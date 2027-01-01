package io.github.dp3510.infra_plane_integration_sdk.main;
// java
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
// mvn
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.interfaces.lifecycle.LxAppActivityInt;
import io.github.dp3510.core.interfaces.logging.LxLogSinkInt;
import io.github.dp3510.core.interfaces.progress.LxProgressControllerInt;
import io.github.dp3510.core.interfaces.progress.LxProgressSessionInt;
import io.github.dp3510.core.interfaces.lifecycle.LxStoppableInt;
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.VariablesModule;
import io.github.dp3510.core.tools.debugging.LogOutputModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.tools.progress.TerminalProgressMode;
import io.github.dp3510.core.tools.progress.TerminalProgressState;
import io.github.dp3510.core.tools.progress.TerminalProgressStatus;
import io.github.dp3510.core.modules.ExecutionModule;
import io.github.dp3510.core.modules.ProgressModule;
import io.github.dp3510.core.modules.SecurityModule;
import io.github.dp3510.core.terminal.TerminalModule;
// own

public class L1AppStarterTest {

    private RecordingProgressController progressController;
    private final StringBuilder capturedLog = new StringBuilder();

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
        ModuleManager.resetForTests();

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
        stopAppActivityWatchdog();

        // a failsafe keep-alive leaves a NON-DAEMON terminal thread that
        // pins the test JVM: resetForTests clears the latches but does not
        // stop the thread, so it must be joined before the registry reset
        TerminalModule terminal = ModuleManager.getTerminal();

        if (terminal != null)
            terminal.stopAndWait(5000);

        LogOutputModule.getInstance().resetSink();
        ModuleManager.resetForTests();
    }

    private void stopAppActivityWatchdog() {
        if (!ModuleManager.existModule(LxAppActivityInt.class))
            return;

        LxAppActivityInt appActivity = ModuleManager.getModule(LxAppActivityInt.class);

        if (appActivity instanceof LxStoppableInt)
            ((LxStoppableInt) appActivity).stop();
    }

    private Map<String, String> baseEnvironmentValues() {
        Map<String, String> values = new HashMap<>();
        values.put("MAIN_MODULE_CORE_AUTO_START", "true");
        values.put("MAIN_MODULE_APP_NAME", "test-app");
        values.put("MAIN_MODULE_IS_APP_ACTIVE", "false");
        values.put("FILE_LOGGING_ENABLED", "false");
        values.put("DEBUGGING_MODULE_INFO_OUT_PUT", "true");
        values.put("NETWORK_MODULE_SSL_ENABLED", "false");
        values.put("VAULT_MODULE_USE", "false");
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

    private VariablesModule environmentWith(
        Map<String, String> values
    ) {
        return VariablesModule.of(values);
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
        assertEquals(7, l1Session.totalSteps);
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
        assertEquals(7, l1Session.totalSteps);
        assertEquals(7, l1Session.advanceStepCalls);
        assertEquals(TerminalProgressStatus.COMPLETED, l1Session.fetchState().getStatus());
        assertEquals(100, l1Session.fetchState().getPercent());
        assertFalse(l1Session.fetchState().getInterrupted());

        assertTrue(this.capturedLog.toString().contains("L1 terminal command registration was skipped"));
        assertTrue(this.capturedLog.toString().contains("L1 bootstrap completed successfully."));

        // the SDK bootstrap wires the core config modules explicitly:
        // all three are retrievable as typed modules with ARE_SET=true
        SecurityModule securityModule = ModuleManager.getModule(SecurityModule.class);
        assertNotNull(securityModule);
        assertTrue(securityModule.ARE_SET);

        ProgressModule progressModule = ModuleManager.getModule(ProgressModule.class);
        assertNotNull(progressModule);
        assertTrue(progressModule.ARE_SET);

        ExecutionModule executionModule = ModuleManager.getModule(ExecutionModule.class);
        assertNotNull(executionModule);
        assertTrue(executionModule.ARE_SET);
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
        assertEquals(7, l1Session.advanceStepCalls);

        String log = this.capturedLog.toString();
        int envSecretsFailureIndex = log.indexOf("APP_AUTH_CLEAR_KEY");
        int remoteSecretsIndex = log.indexOf("skipping remote infrastructure secrets loading");

        assertTrue(envSecretsFailureIndex >= 0);
        assertTrue(remoteSecretsIndex >= 0);
        assertTrue(envSecretsFailureIndex < remoteSecretsIndex);
    }

    // FAILSAFE MODE (MAIN_MODULE_FAILSAFE_MODE) — the SDK path boots via
    // CoreStarterModule directly, bypassing CoreBootstrapModule, so
    // L1AppStarter owns the failsafe wiring itself; the flag is parsed
    // from the constructor-injected environment at failure time. Flag-on
    // tests replace System.in with an immediate-EOF stream so the
    // NON-DAEMON terminal read loop cannot hang the test JVM, and the
    // terminal is joined before System.in is restored.

    @Test
    void failsafeModeKeepsTerminalAliveOnCoreStartFailure() {
        Map<String, String> values = failingCoreEnvironmentValues();
        values.put("MAIN_MODULE_FAILSAFE_MODE", "true");

        InputStream originalInput = System.in;
        System.setIn(new ByteArrayInputStream(new byte[0]));

        try {
            L1AppStarter starter = new L1AppStarter(environmentWith(values));
            ProcessingResult<Boolean> result = starter.processingWithResult();

            assertFalse(result.getSuccess(), "failsafe mode must not convert the core start failure into a success");
            assertEquals("Cannot proceed, failed to start core layer.", result.getMessage());
            assertNotNull(ModuleManager.getTerminal(), "failsafe mode must initialize the TERMINAL module on core start failure");
            assertTrue(ModuleManager.isKeepAliveTerminalEngaged());
            assertTrue(this.capturedLog.toString().contains("kept the terminal alive for operator access"));
        }
        finally {
            TerminalModule terminal = ModuleManager.getTerminal();

            if (terminal != null)
                terminal.stopAndWait(5000);

            System.setIn(originalInput);
        }
    }

    @Test
    void failsafeModeKeepsTerminalAliveOnL1BootstrapFailure() {
        Map<String, String> values = baseEnvironmentValues();
        values.remove("APP_AUTH_CLEAR_KEY");
        values.put("MAIN_MODULE_FAILSAFE_MODE", "true");

        InputStream originalInput = System.in;
        System.setIn(new ByteArrayInputStream(new byte[0]));

        try {
            L1AppStarter starter = new L1AppStarter(environmentWith(values));
            ProcessingResult<Boolean> result = starter.processingWithResult();

            assertFalse(result.getSuccess(), "failsafe mode must not convert the L1 bootstrap failure into a success");
            assertNotNull(result.getMessage());
            assertNotNull(ModuleManager.getTerminal(), "failsafe mode must initialize the TERMINAL module on L1 bootstrap failure");
            assertTrue(ModuleManager.isKeepAliveTerminalEngaged());
            assertTrue(this.capturedLog.toString().contains("kept the terminal alive for operator access"));
        }
        finally {
            TerminalModule terminal = ModuleManager.getTerminal();

            if (terminal != null)
                terminal.stopAndWait(5000);

            System.setIn(originalInput);
        }
    }

    @Test
    void failsafeModeAbsentLeavesTerminalUninitializedOnCoreStartFailure() {
        L1AppStarter starter = new L1AppStarter(environmentWith(failingCoreEnvironmentValues()));
        ProcessingResult<Boolean> result = starter.processingWithResult();

        assertFalse(result.getSuccess());
        assertNull(ModuleManager.getTerminal(), "failsafe off must not initialize the TERMINAL module on core start failure");
        assertFalse(ModuleManager.isKeepAliveTerminalEngaged());
    }

    @Test
    void failsafeModeFalseLeavesTerminalUninitializedOnL1BootstrapFailure() {
        Map<String, String> values = baseEnvironmentValues();
        values.remove("APP_AUTH_CLEAR_KEY");
        values.put("MAIN_MODULE_FAILSAFE_MODE", "false");

        L1AppStarter starter = new L1AppStarter(environmentWith(values));
        ProcessingResult<Boolean> result = starter.processingWithResult();

        assertFalse(result.getSuccess());
        assertNull(ModuleManager.getTerminal(), "an explicit failsafe=false must not initialize the TERMINAL module on L1 bootstrap failure");
        assertFalse(ModuleManager.isKeepAliveTerminalEngaged());
    }

    @Test
    void failsafeModeUnparsableFallsBackToDisabled() {
        Map<String, String> values = baseEnvironmentValues();
        values.remove("APP_AUTH_CLEAR_KEY");
        values.put("MAIN_MODULE_FAILSAFE_MODE", "not-a-boolean");

        L1AppStarter starter = new L1AppStarter(environmentWith(values));
        ProcessingResult<Boolean> result = starter.processingWithResult();

        assertFalse(result.getSuccess());
        assertNull(ModuleManager.getTerminal(), "an unparsable failsafe flag must fall back to the default (off)");
        assertFalse(ModuleManager.isKeepAliveTerminalEngaged());
    }

    @Test
    void failsafeModeDoesNotEngageOnAutoStartDisabledSuccess() {
        Map<String, String> values = baseEnvironmentValues();
        values.put("MAIN_MODULE_CORE_AUTO_START", "false");
        values.put("MAIN_MODULE_FAILSAFE_MODE", "true");

        L1AppStarter starter = new L1AppStarter(environmentWith(values));
        ProcessingResult<Boolean> result = starter.processingWithResult();

        assertTrue(result.getSuccess());
        assertNull(ModuleManager.getTerminal(), "failsafe mode only affects the failure path; a successful bootstrap must not start the terminal");
        assertFalse(ModuleManager.isKeepAliveTerminalEngaged());
    }

    // same failure injection as the core failsafe precedent
    // (CoreBootstrapFailsafeModeTest): an unsupported NETWORK_MODULE_TLS_VERSION fails
    // inside the additional-modules build so CoreStarterModule returns a
    // failure ProcessingResult; MAIN_MODULE_FAILSAFE_MODE is added by the
    // caller
    private Map<String, String> failingCoreEnvironmentValues() {
        Map<String, String> values = baseEnvironmentValues();
        values.put("NETWORK_MODULE_SSL_ENABLED", "false");
        values.put("VAULT_MODULE_USE", "false");
        values.put("BUILD_DEFAULT_HTTP_CLIENT", "false");
        values.put("BUILD_CUSTOM_HTTP_CLIENT", "false");
        values.put("BUILD_TRUST_EVERY_ONE_HTTP_CLIENT", "false");
        values.put("NETWORK_MODULE_TLS_VERSION", "TLSv1.0");
        return values;
    }
}
