package infra_plane_integration_sdk.loaders.env.secrets;
// java
// mvn
// core
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
import core.tools.Parse;
import core.secrets.SecretManager;
import core.configs.VaultConfigurations;
import core.main.ModuleManager;
// own
import infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class InfrastructureSecretsEnvLoader {
    
    private void tryToLoad() {            
        SecretManager secretsManager = ModuleManager.getSecreManager();
        
        InfrastructureConfigurations infrastructureConfigurations = 
        (InfrastructureConfigurations) ModuleManager.getAdditionalConfigurations("infrastructure-configurations");

        if (infrastructureConfigurations == null) {
            ProcessingResult.error(LogStatus.WARNING, "Cannot load infrastructure secrets cause, infrastructure configurations module wasn`t build yet.");
            return;
        }

        if (!infrastructureConfigurations.IS_CONNECTED_TO_INFRASTRUCTURE) {
            ProcessingResult.error(LogStatus.WARNING, "Canot load infrastructure secrets cause, this application is not signed as connected to infrastrucutre.");
            return;
        }            
        
        if (!secretsManager.exist("APP_AUTH_CLEAR_KEY")) {
            ProcessingResult<char[]> appAuthClearKeyResult = Parse.toCharArray("APP_AUTH_CLEAR_KEY", System.getenv("APP_AUTH_CLEAR_KEY"));
            
            if (appAuthClearKeyResult.getSuccess())
                secretsManager.put("APP_AUTH_CLEAR_KEY", appAuthClearKeyResult.getData());
        }
        if (!secretsManager.exist("APP_ACCESS_TOKEN")) {
            ProcessingResult<char[]> appAccessTokenResult = Parse.toCharArray("APP_ACCESS_TOKEN", System.getenv("APP_ACCESS_TOKEN"));

            if (appAccessTokenResult.getSuccess())
                secretsManager.put("APP_ACCESS_TOKEN", appAccessTokenResult.getData());
        }                
    }

    public void processing() {
        try {
            VaultConfigurations vaultConfigurations = ModuleManager.getVaultConfigurations();
            
            if (vaultConfigurations != null && vaultConfigurations.VAULT_USE)
                return;
            
            tryToLoad();
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while loading INFRASTRUCTURE_SECRETS", e);
        }
    }
}
