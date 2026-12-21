package io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders;
// java
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.URI;
import java.nio.charset.StandardCharsets;
// mvn
// core
import io.github.dp3510.core.modules.MainModule;
import io.github.dp3510.core.interfaces.environment.LxSecretStoreInt;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;

public abstract class BaseRequestsBuilder {

    // VARIABLES
    protected final MainModule mainModule;
    protected final InfrastructureModule infrastructureModule;
    protected final LxSecretStoreInt secretManager;

    // CONSTRUCTORS
    protected BaseRequestsBuilder(
        MainModule mainModule,
        InfrastructureModule infrastructureModule,
        LxSecretStoreInt secretManager
    ) {
        this.mainModule = mainModule;
        this.infrastructureModule = infrastructureModule;
        this.secretManager = secretManager;
    }

    // TOOLS
    protected String buildServerUrl(
        String endPoint
    ) {
        return this.infrastructureModule.INFRASTRUCTURE_SERVER_ADDR + endPoint;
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
            ProcessingResult<char[]> authClearKeyResult = this.secretManager.get("APP_AUTH_CLEAR_KEY");

            if (authClearKeyResult == null || !authClearKeyResult.getSuccess() || authClearKeyResult.getData() == null)
                return ProcessingResult.error(LogStatus.SECURITY, "Cannot proceed, secret [APP_AUTH_CLEAR_KEY] is missing.");

            HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(new URI(uri))
                .header("Request-Maker-Id", this.mainModule.APP_NAME)
                .header("Auth-Clear-Key", new String(authClearKeyResult.getData()));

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
                if (headerValues == null || headerNames.length != headerValues.length)
                    return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request for uri [" + uri + "], header names and header values count mismatch.");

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
            return ProcessingResult.error(builderResult.getLogStatus(), builderResult.getMessage());

        if (builderResult.getData() == null)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request for uri [" + uri + "], request builder is null.");

        return buildRequest(uri, builderResult.getData(), "GET", null, null, null);
    }

    protected ProcessingResult<HttpRequest> buildJsonPostRequest(
        String uri,
        String body
    ) {
        ProcessingResult<HttpRequest.Builder> builderResult = newRequestBuilder(uri);

        if (!builderResult.getSuccess())
            return ProcessingResult.error(builderResult.getLogStatus(), builderResult.getMessage());

        if (builderResult.getData() == null)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request for uri [" + uri + "], request builder is null.");

        return buildRequest(uri, builderResult.getData(), "POST", body, null, null);
    }

    protected ProcessingResult<HttpRequest> buildJsonPutRequest(
        String uri,
        String body
    ) {
        ProcessingResult<HttpRequest.Builder> builderResult = newRequestBuilder(uri);

        if (!builderResult.getSuccess())
            return ProcessingResult.error(builderResult.getLogStatus(), builderResult.getMessage());

        if (builderResult.getData() == null)
            return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request for uri [" + uri + "], request builder is null.");

        return buildRequest(uri, builderResult.getData(), "PUT", body, null, null);
    }

    // POST without a request body — used by the universal binary endpoints
    // (fetch-binary-metadata, exist-binary-by-id, remove-binary) that carry
    // every argument as a query parameter
    protected ProcessingResult<HttpRequest> buildNoBodyPostRequest(
        String uri
    ) {
        try {
            ProcessingResult<HttpRequest.Builder> builderResult = newRequestBuilder(uri);

            if (!builderResult.getSuccess())
                return ProcessingResult.error(builderResult.getLogStatus(), builderResult.getMessage());

            if (builderResult.getData() == null)
                return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request for uri [" + uri + "], request builder is null.");

            HttpRequest request = builderResult.getData()
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    // POST with a streaming BodyPublisher and an explicit content type — used
    // by place-binary (application/octet-stream). The publisher MUST stream
    // (BodyPublishers.ofInputStream): the payload is NEVER buffered into a
    // String/byte[] envelope, so RAM stays O(chunk) end to end
    protected ProcessingResult<HttpRequest> buildStreamingPostRequest(
        String uri,
        HttpRequest.BodyPublisher bodyPublisher,
        String contentType
    ) {
        try {
            if (bodyPublisher == null)
                return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request for uri [" + uri + "], body publisher is null.");
            if (contentType == null || contentType.isBlank())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request for uri [" + uri + "], content type is null or blank.");

            ProcessingResult<HttpRequest.Builder> builderResult = newRequestBuilder(uri);

            if (!builderResult.getSuccess())
                return ProcessingResult.error(builderResult.getLogStatus(), builderResult.getMessage());

            if (builderResult.getData() == null)
                return ProcessingResult.error(LogStatus.ERROR, "Cannot build http request for uri [" + uri + "], request builder is null.");

            HttpRequest request = builderResult.getData()
                .header("Content-Type", contentType)
                .POST(bodyPublisher)
                .build();

            return ProcessingResult.success(LogStatus.INFO, "Successfully build http request for uri [" + uri + "].", request);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

}
