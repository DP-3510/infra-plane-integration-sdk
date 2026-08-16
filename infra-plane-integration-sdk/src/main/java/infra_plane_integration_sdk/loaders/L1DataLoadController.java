package infra_plane_integration_sdk.loaders;
// java
// mvn
// core
// own
import infra_plane_integration_sdk.loaders.remote.secrets.InfrastructureSecretsLoader;
import infra_plane_integration_sdk.loaders.env.secrets.VaultSecretsEnvLoader;

public class L1DataLoadController {
    public void loadEnvSecrets() {
        // infrastructure
        InfrastructureSecretsLoader infrastructureSecretsLoader = new InfrastructureSecretsLoader();
        infrastructureSecretsLoader.processing();
    }
    
    public void loadRemoteSecrets() {
        // vault
        VaultSecretsEnvLoader vaultSecretsLoader = new VaultSecretsEnvLoader();
        vaultSecretsLoader.processing();  

        // infrastructure
        InfrastructureSecretsLoader infrastructureSecretsLoader = new InfrastructureSecretsLoader();
        infrastructureSecretsLoader.processing();
    }
}
