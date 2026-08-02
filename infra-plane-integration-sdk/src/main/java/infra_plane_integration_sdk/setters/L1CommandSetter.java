package infra_plane_integration_sdk.setters;
// java
// mvn
// core
import core.main.ModuleManager;
import core.terminal.Terminal;
// own
import infra_plane_integration_sdk.commands.status.*;
import infra_plane_integration_sdk.commands.main.L1HelpCommand;

public class L1CommandSetter {
    public void processing() {
        Terminal terminal = ModuleManager.getTerminal();
        // help command
        terminal.replaceCommand("$ help", new L1HelpCommand());
        // all status
        terminal.replaceCommand("$ all-stats", new L1AllCommandStatus());        
        // infrastructure
        terminal.placeCommand("$ infrastructure-stats", new EndPointStatusCommand());
        terminal.placeCommand("$ infr-stats", new EndPointStatusCommand());
        // end points
        terminal.placeCommand("$ endpoints-stats", new InfrastructureStatusCommand());
    }
}
