package infra_plane_integration_sdk.builders.env.configurations;
// java
// mvn
// core
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
import core.tools.Parse;
// own
import infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class InfrastructureConfigurationsBuilder {
    
    private InfrastructureConfigurations tryToLoad() {
        
        ProcessingResult<Boolean> isServiceResult = Parse.toBoolean("IS_SERVICE", System.getenv("IS_SERVICE"));
        ProcessingResult<Boolean> isServerResult = Parse.toBoolean("IS_SERVER", System.getenv("IS_SERVER"));
        
        ProcessingResult<Boolean> isConnectedToInfrastructureResult = Parse.toBoolean("IS_CONNECTED_TO_INFRASTRUCTURE", System.getenv("IS_CONNECTED_TO_INFRASTRUCTURE"));
        
        ProcessingResult<String> infrastructureServerProtocolResult = 
        Parse.toString("INFRASTRUCTURE_SERVER_PROTOCOL", System.getenv("INFRASTRUCTURE_SERVER_PROTOCOL"));
        
        ProcessingResult<String> infrastructureServerHostResult = 
        Parse.toString("INFRASTRUCTURE_SERVER_HOST", System.getenv("INFRASTRUCTURE_SERVER_HOST"));
        
        ProcessingResult<Integer> infrastructureServerPortResult = 
        Parse.toPort("INFRASTRUCTURE_SERVER_PORT", System.getenv("INFRASTRUCTURE_SERVER_PORT"));

        ProcessingResult<Boolean> hasRemoteConfigResult = Parse.toBoolean("HAS_REMOTE_CONFIG", System.getenv("HAS_REMOTE_CONFIG"));
        
        ProcessingResult<String> remoteConfigNameResult =
        Parse.toString("REMOTE_CONFIG_NAME", System.getenv("REMOTE_CONFIG_NAME"));

        ProcessingResult<Boolean> remoteConfigAutoLoadResult = 
        Parse.toBoolean("REMOTE_CONFIG_AUTO_LOAD", System.getenv("REMOTE_CONFIG_AUTO_LOAD"));        


        ProcessingResult<Boolean> hasRemoteServiceReportResult = 
            Parse.toBoolean("HAS_REMOTE_SERVICE_REPORT", System.getenv("HAS_REMOTE_SERVICE_REPORT"));
                
        ProcessingResult<String> remoteServiceReportNameResult = 
            Parse.toString("REMOTE_SERVICE_REPORT_NAME", System.getenv("REMOTE_SERVICE_REPORT_NAME"));
        
        if (isServiceResult.getSuccess() && 
            isServerResult.getSuccess() && 
            
            isConnectedToInfrastructureResult.getSuccess() && 
            infrastructureServerProtocolResult.getSuccess() && 
            infrastructureServerHostResult.getSuccess() && 
            infrastructureServerPortResult.getSuccess() && 
            
            hasRemoteConfigResult.getSuccess() && 
            remoteConfigNameResult.getSuccess() && 
            remoteConfigAutoLoadResult.getSuccess() && 
            
            hasRemoteServiceReportResult.getSuccess() && 
            remoteServiceReportNameResult.getSuccess()
        ) {
            return new InfrastructureConfigurations(
                isServiceResult.getData(), 
                isServerResult.getData(), 
                
                isConnectedToInfrastructureResult.getData(), 
                infrastructureServerProtocolResult.getData(), 
                infrastructureServerHostResult.getData(),
                infrastructureServerPortResult.getData(), 
                
                hasRemoteConfigResult.getData(),
                remoteConfigNameResult.getData(),
                remoteConfigAutoLoadResult.getData(),

                hasRemoteConfigResult.getData(), 
                remoteServiceReportNameResult.getData());
        }
        return null;
    }

    public ProcessingResult<InfrastructureConfigurations> processing() {
        try {
            InfrastructureConfigurations INFRASTRUCTURE_CONFIGURATIONS = tryToLoad();            
        
            if (INFRASTRUCTURE_CONFIGURATIONS == null)
                return ProcessingResult.error(LogStatus.ERROR, "Failed build INFRASTRUCTURE_CONFIGURATIONS module.");

            return ProcessingResult.success(LogStatus.INFO, "INFRASTRUCTURE_CONFIGURATIONS module was build successfully.", INFRASTRUCTURE_CONFIGURATIONS);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building INFRASTRUCTURE_CONFIGURATIONS module", e);
        }
    }
}