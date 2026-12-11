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
import io.github.dp3510.core.main.ModuleManager;
import io.github.dp3510.core.secrets.SecretManager;
// own
import io.github.dp3510.infra_plane_integration_sdk.configs.EndPointConfigurations;
import io.github.dp3510.infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class OwnedEntitesRequestsBuilder {
    
    private MainConfigurations mainConfigurations;
    private InfrastructureConfigurations infrastructureConfigurations;
    
    private SecretManager secretManager;

    public OwnedEntitesRequestsBuilder(
        MainConfigurations mainConfigurations,
        InfrastructureConfigurations infrastructureConfigurations,
        SecretManager secretManager
    ) {
        this.mainConfigurations = mainConfigurations;
        this.infrastructureConfigurations = infrastructureConfigurations;
        this.secretManager = secretManager;
    }    

    public ProcessingResult<HttpRequest> fetchOwnedConfigById() {
        if (!infrastructureConfigurations.HAS_REMOTE_CONFIG || infrastructureConfigurations.REMOTE_CONFIG_NAME == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t fetch remote service config, cause this application doesn`t have it");

        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.CONFIGS_ROOT_END_POINT +
        EndPointConfigurations.CONFIGS_FETCH_OWNED_BY_ID_END_POINT  + 
        "?id=" + infrastructureConfigurations.REMOTE_CONFIG_NAME;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(uri))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .GET()
            .build();
        
            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> fetchOwnedConfigById(
        String configId
    ) {
        if (!infrastructureConfigurations.HAS_REMOTE_CONFIG || configId == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t fetch remote service config, cause this application doesn`t have it");

        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.CONFIGS_ROOT_END_POINT +
        EndPointConfigurations.CONFIGS_FETCH_OWNED_BY_ID_END_POINT  + 
        "?id=" + configId;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(uri))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .GET()
            .build();
        
            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> fetchOwnedServiceReportById() {
        if (!infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT || infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t fetch remote service report, cause this application doesn`t have it");

        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT + 
        "?id=" + infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(uri))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .GET()
            .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> fetchOwnedServiceReportById(
        String serviceReportId
    ) { 
        if (!infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT || serviceReportId == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t fetch remote service report, cause this application doesn`t have it");

        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT + 
        "?id=" + serviceReportId;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(uri))
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .GET()
            .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> replaceOwnedServiceReportContentById(
        String content
    ) {
        if (!infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT || infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t replace remote service report, cause this application doesn`t have it");

        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_REPLACE_CONTENT_BY_ID_END_POINT  + 
        "?id=" + infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(uri))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .PUT(HttpRequest.BodyPublishers.ofString(content))
            .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> replaceOwnedServiceReportContentById(
        String id,
        JsonNode content
    ) {
        if (!infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT || id == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can`t replace remote service report, cause this application doesn`t have it");

        String uri = infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR +
        EndPointConfigurations.ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_ROOT_END_POINT +
        EndPointConfigurations.SERVICE_REPORTS_REPLACE_CONTENT_BY_ID_END_POINT  + 
        "?id=" + id;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(uri))
                .header("Content-Type", "application/json")
                .header("Request-Maker-Id", mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")))
                .PUT(HttpRequest.BodyPublishers.ofString(content.toString()))
            .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }
}