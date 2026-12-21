package io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders;
// java
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.http.HttpRequest;
// mvn
import tools.jackson.databind.JsonNode;
// core
import io.github.dp3510.core.modules.MainModule;
import io.github.dp3510.core.interfaces.environment.LxSecretStoreInt;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.EndPointModule;
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;

// request builders for the universal GridFS binary-artifact endpoints
// (/infra-plane/universal/*-binary*). place-binary streams the payload as
// application/octet-stream through BodyPublishers.ofInputStream — the body
// is NEVER materialized as a String/byte[] envelope; fetch-binary is a GET
// whose response is consumed through HttpResponse.BodyHandlers.ofInputStream
// on the adapter side. The remaining endpoints are POSTs that carry every
// argument as a query parameter and have no request body
public class BinaryArtifactRequestsBuilder extends BaseRequestsBuilder {

    // CONSTRUCTORS
    public BinaryArtifactRequestsBuilder(
        MainModule mainModule,
        InfrastructureModule infrastructureModule,
        LxSecretStoreInt secretManager
    ) {
        super(
            mainModule,
            infrastructureModule,
            secretManager
        );
    }

    // SECTION — URI helpers

    private String universalBinaryUri(
        String endPoint,
        String dataBaseName,
        String collectionName,
        String artifactId
    ) {
        return buildServerUrl(
            EndPointModule.ROOT_END_POINT +
            EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
            endPoint +
            "?dataBaseName=" + encodeQueryParam(dataBaseName) +
            "&collectionName=" + encodeQueryParam(collectionName) +
            "&id=" + encodeQueryParam(artifactId)
        );
    }

    // SECTION — place-binary

    // streams [content] as the octet-stream request body; the InputStream is
    // consumed exactly once by the HTTP client — callers must not reuse it.
    // Optional arguments (contentType, sha256, metadata, overwrite) are
    // appended as query params only when set, matching the server contract
    public ProcessingResult<HttpRequest> placeBinary(
        InputStream content,
        String artifactId,
        String contentType,
        String sha256,
        JsonNode metadata,
        boolean overwrite,
        String dataBaseName,
        String collectionName
    ) {
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_PLACE_BINARY_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName) +
                "&id=" + encodeQueryParam(artifactId)
            );

            if (contentType != null && !contentType.isBlank())
                uri += "&contentType=" + encodeQueryParam(contentType);
            if (sha256 != null && !sha256.isBlank())
                uri += "&sha256=" + encodeQueryParam(sha256);
            if (metadata != null)
                uri += "&metadata=" + encodeQueryParam(metadata.toString());
            uri += "&overwrite=" + overwrite;

            // ofInputStream keeps the upload streaming — the publisher reports
            // an unknown content length, so the request goes out chunked and
            // the payload is never buffered whole
            return buildStreamingPostRequest(
                uri,
                HttpRequest.BodyPublishers.ofInputStream(() -> content),
                "application/octet-stream"
            );
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    // byte[] convenience overload — the array is wrapped in a
    // ByteArrayInputStream so the wire encoding stays the streaming
    // ofInputStream publisher (no ofByteArray/ofString body materialization
    // inside the request pipeline)
    public ProcessingResult<HttpRequest> placeBinary(
        byte[] content,
        String artifactId,
        String contentType,
        String sha256,
        JsonNode metadata,
        boolean overwrite,
        String dataBaseName,
        String collectionName
    ) {
        if (content == null)
            return ProcessingResult.error(LogStatus.WARNING, "Cannot build place-binary request, variable [content] is null.");

        return placeBinary(
            new ByteArrayInputStream(content),
            artifactId,
            contentType,
            sha256,
            metadata,
            overwrite,
            dataBaseName,
            collectionName
        );
    }

    // SECTION — fetch-binary (GET — the one deliberate exception to the
    // all-POST universal convention; 200 streams application/octet-stream,
    // every failure returns a non-2xx JSON ProcessingResult-shaped body)

    public ProcessingResult<HttpRequest> fetchBinary(
        String artifactId,
        String dataBaseName,
        String collectionName
    ) {
        String uri = null;

        try {
            uri = universalBinaryUri(
                EndPointModule.UNIVERSAL_FETCH_BINARY_END_POINT,
                dataBaseName,
                collectionName,
                artifactId
            );

            return buildGetRequest(uri);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    // SECTION — binary metadata / existence / removal (POST, query params only)

    public ProcessingResult<HttpRequest> fetchBinaryMetadata(
        String artifactId,
        String dataBaseName,
        String collectionName
    ) {
        String uri = null;

        try {
            uri = universalBinaryUri(
                EndPointModule.UNIVERSAL_FETCH_BINARY_METADATA_END_POINT,
                dataBaseName,
                collectionName,
                artifactId
            );

            return buildNoBodyPostRequest(uri);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> checkBinaryExistanceById(
        String artifactId,
        String dataBaseName,
        String collectionName
    ) {
        String uri = null;

        try {
            uri = universalBinaryUri(
                EndPointModule.UNIVERSAL_EXIST_BINARY_BY_ID_END_POINT,
                dataBaseName,
                collectionName,
                artifactId
            );

            return buildNoBodyPostRequest(uri);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> removeBinary(
        String artifactId,
        String dataBaseName,
        String collectionName
    ) {
        String uri = null;

        try {
            uri = universalBinaryUri(
                EndPointModule.UNIVERSAL_REMOVE_BINARY_END_POINT,
                dataBaseName,
                collectionName,
                artifactId
            );

            return buildNoBodyPostRequest(uri);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

}
