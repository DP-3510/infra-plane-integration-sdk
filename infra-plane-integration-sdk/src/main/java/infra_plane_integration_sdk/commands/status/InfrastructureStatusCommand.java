package infra_plane_integration_sdk.commands.status;
// java
// mvn
// core
import core.interfaces.LxCommandInt;
import core.main.ModuleManager;
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
// own
import infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class InfrastructureStatusCommand implements LxCommandInt {
    @Override
    public void processing() {
        try {
            String rowTemplate = "%-40s [%s]\n";
            StringBuilder sb = new StringBuilder();

            InfrastructureConfigurations infrastructureConfigurations = 
            (InfrastructureConfigurations) ModuleManager.getAdditionalModules("infrastructure-configurations");

            if (infrastructureConfigurations == null) {
                sb.append("Infrastructure configurations weren`t load yet.\n");
            }
            else {
                sb.append("Infrastructure configurations:\n");

                sb.append(String.format(rowTemplate, "IS_SERVICE:", infrastructureConfigurations.IS_SERVICE));
                sb.append(String.format(rowTemplate, "IS_SERVER:", infrastructureConfigurations.IS_SERVER));
                sb.append(String.format(rowTemplate, "IS_CONNECTED_TO_INFRASTRUCTURE:", infrastructureConfigurations.IS_CONNECTED_TO_INFRASTRUCTURE));
                sb.append("\n");

                sb.append(String.format(rowTemplate, "INFRASTRUCTURE_SERVER_PROTOCOL:", infrastructureConfigurations.INFRASTRUCTURE_SERVER_PROTOCOL));            
                sb.append(String.format(rowTemplate, "INFRASTRUCTURE_SERVER_HOST:", infrastructureConfigurations.INFRASTRUCTURE_SERVER_HOST));
                sb.append(String.format(rowTemplate, "INFRASTRUCTURE_SERVER_PORT:", infrastructureConfigurations.INFRASTRUCTURE_SERVER_PORT));
                sb.append(String.format(rowTemplate, "INFRASTRUCTURE_SERVER_ADDR:", infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR));
                sb.append("\n");

                sb.append(String.format(rowTemplate, "HAS_REMOTE_CONFIG:", infrastructureConfigurations.HAS_REMOTE_CONFIG));
                sb.append(String.format(rowTemplate, "REMOTE_CONFIG_AUTO_LOAD:", infrastructureConfigurations.REMOTE_CONFIG_AUTO_LOAD));
                sb.append(String.format(rowTemplate, "REMOTE_CONFIG_NAME:", infrastructureConfigurations.REMOTE_CONFIG_NAME));
                sb.append("\n");

                sb.append(String.format(rowTemplate, "HAS_REMOTE_SERVICE_REPORT:", infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT));
                sb.append(String.format(rowTemplate, "REMOTE_SERVICE_REPORT_NAME:", infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME));
            }
            System.out.println();
            System.out.print(sb.toString());
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while trying to processing [InfrastructureStatusCommand]", e);
        }
    }    
}