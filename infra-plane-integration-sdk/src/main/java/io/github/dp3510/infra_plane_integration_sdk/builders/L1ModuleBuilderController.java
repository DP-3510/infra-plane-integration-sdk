package io.github.dp3510.infra_plane_integration_sdk.builders;
// java
// mvn
// core
import io.github.dp3510.core.main.ModuleManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.tools.Environment;
// own
import io.github.dp3510.infra_plane_integration_sdk.configs.*;
import io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers.ResponseHandler;
import io.github.dp3510.infra_plane_integration_sdk.builders.env.configurations.*;

public class L1ModuleBuilderController {
    
    private final Environment environment;

    public L1ModuleBuilderController() {
        this(ModuleManager.getEnvironment());
    }

    public L1ModuleBuilderController(
        Environment environment
    ) {
        this.environment = environment == null ? ModuleManager.getEnvironment() : environment;
    }

    public ProcessingResult<Boolean> buildAdditionalConfigModules() {
        try {
            // infrastructure
            InfrastructureConfigurationsBuilder infrastructureConfigurationsBuilder = new InfrastructureConfigurationsBuilder(environment);
            ProcessingResult<InfrastructureConfigurations> infrastructureConfigurationsBuildResult = infrastructureConfigurationsBuilder.processing();

            if (!infrastructureConfigurationsBuildResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to build INFRASTRUCTURE_CONFIGURATIONS module.");

            ModuleManager.addAdditionalModule("infrastructure-configurations", infrastructureConfigurationsBuildResult.getData());
        
            // response parser
            ModuleManager.addAdditionalModule("infra-plane-response-parser", new ResponseHandler());

            return ProcessingResult.success(LogStatus.INFO, "L1 additional config modules were built successfully.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building L1 additional config modules.", e);
        }
    }

}
