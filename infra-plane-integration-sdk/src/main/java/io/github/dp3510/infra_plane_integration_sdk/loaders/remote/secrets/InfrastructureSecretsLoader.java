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

    private String requireText(JsonNode node, String key) {
        JsonNode value = node.get(key);
        if (value == null || value.isNull()) {
            ProcessingResult.error(LogStatus.SECURITY,"Missing secret [" + key + "] in Vault response.");
            return "";
        }
        return value.asString();
    }

    private void putSecrets() {
        SecretManager secretManager = ModuleManager.getSecretManager();

        secretManager.put("APP_AUTH_CLEAR_KEY", requireText(dataNode, "APP_AUTH_CLEAR_KEY").toCharArray());
        secretManager.put("APP_ACCESS_TOKEN", requireText(dataNode, "APP_ACCESS_TOKEN").toCharArray());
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

            putSecrets();                    
            
            secretManager.remove("INFR_VAULT_SECRET_PATH");
            secretManager.remove("INFR_VAULT_SECRET_TOKEN");

            return ProcessingResult.success(LogStatus.SECURITY, "Infrastructure secrets were loaded from vault.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while loading infrastructure secrets", e);
        }
    }    
}
