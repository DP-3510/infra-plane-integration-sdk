package io.github.dp3510.infra_plane_integration_sdk.builders;
// java
// mvn
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.interfaces.variables.LxVariablesInt;
import io.github.dp3510.core.builders.variables.modules.ExecutionModuleBuilder;
import io.github.dp3510.core.builders.variables.modules.ProgressModuleBuilder;
import io.github.dp3510.core.builders.variables.modules.SecurityModuleBuilder;
import io.github.dp3510.core.modules.ExecutionModule;
import io.github.dp3510.core.modules.ProgressModule;
import io.github.dp3510.core.modules.SecurityModule;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.*;
import io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers.ResponseHandler;
import io.github.dp3510.infra_plane_integration_sdk.builders.env.modules.*;

public class L1ModuleBuilderController {
    
    private final LxVariablesInt environment;

    public L1ModuleBuilderController() {
        this(ModuleManager.getVariables());
    }

    public L1ModuleBuilderController(
        LxVariablesInt environment
    ) {
        this.environment = environment == null ? ModuleManager.getVariables() : environment;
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

    // CORE CONFIG MODULES
    // the three process-wide core configuration modules (the SECURITY_*,
    // TERMINAL_PROGRESS_* and EXECUTION_MODULE_* env surfaces) are built
    // explicitly at L1 bootstrap through core's own env builders and
    // upserted into the typed module registry — the same storeModule path
    // core's ModuleBuilderControllerModule.placeModuleByType uses when
    // placing L0-built modules — so the SDK bootstrap owns the wiring
    // instead of relying on the L0 auto-build alone. The upsert is
    // idempotent: a repeated bootstrap replaces the previously stored
    // instance with an identical env-derived one, and an SDK-provided
    // environment overrides the L0 values exactly like any other
    // consumer-provided LxVariablesInt
    public ProcessingResult<Boolean> buildCoreConfigModules() {
        try {
            // security module
            SecurityModuleBuilder securityModuleBuilder = new SecurityModuleBuilder(environment);
            ProcessingResult<SecurityModule> securityModuleBuildResult = securityModuleBuilder.build();

            if (securityModuleBuildResult == null ||
                !securityModuleBuildResult.getSuccess() ||
                securityModuleBuildResult.getData() == null
            )
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to build SECURITY_MODULE.");

            if (!placeCoreConfigModule(SecurityModule.class, securityModuleBuildResult.getData()))
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to register SECURITY_MODULE.");

            // progress module
            ProgressModuleBuilder progressModuleBuilder = new ProgressModuleBuilder(environment);
            ProcessingResult<ProgressModule> progressModuleBuildResult = progressModuleBuilder.build();

            if (progressModuleBuildResult == null ||
                !progressModuleBuildResult.getSuccess() ||
                progressModuleBuildResult.getData() == null
            )
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to build PROGRESS_MODULE.");

            if (!placeCoreConfigModule(ProgressModule.class, progressModuleBuildResult.getData()))
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to register PROGRESS_MODULE.");

            // execution module
            ExecutionModuleBuilder executionModuleBuilder = new ExecutionModuleBuilder(environment);
            ProcessingResult<ExecutionModule> executionModuleBuildResult = executionModuleBuilder.build();

            if (executionModuleBuildResult == null ||
                !executionModuleBuildResult.getSuccess() ||
                executionModuleBuildResult.getData() == null
            )
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to build EXECUTION_MODULE.");

            if (!placeCoreConfigModule(ExecutionModule.class, executionModuleBuildResult.getData()))
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to register EXECUTION_MODULE.");

            return ProcessingResult.success(LogStatus.INFO, "Core config modules were built and registered successfully.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building core config modules.", e);
        }
    }

    private <T> boolean placeCoreConfigModule(
        Class<T> moduleType,
        T module
    ) {
        try {
            if (moduleType == null) {
                ProcessingResult.error(LogStatus.ERROR, "Variable [module type] is null.");
                return false;
            }

            if (module == null) {
                ProcessingResult.error(LogStatus.ERROR, "Variable [module] is null.");
                return false;
            }

            // storeModule is the unconditional typed upsert of the module
            // registry contract — addModule/replaceModule cannot be used
            // here because SecurityModule and ProgressModule are absent
            // before the L0 auto-build and ExecutionModule is already
            // seeded, so only the upsert covers all three uniformly
            ModuleManager.getModuleRegistry().storeModule(moduleType, module);

            // storeModule returns void by contract; verify the typed entry
            // actually holds the built instance before reporting success
            return ModuleManager.getModule(moduleType) == module;
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while placing core config module.", e);
            return false;
        }
    }

}
