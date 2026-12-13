package io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.request_builders;
// java
import java.net.http.HttpRequest;
// mvn
import tools.jackson.databind.JsonNode;
// core
import io.github.dp3510.core.configs.MainConfigurations;
import io.github.dp3510.core.secrets.SecretManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.configs.EndPointConfigurations;
import io.github.dp3510.infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class OwnedEntitesRequestsBuilder extends BaseRequestsBuilder {

    // CONSTRUCTORS
    public OwnedEntitesRequestsBuilder(
        MainConfigurations mainConfigurations,
        InfrastructureConfigurations infrastructureConfigurations,
        SecretManager secretManager
    ) {
        super(
            mainConfigurations,
            infrastructureConfigurations,
            secretManager
        );
    }

    public ProcessingResult<HttpRequest> fetchOwnedConfigById() {
        if (!infrastructureConfigurations.HAS_REMOTE_CONFIG || infrastructureConfigurations.REMOTE_CONFIG_NAME == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can't fetch remote service config, cause this application doesn't have it.");

        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointConfigurations.ROOT_END_POINT +
                EndPointConfigurations.CONFIGS_ROOT_END_POINT +
                EndPointConfigurations.CONFIGS_FETCH_OWNED_BY_ID_END_POINT +
                "?id=" + encodeQueryParam(infrastructureConfigurations.REMOTE_CONFIG_NAME)
            );

            return buildGetRequest(uri);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> fetchOwnedConfigById(
        String configId
    ) {
        if (!infrastructureConfigurations.HAS_REMOTE_CONFIG || configId == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can't fetch remote service config, cause this application doesn't have it.");

        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointConfigurations.ROOT_END_POINT +
                EndPointConfigurations.CONFIGS_ROOT_END_POINT +
                EndPointConfigurations.CONFIGS_FETCH_OWNED_BY_ID_END_POINT +
                "?id=" + encodeQueryParam(configId)
            );

            return buildGetRequest(uri);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> fetchOwnedServiceReportById() {
        if (!infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT || infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can't fetch remote service report, cause this application doesn't have it.");

        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointConfigurations.ROOT_END_POINT +
                EndPointConfigurations.SERVICE_REPORTS_ROOT_END_POINT +
                EndPointConfigurations.SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT +
                "?id=" + encodeQueryParam(infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME)
            );

            return buildGetRequest(uri);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> fetchOwnedServiceReportById(
        String serviceReportId
    ) {
        if (!infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT || serviceReportId == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can't fetch remote service report, cause this application doesn't have it.");

        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointConfigurations.ROOT_END_POINT +
                EndPointConfigurations.SERVICE_REPORTS_ROOT_END_POINT +
                EndPointConfigurations.SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT +
                "?id=" + encodeQueryParam(serviceReportId)
            );

            return buildGetRequest(uri);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> replaceOwnedServiceReportContentById(
        String content
    ) {
        if (!infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT || infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME == null)
            return ProcessingResult.error(LogStatus.WARNING, "Can't replace remote service report, cause this application doesn't have it.");

        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointConfigurations.ROOT_END_POINT +
                EndPointConfigurations.SERVICE_REPORTS_ROOT_END_POINT +
                EndPointConfigurations.SERVICE_REPORTS_REPLACE_CONTENT_BY_ID_END_POINT +
                "?id=" + encodeQueryParam(infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME)
            );

            return buildJsonPutRequest(uri, content);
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
            return ProcessingResult.error(LogStatus.WARNING, "Can't replace remote service report, cause this application doesn't have it.");

        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointConfigurations.ROOT_END_POINT +
                EndPointConfigurations.SERVICE_REPORTS_ROOT_END_POINT +
                EndPointConfigurations.SERVICE_REPORTS_REPLACE_CONTENT_BY_ID_END_POINT +
                "?id=" + encodeQueryParam(id)
            );

            return buildJsonPutRequest(uri, content.toString());
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

}
