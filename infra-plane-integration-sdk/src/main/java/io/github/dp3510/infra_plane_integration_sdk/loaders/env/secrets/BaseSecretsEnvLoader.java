package io.github.dp3510.infra_plane_integration_sdk.loaders.env.secrets;
// java
// mvn
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.interfaces.environment.LxEnvironmentInt;
import io.github.dp3510.core.modules.VaultModule;
import io.github.dp3510.core.core.ModuleManager;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;

public abstract class BaseSecretsEnvLoader {

    // VARIABLES
    protected final LxEnvironmentInt environment;

    // CONSTRUCTORS
    protected BaseSecretsEnvLoader(
        LxEnvironmentInt environment
    ) {
        this.environment = environment == null ? ModuleManager.getEnvironment() : environment;
    }

    // OTHER
    public ProcessingResult<Boolean> processing() {
        try {
            VaultModule vaultModule = ModuleManager.getVaultModule();

            if (isLoadingSkippedByVault(vaultModule))
                return ProcessingResult.success(LogStatus.INFO, getVaultSkipMessage(), true);

            return tryToLoad();
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, getLoadingExceptionMessage(), e);
        }
    }

    // VALIDATORS
    protected abstract boolean isLoadingSkippedByVault(
        VaultModule vaultModule
    );

    // TOOLS
    protected abstract String getVaultSkipMessage();

    protected abstract String getLoadingExceptionMessage();

    protected abstract ProcessingResult<Boolean> tryToLoad();

    protected InfrastructureModule fetchInfrastructureModule() {
        return (InfrastructureModule) ModuleManager.getAdditionalModules("infrastructure-module");
    }
}
