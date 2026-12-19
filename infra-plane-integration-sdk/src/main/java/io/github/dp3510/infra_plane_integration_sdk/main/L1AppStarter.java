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
import io.github.dp3510.core.lifecycle.TerminalKeepAliveModule;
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

            if (!coreStartResult.getSuccess()) {
                ProcessingResult<Boolean> bootstrapFailureResult = ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to start core layer.", false);
                tryFailsafeTerminalKeepAlive(bootstrapFailureResult.getMessage());
                return bootstrapFailureResult;
            }

            LxProgressControllerInt progressController = ModuleManager.getTerminalProgressController();

            if (progressController == null) {
                ProcessingResult<Boolean> bootstrapFailureResult = ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to initialize terminal progress controller.", false);
                tryFailsafeTerminalKeepAlive(bootstrapFailureResult.getMessage());
                return bootstrapFailureResult;
            }

            TerminalProgressRunnerModule progressRunner = new TerminalProgressRunnerModule(progressController);

            ProcessingResult<Boolean> l1BootstrapResult = progressRunner.processing("l1-bootstrap", 7, new LxProgressTaskInt() {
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

            // the runner returns the task result unchanged, so a single
            // check here covers every failure exit inside the task
            if (!l1BootstrapResult.getSuccess()) {
                tryFailsafeTerminalKeepAlive(l1BootstrapResult.getMessage());
                return l1BootstrapResult;
            }

            return l1BootstrapResult;
        }
        catch (Exception e) {
            ProcessingResult<Boolean> bootstrapExceptionResult = ProcessingResult.error(LogStatus.EXCEPTION, "Exception while starting L1AppStarter.", e);
            tryFailsafeTerminalKeepAlive(bootstrapExceptionResult.getMessage());
            return bootstrapExceptionResult;
        }
    }

    // failsafe mode (MAIN_MODULE_FAILSAFE_MODE, default false): on an L1
    // bootstrap failure the process must not die without operator access,
    // so the TERMINAL module is initialized NON-DAEMON and started
    // regardless of the normal bootstrap outcome — the non-daemon input
    // loop then pins JVM exit exactly like an interactive session. The
    // flag is read from the constructor-injected environment at failure
    // time (NOT ModuleManager.getEnvironment()) because this SDK path
    // bypasses CoreBootstrapModule; any parse problem falls back to the
    // default (off). The original failure ProcessingResult is returned
    // unchanged — upper layers still see the failure honestly. The
    // keep-alive itself is delegated to
    // TerminalKeepAliveModule.ensureNonDaemonTerminalAlive (shared with
    // the core failsafe and the shutdown suppression layer): an existing
    // inactive terminal is upgraded to non-daemon IN PLACE so its command
    // registry survives, and an already-active session is a no-op
    // success. LIMITATION: a caller that invokes System.exit() on the
    // failure result still exits the process — failsafe keeps the JVM
    // alive only when the caller returns normally. A terminal failure
    // here is logged and swallowed so it never masks the original
    // bootstrap failure.
    private void tryFailsafeTerminalKeepAlive(
        String failureMessage
    ) {
        try {
            ProcessingResult<Boolean> failsafeModeResult = this.environment == null
                ? null
                : this.environment.parseBoolean("MAIN_MODULE_FAILSAFE_MODE", false);

            if (failsafeModeResult == null ||
                !failsafeModeResult.getSuccess() ||
                !failsafeModeResult.getData()
            )
                return;

            // the shared keep-alive helper owns the terminal lifecycle:
            // it initializes or upgrades the TERMINAL module to non-daemon
            // in place (preserving its command registry), marks
            // KEEP_ALIVE_TERMINAL_ENGAGED before start(), and is a no-op
            // success when a session is already active
            ProcessingResult<Boolean> keepAliveResult = TerminalKeepAliveModule.ensureNonDaemonTerminalAlive();

            if (keepAliveResult.getSuccess()) {
                ProcessingResult.error(LogStatus.WARNING, "L1 bootstrap failed but failsafe mode [MAIN_MODULE_FAILSAFE_MODE=true] kept the terminal alive for operator access. Failure [" + failureMessage + "].");
            }
            else {
                ProcessingResult.error(LogStatus.WARNING, "L1 bootstrap failed and failsafe mode [MAIN_MODULE_FAILSAFE_MODE=true] is set, but the terminal keep-alive failed. Failure [" + failureMessage + "].");
            }
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while applying failsafe mode after L1 bootstrap failure.", e);
        }
    }
}
