package infra_plane_integration_sdk.tools;
// java
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.net.URI;
// mvn
import com.fasterxml.jackson.databind.node.ObjectNode;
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

public class UniversalHttpRequests {

    private HttpClient httpClient;
    private MainConfigurations mainConfigurations;
    private InfrastructureConfigurations infrastructureConfigurations;
    private EndPointConfigurations endPointConfigurations;
    private SecretManager secretManager;

    public void InfrastructureServerAddapter() {
        ClientsConfigurations clientsConfigurations = ModuleManager.getClientsConfigurations();
        
        if (clientsConfigurations == null)
            return;

        if (ModuleManager.getCustomHttpClient() == null && ModuleManager.getTrustEveryOneHttpClient() == null)
            return;

        HttpClient httpClient = ModuleManager.getCustomHttpClient();

        if (httpClient == null)
            httpClient = ModuleManager.getTrustEveryOneHttpClient();

        this.httpClient = httpClient;
        this.secretManager = ModuleManager.getSecreManager();

        this.mainConfigurations = ModuleManager.getMainConfigurations();
        this.infrastructureConfigurations = (InfrastructureConfigurations) ModuleManager.getAdditionalConfigurations("infrastructure-configurations");
        this.endPointConfigurations = (EndPointConfigurations) ModuleManager.getAdditionalConfigurations("endpoint-configurations");
    }

    private ProcessingResult<Boolean> checkBeforeProcessing() {
        if (infrastructureConfigurations == null || endPointConfigurations == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t make http requests to infrastructure server, cause " +
            "infrastructure or end point configuration modules weren`t build yet.");

        if (!infrastructureConfigurations.IS_CONNECTED_TO_INFRASTRUCTURE)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t make http requests to infrastructure server, cause " + 
            "this application is not signed as connected to infrastructure.");

        if (infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t make http requests to infrastructure server, cause " +
            "infrastructure server addr is not set.");

        if (!secretManager.exist("AUTH_CLEAR_KEY") || !secretManager.exist("APP_ACCESS_TOKEN"))
            return ProcessingResult.error(LogStatus.WARNING, "Can`t make http requests to infrastructure server, cause" +
            "infrastructure secrets weren`t load yet.");

        return ProcessingResult.success(true);
    }

    public ProcessingResult<HttpResponse<String>> fetchOwnedConfigById() {
        ProcessingResult<Boolean> checkBeforeProcessingResult = checkBeforeProcessing();
        
        if (!checkBeforeProcessingResult.getData())
            return ProcessingResult.error(checkBeforeProcessingResult.getLogStatus(), checkBeforeProcessingResult.getLog());

        if (!infrastructureConfigurations.HAS_REMOTE_CONFIG || infrastructureConfigurations.REMOTE_CONFIG_NAME == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t fetch remote service config, cause this application doesn`t have it");


        String currentUri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        endPointConfigurations.INFRASTRUCTURE_ROOT_END_POINT +
        endPointConfigurations.CONFIGS_ROOT_END_POINT +
        endPointConfigurations.FETCH_OWNED_CONFIG_BY_ID_END_POINT;

        try {
            secretManager.use("AUTH_CLEAR_KEY", new SecretManager.SecretAction() {
                @Override
                public void execute(char[] authClearKey) {

                }
            });

            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(currentUri + "?id=" + infrastructureConfigurations.REMOTE_CONFIG_NAME))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("AUTH_CLEAR_KEY")))
                .GET()
            .build();
        
            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
        
            if (response.statusCode() != 200)
                return ProcessingResult.error(LogStatus.ERROR, "Failed make request to infrastructure server, status code [" + response.statusCode() + "].");
        
            return ProcessingResult.success(LogStatus.INFO, "Successfully made request to infrastructure server.", response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while fetching remote service config by id", e);
        }
    }

    public ProcessingResult<HttpResponse<String>> fetchOwnedServiceReportById() {
        ProcessingResult<Boolean> checkBeforeProcessingResult = checkBeforeProcessing();
        
        if (!checkBeforeProcessingResult.getData())
            return ProcessingResult.error(checkBeforeProcessingResult.getLogStatus(), checkBeforeProcessingResult.getLog());

        if (!infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT || infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t fetch remote service report, cause this application doesn`t have it");

        String currentUri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        endPointConfigurations.INFRASTRUCTURE_ROOT_END_POINT +
        endPointConfigurations.CONFIGS_ROOT_END_POINT +
        endPointConfigurations.SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(currentUri + "?id=" + infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("AUTH_CLEAR_KEY")))
                .GET()
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
            
            if (response.statusCode() != 200)
                return ProcessingResult.error(LogStatus.ERROR, "Failed make request to infrastructure server, status code [" + response.statusCode() + "].");
        
            return ProcessingResult.success(LogStatus.INFO, "Successfully made request to infrastructure server.", response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while fetching remote service report by id", e);
        }
    }

    public ProcessingResult<HttpResponse<String>> replaceOwnedServiceReportContentById(ObjectNode content) {
        ProcessingResult<Boolean> checkBeforeProcessingResult = checkBeforeProcessing();
        
        if (!checkBeforeProcessingResult.getData())
            return ProcessingResult.error(checkBeforeProcessingResult.getLogStatus(), checkBeforeProcessingResult.getLog());

        if (!infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT || infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t replace remote service report, cause this application doesn`t have it");

        String currentUri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        endPointConfigurations.INFRASTRUCTURE_ROOT_END_POINT +
        endPointConfigurations.CONFIGS_ROOT_END_POINT +
        endPointConfigurations.SERVICE_REPORTS_REPLACE_OWNED_CONTENT_BY_ID_END_POINT;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(currentUri + "?id=" + infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("AUTH_CLEAR_KEY")))
                .PUT(HttpRequest.BodyPublishers.ofString(content.toString()))
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
            
            if (response.statusCode() != 200)
                return ProcessingResult.error(LogStatus.ERROR, "Failed make request to infrastructure server, status code [" + response.statusCode() + "].");
        
            return ProcessingResult.success(LogStatus.INFO, "Successfully made request to infrastructure server.", response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while replacing remote service report by id", e);
        }
    }

    public ProcessingResult<HttpResponse<String>> checkExistanceOfAnyDataById(String id, String dataBaseName, String collectionName) {
        ProcessingResult<Boolean> checkBeforeProcessingResult = checkBeforeProcessing();
        
        if (!checkBeforeProcessingResult.getData())
            return ProcessingResult.error(checkBeforeProcessingResult.getLogStatus(), checkBeforeProcessingResult.getLog());

        if (id == null)
            return ProcessingResult.error(LogStatus.WARNING, "Variable [id] is null.");
        if (dataBaseName == null)
            return ProcessingResult.error(LogStatus.WARNING, "Varable [dataBaseName] is null.");
        if (collectionName == null)
            return ProcessingResult.error(LogStatus.WARNING, "Varaible [collectionName] is null.");

        String currentUri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        endPointConfigurations.INFRASTRUCTURE_ROOT_END_POINT +
        endPointConfigurations.UNIVERSAL_ROOT_END_POINT +
        endPointConfigurations.UNIVERSAL_EXIST_DATA_BY_ID_END_POINT +
        "?id=" + id +
        "&dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(currentUri))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("AUTH_CLEAR_KEY")))
                .GET()
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
            
            if (response.statusCode() != 200)
                return ProcessingResult.error(LogStatus.ERROR, "Failed make request to infrastructure server, status code [" + response.statusCode() + "].");
        
            return ProcessingResult.success(LogStatus.INFO, "Successfully made request to infrastructure server.", response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while checking data existance by id", e);
        }            
    }

    public ProcessingResult<HttpResponse<String>> fetchAnyDataById(String id, String dataBaseName, String collectionName) {
        ProcessingResult<Boolean> checkBeforeProcessingResult = checkBeforeProcessing();
        
        if (!checkBeforeProcessingResult.getData())
            return ProcessingResult.error(checkBeforeProcessingResult.getLogStatus(), checkBeforeProcessingResult.getLog());

        if (id == null)
            return ProcessingResult.error(LogStatus.WARNING, "Variable [id] is null.");
        if (dataBaseName == null)
            return ProcessingResult.error(LogStatus.WARNING, "Varable [dataBaseName] is null.");
        if (collectionName == null)
            return ProcessingResult.error(LogStatus.WARNING, "Varaible [collectionName] is null.");

        String currentUri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        endPointConfigurations.INFRASTRUCTURE_ROOT_END_POINT +
        endPointConfigurations.UNIVERSAL_ROOT_END_POINT +
        endPointConfigurations.UNIVERSAL_FETCH_DATA_BY_ID_END_POINT +
        "?id=" + id +
        "&dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(currentUri))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("AUTH_CLEAR_KEY")))
                .GET()
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
            
            if (response.statusCode() != 200)
                return ProcessingResult.error(LogStatus.ERROR, "Failed make request to infrastructure server, status code [" + response.statusCode() + "].");
        
            return ProcessingResult.success(LogStatus.INFO, "Successfully made request to infrastructure server.", response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while fetching data by id", e);
        }            
    }

    public ProcessingResult<HttpResponse<String>> placeAnyData(ObjectNode body, String dataBaseName, String collectionName) {
        ProcessingResult<Boolean> checkBeforeProcessingResult = checkBeforeProcessing();
        
        if (!checkBeforeProcessingResult.getData())
            return ProcessingResult.error(checkBeforeProcessingResult.getLogStatus(), checkBeforeProcessingResult.getLog());

        if (body == null)
            return ProcessingResult.error(LogStatus.WARNING, "Variable [body] is null.");
        if (dataBaseName == null)
            return ProcessingResult.error(LogStatus.WARNING, "Varable [dataBaseName] is null.");
        if (collectionName == null)
            return ProcessingResult.error(LogStatus.WARNING, "Varaible [collectionName] is null.");

        String currentUri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        endPointConfigurations.INFRASTRUCTURE_ROOT_END_POINT +
        endPointConfigurations.UNIVERSAL_ROOT_END_POINT +
        endPointConfigurations.UNIVERSAL_PLACE_DATA_END_POINT +
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(currentUri))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
            
            if (response.statusCode() != 200)
                return ProcessingResult.error(LogStatus.ERROR, "Failed make request to infrastructure server, status code [" + response.statusCode() + "].");
        
            return ProcessingResult.success(LogStatus.INFO, "Successfully made request to infrastructure server.", response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while placing data by id", e);
        }    
    }

    public ProcessingResult<HttpResponse<String>> replaceAnyDataById(ObjectNode body, String dataBaseName, String collectionName) {
        ProcessingResult<Boolean> checkBeforeProcessingResult = checkBeforeProcessing();
        
        if (!checkBeforeProcessingResult.getData())
            return ProcessingResult.error(checkBeforeProcessingResult.getLogStatus(), checkBeforeProcessingResult.getLog());

        if (body == null)
            return ProcessingResult.error(LogStatus.WARNING, "Variable [body] is null.");
        if (dataBaseName == null)
            return ProcessingResult.error(LogStatus.WARNING, "Varable [dataBaseName] is null.");
        if (collectionName == null)
            return ProcessingResult.error(LogStatus.WARNING, "Varaible [collectionName] is null.");

        String currentUri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        endPointConfigurations.INFRASTRUCTURE_ROOT_END_POINT +
        endPointConfigurations.UNIVERSAL_ROOT_END_POINT +
        endPointConfigurations.UNIVERSAL_REPLACE_DATA_BY_ID_END_POINT +
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(currentUri))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("AUTH_CLEAR_KEY")))
                .PUT(HttpRequest.BodyPublishers.ofString(body.toString()))
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
            
            if (response.statusCode() != 200)
                return ProcessingResult.error(LogStatus.ERROR, "Failed make request to infrastructure server, status code [" + response.statusCode() + "].");
        
            return ProcessingResult.success(LogStatus.INFO, "Successfully made request to infrastructure server.", response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while replacing data by id", e);
        }    
    }

    public ProcessingResult<HttpResponse<String>> removeAnyDataById(String id, String dataBaseName, String collectionName) {
        ProcessingResult<Boolean> checkBeforeProcessingResult = checkBeforeProcessing();
        
        if (!checkBeforeProcessingResult.getData())
            return ProcessingResult.error(checkBeforeProcessingResult.getLogStatus(), checkBeforeProcessingResult.getLog());

        if (id == null)
            return ProcessingResult.error(LogStatus.WARNING, "Variable [id] is null.");
        if (dataBaseName == null)
            return ProcessingResult.error(LogStatus.WARNING, "Varable [dataBaseName] is null.");
        if (collectionName == null)
            return ProcessingResult.error(LogStatus.WARNING, "Varaible [collectionName] is null.");

        String currentUri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        endPointConfigurations.INFRASTRUCTURE_ROOT_END_POINT +
        endPointConfigurations.UNIVERSAL_ROOT_END_POINT +
        endPointConfigurations.UNIVERSAL_REMOVE_DATA_BY_ID_END_POINT +
        "?id=" + id +
        "&dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(currentUri))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("AUTH_CLEAR_KEY")))
                .DELETE()
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
            
            if (response.statusCode() != 200)
                return ProcessingResult.error(LogStatus.ERROR, "Failed make request to infrastructure server, status code [" + response.statusCode() + "].");
        
            return ProcessingResult.success(LogStatus.INFO, "Successfully made request to infrastructure server.", response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while removing data by id", e);
        }    
    }
}
