package io.github.dp3510.infra_plane_integration_sdk.builders.env.configurations;
// java
// mvn
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.tools.Environment;
import io.github.dp3510.core.main.ModuleManager;
// own
import io.github.dp3510.infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class InfrastructureConfigurationsBuilder {
    
    private final Environment environment;

    public InfrastructureConfigurationsBuilder() {
        this(ModuleManager.getEnvironment());
    }

    public InfrastructureConfigurationsBuilder(
        Environment environment
    ) {
        this.environment = environment == null ? ModuleManager.getEnvironment() : environment;
    }

    private InfrastructureConfigurations tryToLoad() {
        
        ProcessingResult<Boolean> isServiceResult = environment.parseBoolean("IS_SERVICE");
        ProcessingResult<Boolean> isServerResult = environment.parseBoolean("IS_SERVER");
        
        ProcessingResult<Boolean> isConnectedToInfrastructureResult = environment.parseBoolean("IS_CONNECTED_TO_INFRASTRUCTURE");
        
        ProcessingResult<String> infrastructureServerProtocolResult = 
        environment.parseString("INFRASTRUCTURE_SERVER_PROTOCOL");
        
        ProcessingResult<String> infrastructureServerHostResult = 
        environment.parseString("INFRASTRUCTURE_SERVER_HOST");
        
        ProcessingResult<Integer> infrastructureServerPortResult = 
        environment.parsePort("INFRASTRUCTURE_SERVER_PORT");

        ProcessingResult<Boolean> hasRemoteConfigResult = environment.parseBoolean("HAS_REMOTE_CONFIG");
        
        ProcessingResult<String> remoteConfigNameResult =
        environment.parseString("REMOTE_CONFIG_NAME");

        ProcessingResult<Boolean> remoteConfigAutoLoadResult = 
        environment.parseBoolean("REMOTE_CONFIG_AUTO_LOAD");        


        ProcessingResult<Boolean> hasRemoteServiceReportResult = 
        environment.parseBoolean("HAS_REMOTE_SERVICE_REPORT");
                
        ProcessingResult<String> remoteServiceReportNameResult = 
        environment.parseString("REMOTE_SERVICE_REPORT_NAME");
        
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

                hasRemoteServiceReportResult.getData(), 
                remoteServiceReportNameResult.getData());
        }
        return null;
    }

    public ProcessingResult<InfrastructureConfigurations> processing() {
        try {
            InfrastructureConfigurations INFRASTRUCTURE_CONFIGURATIONS = tryToLoad();            
        
            if (INFRASTRUCTURE_CONFIGURATIONS == null)
                return ProcessingResult.error(LogStatus.ERROR, "Failed built INFRASTRUCTURE_CONFIGURATIONS module.");

            return ProcessingResult.success(LogStatus.INFO, "INFRASTRUCTURE_CONFIGURATIONS module was built successfully.", INFRASTRUCTURE_CONFIGURATIONS);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building INFRASTRUCTURE_CONFIGURATIONS module", e);
        }
    }
}
