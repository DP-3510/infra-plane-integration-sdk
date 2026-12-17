package io.github.dp3510.infra_plane_integration_sdk.loaders;
// java
// mvn
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.interfaces.environment.LxEnvironmentInt;
import io.github.dp3510.core.core.ModuleManager;
// own
import io.github.dp3510.infra_plane_integration_sdk.loaders.remote.secrets.InfrastructureSecretsLoader;
import io.github.dp3510.infra_plane_integration_sdk.loaders.env.secrets.*;

public class L1DataLoadController {

    private final LxEnvironmentInt environment;

    public L1DataLoadController() {
        this(ModuleManager.getEnvironment());
    }

    public L1DataLoadController(
        LxEnvironmentInt environment
    ) {
        this.environment = environment == null ? ModuleManager.getEnvironment() : environment;
    }

    public ProcessingResult<Boolean> loadEnvSecrets() {
        try {
            // infrastructure
            return new InfrastructureSecretsEnvLoader(environment).processing();
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while loading L1 environment secrets.", e);
        }
    }
    
    public ProcessingResult<Boolean> loadRemoteSecrets() {
        try {
            // vault
            ProcessingResult<Boolean> vaultSecretsResult = new VaultSecretsEnvLoader(environment).processing();
            
            if (!vaultSecretsResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to load vault secrets.");

            // infrastructure
            return new InfrastructureSecretsLoader().processing();
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while loading L1 remote secrets.", e);
        }
    }
}
