package consumer_example;
// java
// mvn
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.terminal.TerminalModule;
import io.github.dp3510.core.tools.EnvironmentModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// sdk
import io.github.dp3510.infra_plane_integration_sdk.main.L1AppStarter;
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;
import io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.InfraPlaneAdapter;
import io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers.ResponseHandler;
// own

/**
 * Copy-and-adapt entry point for an L2 application consuming
 * io.github.dp-3510:infra-plane-integration-sdk.
 *
 * The SDK ships no application entry point: the consuming application owns
 * this main method, starts the L1 layer through L1AppStarter, and then uses
 * the modules L1 registered in ModuleManager. The environment is read from
 * the process environment; copy one of the templates under expl/environment/
 * and export the variables before running.
 */
public class Main {

    public static void main(
        String[] args
    ) {
        // Optional interactive terminal; the input loop runs on a daemon
        // thread, so it does not pin JVM exit. Without a terminal the L1
        // command registration step is skipped with a warning.
        ModuleManager.initTerminal();

        // L0 core bootstrap + L1 SDK layer (infrastructure module, terminal
        // commands, environment and remote secrets, adapter registration).
        ProcessingResult<Boolean> l1StartResult =
            new L1AppStarter(EnvironmentModule.system()).processingWithResult();

        if (l1StartResult == null || !l1StartResult.getSuccess()) {
            System.exit(1);
            return;
        }

        // L1 registered these documented additional-module keys; an L2
        // service fetches them with a cast, for example:
        //   InfraPlaneAdapter adapter =
        //       (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");
        boolean l1ModulesRegistered =
            ModuleManager.getAdditionalModules("infrastructure-module") instanceof InfrastructureModule &&
            ModuleManager.getAdditionalModules("infra-plane-adapter") instanceof InfraPlaneAdapter &&
            ModuleManager.getAdditionalModules("infra-plane-response-parser") instanceof ResponseHandler;

        if (!l1ModulesRegistered) {
            ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, L1 bootstrap did not register the documented module keys.");
            System.exit(1);
            return;
        }

        TerminalModule terminal = ModuleManager.getTerminal();

        if (terminal != null)
            terminal.start();

        ProcessingResult.success(LogStatus.MESSAGE, "Consumer example completed: L1 layer is running.");
    }
}
