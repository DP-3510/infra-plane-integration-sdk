package io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.request_builders;
// java
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.URI;
import java.nio.charset.StandardCharsets;
// mvn
// core
import io.github.dp3510.core.configs.MainConfigurations;
import io.github.dp3510.core.secrets.SecretManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public abstract class BaseRequestsBuilder {

    // VARIABLES
    protected final MainConfigurations mainConfigurations;
    protected final InfrastructureConfigurations infrastructureConfigurations;
    protected final SecretManager secretManager;

    // CONSTRUCTORS
    protected BaseRequestsBuilder(
        MainConfigurations mainConfigurations,
        InfrastructureConfigurations infrastructureConfigurations,
        SecretManager secretManager
    ) {
        this.mainConfigurations = mainConfigurations;
        this.infrastructureConfigurations = infrastructureConfigurations;
        this.secretManager = secretManager;
    }

    // TOOLS
    protected String buildServerUrl(
        String endPoint
    ) {
        return this.infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR + endPoint;
    }

    protected String encodeQueryParam(
        String value
    ) {
        return URLEncoder.encode(String.valueOf(value), StandardCharsets.UTF_8);
    }

    protected ProcessingResult<HttpRequest.Builder> newRequestBuilder(
        String uri
    ) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(new URI(uri))
                .header("Request-Maker-Id", this.mainConfigurations.APP_NAME)
                .header("Auth-Clear-Key", new String(this.secretManager.get("APP_AUTH_CLEAR_KEY")));

            return ProcessingResult.success(LogStatus.INFO, "Request builder created for uri [" + uri + "].", builder);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    protected ProcessingResult<HttpRequest> buildRequest(
        String uri,
        HttpRequest.Builder builder,
        String method,
        String body,
        String[] headerNames,
        String[] headerValues
    ) {
        try {
            if (headerNames != null) {
                for (int i = 0; i < headerNames.length; i++)
                    builder.header(headerNames[i], headerValues[i]);
            }

            if ("POST".equals(method) || "PUT".equals(method))
                builder.header("Content-Type", "application/json");

            HttpRequest request;

            if ("GET".equals(method))
                request = builder.GET().build();
            else if ("POST".equals(method))
                request = builder.POST(HttpRequest.BodyPublishers.ofString(body)).build();
            else if ("PUT".equals(method))
                request = builder.PUT(HttpRequest.BodyPublishers.ofString(body)).build();
            else
                return ProcessingResult.error(LogStatus.ERROR, "Unsupported http method [" + method + "] for uri [" + uri + "].");

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    protected ProcessingResult<HttpRequest> buildGetRequest(
        String uri
    ) {
        ProcessingResult<HttpRequest.Builder> builderResult = newRequestBuilder(uri);

        if (!builderResult.getSuccess())
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to build http request for uri [" + uri + "].");

        return buildRequest(uri, builderResult.getData(), "GET", null, null, null);
    }

    protected ProcessingResult<HttpRequest> buildJsonPostRequest(
        String uri,
        String body
    ) {
        ProcessingResult<HttpRequest.Builder> builderResult = newRequestBuilder(uri);

        if (!builderResult.getSuccess())
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to build http request for uri [" + uri + "].");

        return buildRequest(uri, builderResult.getData(), "POST", body, null, null);
    }

    protected ProcessingResult<HttpRequest> buildJsonPutRequest(
        String uri,
        String body
    ) {
        ProcessingResult<HttpRequest.Builder> builderResult = newRequestBuilder(uri);

        if (!builderResult.getSuccess())
            return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to build http request for uri [" + uri + "].");

        return buildRequest(uri, builderResult.getData(), "PUT", body, null, null);
    }

}
