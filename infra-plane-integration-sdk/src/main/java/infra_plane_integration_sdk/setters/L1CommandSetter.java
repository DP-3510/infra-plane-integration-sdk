package infra_plane_integration_sdk.setters;
// java
// mvn
// core
import core.main.ModuleManager;
import core.terminal.Terminal;
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
// own
import infra_plane_integration_sdk.commands.status.*;
import infra_plane_integration_sdk.commands.configurations_secrets_managment.*;
import infra_plane_integration_sdk.commands.main.*;

public class L1CommandSetter {

    public void processing() {
        Terminal terminal = ModuleManager.getTerminal();

        if (terminal == null) {
            ProcessingResult.error(LogStatus.ERROR, "Terminal module is null.");
            return;
        }

        // main
        setMainCommands(terminal);

        // status
        setStatusCommands(terminal);

        // configurations & secrets management
        setConfigurationsAndSecretsManagmentCommands(terminal);
    }

    private void setMainCommands(Terminal terminal) {
        terminal.replaceCommand("$ help", new L1HelpCommand());
    }

    private void setStatusCommands(Terminal terminal) {
        terminal.replaceCommand("$ all-stats", new L1AllCommandStatus());
        terminal.placeCommand("$ infrastructure-stats", new InfrastructureStatusCommand());
        terminal.placeCommand("$ infr-stats", new InfrastructureStatusCommand());
    }

    private void setConfigurationsAndSecretsManagmentCommands(Terminal terminal) {
        terminal.placeCommand("$ load-infr-secrets", new LoadInfrastructureSecretsCommand());
    }
}
