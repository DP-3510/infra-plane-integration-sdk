package infra_plane_integration_sdk.loaders.remote.secrets;
// java
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
// mvn
import com.fasterxml.jackson.databind.JsonNode;
// core
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
import core.configs.ClientsConfigurations;
import core.configs.VaultConfigurations;
import core.main.ModuleManager;
import core.secrets.SecretManager;
import core.tools.adapters.VaultServerAddapter;
// own
import infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class InfrastructureSecretsLoader {
    
    private HttpResponse<String> response;
    private JsonNode dataNode;

    private HttpClient setClient() {
        ClientsConfigurations clientsConfigurations = ModuleManager.getClientsConfigurations();
        
        if (clientsConfigurations == null)
            return null;

        if (ModuleManager.getCustomHttpClient() == null && ModuleManager.getTrustEveryOneHttpClient() == null)
            return null;

        HttpClient httpClient = ModuleManager.getCustomHttpClient();

        if (httpClient == null)
            httpClient = ModuleManager.getTrustEveryOneHttpClient();

        return httpClient;
    }
    
    private ProcessingResult readResponse(JsonNode dataNode) {
        try {
            if (response.statusCode() != 200) {                
                return ProcessingResult.error(LogStatus.ERROR,"Failed retrive data from Vault.");
            }

            if (dataNode.isMissingNode()) {                
                return ProcessingResult.error(LogStatus.ERROR,"Vault response doesn't contain the [/data/data] node.");
            }

            this.dataNode = dataNode;
            return ProcessingResult.success(LogStatus.INFO, "Vault`s response contain data.");
        } 
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION,"Failed read response from Vault", e);
        }
    }

    private String requireText(JsonNode node, String key) {
        JsonNode value = node.get(key);
        if (value == null || value.isNull()) {
            ProcessingResult.error(LogStatus.ERROR,"Missing secret [" + key + "] in Vault response.");
            return "";
        }
        return value.asText();
    }

    private void putSecrets() {
        SecretManager secretManager = ModuleManager.getSecreManager();

        secretManager.put("APP_AUTH_CLEAR_KEY", requireText(dataNode, "APP_AUTH_CLEAR_KEY").toCharArray());
        secretManager.put("APP_ACCESS_TOKEN", requireText(dataNode, "APP_ACCESS_TOKEN").toCharArray());
    }

    public void processing() {
        try {
            InfrastructureConfigurations infrastructureConfigurations = 
            (InfrastructureConfigurations) ModuleManager.getAdditionalConfigurations("infrastructure-configurations");
            
            VaultConfigurations vaultConfigurations = ModuleManager.getVaultConfigurations();

            if (infrastructureConfigurations != null && infrastructureConfigurations.IS_CONNECTED_TO_INFRASTRUCTURE) {
                
                if (vaultConfigurations != null && !vaultConfigurations.VAULT_USE) {
                    ProcessingResult.error(LogStatus.INFO, "Vault usage is signed as false.");
                    return;
                }

                SecretManager secretManager = ModuleManager.getSecreManager();

                if (secretManager.exist("INFR_VAULT_SECRET_PATH") && secretManager.exist("INFR_VAULT_SECRET_TOKEN")) {
                    VaultServerAddapter vaultServerAdapter = new VaultServerAddapter();

                    ProcessingResult<JsonNode> fetchSecretResult = 
                    vaultServerAdapter.fetchSecrets(setClient(), secretManager, "INFR_VAULT_SECRET_PATH", "INFR_VAULT_SECRET_TOKEN");

                    if (!fetchSecretResult.getSuccess())
                        return;

                    if (readResponse(fetchSecretResult.getData()).getSuccess()) 
                        putSecrets();                    
                }
            }
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while loading infrastructure secrets", e);
        }
    }    
}