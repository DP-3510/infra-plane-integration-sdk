package io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.request_builders;
// java
import java.net.http.HttpRequest;
import java.net.URI;
// mvn
import tools.jackson.databind.JsonNode;
// core
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
import io.github.dp3510.core.configs.MainConfigurations;
import io.github.dp3510.core.secrets.SecretManager;
// own
import io.github.dp3510.infra_plane_integration_sdk.configs.EndPointConfigurations;
import io.github.dp3510.infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class AnyDataRequestsBuilder {

    private MainConfigurations mainConfigurations;
    private InfrastructureConfigurations infrastructureConfigurations;
    private SecretManager secretManager;
    
    public AnyDataRequestsBuilder(
        MainConfigurations mainConfigurations,
        InfrastructureConfigurations infrastructureConfigurations,
        SecretManager secretManager
    ) {
        this.mainConfigurations = mainConfigurations;
        this.infrastructureConfigurations = infrastructureConfigurations;
        this.secretManager = secretManager;
    }

    public ProcessingResult<HttpRequest> checkExistanceById(
        JsonNode id,
        String dataBaseName,
        String collectionName
    ) {
        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_EXIST_BY_ID_END_POINT +
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(uri))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(id.asString()))
            .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }            
    }

    public ProcessingResult<HttpRequest> checkExistanceManyById(
        JsonNode ids,
        String dataBaseName,
        String collectionName
    ) {
        
        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_EXIST_MANY_BY_ID_END_POINT +
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(uri))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(ids.toString()))
            .build();
            
            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> fetchById(
        JsonNode id, 
        String dataBaseName, 
        String collectionName
    ) {
        
        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_FETCH_BY_ID_END_POINT +
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(uri))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(id.asString()))
            .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }            
    }

    public ProcessingResult<HttpRequest> fetchManyById(
        JsonNode ids,
        String dataBaseName,
        String collectionName
    ) {
        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_FETCH_MANY_BY_ID_END_POINT + 
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(uri))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(ids.toString()))
            .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> place(
        JsonNode document,
        String dataBaseName,
        String collectionName
    ) {
        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_PLACE_END_POINT +
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(uri))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(document.toString()))
            .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }    
    }

    public ProcessingResult<HttpRequest> placeMany(
        JsonNode documents,
        String dataBaseName,
        String collectionName
    ) {
        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_PLACE_MANY_END_POINT +
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(uri))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(documents.toString()))
            .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> replaceById(
        JsonNode document,
        String dataBaseName,
        String collectionName
    ) {
        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_REPLACE_BY_ID_END_POINT +
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(uri))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .PUT(HttpRequest.BodyPublishers.ofString(document.toString()))
            .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }    
    }

    public ProcessingResult<HttpRequest> replaceManyById(
        JsonNode document,
        String dataBaseName,
        String collectionName
    ) {
        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_REPLACE_MANY_BY_ID_END_POINT + 
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(uri))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .PUT(HttpRequest.BodyPublishers.ofString(document.toString()))
            .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> removeById(
        JsonNode id,
        String dataBaseName,
        String collectionName
    ) {
        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_REMOVE_BY_ID_END_POINT +
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(uri))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(id.asString()))
            .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }    
    }

    public ProcessingResult<HttpRequest> removeManyById(
        JsonNode ids,
        String dataBaseName,
        String collectionName
    ) {
        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.UNIVERSAL_ROOT_ENDPOINT +
        EndPointConfigurations.UNIVERSAL_REMOVE_MANY_BY_ID_END_POINT + 
        "?dataBaseName=" + dataBaseName +
        "&collectionName=" + collectionName;

        try {
            HttpRequest request = HttpRequest.newBuilder()
            .uri(new URI(uri))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .POST(HttpRequest.BodyPublishers.ofString(ids.toString()))
            .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }
}