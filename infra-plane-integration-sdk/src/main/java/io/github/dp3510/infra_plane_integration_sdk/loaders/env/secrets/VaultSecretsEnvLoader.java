package io.github.dp3510.infra_plane_integration_sdk.loaders.env.secrets;
// java
// mvn
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.interfaces.environment.LxEnvironmentInt;
import io.github.dp3510.core.interfaces.environment.LxSecretStoreInt;
import io.github.dp3510.core.modules.VaultModule;
import io.github.dp3510.core.core.ModuleManager;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;

public class VaultSecretsEnvLoader extends BaseSecretsEnvLoader {

    // CONSTRUCTORS
    public VaultSecretsEnvLoader() {
        super(ModuleManager.getEnvironment());
    }

    public VaultSecretsEnvLoader(
        LxEnvironmentInt environment
    ) {
        super(environment);
    }

    // VALIDATORS
    @Override
    protected boolean isLoadingSkippedByVault(
        VaultModule vaultModule
    ) {
        return vaultModule == null || !vaultModule.VAULT_USE;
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
        LxSecretStoreInt secretsManager = ModuleManager.getSecretManager();

        if (secretsManager == null)
            return ProcessingResult.error(LogStatus.SECURITY, "Cannot load vault secrets cause, secret manager is null.");

        InfrastructureModule infrastructureModule = fetchInfrastructureModule();

        if (infrastructureModule == null || !infrastructureModule.IS_CONNECTED_TO_INFRASTRUCTURE)
            return ProcessingResult.error(LogStatus.SECURITY, "Cannot load vault secrets cause, this application is not signed as connected to infrastructure.");

        ProcessingResult<char[]> vaultInfrSecretPathResult = environment.parseCharArray("INFR_VAULT_SECRET_PATH");
        ProcessingResult<char[]> vaultInfrSecretTokenResult = environment.parseCharArray("INFR_VAULT_SECRET_TOKEN");

        if (!vaultInfrSecretPathResult.getSuccess() || !vaultInfrSecretTokenResult.getSuccess())
            return ProcessingResult.error(LogStatus.ERROR, "Failed load INFR_VAULT_SECRETS.");

        ProcessingResult<Boolean> putSecretPathResult = secretsManager.put("INFR_VAULT_SECRET_PATH", vaultInfrSecretPathResult.getData());

        if (putSecretPathResult == null || !putSecretPathResult.getSuccess())
            return ProcessingResult.error(LogStatus.SECURITY, "Cannot put secret [INFR_VAULT_SECRET_PATH] into secret manager.");

        ProcessingResult<Boolean> putSecretTokenResult = secretsManager.put("INFR_VAULT_SECRET_TOKEN", vaultInfrSecretTokenResult.getData());

        if (putSecretTokenResult == null || !putSecretTokenResult.getSuccess())
            return ProcessingResult.error(LogStatus.SECURITY, "Cannot put secret [INFR_VAULT_SECRET_TOKEN] into secret manager.");

        return ProcessingResult.success(LogStatus.INFO, "Vault secrets were loaded from environment.", true);
    }
}
