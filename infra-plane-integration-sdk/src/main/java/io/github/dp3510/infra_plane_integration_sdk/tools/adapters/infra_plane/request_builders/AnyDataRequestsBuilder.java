package io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders;
// java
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

public class AnyDataRequestsBuilder extends BaseRequestsBuilder {

    // CONSTRUCTORS
    public AnyDataRequestsBuilder(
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

    public ProcessingResult<HttpRequest> checkExistanceById(
        JsonNode id,
        String dataBaseName,
        String collectionName
    ) {
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_EXIST_BY_ID_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            return buildJsonPostRequest(uri, id.asString());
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
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_EXIST_MANY_BY_ID_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            return buildJsonPostRequest(uri, ids.toString());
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
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_FETCH_BY_ID_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            return buildJsonPostRequest(uri, id.asString());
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
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_FETCH_MANY_BY_ID_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            return buildJsonPostRequest(uri, ids.toString());
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> fetchIdsByTimeRange(
        JsonNode request,
        String dataBaseName,
        String collectionName
    ) {
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_FETCH_IDS_BY_TIME_RANGE_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            return buildJsonPostRequest(uri, request.toString());
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    public ProcessingResult<HttpRequest> fetchDocsByTimeRange(
        JsonNode request,
        String dataBaseName,
        String collectionName
    ) {
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_FETCH_DOCS_BY_TIME_RANGE_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            return buildJsonPostRequest(uri, request.toString());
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
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_PLACE_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            return buildJsonPostRequest(uri, document.toString());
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
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_PLACE_MANY_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            return buildJsonPostRequest(uri, documents.toString());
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
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_REPLACE_BY_ID_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            return buildJsonPutRequest(uri, document.toString());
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
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_REPLACE_MANY_BY_ID_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            return buildJsonPutRequest(uri, document.toString());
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
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_REMOVE_BY_ID_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            return buildJsonPostRequest(uri, id.asString());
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
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_REMOVE_MANY_BY_ID_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            return buildJsonPostRequest(uri, ids.toString());
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    // POST /universal/upsert-by-id — document body MUST contain "_id"; the
    // server performs a single replaceOne(upsert=true) round trip
    public ProcessingResult<HttpRequest> upsertById(
        JsonNode document,
        String dataBaseName,
        String collectionName
    ) {
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_UPSERT_BY_ID_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            return buildJsonPostRequest(uri, document.toString());
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    // POST /universal/increment-field — request body is serialized verbatim
    // as {"id", "field", "delta"}; "delta" must be an integral number
    public ProcessingResult<HttpRequest> incrementField(
        JsonNode request,
        String dataBaseName,
        String collectionName
    ) {
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_INCREMENT_FIELD_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            return buildJsonPostRequest(uri, request.toString());
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

    // POST /universal/create-collection — idempotent namespace provisioning;
    // [indexes] is the optional {"indexes": [...]} body (each entry carries
    // "keys" plus optional name/unique/sparse/expireAfterSeconds). A null
    // [indexes] sends a no-body POST, matching the server's optional body
    public ProcessingResult<HttpRequest> createCollection(
        JsonNode indexes,
        String dataBaseName,
        String collectionName
    ) {
        String uri = null;

        try {
            uri = buildServerUrl(
                EndPointModule.ROOT_END_POINT +
                EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
                EndPointModule.UNIVERSAL_CREATE_COLLECTION_END_POINT +
                "?dataBaseName=" + encodeQueryParam(dataBaseName) +
                "&collectionName=" + encodeQueryParam(collectionName)
            );

            if (indexes == null)
                return buildNoBodyPostRequest(uri);

            return buildJsonPostRequest(uri, "{\"indexes\":" + indexes.toString() + "}");
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while building http request, uri [" + uri + "]", e);
        }
    }

}
