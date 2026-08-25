package infra_plane_integration_sdk.loaders.env.secrets;
// java
// mvn
// core
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
import core.tools.Parse;
import core.secrets.SecretManager;
import core.main.ModuleManager;
// own
import infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class VaultSecretsEnvLoader {
    
    private void tryToLoad() {
        SecretManager secretsManager = ModuleManager.getSecretManager();
        
        InfrastructureConfigurations infrastructureConfigurations = 
        (InfrastructureConfigurations) ModuleManager.getAdditionalModules("infrastructure-configurations");

        if (infrastructureConfigurations != null && infrastructureConfigurations.IS_CONNECTED_TO_INFRASTRUCTURE) {            
            ProcessingResult<char[]> vaultInfrSecretPathResult = Parse.toCharArray("INFR_VAULT_SECRET_PATH", System.getenv("INFR_VAULT_SECRET_PATH"));
            ProcessingResult<char[]> vaultInfrSecretTokenResult = Parse.toCharArray("INFR_VAULT_SECRET_TOKEN", System.getenv("INFR_VAULT_SECRET_TOKEN"));
            
            if (vaultInfrSecretPathResult.getSuccess() && vaultInfrSecretTokenResult.getSuccess()) {
                secretsManager.put("INFR_VAULT_SECRET_PATH", vaultInfrSecretPathResult.getData());
                secretsManager.put("INFR_VAULT_SECRET_TOKEN", vaultInfrSecretTokenResult.getData());                
            }                
            else ProcessingResult.error(LogStatus.ERROR, "Failed load INFR_VAULT_SECRETS.");            
        }
    }

    public void processing() {
        try {
            tryToLoad();
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while loading VAULT_SECRETS", e);
        }
    }
}
