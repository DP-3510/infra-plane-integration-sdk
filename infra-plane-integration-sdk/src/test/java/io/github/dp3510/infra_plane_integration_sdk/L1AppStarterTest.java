package io.github.dp3510.infra_plane_integration_sdk;
// java
import java.lang.reflect.Method;
import java.net.http.HttpClient;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
// mvn
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.interfaces.lifecycle.LxAppActivityInt;
import io.github.dp3510.core.interfaces.environment.LxEnvironmentInt;
import io.github.dp3510.core.interfaces.logging.LxLogSinkInt;
import io.github.dp3510.core.interfaces.progress.LxProgressControllerInt;
import io.github.dp3510.core.interfaces.progress.LxProgressSessionInt;
import io.github.dp3510.core.interfaces.lifecycle.LxStoppableInt;
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.interfaces.environment.LxSecretStoreInt;
import io.github.dp3510.core.tools.EnvironmentModule;
import io.github.dp3510.core.tools.debugging.LogOutputModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.tools.progress.TerminalProgressMode;
import io.github.dp3510.core.tools.progress.TerminalProgressState;
import io.github.dp3510.core.tools.progress.TerminalProgressStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.main.L1AppStarter;

public class L1AppStarterTest {

    private static final String INFRASTRUCTURE_MODULE_KEY = "infrastructure-module";
    private static final String INFRA_PLANE_RESPONSE_PARSER_KEY = "infra-plane-response-parser";
    private static final String INFRA_PLANE_ADAPTER_KEY = "infra-plane-adapter";

    private RecordingProgressController progressController;
    private final StringBuilder capturedLog = new StringBuilder();

    private LxEnvironmentInt previousEnvironment;
    private HttpClient previousCustomHttpClient;
    private HttpClient previousDefaultHttpClient;
    private HttpClient previousTrustEveryOneHttpClient;
    private LxProgressControllerInt previousProgressController;
    private final Map<Class<?>, Object> previousTypedModules = new HashMap<>();
    private final Map<String, Object> previousAdditionalModules = new HashMap<>();
    private final Map<String, char[]> previousSecrets = new HashMap<>();

    private static class RecordingProgress implements LxProgressSessionInt {

        private final String progressName;
        private final TerminalProgressMode mode;
        private final long totalSteps;

        private int percent;
        private long completedSteps;
        private long skippedSteps;
        private TerminalProgressStatus status;
        private boolean interrupted;
        private long updateSequence;
        private long advanceStepCalls;

        RecordingProgress(
            String progressName,
            TerminalProgressMode mode,
            long totalSteps
        ) {
            this.progressName = progressName;
            this.mode = mode;
            this.totalSteps = totalSteps;
            this.percent = 0;
            this.completedSteps = 0;
            this.skippedSteps = 0;
            this.status = TerminalProgressStatus.RUNNING;
            this.interrupted = false;
            this.updateSequence = 0;
            this.advanceStepCalls = 0;
        }

        @Override
        public ProcessingResult<TerminalProgressState> updatePercent(
            int percent
        ) {
            this.percent = percent;
            this.updateSequence++;
            return ProcessingResult.success(LogStatus.INFO, "Progress percent updated.", fetchState());
        }

        @Override
        public ProcessingResult<TerminalProgressState> updateSteps(
            long completedSteps
        ) {
            this.completedSteps = completedSteps;
            recalculatePercent();
            this.updateSequence++;
            return ProcessingResult.success(LogStatus.INFO, "Progress steps updated.", fetchState());
        }

        @Override
        public ProcessingResult<TerminalProgressState> advanceStep() {
            this.advanceStepCalls++;
            this.completedSteps++;
            recalculatePercent();
            this.updateSequence++;
            return ProcessingResult.success(LogStatus.INFO, "Progress step advanced.", fetchState());
        }

        @Override
        public ProcessingResult<TerminalProgressState> advanceSteps(
            long steps
        ) {
            this.completedSteps += steps;
            recalculatePercent();
            this.updateSequence++;
            return ProcessingResult.success(LogStatus.INFO, "Progress steps advanced.", fetchState());
        }

        @Override
        public ProcessingResult<TerminalProgressState> advanceSkippedSteps(
            long steps
        ) {
            this.skippedSteps += steps;
            recalculatePercent();
            this.updateSequence++;
            return ProcessingResult.success(LogStatus.INFO, "Progress skipped steps advanced.", fetchState());
        }

        @Override
        public ProcessingResult<TerminalProgressState> markInterrupted() {
            this.interrupted = true;
            this.updateSequence++;
            return ProcessingResult.success(LogStatus.INFO, "Progress was marked as interrupted.", fetchState());
        }

        @Override
        public ProcessingResult<TerminalProgressState> complete() {
            this.status = TerminalProgressStatus.COMPLETED;
            this.percent = 100;
            this.completedSteps = Math.max(this.completedSteps, this.totalSteps - this.skippedSteps);
            this.updateSequence++;
            return ProcessingResult.success(LogStatus.INFO, "Progress completed.", fetchState());
        }

        @Override
        public ProcessingResult<TerminalProgressState> completeInterrupted() {
            this.status = TerminalProgressStatus.INTERRUPTED;
            this.interrupted = true;
            this.percent = 100;
            this.completedSteps = Math.max(this.completedSteps, this.totalSteps - this.skippedSteps);
            this.updateSequence++;
            return ProcessingResult.success(LogStatus.INFO, "Progress was interrupted.", fetchState());
        }

        @Override
        public ProcessingResult<TerminalProgressState> completeFailed() {
            this.status = TerminalProgressStatus.FAILED;
            this.updateSequence++;
            return ProcessingResult.success(LogStatus.INFO, "Progress failed.", fetchState());
        }

        @Override
        public TerminalProgressState fetchState() {
            return new TerminalProgressState(
                "test-progress-id",
                this.progressName,
                this.mode,
                this.percent,
                this.completedSteps,
                this.skippedSteps,
                this.totalSteps,
                this.status,
                this.interrupted,
                this.updateSequence,
                System.nanoTime(),
                null,
                -1,
                0,
                System.nanoTime()
            );
        }

        private void recalculatePercent() {
            if (this.mode != TerminalProgressMode.STEPS || this.totalSteps < 1)
                return;

            this.percent = (int) ((this.completedSteps + this.skippedSteps) * 100 / this.totalSteps);
        }
    }

    private static class RecordingProgressController implements LxProgressControllerInt {

        private final List<RecordingProgress> sessions = new ArrayList<>();
        private RecordingProgress activeProgress;

        @Override
        public ProcessingResult<LxProgressSessionInt> startProgress(
            String progressName
        ) {
            RecordingProgress progress = new RecordingProgress(progressName, TerminalProgressMode.PERCENT, 0);
            this.sessions.add(progress);
            this.activeProgress = progress;
            return ProcessingResult.success(LogStatus.INFO, "Progress session started.", progress);
        }

        @Override
        public ProcessingResult<LxProgressSessionInt> startProgress(
            String progressName,
            String progressDescription
        ) {
            return startProgress(progressName);
        }

        @Override
        public ProcessingResult<LxProgressSessionInt> startStepProgress(
            String progressName,
            long totalSteps
        ) {
            RecordingProgress progress = new RecordingProgress(progressName, TerminalProgressMode.STEPS, totalSteps);
            this.sessions.add(progress);
            this.activeProgress = progress;
            return ProcessingResult.success(LogStatus.INFO, "Step progress session started.", progress);
        }

        @Override
        public ProcessingResult<LxProgressSessionInt> startStepProgress(
            String progressName,
            long totalSteps,
            String progressDescription
        ) {
            return startStepProgress(progressName, totalSteps);
        }

        @Override
        public ProcessingResult<LxProgressSessionInt> startProgress(
            String progressName,
            String progressDescription,
            LxProgressSessionInt parentProgress
        ) {
            return startProgress(progressName, progressDescription);
        }

        @Override
        public ProcessingResult<LxProgressSessionInt> startStepProgress(
            String progressName,
            long totalSteps,
            String progressDescription,
            LxProgressSessionInt parentProgress
        ) {
            return startStepProgress(progressName, totalSteps, progressDescription);
        }

        @Override
        public boolean hasActiveProgress() {
            return this.activeProgress != null && this.activeProgress.fetchState().getStatus() == TerminalProgressStatus.RUNNING;
        }

        @Override
        public TerminalProgressState fetchActiveState() {
            if (this.activeProgress == null)
                return null;

            TerminalProgressState state = this.activeProgress.fetchState();
            return state.isFinal() ? null : state;
        }

        @Override
        public List<TerminalProgressState> fetchActiveStates() {
            List<TerminalProgressState> states = new ArrayList<>();

            for (int i = 0; i < this.sessions.size(); i++) {
                TerminalProgressState state = this.sessions.get(i).fetchState();

                if (!state.isFinal())
                    states.add(state);
            }

            return states;
        }

        RecordingProgress fetchSession(
            String progressName
        ) {
            for (int i = 0; i < this.sessions.size(); i++) {
                RecordingProgress session = this.sessions.get(i);

                if (session.progressName.equals(progressName))
                    return session;
            }

            return null;
        }
    }

    @BeforeEach
    void setUp() {
        snapshotSharedState();
        cleanupSharedState();

        ModuleManager.setCustomHttpClient(null);
        ModuleManager.setDefaultHttpClient(null);
        ModuleManager.setTrustEveryOneHttpClient(null);

        this.progressController = new RecordingProgressController();
        ModuleManager.setTerminalProgressController(this.progressController);

        LogOutputModule.getInstance().setSink(new LxLogSinkInt() {
            @Override
            public void print(
                String output,
                boolean isErrorStream
            ) {
                L1AppStarterTest.this.capturedLog.append(output);
            }
        });
    }

    @AfterEach
    void tearDown() {
        LogOutputModule.getInstance().resetSink();
        restoreSharedState();
    }

    private void snapshotSharedState() {
        this.previousEnvironment = ModuleManager.getEnvironment();
        this.previousCustomHttpClient = ModuleManager.getCustomHttpClient();
        this.previousDefaultHttpClient = ModuleManager.getDefaultHttpClient();
        this.previousTrustEveryOneHttpClient = ModuleManager.getTrustEveryOneHttpClient();
        this.previousProgressController = ModuleManager.getTerminalProgressController();

        snapshotTypedModules();
        snapshotAdditionalModules();
        snapshotSecrets();
    }

    private void snapshotTypedModules() {
        this.previousTypedModules.clear();

        Set<Class<?>> moduleTypes = ModuleManager.getTypedModuleTypes();
        List<Class<?>> moduleTypeList = new ArrayList<>(moduleTypes);

        for (int i = 0; i < moduleTypeList.size(); i++) {
            Class<?> moduleType = moduleTypeList.get(i);
            this.previousTypedModules.put(moduleType, ModuleManager.getModule(moduleType));
        }
    }

    private void snapshotAdditionalModules() {
        this.previousAdditionalModules.clear();

        snapshotAdditionalModule(INFRASTRUCTURE_MODULE_KEY);
        snapshotAdditionalModule(INFRA_PLANE_RESPONSE_PARSER_KEY);
        snapshotAdditionalModule(INFRA_PLANE_ADAPTER_KEY);
    }

    private void snapshotAdditionalModule(
        String key
    ) {
        Object module = ModuleManager.getAdditionalModules(key);

        if (module != null)
            this.previousAdditionalModules.put(key, module);
    }

    private void snapshotSecrets() {
        this.previousSecrets.clear();

        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();

        if (secretManager == null)
            return;

        Set<String> keys = secretManager.keySet();
        List<String> keyList = new ArrayList<>(keys);

        for (int i = 0; i < keyList.size(); i++) {
            String key = keyList.get(i);
            ProcessingResult<char[]> secretResult = secretManager.get(key);

            if (secretResult.getSuccess() && secretResult.getData() != null)
                this.previousSecrets.put(key, secretResult.getData());
        }
    }

    private void restoreSharedState() {
        stopAppActivityWatchdog();
        cleanupSharedState();
        restoreTypedModules();
        restoreAdditionalModules();
        restoreSecrets();

        ModuleManager.setEnvironment(this.previousEnvironment);
        ModuleManager.setCustomHttpClient(this.previousCustomHttpClient);
        ModuleManager.setDefaultHttpClient(this.previousDefaultHttpClient);
        ModuleManager.setTrustEveryOneHttpClient(this.previousTrustEveryOneHttpClient);
        ModuleManager.setTerminalProgressController(this.previousProgressController);
    }

    private void restoreTypedModules() {
        // drop typed modules registered while the test ran
        Set<Class<?>> currentTypes = ModuleManager.getTypedModuleTypes();
        List<Class<?>> addedTypes = new ArrayList<>();

        for (Class<?> moduleType : currentTypes) {
            if (!this.previousTypedModules.containsKey(moduleType))
                addedTypes.add(moduleType);
        }

        for (int i = 0; i < addedTypes.size(); i++)
            ModuleManager.removeModule(addedTypes.get(i));

        // restore the previous typed module instances; storeModule removes
        // the entry when the previous module was absent
        List<Map.Entry<Class<?>, Object>> entries = new ArrayList<>(this.previousTypedModules.entrySet());

        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<Class<?>, Object> entry = entries.get(i);
            Class<?> moduleType = entry.getKey();
            Object previousModule = entry.getValue();

            if (ModuleManager.getModule(moduleType) == previousModule)
                continue;

            restoreTypedModule(moduleType, previousModule);
        }
    }

    private <T> void restoreTypedModule(
        Class<T> moduleType,
        Object module
    ) {
        ModuleManager.getModuleRegistry().storeModule(moduleType, moduleType.cast(module));
    }

    private void stopAppActivityWatchdog() {
        if (!ModuleManager.existModule(LxAppActivityInt.class))
            return;

        LxAppActivityInt appActivity = ModuleManager.getModule(LxAppActivityInt.class);

        if (appActivity instanceof LxStoppableInt)
            ((LxStoppableInt) appActivity).stop();
    }

    private void restoreAdditionalModules() {
        List<Map.Entry<String, Object>> entries = new ArrayList<>(this.previousAdditionalModules.entrySet());

        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<String, Object> entry = entries.get(i);
            ModuleManager.addAdditionalModule(entry.getKey(), entry.getValue());
        }
    }

    private void restoreSecrets() {
        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();

        if (secretManager == null)
            return;

        secretManager.clear();

        List<Map.Entry<String, char[]>> entries = new ArrayList<>(this.previousSecrets.entrySet());

        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<String, char[]> entry = entries.get(i);
            secretManager.put(entry.getKey(), entry.getValue());
        }
    }

    private void cleanupSharedState() {
        ModuleManager.removeAdditionalModule(INFRASTRUCTURE_MODULE_KEY);
        ModuleManager.removeAdditionalModule(INFRA_PLANE_RESPONSE_PARSER_KEY);
        ModuleManager.removeAdditionalModule(INFRA_PLANE_ADAPTER_KEY);

        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();

        if (secretManager != null)
            secretManager.clear();
    }

    private Map<String, String> baseEnvironmentValues() {
        Map<String, String> values = new HashMap<>();
        values.put("MAIN_MODULE_CORE_AUTO_START", "true");
        values.put("MAIN_MODULE_APP_NAME", "test-app");
        values.put("MAIN_MODULE_IS_APP_ACTIVE", "false");
        values.put("FILE_LOGGING_ENABLED", "false");
        values.put("DEBUGGING_MODULE_INFO_OUT_PUT", "true");
        values.put("SSL_ENABLED", "false");
        values.put("VAULT_USE", "false");
        values.put("IS_SERVICE", "true");
        values.put("IS_SERVER", "false");
        values.put("IS_CONNECTED_TO_INFRASTRUCTURE", "true");
        values.put("INFRASTRUCTURE_SERVER_PROTOCOL", "http");
        values.put("INFRASTRUCTURE_SERVER_HOST", "localhost");
        values.put("INFRASTRUCTURE_SERVER_PORT", "8080");
        values.put("HAS_REMOTE_CONFIG", "true");
        values.put("REMOTE_CONFIG_NAME", "test-config");
        values.put("REMOTE_CONFIG_AUTO_LOAD", "true");
        values.put("HAS_REMOTE_SERVICE_REPORT", "false");
        values.put("REMOTE_SERVICE_REPORT_NAME", "test-report");
        values.put("APP_AUTH_CLEAR_KEY", "test-clear-key");
        values.put("APP_ACCESS_TOKEN", "test-access-token");
        return values;
    }

    private EnvironmentModule environmentWith(
        Map<String, String> values
    ) {
        return EnvironmentModule.of(values);
    }

    @Test
    void processingIsVoidAndProcessingWithResultReturnsBooleanResult() throws Exception {
        Method processingMethod = L1AppStarter.class.getMethod("processing");
        Method processingWithResultMethod = L1AppStarter.class.getMethod("processingWithResult");

        assertEquals(void.class, processingMethod.getReturnType());
        assertEquals(ProcessingResult.class, processingWithResultMethod.getReturnType());
    }

    @Test
    void autoStartDisabledReturnsSuccessAfterFirstStep() {
        Map<String, String> values = baseEnvironmentValues();
        values.put("MAIN_MODULE_CORE_AUTO_START", "false");

        L1AppStarter starter = new L1AppStarter(environmentWith(values));
        ProcessingResult<Boolean> result = starter.processingWithResult();

        assertTrue(result.getSuccess());
        assertTrue(result.getData());

        RecordingProgress l1Session = this.progressController.fetchSession("l1-bootstrap");
        assertNotNull(l1Session);
        assertEquals(6, l1Session.totalSteps);
        assertEquals(1, l1Session.advanceStepCalls);
        assertEquals(TerminalProgressStatus.COMPLETED, l1Session.fetchState().getStatus());
        assertEquals(100, l1Session.fetchState().getPercent());
        assertFalse(l1Session.fetchState().getInterrupted());
    }

    @Test
    void fullBootstrapWithoutTerminalSucceedsWithWarningSkip() {
        L1AppStarter starter = new L1AppStarter(environmentWith(baseEnvironmentValues()));
        ProcessingResult<Boolean> result = starter.processingWithResult();

        assertTrue(result.getSuccess());
        assertTrue(result.getData());

        RecordingProgress l1Session = this.progressController.fetchSession("l1-bootstrap");
        assertNotNull(l1Session);
        assertEquals(6, l1Session.totalSteps);
        assertEquals(6, l1Session.advanceStepCalls);
        assertEquals(TerminalProgressStatus.COMPLETED, l1Session.fetchState().getStatus());
        assertEquals(100, l1Session.fetchState().getPercent());
        assertFalse(l1Session.fetchState().getInterrupted());

        assertTrue(this.capturedLog.toString().contains("L1 terminal command registration was skipped"));
        assertTrue(this.capturedLog.toString().contains("L1 bootstrap completed successfully."));
    }

    @Test
    void missingAuthClearKeyFailsBootstrapWithoutInterruption() {
        Map<String, String> values = baseEnvironmentValues();
        values.remove("APP_AUTH_CLEAR_KEY");

        L1AppStarter starter = new L1AppStarter(environmentWith(values));
        ProcessingResult<Boolean> result = starter.processingWithResult();

        assertFalse(result.getSuccess());
        assertFalse(result.getData());

        RecordingProgress l1Session = this.progressController.fetchSession("l1-bootstrap");
        assertNotNull(l1Session);
        assertEquals(TerminalProgressStatus.FAILED, l1Session.fetchState().getStatus());
        assertNotEquals(TerminalProgressStatus.INTERRUPTED, l1Session.fetchState().getStatus());
        assertFalse(l1Session.fetchState().getInterrupted());
        assertEquals(6, l1Session.advanceStepCalls);

        String log = this.capturedLog.toString();
        int envSecretsFailureIndex = log.indexOf("APP_AUTH_CLEAR_KEY");
        int remoteSecretsIndex = log.indexOf("skipping remote infrastructure secrets loading");

        assertTrue(envSecretsFailureIndex >= 0);
        assertTrue(remoteSecretsIndex >= 0);
        assertTrue(envSecretsFailureIndex < remoteSecretsIndex);
    }
}
