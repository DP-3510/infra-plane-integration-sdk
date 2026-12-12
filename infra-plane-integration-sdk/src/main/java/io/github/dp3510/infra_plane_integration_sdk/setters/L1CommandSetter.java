package io.github.dp3510.infra_plane_integration_sdk.setters;
// java
// mvn
// core
import io.github.dp3510.core.main.ModuleManager;
import io.github.dp3510.core.terminal.Terminal;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.commands.status.*;
import io.github.dp3510.infra_plane_integration_sdk.commands.configurations_secrets_managment.*;
import io.github.dp3510.infra_plane_integration_sdk.commands.main.*;

public class L1CommandSetter {

    public void processing() {
        processingWithResult();
    }

    public ProcessingResult<Boolean> processingWithResult() {
        try {
            Terminal terminal = ModuleManager.getTerminal();

            if (terminal == null)
                return ProcessingResult.success(LogStatus.WARNING, "Terminal module is null. L1 terminal command registration was skipped.", false);

            // main
            setMainCommands(terminal);

            // status
            setStatusCommands(terminal);

            // configurations & secrets management
            setConfigurationsAndSecretsManagmentCommands(terminal);

            return ProcessingResult.success(LogStatus.INFO, "L1 terminal commands were registered.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while setting L1 terminal commands.", e);
        }
    }

    private void setMainCommands(Terminal terminal) {
        terminal.replaceCommand("$ help", new L1HelpCommand());
    }

    private void setStatusCommands(Terminal terminal) {
        terminal.replaceCommand("$ all-stats", new L1AllCommandStatus());
        terminal.placeCommand("$ infrastructure-stats", new InfrastructureStatusCommand());
        // hidden alias of $ infrastructure-stats, kept for backward compatibility
        terminal.placeCommand("$ infr-stats", new InfrastructureStatusCommand());
    }

    private void setConfigurationsAndSecretsManagmentCommands(Terminal terminal) {
        terminal.placeCommand("$ load-infrastructure-secrets", new LoadInfrastructureSecretsCommand());
        // hidden alias of $ load-infrastructure-secrets, kept for backward compatibility
        terminal.placeCommand("$ load-infr-secrets", new LoadInfrastructureSecretsCommand());
    }
}
