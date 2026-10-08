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

public class AnyDataAdapter {

    private HttpClient httpClient;
    private MainConfigurations mainConfigurations;
    private InfrastructureConfigurations infrastructureConfigurations;
    private SecretManager secretManager;
    private ResponseParser responseParser;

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
        this.secretManager = ModuleManager.getSecretManager();

        this.mainConfigurations = ModuleManager.getMainConfigurations();
        this.infrastructureConfigurations = (InfrastructureConfigurations) ModuleManager.getAdditionalModules("infrastructure-configurations");
        this.responseParser = (ResponseParser) ModuleManager.getAdditionalModules("infra-plane-response-parser");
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

    private ProcessingResult<Boolean> checkArguments(
        String argument, // id | ids | body
        String dataBaseName, 
        String collectionName
    ) {
        
        if (argument == null || argument.isEmpty() || argument.isBlank())
            return ProcessingResult.error(LogStatus.ERROR, "Variable argument is null, empty or blank.", false);
        if (dataBaseName == null || dataBaseName.isEmpty() || dataBaseName.isBlank())
            return ProcessingResult.error(LogStatus.ERROR, "Variable dataBaseName is null empty or blank.", false);
        if (collectionName == null || collectionName.isEmpty() || collectionName.isBlank())
            return ProcessingResult.error(LogStatus.ERROR, "Variable collectionName is null empty or blank.", false);

        return ProcessingResult.success(LogStatus.INFO, "All checks passed successfully.", true);
    }

    public ProcessingResult<JsonNode> checkExistanceById(
        String id,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkModulesAvailability().getData() || !checkArguments(id, dataBaseName, collectionName).getData())
            return null;

        String currentUrl = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_EXIST_BY_ID_END_POINT +
        "?id=" + id +
        "&dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(currentUrl))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .GET()
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
            return responseParser.parse(currentUrl, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUrl + "], ", e);
        }            
    }

    public ProcessingResult<JsonNode> checkExistanceManyById(
        String body,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkModulesAvailability().getData() || !checkArguments(body, dataBaseName, collectionName).getData())
            return null;

        String currentUrl = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_EXIST_MANY_BY_ID_END_POINT +
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(currentUrl))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
            .build();
            
            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());
            return responseParser.parse(currentUrl, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUrl + "], ", e);
        }
    }

    public ProcessingResult<JsonNode> fetchById(
        String id, 
        String dataBaseName, 
        String collectionName
    ) {
        if (!checkModulesAvailability().getData() || !checkArguments(id, dataBaseName, collectionName).getData())
            return null;

        String currentUrl = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_FETCH_BY_ID_END_POINT +
        "?id=" + id +
        "&dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(currentUrl))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .GET()
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
            return responseParser.parse(currentUrl, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUrl + "], ", e);
        }            
    }

    public ProcessingResult<JsonNode> fetchManyById(
        String body,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkModulesAvailability().getData() || !checkArguments(body, dataBaseName, collectionName).getData())
            return null;

        String currentUrl = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_FETCH_MANY_BY_ID_END_POINT + 
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(currentUrl))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());
            return responseParser.parse(currentUrl, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUrl + "], ", e);
        }
    }

    public ProcessingResult<JsonNode> place(
        String body, 
        String dataBaseName, 
        String collectionName
    ) {
        if (!checkModulesAvailability().getData() || !checkArguments(body, dataBaseName, collectionName).getData())
            return null;

        String currentUrl = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_PLACE_END_POINT +
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(currentUrl))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
            return responseParser.parse(currentUrl, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUrl + "], ", e);
        }    
    }

    public ProcessingResult<JsonNode> placeMany(
        String body,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkModulesAvailability().getData() || !checkArguments(body, dataBaseName, collectionName).getData())
            return null;

        String currentUrl = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_PLACE_MANY_END_POINT +
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(currentUrl))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());
            return responseParser.parse(currentUrl, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUrl + "], ", e);
        }
    }

    public ProcessingResult<JsonNode> replaceById(
        String body, 
        String dataBaseName, 
        String collectionName
    ) {
        if (!checkModulesAvailability().getData() || !checkArguments(body, dataBaseName, collectionName).getData())
            return null;

        String currentUrl = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_REPLACE_BY_ID_END_POINT +
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(currentUrl))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .PUT(HttpRequest.BodyPublishers.ofString(body.toString()))
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
            return responseParser.parse(currentUrl, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUrl + "], ", e);
        }    
    }

    public ProcessingResult<JsonNode> replaceManyById(
        String body,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkModulesAvailability().getData() || !checkArguments(body, dataBaseName, collectionName).getData())
            return null;

        String currentUrl = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_REPLACE_MANY_BY_ID_END_POINT + 
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(currentUrl))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());
            return responseParser.parse(currentUrl, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUrl + "], ", e);
        }
    }

    public ProcessingResult<JsonNode> removeById(
        String id, 
        String dataBaseName, 
        String collectionName
    ) {
        if (!checkModulesAvailability().getData() || !checkArguments(id, dataBaseName, collectionName).getData())
            return null;

        String currentUrl = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_REMOVE_BY_ID_END_POINT +
        "?id=" + id +
        "&dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(currentUrl))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .DELETE()
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());            
            return responseParser.parse(currentUrl, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUrl + "], ", e);
        }    
    }

    public ProcessingResult<JsonNode> removeManyById(
        String body,
        String dataBaseName,
        String collectionName
    ) {
        if (!checkModulesAvailability().getData() || !checkArguments(body, dataBaseName, collectionName).getData())
            return null;

        String currentUrl = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_REMOVE_MANY_BY_ID_END_POINT + 
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(currentUrl))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();

            HttpResponse<String> response = httpClient.send(request, BodyHandlers.ofString());
            return responseParser.parse(currentUrl, response);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception on url [" + currentUrl + "], ", e);
        }
    }
}