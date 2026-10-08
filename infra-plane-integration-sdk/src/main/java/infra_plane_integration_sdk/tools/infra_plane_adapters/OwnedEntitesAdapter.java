package infra_plane_integration_sdk.tools.infra_plane_adapters;
// java
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.net.URI;
// mvn
import com.fasterxml.jackson.databind.JsonNode;
// core
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
import core.configs.MainConfigurations;
import core.configs.ClientsConfigurations;
import core.main.ModuleManager;
import core.secrets.SecretManager;
// own
import infra_plane_integration_sdk.configs.EndPointConfigurations;
import infra_plane_integration_sdk.configs.InfrastructureConfigurations;
import infra_plane_integration_sdk.tools.parsers.ResponseParser;

public class OwnedEntitesAdapter {
    
    private HttpClient httpClient;
    private MainConfigurations mainConfigurations;
    private InfrastructureConfigurations infrastructureConfigurations;
    private SecretManager secretManager;
    private ResponseParser reponseParser;

    public OwnedEntitesAdapter() {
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
        this.reponseParser = (ResponseParser) ModuleManager.getAdditionalModules("infra-plane-response-parser");
    }

    private ProcessingResult<Boolean> checkBeforeProcessing() {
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
            return ProcessingResult.error(LogStatus.SECURITY, "Can`t make http requests to infrastructure server, cause" +
            "infrastructure secrets weren`t load yet.", false);

        return ProcessingResult.success(true);
    }

    public ProcessingResult<JsonNode> fetchOwnedConfigById() {
        ProcessingResult<Boolean> checkBeforeProcessingResult = checkBeforeProcessing();
        
        if (!checkBeforeProcessingResult.getData())
            return ProcessingResult.error(checkBeforeProcessingResult.getLogStatus(), checkBeforeProcessingResult.getLog());

        if (!infrastructureConfigurations.HAS_REMOTE_CONFIG || infrastructureConfigurations.REMOTE_CONFIG_NAME == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t fetch remote service config, cause this application doesn`t have it");


        String currentUri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.CONFIGS_ROOT_END_POINT +
        EndPointConfigurations.CONFIGS_FETCH_OWNED_BY_ID_END_POINT  + 
        "?id=" + infrastructureConfigurations.REMOTE_CONFIG_NAME;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(currentUri))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .GET()
            .build();
        
            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());        
            return reponseParser.parse(currentUri, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUri + "]", e);
        }
    }

    public ProcessingResult<JsonNode> fetchOwnedConfigById(
        String configId
    ) {
        ProcessingResult<Boolean> checkBeforeProcessingResult = checkBeforeProcessing();
        
        if (!checkBeforeProcessingResult.getData())
            return ProcessingResult.error(checkBeforeProcessingResult.getLogStatus(), checkBeforeProcessingResult.getLog());

        if (!infrastructureConfigurations.HAS_REMOTE_CONFIG || configId == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t fetch remote service config, cause this application doesn`t have it");


        String currentUri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.CONFIGS_ROOT_END_POINT +
        EndPointConfigurations.CONFIGS_FETCH_OWNED_BY_ID_END_POINT  + 
        "?id=" + configId;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(currentUri))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .GET()
            .build();
        
            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());        
            return reponseParser.parse(currentUri, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUri + "]", e);
        }
    }

    public ProcessingResult<JsonNode> fetchOwnedServiceReportById() {
        ProcessingResult<Boolean> checkBeforeProcessingResult = checkBeforeProcessing();
        
        if (!checkBeforeProcessingResult.getData())
            return ProcessingResult.error(checkBeforeProcessingResult.getLogStatus(), checkBeforeProcessingResult.getLog());

        if (!infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT || infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t fetch remote service report, cause this application doesn`t have it");

        String currentUri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT + 
        "?id=" + infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(currentUri))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .GET()
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
            return reponseParser.parse(currentUri, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUri + "]", e);
        }
    }

    public ProcessingResult<JsonNode> fetchOwnedServiceReportById(
        String serviceReportId
    ) {
        ProcessingResult<Boolean> checkBeforeProcessingResult = checkBeforeProcessing();
        
        if (!checkBeforeProcessingResult.getData())
            return ProcessingResult.error(checkBeforeProcessingResult.getLogStatus(), checkBeforeProcessingResult.getLog());

        if (!infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT || serviceReportId == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t fetch remote service report, cause this application doesn`t have it");

        String currentUri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT + 
        "?id=" + serviceReportId;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(currentUri))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .GET()
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
            return reponseParser.parse(currentUri, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUri + "]", e);
        }
    }

    public ProcessingResult<JsonNode> replaceOwnedServiceReportContentById(
        String content
    ) {
        ProcessingResult<Boolean> checkBeforeProcessingResult = checkBeforeProcessing();
        
        if (!checkBeforeProcessingResult.getData())
            return ProcessingResult.error(checkBeforeProcessingResult.getLogStatus(), checkBeforeProcessingResult.getLog());

        if (!infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT || infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t replace remote service report, cause this application doesn`t have it");

        String currentUri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_REPLACE_CONTENT_BY_ID_END_POINT  + 
        "?id=" + infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(currentUri))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .PUT(HttpRequest.BodyPublishers.ofString(content))
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());
            return reponseParser.parse(currentUri, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUri + "]", e);
        }
    }

    public ProcessingResult<JsonNode> replaceOwnedServiceReportContentById(
        String serviceReportId,
        String content
    ) {
        ProcessingResult<Boolean> checkBeforeProcessingResult = checkBeforeProcessing();
        
        if (!checkBeforeProcessingResult.getData())
            return ProcessingResult.error(checkBeforeProcessingResult.getLogStatus(), checkBeforeProcessingResult.getLog());

        if (!infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT || serviceReportId == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t replace remote service report, cause this application doesn`t have it");

        String currentUri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_REPLACE_CONTENT_BY_ID_END_POINT  + 
        "?id=" + serviceReportId;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(currentUri))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .PUT(HttpRequest.BodyPublishers.ofString(content))
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());
            return reponseParser.parse(currentUri, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUri + "]", e);
        }
    }

}
