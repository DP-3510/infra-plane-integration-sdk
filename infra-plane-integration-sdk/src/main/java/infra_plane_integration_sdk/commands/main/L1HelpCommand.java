package infra_plane_integration_sdk.commands.main;
// java
// mvn
// core
import core.interfaces.LxCommandInt;
import core.terminal.available_commands.main.HelpCommand;
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
// own

public class L1HelpCommand implements LxCommandInt {
    
    private String commandText;

    public L1HelpCommand() {
        try {
            HelpCommand helpCommand = new HelpCommand();

            String rowTemplate = "Command: %-30s %s\n";
            StringBuilder sb = new StringBuilder();
            
            sb.append("INFRA_PLANE_INTEGRATION_SDK commands:\n");
            
            sb.append(String.format(rowTemplate, "[$ infrastructure-stats]", "output infrastructure configurations."));
            sb.append(String.format(rowTemplate, "[$ infr-stats]", "output infrastructure configurations."));
            sb.append("\n");
            
            sb.append(String.format(rowTemplate, "[$ load-infr-secrets]", "loads infrastructure secrets from env or vault, depends on confiurations."));
            sb.append("\n");

            commandText = helpCommand.fetchCommandText() + "\n" + sb.toString();
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while trying to processing [L1HelpCommand]", e);
        }
    }

    @Override
    public void processing() {
        System.out.println(commandText);
    }

    public String fetchCommandText() {
        return commandText;
    }
}