package infra_plane_integration_sdk.commands.status;
// java
// mvn
// core
import core.interfaces.LxCommandInt;
import core.main.ModuleManager;
// own
import infra_plane_integration_sdk.configs.EndPointConfigurations;

public class EndPointStatusCommand implements LxCommandInt {
    @Override
    public void processing() {
        String rowTemplate = "%-40s [%s]\n";
        StringBuilder sb = new StringBuilder();

        EndPointConfigurations endPointConfigurations = 
        (EndPointConfigurations) ModuleManager.getAdditionalConfigurations("endpoint-configurations");

        if (endPointConfigurations == null) {
            sb.append("Endpoint configurations module wasn`t build yet.\n");
        }
        else {
            sb.append("Endpoint configurations:\n");
            
            sb.append(String.format(rowTemplate, "INFRASTRUCTURE_ROOT_END_POINT:", endPointConfigurations.INFRASTRUCTURE_ROOT_END_POINT));
            sb.append("\n");

            sb.append(String.format(rowTemplate, "CONFIGS_ROOT_END_POINT:", endPointConfigurations.CONFIGS_ROOT_END_POINT));
            
            sb.append(String.format(rowTemplate, "FETCH_OWNED_CONFIG_BY_ID_END_POINT:", endPointConfigurations.FETCH_OWNED_CONFIG_BY_ID_END_POINT));
            sb.append(String.format(rowTemplate, "FETCH_OWNED_CONFIGS_LIST_END_POINT:", endPointConfigurations.FETCH_OWNED_CONFIGS_LIST_END_POINT));
            sb.append("\n");
            
            sb.append(String.format(rowTemplate, "SERVICE_REPORTS_ROOT_END_POINT:", endPointConfigurations.SERVICE_REPORTS_ROOT_END_POINT));
            sb.append(String.format(rowTemplate, "SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT:", endPointConfigurations.SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT));
            sb.append(String.format(rowTemplate, "SERVICE_REPORTS_REPLACE_OWNED_CONTENT_BY_ID_END_POINT:", 
            endPointConfigurations.SERVICE_REPORTS_REPLACE_OWNED_CONTENT_BY_ID_END_POINT));
            sb.append("\n");

            sb.append(String.format(rowTemplate, "TOKENS_ROOT_END_POINT:", endPointConfigurations.TOKENS_ROOT_END_POINT));
            
            sb.append(String.format(rowTemplate, "APPROVE_ACCESS_TO_END_POINT_END_POINT:", endPointConfigurations.APPROVE_ACCESS_TO_END_POINT_END_POINT));
            sb.append("\n");
            
            sb.append(String.format(rowTemplate, "UNIVERSAL_ROOT_END_POINT:", endPointConfigurations.UNIVERSAL_ROOT_END_POINT));
            
            sb.append(String.format(rowTemplate, "UNIVERSAL_EXIST_DATA_BY_ID_END_POINT:", endPointConfigurations.UNIVERSAL_EXIST_DATA_BY_ID_END_POINT));
            sb.append(String.format(rowTemplate, "UNIVERSAL_FETCH_DATA_BY_ID_END_POINT:", endPointConfigurations.UNIVERSAL_FETCH_DATA_BY_ID_END_POINT));
            sb.append(String.format(rowTemplate, "UNIVERSAL_FETCH_ALL_DATA_END_POINT:", endPointConfigurations.UNIVERSAL_FETCH_ALL_DATA_END_POINT));
            
            sb.append(String.format(rowTemplate, "UNIVERSAL_PLACE_DATA_END_POINT:", endPointConfigurations.UNIVERSAL_PLACE_DATA_END_POINT));
            sb.append(String.format(rowTemplate, "UNIVERSAL_REPLACE_DATA_BY_ID_END_POINT:", endPointConfigurations.UNIVERSAL_REPLACE_DATA_BY_ID_END_POINT));
            
            sb.append(String.format(rowTemplate, "UNIVERSAL_REMOVE_DATA_BY_ID_END_POINT:", endPointConfigurations.UNIVERSAL_REMOVE_DATA_BY_ID_END_POINT));
            sb.append("\n");            
        }
        System.out.println();
        System.out.print(sb.toString());
    }    
}
