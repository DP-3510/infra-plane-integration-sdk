package infra_plane_integration_sdk.builders;
// java
// mvn
// core
import core.main.ModuleManager;
import core.tools.debugging.ProcessingResult;
// own
import infra_plane_integration_sdk.configs.*;
import infra_plane_integration_sdk.builders.env.configurations.*;

public class L1ModuleBuilderController {
    
    public void buildAdditionalConfigModules() {
        
        // infrastructure
        InfrastructureConfigurationsBuilder infrastructureConfigurationsBuilder = new InfrastructureConfigurationsBuilder();
        ProcessingResult<InfrastructureConfigurations> infrastructureConfigurationsBuildResult = infrastructureConfigurationsBuilder.processing();

        if (infrastructureConfigurationsBuildResult.getSuccess())
            ModuleManager.addAdditionalConfigurations("infrastructure-configurations", infrastructureConfigurationsBuildResult.getData());

        // end point
        EndPointConfigurationsBuilder endPointConfigurationsBuilder = new EndPointConfigurationsBuilder();
        ProcessingResult<EndPointConfigurations> endPointConfigurationsBuildResult = endPointConfigurationsBuilder.processing();

        if (endPointConfigurationsBuildResult.getSuccess())
            ModuleManager.addAdditionalConfigurations("endpoint-configurations", endPointConfigurationsBuildResult.getData());
    }

}
