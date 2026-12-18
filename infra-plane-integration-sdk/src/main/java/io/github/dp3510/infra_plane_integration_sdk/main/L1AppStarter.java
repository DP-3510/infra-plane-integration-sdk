package io.github.dp3510.infra_plane_integration_sdk.main;
// java
// mvn
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.interfaces.lifecycle.LxAppStarterInt;
import io.github.dp3510.core.interfaces.environment.LxEnvironmentInt;
import io.github.dp3510.core.interfaces.progress.LxProgressControllerInt;
import io.github.dp3510.core.interfaces.progress.LxProgressSessionInt;
import io.github.dp3510.core.interfaces.progress.LxProgressTaskInt;
import io.github.dp3510.core.core.CoreStarterModule;
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.modules.MainModule;
import io.github.dp3510.core.tools.progress.TerminalProgressRunnerModule;
// own
import io.github.dp3510.infra_plane_integration_sdk.builders.L1ModuleBuilderController;
import io.github.dp3510.infra_plane_integration_sdk.loaders.L1DataLoadController;
import io.github.dp3510.infra_plane_integration_sdk.setters.L1CommandSetter;
import io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.InfraPlaneAdapter;

public class L1AppStarter implements LxAppStarterInt {
    
    private final LxEnvironmentInt environment;

    public L1AppStarter() {
        this(ModuleManager.getEnvironment());
    }

    public L1AppStarter(
        LxEnvironmentInt environment
    ) {
        this.environment = environment == null ? ModuleManager.getEnvironment() : environment;
    }

    public void processing() {
        processingWithResult();
    }

    public ProcessingResult<Boolean> processingWithResult() {
        try {
            CoreStarterModule coreStarter = new CoreStarterModule(null, environment);
            ProcessingResult<Boolean> coreStartResult = coreStarter.processingWithResult();

            if (!coreStartResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to start core layer.", false);

            LxProgressControllerInt progressController = ModuleManager.getTerminalProgressController();

            if (progressController == null)
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to initialize terminal progress controller.", false);

            TerminalProgressRunnerModule progressRunner = new TerminalProgressRunnerModule(progressController);

            return progressRunner.processing("l1-bootstrap", 7, new LxProgressTaskInt() {
                @Override
                public ProcessingResult<Boolean> processing(
                    LxProgressSessionInt progress
                ) {
                    try {
                        ProcessingResult.success(LogStatus.MESSAGE, "<=== L1 INFRA-PLANE-INTEGRATION-SDK STARTED ===>");
                        progress.advanceStep();

                        MainModule mainModule = ModuleManager.getMainModule();

                        if (mainModule == null)
                            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, main module is null.", false);

                        if (!mainModule.CORE_AUTO_START)
                            return ProcessingResult.success(LogStatus.MESSAGE, "L1 bootstrap completed successfully. Full bootstrap is disabled.", true);

                        L1ModuleBuilderController l1ModuleBuilderController = new L1ModuleBuilderController(environment);

                        // core config modules are wired before the L1
                        // additional modules because SDK modules and tools
                        // may consume them (execution engine, security
                        // token issuance, terminal progress rendering)
                        ProcessingResult<Boolean> coreConfigModulesResult = l1ModuleBuilderController.buildCoreConfigModules();
                        progress.advanceStep();

                        if (!coreConfigModulesResult.getSuccess())
                            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to build core config modules.", false);

                        ProcessingResult<Boolean> additionalModulesResult = l1ModuleBuilderController.buildAdditionalModules();
                        progress.advanceStep();

                        if (!additionalModulesResult.getSuccess())
                            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to build L1 additional modules.", false);

                        ProcessingResult<Boolean> commandSetterResult = new L1CommandSetter().processingWithResult();
                        progress.advanceStep();

                        boolean adapterRegistrationFailed = false;

                        if (ModuleManager.getAdditionalModules("infra-plane-adapter") instanceof InfraPlaneAdapter)
                            ProcessingResult.success(LogStatus.WARNING, "The infra-plane adapter is already registered.", true);
                        else {
                            adapterRegistrationFailed =
                                !ModuleManager.addAdditionalModule("infra-plane-adapter", new InfraPlaneAdapter()) ||
                                !(ModuleManager.getAdditionalModules("infra-plane-adapter") instanceof InfraPlaneAdapter);

                            if (adapterRegistrationFailed)
                                ProcessingResult.error(LogStatus.ERROR, "Failed to register the infra-plane adapter.");
                        }

                        progress.advanceStep();

                        L1DataLoadController l1DataLoadController = new L1DataLoadController(environment);
                        ProcessingResult<Boolean> envSecretsResult = l1DataLoadController.loadEnvSecrets();
                        progress.advanceStep();

                        ProcessingResult<Boolean> remoteSecretsResult = l1DataLoadController.loadRemoteSecrets();
                        progress.advanceStep();

                        boolean integrationStepsFailed =
                            commandSetterResult == null ||
                            !commandSetterResult.getSuccess() ||
                            adapterRegistrationFailed ||
                            envSecretsResult == null ||
                            !envSecretsResult.getSuccess() ||
                            remoteSecretsResult == null ||
                            !remoteSecretsResult.getSuccess();

                        if (integrationStepsFailed)
                            return ProcessingResult.error(LogStatus.ERROR, "L1 bootstrap completed with failed integration steps.", false);

                        ProcessingResult.success(LogStatus.MESSAGE, "<=== L1 INFRA-PLANE-INTEGRATION-SDK LAYER LOGS ENDS HERE ===>");

                        return ProcessingResult.success(LogStatus.MESSAGE, "L1 bootstrap completed successfully.", true);
                    }
                    catch (Exception e) {
                        return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while starting L1AppStarter.", e);
                    }
                }
            });
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while starting L1AppStarter.", e);
        }
    }
}
