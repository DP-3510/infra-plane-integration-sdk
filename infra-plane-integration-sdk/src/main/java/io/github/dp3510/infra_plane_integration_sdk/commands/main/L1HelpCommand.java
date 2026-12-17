package io.github.dp3510.infra_plane_integration_sdk.commands.main;
// java
import java.util.LinkedHashMap;
// mvn
// core
import io.github.dp3510.core.interfaces.commands.LxNonInteractiveCommandInt;
import io.github.dp3510.core.terminal.available_commands.main.HelpCommand;
import io.github.dp3510.core.tools.Output;
import io.github.dp3510.core.tools.debugging.LogOutputModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own

public class L1HelpCommand implements LxNonInteractiveCommandInt {
    
    private String commandText;

    public L1HelpCommand() {
        try {
            HelpCommand helpCommand = new HelpCommand();

            LinkedHashMap<String, Object> statusCommands = new LinkedHashMap<>();
            statusCommands.put("[$ all-stats]", "outputs all modules, including infrastructure.");
            statusCommands.put("[$ infra-stats]", "outputs the infrastructure module.");

            LinkedHashMap<String, Object> managementCommands = new LinkedHashMap<>();
            managementCommands.put("[$ ld-infr-sec]", "loads infrastructure secrets from environment or Vault, depending on modules.");

            LinkedHashMap<String, Object> commandGroups = new LinkedHashMap<>();
            commandGroups.put("Status", statusCommands);
            commandGroups.put("Module & secrets management", managementCommands);

            commandText = helpCommand.fetchCommandText() + Output.formatSection("INFRA-PLANE-INTEGRATION-SDK commands", commandGroups);
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while processing [L1HelpCommand].", e);
        }
    }

    @Override
    public void processing() {
        LogOutputModule.getInstance().printCommandOutput(commandText);
    }

    public String fetchCommandText() {
        return commandText;
    }
}
