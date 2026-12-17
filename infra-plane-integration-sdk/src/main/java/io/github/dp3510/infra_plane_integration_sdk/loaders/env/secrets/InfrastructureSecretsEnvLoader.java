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

public class InfrastructureSecretsEnvLoader extends BaseSecretsEnvLoader {

    // CONSTRUCTORS
    public InfrastructureSecretsEnvLoader() {
        super(ModuleManager.getEnvironment());
    }

    public InfrastructureSecretsEnvLoader(
        LxEnvironmentInt environment
    ) {
        super(environment);
    }

    // VALIDATORS
    @Override
    protected boolean isLoadingSkippedByVault(
        VaultModule vaultModule
    ) {
        return vaultModule != null && vaultModule.VAULT_USE;
    }

    // TOOLS
    @Override
    protected String getVaultSkipMessage() {
        return "Vault usage is signed as true, skipping infrastructure secrets environment loading.";
    }

    @Override
    protected String getLoadingExceptionMessage() {
        return "Exception while loading INFRASTRUCTURE_SECRETS";
    }

    @Override
    protected ProcessingResult<Boolean> tryToLoad() {
        LxSecretStoreInt secretsManager = ModuleManager.getSecretManager();

        if (secretsManager == null)
            return ProcessingResult.error(LogStatus.SECURITY, "Cannot load infrastructure secrets cause, secret manager is null.");

        InfrastructureModule infrastructureModule = fetchInfrastructureModule();

        if (infrastructureModule == null)
            return ProcessingResult.error(LogStatus.SECURITY, "Cannot load infrastructure secrets because the infrastructure module was not built yet.");

        if (!infrastructureModule.IS_CONNECTED_TO_INFRASTRUCTURE)
            return ProcessingResult.error(LogStatus.SECURITY, "Cannot load infrastructure secrets cause, this application is not signed as connected to infrastructure.");

        if (!secretsManager.exist("APP_AUTH_CLEAR_KEY")) {
            ProcessingResult<char[]> appAuthClearKeyResult = environment.parseCharArray("APP_AUTH_CLEAR_KEY");

            if (appAuthClearKeyResult.getSuccess()) {
                ProcessingResult<Boolean> putResult = secretsManager.put("APP_AUTH_CLEAR_KEY", appAuthClearKeyResult.getData());

                if (putResult == null || !putResult.getSuccess())
                    return ProcessingResult.error(LogStatus.SECURITY, "Cannot put secret [APP_AUTH_CLEAR_KEY] into secret manager.");
            }
        }
        if (!secretsManager.exist("APP_ACCESS_TOKEN")) {
            ProcessingResult<char[]> appAccessTokenResult = environment.parseCharArray("APP_ACCESS_TOKEN");

            if (appAccessTokenResult.getSuccess()) {
                ProcessingResult<Boolean> putResult = secretsManager.put("APP_ACCESS_TOKEN", appAccessTokenResult.getData());

                if (putResult == null || !putResult.getSuccess())
                    return ProcessingResult.error(LogStatus.SECURITY, "Cannot put secret [APP_ACCESS_TOKEN] into secret manager.");
            }
        }

        if (!secretsManager.exist("APP_AUTH_CLEAR_KEY"))
            return ProcessingResult.error(LogStatus.SECURITY, "Cannot proceed, secret [APP_AUTH_CLEAR_KEY] is missing.");

        if (!secretsManager.exist("APP_ACCESS_TOKEN"))
            return ProcessingResult.error(LogStatus.SECURITY, "Cannot proceed, secret [APP_ACCESS_TOKEN] is missing.");

        return ProcessingResult.success(LogStatus.INFO, "Infrastructure secrets were loaded from environment.", true);
    }
}
