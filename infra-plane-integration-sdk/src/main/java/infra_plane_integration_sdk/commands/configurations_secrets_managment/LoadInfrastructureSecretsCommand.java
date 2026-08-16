package infra_plane_integration_sdk.commands.configurations_secrets_managment;
// java
// mvn
// core
import core.interfaces.LxCommandInt;
// sdk
// own
import infra_plane_integration_sdk.loaders.env.secrets.*;
import infra_plane_integration_sdk.loaders.remote.secrets.InfrastructureSecretsLoader;

public class LoadInfrastructureSecretsCommand implements LxCommandInt {
    
    @Override
    public void processing() {
        new InfrastructureSecretsEnvLoader().processing();
        
        new VaultSecretsEnvLoader().processing();
        new InfrastructureSecretsLoader().processing();
    }

}
