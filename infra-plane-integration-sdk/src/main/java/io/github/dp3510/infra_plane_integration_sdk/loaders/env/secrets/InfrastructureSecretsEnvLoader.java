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

public class InfrastructureSecretsEnvLoader extends BaseSecretsEnvLoader {

    // CONSTRUCTORS
    public InfrastructureSecretsEnvLoader() {
        super(ModuleManager.getEnvironment());
    }

    public InfrastructureSecretsEnvLoader(
        Environment environment
    ) {
        super(environment);
    }

    // VALIDATORS
    @Override
    protected boolean isLoadingSkippedByVault(
        VaultConfigurations vaultConfigurations
    ) {
        return vaultConfigurations != null && vaultConfigurations.VAULT_USE;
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
        SecretManager secretsManager = ModuleManager.getSecretManager();

        InfrastructureConfigurations infrastructureConfigurations = fetchInfrastructureConfigurations();

        if (infrastructureConfigurations == null)
            return ProcessingResult.error(LogStatus.SECURITY, "Cannot load infrastructure secrets cause, infrastructure configurations module wasn`t build yet.");

        if (!infrastructureConfigurations.IS_CONNECTED_TO_INFRASTRUCTURE)
            return ProcessingResult.error(LogStatus.SECURITY, "Cannot load infrastructure secrets cause, this application is not signed as connected to infrastructure.");

        if (!secretsManager.exist("APP_AUTH_CLEAR_KEY")) {
            ProcessingResult<char[]> appAuthClearKeyResult = environment.parseCharArray("APP_AUTH_CLEAR_KEY");

            if (appAuthClearKeyResult.getSuccess())
                secretsManager.put("APP_AUTH_CLEAR_KEY", appAuthClearKeyResult.getData());
        }
        if (!secretsManager.exist("APP_ACCESS_TOKEN")) {
            ProcessingResult<char[]> appAccessTokenResult = environment.parseCharArray("APP_ACCESS_TOKEN");

            if (appAccessTokenResult.getSuccess())
                secretsManager.put("APP_ACCESS_TOKEN", appAccessTokenResult.getData());
        }

        if (!secretsManager.exist("APP_AUTH_CLEAR_KEY"))
            return ProcessingResult.error(LogStatus.SECURITY, "Cannot proceed, secret [APP_AUTH_CLEAR_KEY] is missing.");

        if (!secretsManager.exist("APP_ACCESS_TOKEN"))
            return ProcessingResult.error(LogStatus.SECURITY, "Cannot proceed, secret [APP_ACCESS_TOKEN] is missing.");

        return ProcessingResult.success(LogStatus.INFO, "Infrastructure secrets were loaded from environment.", true);
    }
}
