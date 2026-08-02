package infra_plane_integration_sdk.commands.main;
// java
// mvn
// core
import core.interfaces.LxCommandInt;
import core.terminal.available_commands.main.HelpCommand;
// own

public class L1HelpCommand implements LxCommandInt {
    
    private String commandText;

    public L1HelpCommand() {
        HelpCommand helpCommand = new HelpCommand();

        String rowTemplate = "Command: %-30s %s\n";
        StringBuilder sb = new StringBuilder();
        
        sb.append("infra_plane_integration_sdk commands:\n");
        
        sb.append(String.format(rowTemplate, "[$ infrastructure-stats]", "output infrastructure configurations."));
        sb.append(String.format(rowTemplate, "[$ infr-stats]", "output infrastructure configurations."));
        sb.append("\n");
        
        sb.append(String.format(rowTemplate, "[$ endpoints-stats]", "output endpoints configurations."));
        sb.append("\n");

        commandText = helpCommand.fetchCommandText() + "\n" + sb.toString();
    }

    @Override
    public void processing() {
        System.out.println(commandText);
    }

    public String fetchCommandText() {
        return commandText;
    }
}