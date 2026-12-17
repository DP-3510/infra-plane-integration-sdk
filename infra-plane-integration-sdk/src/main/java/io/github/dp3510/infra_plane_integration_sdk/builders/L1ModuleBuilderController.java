package io.github.dp3510.infra_plane_integration_sdk.builders;
// java
// mvn
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.interfaces.environment.LxEnvironmentInt;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.*;
import io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers.ResponseHandler;
import io.github.dp3510.infra_plane_integration_sdk.builders.env.modules.*;

public class L1ModuleBuilderController {
    
    private final LxEnvironmentInt environment;

    public L1ModuleBuilderController() {
        this(ModuleManager.getEnvironment());
    }

    public L1ModuleBuilderController(
        LxEnvironmentInt environment
    ) {
        this.environment = environment == null ? ModuleManager.getEnvironment() : environment;
    }

    public ProcessingResult<Boolean> buildAdditionalModules() {
        try {
            // infrastructure
            InfrastructureModuleBuilder infrastructureModuleBuilder = new InfrastructureModuleBuilder(environment);
            ProcessingResult<InfrastructureModule> infrastructureModuleBuildResult = infrastructureModuleBuilder.processing();

            if (!infrastructureModuleBuildResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to build INFRASTRUCTURE_MODULE.");

            ModuleManager.addAdditionalModule("infrastructure-module", infrastructureModuleBuildResult.getData());
        
            // response parser
            ModuleManager.addAdditionalModule("infra-plane-response-parser", new ResponseHandler());

            return ProcessingResult.success(LogStatus.INFO, "L1 additional modules were built successfully.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building L1 additional modules.", e);
        }
    }

}
