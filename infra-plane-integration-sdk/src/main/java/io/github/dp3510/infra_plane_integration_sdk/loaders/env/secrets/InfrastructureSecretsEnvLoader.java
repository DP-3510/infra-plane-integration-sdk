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

public class InfrastructureSecretsEnvLoader {
    
    private final Environment environment;

    public InfrastructureSecretsEnvLoader() {
        this(ModuleManager.getEnvironment());
    }

    public InfrastructureSecretsEnvLoader(
        Environment environment
    ) {
        this.environment = environment == null ? ModuleManager.getEnvironment() : environment;
    }

    private ProcessingResult<Boolean> tryToLoad() {            
        SecretManager secretsManager = ModuleManager.getSecretManager();
        
        InfrastructureConfigurations infrastructureConfigurations = 
        (InfrastructureConfigurations) ModuleManager.getAdditionalModules("infrastructure-configurations");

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

        return ProcessingResult.success(LogStatus.INFO, "Infrastructure secrets were loaded from environment.", true);
    }

    public ProcessingResult<Boolean> processing() {
        try {
            VaultConfigurations vaultConfigurations = ModuleManager.getVaultConfigurations();
            
            if (vaultConfigurations != null && vaultConfigurations.VAULT_USE)
                return ProcessingResult.success(LogStatus.INFO, "Vault usage is signed as true, skipping infrastructure secrets environment loading.", true);
            
            return tryToLoad();
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while loading INFRASTRUCTURE_SECRETS", e);
        }
    }
}
