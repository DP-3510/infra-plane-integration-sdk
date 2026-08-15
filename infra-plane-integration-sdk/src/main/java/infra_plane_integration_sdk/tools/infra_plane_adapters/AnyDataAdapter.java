package infra_plane_integration_sdk.tools.infra_plane_adapters;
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

public class AnyDataAdapter {

    private HttpClient httpClient;
    private MainConfigurations mainConfigurations;
    private InfrastructureConfigurations infrastructureConfigurations;
    private SecretManager secretManager;

    public AnyDataAdapter() {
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
    }

    private ProcessingResult<Boolean> checkBeforeProcessing() {
        if (infrastructureConfigurations == null)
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
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_EXIST_BY_ID_END_POINT +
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
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_FETCH_BY_ID_END_POINT +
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
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_PLACE_END_POINT +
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
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_REPLACE_BY_ID_END_POINT +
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
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_REMOVE_BY_ID_END_POINT +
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
