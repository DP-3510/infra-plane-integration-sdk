package infra_plane_integration_sdk.loaders;
// java
// mvn
// core
// own
import infra_plane_integration_sdk.loaders.remote.secrets.InfrastructureSecretsLoader;
import infra_plane_integration_sdk.loaders.env.secrets.VaultSecretsLoader;

public class L1DataLoadController {
    public void loadEnvSecrets() {
        // infrastructure
        InfrastructureSecretsLoader infrastructureSecretsLoader = new InfrastructureSecretsLoader();
        infrastructureSecretsLoader.processing();
    }
    
    public void loadRemoteSecrets() {
        // vault
        VaultSecretsLoader vaultSecretsLoader = new VaultSecretsLoader();
        vaultSecretsLoader.processing();  

        // infrastructure
        InfrastructureSecretsLoader infrastructureSecretsLoader = new InfrastructureSecretsLoader();
        infrastructureSecretsLoader.processing();
    }
}
