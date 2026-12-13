package io.github.dp3510.infra_plane_integration_sdk.loaders.remote.secrets;
// java
import java.net.http.HttpClient;
// mvn
import tools.jackson.databind.JsonNode;
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.configs.VaultConfigurations;
import io.github.dp3510.core.main.ModuleManager;
import io.github.dp3510.core.secrets.SecretManager;
import io.github.dp3510.core.tools.adapters.VaultServerAdapter;
// own
import io.github.dp3510.infra_plane_integration_sdk.configs.InfrastructureConfigurations;
import io.github.dp3510.infra_plane_integration_sdk.tools.clients.HttpClientsFallbackHandler;

public class InfrastructureSecretsLoader {
    
    private JsonNode dataNode;

    private ProcessingResult<Boolean> readResponse(JsonNode dataNode) {
        try {
            if (dataNode.isMissingNode()) {                
                return ProcessingResult.error(LogStatus.SECURITY,"Vault response doesn't contain the [/data/data] node.");
            }

            this.dataNode = dataNode;
            return ProcessingResult.success(LogStatus.SECURITY, "Vault`s response contain data.");
        } 
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION,"Failed read response from Vault", e);
        }
    }

    private ProcessingResult<String> requireText(JsonNode node, String key) {
        try {
            JsonNode value = node.get(key);
            if (value == null || value.isNull())
                return ProcessingResult.error(LogStatus.SECURITY, "Missing secret [" + key + "] in Vault response.");

            return ProcessingResult.success(LogStatus.INFO, "Secret [" + key + "] was found in Vault response.", value.asString());
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while reading secret [" + key + "] from Vault response.", e);
        }
    }

    private ProcessingResult<Boolean> putSecrets(
        String appAuthClearKey,
        String appAccessToken
    ) {
        try {
            SecretManager secretManager = ModuleManager.getSecretManager();

            secretManager.put("APP_AUTH_CLEAR_KEY", appAuthClearKey.toCharArray());
            secretManager.put("APP_ACCESS_TOKEN", appAccessToken.toCharArray());

            return ProcessingResult.success(LogStatus.INFO, "Infrastructure secrets were put into secret manager.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while putting infrastructure secrets into secret manager.", e);
        }
    }

    public ProcessingResult<Boolean> processing() {
        try {
            InfrastructureConfigurations infrastructureConfigurations = 
            (InfrastructureConfigurations) ModuleManager.getAdditionalModules("infrastructure-configurations");
            
            VaultConfigurations vaultConfigurations = ModuleManager.getVaultConfigurations();

            if (infrastructureConfigurations == null || !infrastructureConfigurations.IS_CONNECTED_TO_INFRASTRUCTURE)
                return ProcessingResult.error(LogStatus.SECURITY, "Cannot load infrastructure secrets cause, this application is not signed as connected to infrastructure.");
                
            if (vaultConfigurations == null || !vaultConfigurations.VAULT_USE)
                return ProcessingResult.success(LogStatus.INFO, "Vault usage is signed as false, skipping remote infrastructure secrets loading.", true);

            SecretManager secretManager = ModuleManager.getSecretManager();

            if (!secretManager.exist("INFR_VAULT_SECRET_PATH") || !secretManager.exist("INFR_VAULT_SECRET_TOKEN"))
                return ProcessingResult.error(LogStatus.SECURITY, "Cannot load infrastructure secrets cause, vault secrets are missing.");

            HttpClientsFallbackHandler clientsFallbackHandler = new HttpClientsFallbackHandler();

            if (!clientsFallbackHandler.existClients())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot load infrastructure secrets cause, no http client is available.");

            VaultServerAdapter vaultServerAdapter = new VaultServerAdapter();

            ProcessingResult<JsonNode> fetchSecretResult = clientsFallbackHandler.executeWithFallback(new HttpClientsFallbackHandler.ClientOperationInt<JsonNode>() {
                @Override
                public ProcessingResult<JsonNode> execute(HttpClient client) {
                    return vaultServerAdapter.fetchSecrets(client, secretManager, "INFR_VAULT_SECRET_PATH", "INFR_VAULT_SECRET_TOKEN");
                }
            });

            if (!fetchSecretResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to fetch infrastructure secrets from vault.");

            if (!readResponse(fetchSecretResult.getData()).getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to read vault response.");

            ProcessingResult<String> appAuthClearKeyResult = requireText(dataNode, "APP_AUTH_CLEAR_KEY");
            ProcessingResult<String> appAccessTokenResult = requireText(dataNode, "APP_ACCESS_TOKEN");

            if (!appAuthClearKeyResult.getSuccess() || !appAccessTokenResult.getSuccess())
                return ProcessingResult.error(LogStatus.SECURITY, "Cannot proceed, infrastructure secrets are missing in Vault response.");

            if (!putSecrets(appAuthClearKeyResult.getData(), appAccessTokenResult.getData()).getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to put infrastructure secrets into secret manager.");

            secretManager.remove("INFR_VAULT_SECRET_PATH");
            secretManager.remove("INFR_VAULT_SECRET_TOKEN");

            return ProcessingResult.success(LogStatus.SECURITY, "Infrastructure secrets were loaded from vault.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while loading infrastructure secrets", e);
        }
    }    
}
