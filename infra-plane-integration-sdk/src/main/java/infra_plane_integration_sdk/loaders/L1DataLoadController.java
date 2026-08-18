package infra_plane_integration_sdk.loaders;
// java
// mvn
// core
// own
import infra_plane_integration_sdk.loaders.remote.secrets.InfrastructureSecretsLoader;
import infra_plane_integration_sdk.loaders.env.secrets.*;

public class L1DataLoadController {
    public void loadEnvSecrets() {
        // infrastructure
        new InfrastructureSecretsLoader().processing();
    }
    
    public void loadRemoteSecrets() {
        // vault
        new VaultSecretsEnvLoader().processing();

        // infrastructure
        new InfrastructureSecretsLoader().processing();
    }
}
