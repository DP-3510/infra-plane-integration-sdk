package infra_plane_integration_sdk.tools.infra_plane_adapters;
// java
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.net.URI;
// mvn
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
// core
import core.configs.MainConfigurations;
import core.main.ModuleManager;
import core.secrets.SecretManager;
import core.configs.ClientsConfigurations;
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
// own
import infra_plane_integration_sdk.configs.EndPointConfigurations;
import infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class AdditionalAdapter {
    
    private HttpClient httpClient;
    private MainConfigurations mainConfigurations;
    private InfrastructureConfigurations infrastructureConfigurations;
    private SecretManager secretManager;

    public AdditionalAdapter() {
        ClientsConfigurations clientsConfigurations = ModuleManager.getClientsConfigurations();
        
        if (clientsConfigurations == null)
            return;

        if (ModuleManager.getCustomHttpClient() == null && ModuleManager.getTrustEveryOneHttpClient() == null)
            return;

        HttpClient httpClient = ModuleManager.getCustomHttpClient();

        if (httpClient == null)
            httpClient = ModuleManager.getTrustEveryOneHttpClient();

        this.httpClient = httpClient;
        this.secretManager = ModuleManager.getSecretManager();

        this.mainConfigurations = ModuleManager.getMainConfigurations();
        this.infrastructureConfigurations = (InfrastructureConfigurations) ModuleManager.getAdditionalModules("infrastructure-configurations");
    }

    private ProcessingResult<Boolean> checkModulesAvailability() {
        if (infrastructureConfigurations == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t make http requests to infrastructure server, cause " +
            "infrastructure or end point configuration modules weren`t build yet.", false);

        if (!infrastructureConfigurations.IS_CONNECTED_TO_INFRASTRUCTURE)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t make http requests to infrastructure server, cause " + 
            "this application is not signed as connected to infrastructure.", false);

        if (infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t make http requests to infrastructure server, cause " +
            "infrastructure server addr is not set.", false);

        if (!secretManager.exist("APP_AUTH_CLEAR_KEY") || !secretManager.exist("APP_ACCESS_TOKEN"))
            return ProcessingResult.error(LogStatus.SECURITY, "Can`t make http requests to infrastructure server, cause " +
            "infrastructure secrets weren`t load yet.", false);

        return ProcessingResult.success(true);
    }

    public ProcessingResult<Boolean> approveAccessToEndPoint(
        String tokenId, 
        String tokenOwner,
        String endPoint
    ) {
        if (!checkModulesAvailability().getData())
            return null; 

        if (tokenId == null || tokenId.isEmpty() || tokenId.isBlank())
            return ProcessingResult.error(LogStatus.SECURITY, "Variable tokenId is null, empty or blank.", false);
        if (tokenOwner == null || tokenOwner.isEmpty() || tokenOwner.isBlank())
            return ProcessingResult.error(LogStatus.SECURITY, "Variable tokenOwner is null, empty or blank.", false);
        if (endPoint == null || endPoint.isEmpty() || endPoint.isBlank())
            return ProcessingResult.error(LogStatus.SECURITY, "Variable endPoint is null, empty or blank.", false);

        String currentUrl = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.TOKENS_ROOT_ENDPOINT +
        EndPointConfigurations.TOKENS_APPROVE_ACCESS_TO_END_POINT_END_POINT +
        "?endPoint=" + endPoint;

        try {
            
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(currentUrl))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .header("Token-Owner", tokenId) // Token-Owner : requestMakerId service that requirested current service
                .header("Id", tokenOwner) // clear token id
                .GET()
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());
            ObjectMapper mapper = ModuleManager.getObjectMapper();
            
            JsonNode body = mapper.readTree(response.body());
            boolean result = body.at("/data").asBoolean();

            if (result)
                return ProcessingResult.success(LogStatus.SECURITY, "Failed approve access to end point.", false);
            else
                return ProcessingResult.success(LogStatus.SECURITY, "Successfully approved access to end point.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUrl + "]", e);
        }
    }

}
