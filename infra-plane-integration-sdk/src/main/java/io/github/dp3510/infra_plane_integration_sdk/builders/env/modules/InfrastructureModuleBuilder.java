package io.github.dp3510.infra_plane_integration_sdk.builders.env.modules;
// java
// mvn
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.interfaces.environment.LxEnvironmentInt;
import io.github.dp3510.core.core.ModuleManager;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;

public class InfrastructureModuleBuilder {
    
    private final LxEnvironmentInt environment;

    public InfrastructureModuleBuilder() {
        this(ModuleManager.getEnvironment());
    }

    public InfrastructureModuleBuilder(
        LxEnvironmentInt environment
    ) {
        this.environment = environment == null ? ModuleManager.getEnvironment() : environment;
    }

    private InfrastructureModule tryToLoad() {
        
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
            return new InfrastructureModule(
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

    public ProcessingResult<InfrastructureModule> processing() {
        try {
            InfrastructureModule INFRASTRUCTURE_MODULE = tryToLoad();            
        
            if (INFRASTRUCTURE_MODULE == null)
                return ProcessingResult.error(LogStatus.ERROR, "Failed to build INFRASTRUCTURE_MODULE.");

            return ProcessingResult.success(LogStatus.INFO, "INFRASTRUCTURE_MODULE was built successfully.", INFRASTRUCTURE_MODULE);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building INFRASTRUCTURE_MODULE.", e);
        }
    }
}
