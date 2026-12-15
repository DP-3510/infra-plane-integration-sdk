package io.github.dp3510.infra_plane_integration_sdk.setters;
// java
// mvn
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.terminal.TerminalModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.commands.status.*;
import io.github.dp3510.infra_plane_integration_sdk.commands.modules_secrets_management.*;
import io.github.dp3510.infra_plane_integration_sdk.commands.main.*;

public class L1CommandSetter {

    public void processing() {
        processingWithResult();
    }

    public ProcessingResult<Boolean> processingWithResult() {
        try {
            TerminalModule terminal = ModuleManager.getTerminal();

            if (terminal == null)
                return ProcessingResult.success(LogStatus.WARNING, "Terminal module is null. L1 terminal command registration was skipped.", false);

            // main
            ProcessingResult<Boolean> mainCommandsResult = setMainCommands(terminal);

            if (mainCommandsResult == null || !mainCommandsResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to register L1 main commands.");

            // status
            ProcessingResult<Boolean> statusCommandsResult = setStatusCommands(terminal);

            if (statusCommandsResult == null || !statusCommandsResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to register L1 status commands.");

            // modules & secrets management
            ProcessingResult<Boolean> modulesCommandsResult = setModulesAndSecretsManagementCommands(terminal);

            if (modulesCommandsResult == null || !modulesCommandsResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to register L1 modules and secrets management commands.");

            return ProcessingResult.success(LogStatus.INFO, "L1 terminal commands were registered.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while setting L1 terminal commands.", e);
        }
    }

    private ProcessingResult<Boolean> setMainCommands(
        TerminalModule terminal
    ) {
        try {
            ProcessingResult<Boolean> helpCommandResult = terminal.replaceCommand("$ help", new L1HelpCommand());

            if (helpCommandResult == null || !helpCommandResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Failed to register the [$ help] command.");

            return ProcessingResult.success(LogStatus.INFO, "L1 main commands were registered.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while registering L1 main commands.", e);
        }
    }

    private ProcessingResult<Boolean> setStatusCommands(
        TerminalModule terminal
    ) {
        try {
            ProcessingResult<Boolean> allStatsCommandResult = terminal.replaceCommand("$ all-stats", new L1AllCommandStatus());

            if (allStatsCommandResult == null || !allStatsCommandResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Failed to register the [$ all-stats] command.");

            ProcessingResult<Boolean> infraStatsCommandResult = terminal.placeCommand("$ infra-stats", new InfrastructureStatusCommand());

            if (infraStatsCommandResult == null || !infraStatsCommandResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Failed to register the [$ infra-stats] command.");

            return ProcessingResult.success(LogStatus.INFO, "L1 status commands were registered.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while registering L1 status commands.", e);
        }
    }

    private ProcessingResult<Boolean> setModulesAndSecretsManagementCommands(
        TerminalModule terminal
    ) {
        try {
            ProcessingResult<Boolean> loadSecretsCommandResult = terminal.placeCommand("$ ld-infr-sec", new LoadInfrastructureSecretsCommand());

            if (loadSecretsCommandResult == null || !loadSecretsCommandResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Failed to register the [$ ld-infr-sec] command.");

            return ProcessingResult.success(LogStatus.INFO, "L1 modules and secrets management commands were registered.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while registering L1 modules and secrets management commands.", e);
        }
    }
}
