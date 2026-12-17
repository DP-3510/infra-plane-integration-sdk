package io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders;
// java
import java.net.http.HttpRequest;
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
}
