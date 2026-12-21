package io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders;
// java
import java.io.ByteArrayOutputStream;
import java.net.http.HttpRequest;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Flow;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
// mvn
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.modules.MainModule;
import io.github.dp3510.core.interfaces.environment.LxSecretStoreInt;
import io.github.dp3510.core.secrets.SecretManagerModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.EndPointModule;
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;

public class RequestsBuilderContractTest {

    private InfrastructureModule infrastructureModule() {
        return new InfrastructureModule(
            true,
            false,
            true,
            "http",
            "localhost",
            8080,
            true,
            "test-config",
            true,
            false,
            "test-report"
        );
    }

    private LxSecretStoreInt secretManager() {
        LxSecretStoreInt secretManager = new SecretManagerModule();
        secretManager.put("APP_AUTH_CLEAR_KEY", "test-clear-key".toCharArray());
        return secretManager;
    }

    private JsonNode timeRangeRequest(
        ObjectMapper mapper
    ) {
        return mapper.createObjectNode()
            .put("timeField", "timestampUs")
            .put("fromInclusive", 1700000000000000L)
            .put("toExclusive", 1700000060000000L)
            .put("limit", 500)
            .put("cursor", "MTcwMDAwMDAwMDAwMDAwMDoxMjM=");
    }

    private String readBody(
        HttpRequest request
    ) throws Exception {
        AtomicReference<String> bodyRef = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);

        request.bodyPublisher().orElseThrow().subscribe(new Flow.Subscriber<ByteBuffer>() {
            private Flow.Subscription subscription;
            private ByteArrayOutputStream out;

            public void onSubscribe(Flow.Subscription subscription) {
                this.subscription = subscription;
                this.out = new ByteArrayOutputStream();
                subscription.request(1);
            }

            public void onNext(ByteBuffer item) {
                byte[] bytes = new byte[item.remaining()];
                item.get(bytes);
                out.write(bytes, 0, bytes.length);
                subscription.request(1);
            }

            public void onError(Throwable throwable) {
                latch.countDown();
            }

            public void onComplete() {
                bodyRef.set(new String(out.toByteArray(), StandardCharsets.UTF_8));
                latch.countDown();
            }
        });

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        return bodyRef.get();
    }

    @Test
    void replaceManyByIdUsesPutAsServerExpects() {
        // regression: 1.4.0 sent POST while the server maps the endpoint as @PutMapping
        ObjectMapper mapper = new ObjectMapper();
        JsonNode document = mapper.createObjectNode().put("test", "value");

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.replaceManyById(document, "test-db", "test-collection");

        assertTrue(requestResult.getSuccess());
        assertEquals("PUT", requestResult.getData().method());
        assertTrue(requestResult.getData().uri().toString().contains(EndPointModule.UNIVERSAL_REPLACE_MANY_BY_ID_END_POINT));
    }

    @Test
    void replaceByIdUsesPutAsServerExpects() {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode document = mapper.createObjectNode().put("test", "value");

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.replaceById(document, "test-db", "test-collection");

        assertTrue(requestResult.getSuccess());
        assertEquals("PUT", requestResult.getData().method());
    }

    @Test
    void placeUsesPostAsServerExpects() {
        // pins the non-idempotent surface: core's retry gate collapses POST
        // sends to a single attempt unless HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS is set
        ObjectMapper mapper = new ObjectMapper();
        JsonNode document = mapper.createObjectNode().put("test", "value");

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.place(document, "test-db", "test-collection");

        assertTrue(requestResult.getSuccess());
        assertEquals("POST", requestResult.getData().method());
    }

    @Test
    void placeManyUsesPostAsServerExpects() {
        // pins the non-idempotent surface: core's retry gate collapses POST
        // sends to a single attempt unless HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS is set
        ObjectMapper mapper = new ObjectMapper();
        JsonNode documents = mapper.createArrayNode().add(mapper.createObjectNode().put("test", "value"));

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.placeMany(documents, "test-db", "test-collection");

        assertTrue(requestResult.getSuccess());
        assertEquals("POST", requestResult.getData().method());
    }

    @Test
    void approveAccessToEndPointSendsTokenHeadersInCorrectOrder() {
        // regression: 1.4.0 sent Token-Owner and Id swapped, making authorization impossible
        AdditionlRequestsBuilder builder = new AdditionlRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.approveAccessToEndPoint("clear-token-id", "owner-service", "/some-end-point");

        assertTrue(requestResult.getSuccess());
        assertEquals("owner-service", requestResult.getData().headers().firstValue("Token-Owner").orElse(null));
        assertEquals("clear-token-id", requestResult.getData().headers().firstValue("Id").orElse(null));
        assertTrue(requestResult.getData().uri().toString().contains("endPoint=%2Fsome-end-point") 
            || requestResult.getData().uri().toString().contains("endPoint=/some-end-point"));
    }

    @Test
    void queryParamsAreUrlEncoded() {
        // regression: raw concatenation broke URIs when db/collection names contain
        // spaces, '&', '=', '?' or '/'
        ObjectMapper mapper = new ObjectMapper();
        JsonNode id = mapper.readTree("\"doc-id\"");

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.fetchById(id, "my db&x=1", "col?/");

        assertTrue(requestResult.getSuccess());
        String uri = requestResult.getData().uri().toString();
        assertTrue(uri.contains("dataBaseName=my+db%26x%3D1"), "uri [" + uri + "]");
        assertTrue(uri.contains("collectionName=col%3F%2F"), "uri [" + uri + "]");
        assertFalse(uri.contains("my db"), "uri [" + uri + "]");
    }

    @Test
    void approveAccessEndPointParamIsUrlEncoded() {
        AdditionlRequestsBuilder builder = new AdditionlRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.approveAccessToEndPoint("token-id", "owner-service", "/a b?x=1&y=2");

        assertTrue(requestResult.getSuccess());
        String uri = requestResult.getData().uri().toString();
        assertTrue(uri.contains("endPoint=%2Fa+b%3Fx%3D1%26y%3D2"), "uri [" + uri + "]");
    }

    @Test
    void nullBodyReturnsErrorResultInsteadOfThrowing() {
        // regression: request build failures must return ProcessingResult.error, not throw
        OwnedEntitesRequestsBuilder builder = new OwnedEntitesRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.replaceOwnedServiceReportContentById((String) null);

        assertFalse(requestResult.getSuccess());
    }

    @Test
    void nullTokenHeaderReturnsErrorResultInsteadOfThrowing() {
        // regression: header building happens inside the same try/catch as before the refactor
        AdditionlRequestsBuilder builder = new AdditionlRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.approveAccessToEndPoint("token-id", null, "/some-end-point");

        assertFalse(requestResult.getSuccess());
    }

    @Test
    void nullJsonNodeIdReturnsErrorResultInsteadOfThrowing() {
        // regression: eager argument evaluation (id.asString()) must stay inside try/catch
        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.fetchById((JsonNode) null, "test-db", "test-collection");

        assertFalse(requestResult.getSuccess());
    }

    @Test
    void nullJsonNodeContentReturnsErrorResultInsteadOfThrowing() {
        // regression: eager argument evaluation (content.toString()) must stay inside try/catch
        InfrastructureModule infrastructureModule = new InfrastructureModule(
            true,
            false,
            true,
            "http",
            "localhost",
            8080,
            true,
            "test-config",
            true,
            true,
            "test-report"
        );

        OwnedEntitesRequestsBuilder builder = new OwnedEntitesRequestsBuilder(
            new MainModule(),
            infrastructureModule,
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.replaceOwnedServiceReportContentById("report-id", (JsonNode) null);

        assertFalse(requestResult.getSuccess());
    }

    @Test
    void missingClearKeyPropagatesSecurityLogStatus() {
        // regression: builder failures were flattened to ERROR, hiding the
        // SECURITY status of a missing APP_AUTH_CLEAR_KEY secret
        ObjectMapper mapper = new ObjectMapper();
        JsonNode id = mapper.readTree("\"doc-id\"");

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            new SecretManagerModule()
        );

        ProcessingResult<HttpRequest> requestResult = builder.fetchById(id, "test-db", "test-collection");

        assertFalse(requestResult.getSuccess());
        assertEquals(LogStatus.SECURITY, requestResult.getLogStatus());
    }

    @Test
    void ownedEntityIdParamIsUrlEncoded() {
        OwnedEntitesRequestsBuilder builder = new OwnedEntitesRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.fetchOwnedConfigById("cfg/1 2");

        assertTrue(requestResult.getSuccess());
        String uri = requestResult.getData().uri().toString();
        assertTrue(uri.contains("id=cfg%2F1+2"), "uri [" + uri + "]");
    }

    @Test
    void fetchIdsByTimeRangeUsesPostWithEncodedParamsAndScanBody() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode request = timeRangeRequest(mapper);
        MainModule mainModule = new MainModule();

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            mainModule,
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.fetchIdsByTimeRange(request, "my db&x=1", "col?/");

        assertTrue(requestResult.getSuccess());
        HttpRequest httpRequest = requestResult.getData();
        assertEquals("POST", httpRequest.method());
        String uri = httpRequest.uri().toString();
        assertTrue(uri.contains(
            EndPointModule.ROOT_END_POINT +
            EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
            EndPointModule.UNIVERSAL_FETCH_IDS_BY_TIME_RANGE_END_POINT
        ), "uri [" + uri + "]");
        assertTrue(uri.contains("dataBaseName=my+db%26x%3D1"), "uri [" + uri + "]");
        assertTrue(uri.contains("collectionName=col%3F%2F"), "uri [" + uri + "]");
        assertFalse(uri.contains("my db"), "uri [" + uri + "]");
        assertEquals(mainModule.APP_NAME, httpRequest.headers().firstValue("Request-Maker-Id").orElse(null));
        assertEquals("test-clear-key", httpRequest.headers().firstValue("Auth-Clear-Key").orElse(null));
        assertEquals("application/json", httpRequest.headers().firstValue("Content-Type").orElse(null));
        assertEquals(request.toString(), readBody(httpRequest));
    }

    @Test
    void fetchDocsByTimeRangeUsesPostWithEncodedParamsAndScanBody() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode request = timeRangeRequest(mapper);
        MainModule mainModule = new MainModule();

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            mainModule,
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.fetchDocsByTimeRange(request, "my db&x=1", "col?/");

        assertTrue(requestResult.getSuccess());
        HttpRequest httpRequest = requestResult.getData();
        assertEquals("POST", httpRequest.method());
        String uri = httpRequest.uri().toString();
        assertTrue(uri.contains(
            EndPointModule.ROOT_END_POINT +
            EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
            EndPointModule.UNIVERSAL_FETCH_DOCS_BY_TIME_RANGE_END_POINT
        ), "uri [" + uri + "]");
        assertTrue(uri.contains("dataBaseName=my+db%26x%3D1"), "uri [" + uri + "]");
        assertTrue(uri.contains("collectionName=col%3F%2F"), "uri [" + uri + "]");
        assertFalse(uri.contains("my db"), "uri [" + uri + "]");
        assertEquals(mainModule.APP_NAME, httpRequest.headers().firstValue("Request-Maker-Id").orElse(null));
        assertEquals("test-clear-key", httpRequest.headers().firstValue("Auth-Clear-Key").orElse(null));
        assertEquals("application/json", httpRequest.headers().firstValue("Content-Type").orElse(null));
        assertEquals(request.toString(), readBody(httpRequest));
    }

    @Test
    void fetchIdsByTimeRangeMissingClearKeyPropagatesSecurityLogStatus() {
        // regression: builder failures were flattened to ERROR, hiding the
        // SECURITY status of a missing APP_AUTH_CLEAR_KEY secret
        ObjectMapper mapper = new ObjectMapper();
        JsonNode request = timeRangeRequest(mapper);

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            new SecretManagerModule()
        );

        ProcessingResult<HttpRequest> requestResult = builder.fetchIdsByTimeRange(request, "test-db", "test-collection");

        assertFalse(requestResult.getSuccess());
        assertEquals(LogStatus.SECURITY, requestResult.getLogStatus());
    }

    @Test
    void fetchDocsByTimeRangeMissingClearKeyPropagatesSecurityLogStatus() {
        // regression: builder failures were flattened to ERROR, hiding the
        // SECURITY status of a missing APP_AUTH_CLEAR_KEY secret
        ObjectMapper mapper = new ObjectMapper();
        JsonNode request = timeRangeRequest(mapper);

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            new SecretManagerModule()
        );

        ProcessingResult<HttpRequest> requestResult = builder.fetchDocsByTimeRange(request, "test-db", "test-collection");

        assertFalse(requestResult.getSuccess());
        assertEquals(LogStatus.SECURITY, requestResult.getLogStatus());
    }

    @Test
    void nullJsonNodeTimeRangeIdsRequestReturnsErrorResultInsteadOfThrowing() {
        // regression: eager argument evaluation (request.toString()) must stay inside try/catch
        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.fetchIdsByTimeRange((JsonNode) null, "test-db", "test-collection");

        assertFalse(requestResult.getSuccess());
    }

    @Test
    void nullJsonNodeTimeRangeDocsRequestReturnsErrorResultInsteadOfThrowing() {
        // regression: eager argument evaluation (request.toString()) must stay inside try/catch
        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.fetchDocsByTimeRange((JsonNode) null, "test-db", "test-collection");

        assertFalse(requestResult.getSuccess());
    }

    @Test
    void upsertByIdUsesPostWithDocumentBody() throws Exception {
        // contract: POST /universal/upsert-by-id carries the document verbatim
        // as the JSON body (server requires "_id" inside it)
        ObjectMapper mapper = new ObjectMapper();
        JsonNode document = mapper.createObjectNode()
            .put("_id", "counter-1")
            .put("value", 41);

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.upsertById(document, "my db&x=1", "col?/");

        assertTrue(requestResult.getSuccess());
        HttpRequest httpRequest = requestResult.getData();
        assertEquals("POST", httpRequest.method());

        String uri = httpRequest.uri().toString();
        assertTrue(uri.contains(EndPointModule.UNIVERSAL_UPSERT_BY_ID_END_POINT), "uri [" + uri + "]");
        assertTrue(uri.contains("dataBaseName=my+db%26x%3D1"), "uri [" + uri + "]");
        assertTrue(uri.contains("collectionName=col%3F%2F"), "uri [" + uri + "]");
        assertEquals("application/json", httpRequest.headers().firstValue("Content-Type").orElse(null));
        assertEquals(document.toString(), readBody(httpRequest));
    }

    @Test
    void incrementFieldUsesPostWithRequestBody() throws Exception {
        // contract: POST /universal/increment-field body is {"id","field","delta"}
        ObjectMapper mapper = new ObjectMapper();
        JsonNode request = mapper.createObjectNode()
            .put("id", "counter-1")
            .put("field", "stats.hits")
            .put("delta", 5);

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.incrementField(request, "test-db", "test-collection");

        assertTrue(requestResult.getSuccess());
        HttpRequest httpRequest = requestResult.getData();
        assertEquals("POST", httpRequest.method());

        String uri = httpRequest.uri().toString();
        assertTrue(uri.contains(EndPointModule.UNIVERSAL_INCREMENT_FIELD_END_POINT), "uri [" + uri + "]");
        assertEquals(request.toString(), readBody(httpRequest));
    }

    @Test
    void createCollectionWithIndexesSendsIndexesEnvelope() throws Exception {
        // contract: optional body is {"indexes": [<index spec>, ...]}
        ObjectMapper mapper = new ObjectMapper();
        JsonNode indexes = mapper.createArrayNode()
            .add(mapper.createObjectNode()
                .putObject("keys").put("artifactId", 1)
                .put("name", "artifactId_1")
                .put("unique", true));

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.createCollection(indexes, "test-db", "test-collection");

        assertTrue(requestResult.getSuccess());
        HttpRequest httpRequest = requestResult.getData();
        assertEquals("POST", httpRequest.method());

        String uri = httpRequest.uri().toString();
        assertTrue(uri.contains(EndPointModule.UNIVERSAL_CREATE_COLLECTION_END_POINT), "uri [" + uri + "]");
        assertEquals("application/json", httpRequest.headers().firstValue("Content-Type").orElse(null));
        assertEquals("{\"indexes\":" + indexes.toString() + "}", readBody(httpRequest));
    }

    @Test
    void createCollectionWithoutIndexesSendsNoBody() {
        // contract: a null indexes argument maps to the server's optional-body
        // POST (no request body at all)
        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.createCollection(null, "test-db", "test-collection");

        assertTrue(requestResult.getSuccess());
        HttpRequest httpRequest = requestResult.getData();
        assertEquals("POST", httpRequest.method());

        String uri = httpRequest.uri().toString();
        assertTrue(uri.contains(EndPointModule.UNIVERSAL_CREATE_COLLECTION_END_POINT), "uri [" + uri + "]");
    }

    @Test
    void nullJsonNodeUpsertDocumentReturnsErrorResultInsteadOfThrowing() {
        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.upsertById((JsonNode) null, "test-db", "test-collection");

        assertFalse(requestResult.getSuccess());
    }
}
