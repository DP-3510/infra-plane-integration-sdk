package io.github.dp3510.infra_plane_integration_sdk.loaders.env.secrets;
// java
// mvn
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.tools.Environment;
import io.github.dp3510.core.configs.VaultConfigurations;
import io.github.dp3510.core.main.ModuleManager;
// own
import io.github.dp3510.infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public abstract class BaseSecretsEnvLoader {

    // VARIABLES
    protected final Environment environment;

    // CONSTRUCTORS
    protected BaseSecretsEnvLoader(
        Environment environment
    ) {
        this.environment = environment == null ? ModuleManager.getEnvironment() : environment;
    }

    // OTHER
    public ProcessingResult<Boolean> processing() {
        try {
            VaultConfigurations vaultConfigurations = ModuleManager.getVaultConfigurations();

            if (isLoadingSkippedByVault(vaultConfigurations))
                return ProcessingResult.success(LogStatus.INFO, getVaultSkipMessage(), true);

            return tryToLoad();
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, getLoadingExceptionMessage(), e);
        }
    }

    // VALIDATORS
    protected abstract boolean isLoadingSkippedByVault(
        VaultConfigurations vaultConfigurations
    );

    // TOOLS
    protected abstract String getVaultSkipMessage();

    protected abstract String getLoadingExceptionMessage();

    protected abstract ProcessingResult<Boolean> tryToLoad();

    protected InfrastructureConfigurations fetchInfrastructureConfigurations() {
        return (InfrastructureConfigurations) ModuleManager.getAdditionalModules("infrastructure-configurations");
    }
}
