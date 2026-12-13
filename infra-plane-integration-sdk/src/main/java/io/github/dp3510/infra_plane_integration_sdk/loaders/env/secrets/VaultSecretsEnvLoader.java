package io.github.dp3510.infra_plane_integration_sdk.loaders.env.secrets;
// java
// mvn
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.tools.Environment;
import io.github.dp3510.core.secrets.SecretManager;
import io.github.dp3510.core.configs.VaultConfigurations;
import io.github.dp3510.core.main.ModuleManager;
// own
import io.github.dp3510.infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class VaultSecretsEnvLoader extends BaseSecretsEnvLoader {

    // CONSTRUCTORS
    public VaultSecretsEnvLoader() {
        super(ModuleManager.getEnvironment());
    }

    public VaultSecretsEnvLoader(
        Environment environment
    ) {
        super(environment);
    }

    // VALIDATORS
    @Override
    protected boolean isLoadingSkippedByVault(
        VaultConfigurations vaultConfigurations
    ) {
        return vaultConfigurations == null || !vaultConfigurations.VAULT_USE;
    }

    // TOOLS
    @Override
    protected String getVaultSkipMessage() {
        return "Vault usage is signed as false, skipping vault secrets loading.";
    }

    @Override
    protected String getLoadingExceptionMessage() {
        return "Exception while loading VAULT_SECRETS";
    }

    @Override
    protected ProcessingResult<Boolean> tryToLoad() {
        SecretManager secretsManager = ModuleManager.getSecretManager();

        InfrastructureConfigurations infrastructureConfigurations = fetchInfrastructureConfigurations();

        if (infrastructureConfigurations == null || !infrastructureConfigurations.IS_CONNECTED_TO_INFRASTRUCTURE)
            return ProcessingResult.error(LogStatus.SECURITY, "Cannot load vault secrets cause, this application is not signed as connected to infrastructure.");

        ProcessingResult<char[]> vaultInfrSecretPathResult = environment.parseCharArray("INFR_VAULT_SECRET_PATH");
        ProcessingResult<char[]> vaultInfrSecretTokenResult = environment.parseCharArray("INFR_VAULT_SECRET_TOKEN");

        if (!vaultInfrSecretPathResult.getSuccess() || !vaultInfrSecretTokenResult.getSuccess())
            return ProcessingResult.error(LogStatus.ERROR, "Failed load INFR_VAULT_SECRETS.");

        secretsManager.put("INFR_VAULT_SECRET_PATH", vaultInfrSecretPathResult.getData());
        secretsManager.put("INFR_VAULT_SECRET_TOKEN", vaultInfrSecretTokenResult.getData());

        return ProcessingResult.success(LogStatus.INFO, "Vault secrets were loaded from environment.", true);
    }
}
