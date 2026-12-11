package io.github.dp3510.infra_plane_integration_sdk.commands.configurations_secrets_managment;
// java
// mvn
// core
import io.github.dp3510.core.interfaces.LxCommandInt;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// sdk
// own
import io.github.dp3510.infra_plane_integration_sdk.loaders.env.secrets.*;
import io.github.dp3510.infra_plane_integration_sdk.loaders.remote.secrets.InfrastructureSecretsLoader;

public class LoadInfrastructureSecretsCommand implements LxCommandInt {
    
    @Override
    public void processing() {
        try {
            new InfrastructureSecretsEnvLoader().processing();
        
            new VaultSecretsEnvLoader().processing();
            new InfrastructureSecretsLoader().processing();
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while trying to processing [LoadInfrastructureSecretsCommand]", e);
        }
    }

}
