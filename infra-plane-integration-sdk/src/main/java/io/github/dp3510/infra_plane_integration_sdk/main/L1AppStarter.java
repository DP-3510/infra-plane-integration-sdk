package io.github.dp3510.infra_plane_integration_sdk.main;
// java
// mvn
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.tools.Environment;
import io.github.dp3510.core.interfaces.LxAppStarterInt;
import io.github.dp3510.core.interfaces.LxTerminalProgressControllerInt;
import io.github.dp3510.core.interfaces.LxTerminalProgressInt;
import io.github.dp3510.core.interfaces.LxTerminalProgressTaskInt;
import io.github.dp3510.core.main.CoreStarter;
import io.github.dp3510.core.main.ModuleManager;
import io.github.dp3510.core.tools.progress.TerminalProgressRunner;
// own
import io.github.dp3510.infra_plane_integration_sdk.builders.L1ModuleBuilderController;
import io.github.dp3510.infra_plane_integration_sdk.loaders.L1DataLoadController;
import io.github.dp3510.infra_plane_integration_sdk.setters.L1CommandSetter;
import io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.main.InfraPlaneAdapter;

public class L1AppStarter implements LxAppStarterInt {
    
    private final Environment environment;

    public L1AppStarter() {
        this(ModuleManager.getEnvironment());
    }

    public L1AppStarter(
        Environment environment
    ) {
        this.environment = environment == null ? ModuleManager.getEnvironment() : environment;
    }

    public void processing() {
        processingWithResult();
    }

    public ProcessingResult<Boolean> processingWithResult() {
        try {
            CoreStarter coreStarter = new CoreStarter(null, environment);
            ProcessingResult<Boolean> coreStartResult = coreStarter.processingWithResult();

            if (!coreStartResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to start core layer.", false);

            LxTerminalProgressControllerInt progressController = ModuleManager.getTerminalProgressController();

            if (progressController == null)
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to initialize terminal progress controller.", false);

            TerminalProgressRunner progressRunner = new TerminalProgressRunner(progressController);

            return progressRunner.processing("l1-bootstrap", 6, new LxTerminalProgressTaskInt() {
                @Override
                public ProcessingResult<Boolean> processing(
                    LxTerminalProgressInt progress
                ) {
                    try {
                        ProcessingResult.success(LogStatus.MESSAGE, "<=== L1 INFRA-PLANE-INTEGRATION-SDK STARTED ===>");
                        progress.advanceStep();

                        if (!ModuleManager.getMainConfigurations().CORE_AUTO_START)
                            return ProcessingResult.success(LogStatus.MESSAGE, "L1 bootstrap completed successfully. Full bootstrap is disabled.", true);

                        ProcessingResult<Boolean> configModulesResult = new L1ModuleBuilderController(environment).buildAdditionalConfigModules();
                        progress.advanceStep();

                        if (!configModulesResult.getSuccess())
                            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to build L1 additional config modules.", false);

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
