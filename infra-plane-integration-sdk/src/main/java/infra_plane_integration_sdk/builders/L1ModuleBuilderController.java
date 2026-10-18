package infra_plane_integration_sdk.builders;
// java
// mvn
// core
import core.main.ModuleManager;
import core.tools.debugging.ProcessingResult;
// own
import infra_plane_integration_sdk.configs.*;
import infra_plane_integration_sdk.tools.response_handlers.ResponseHandler;
import infra_plane_integration_sdk.builders.env.configurations.*;

public class L1ModuleBuilderController {
    
    public void buildAdditionalConfigModules() {
        
        // infrastructure
        InfrastructureConfigurationsBuilder infrastructureConfigurationsBuilder = new InfrastructureConfigurationsBuilder();
        ProcessingResult<InfrastructureConfigurations> infrastructureConfigurationsBuildResult = infrastructureConfigurationsBuilder.processing();

        if (infrastructureConfigurationsBuildResult.getSuccess())
            ModuleManager.addAdditionalModules("infrastructure-configurations", infrastructureConfigurationsBuildResult.getData());
        
        // reponse parser
        ModuleManager.addAdditionalModules("infra-plane-response-parser", new ResponseHandler());
    }

}
