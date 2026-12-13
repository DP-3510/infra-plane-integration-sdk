package io.github.dp3510.infra_plane_integration_sdk;
// java
import java.net.http.HttpRequest;
// mvn
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.configs.MainConfigurations;
import io.github.dp3510.core.secrets.SecretManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
// own
import io.github.dp3510.infra_plane_integration_sdk.configs.EndPointConfigurations;
import io.github.dp3510.infra_plane_integration_sdk.configs.InfrastructureConfigurations;
import io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.request_builders.AdditionlRequestsBuilder;
import io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.request_builders.AnyDataRequestsBuilder;
import io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.request_builders.OwnedEntitesRequestsBuilder;

public class RequestsBuilderContractTest {

    private InfrastructureConfigurations infrastructureConfigurations() {
        return new InfrastructureConfigurations(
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

    private SecretManager secretManager() {
        SecretManager secretManager = new SecretManager();
        secretManager.put("APP_AUTH_CLEAR_KEY", "test-clear-key".toCharArray());
        return secretManager;
    }

    @Test
    void replaceManyByIdUsesPutAsServerExpects() {
        // regression: 1.4.0 sent POST while the server maps the endpoint as @PutMapping
        ObjectMapper mapper = new ObjectMapper();
        JsonNode document = mapper.createObjectNode().put("test", "value");

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainConfigurations(),
            infrastructureConfigurations(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.replaceManyById(document, "test-db", "test-collection");

        assertTrue(requestResult.getSuccess());
        assertEquals("PUT", requestResult.getData().method());
        assertTrue(requestResult.getData().uri().toString().contains(EndPointConfigurations.UNIVERSAL_REPLACE_MANY_BY_ID_END_POINT));
    }

    @Test
    void replaceByIdUsesPutAsServerExpects() {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode document = mapper.createObjectNode().put("test", "value");

        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainConfigurations(),
            infrastructureConfigurations(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.replaceById(document, "test-db", "test-collection");

        assertTrue(requestResult.getSuccess());
        assertEquals("PUT", requestResult.getData().method());
    }

    @Test
    void approveAccessToEndPointSendsTokenHeadersInCorrectOrder() {
        // regression: 1.4.0 sent Token-Owner and Id swapped, making authorization impossible
        AdditionlRequestsBuilder builder = new AdditionlRequestsBuilder(
            new MainConfigurations(),
            infrastructureConfigurations(),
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
            new MainConfigurations(),
            infrastructureConfigurations(),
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
            new MainConfigurations(),
            infrastructureConfigurations(),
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
            new MainConfigurations(),
            infrastructureConfigurations(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.replaceOwnedServiceReportContentById((String) null);

        assertFalse(requestResult.getSuccess());
    }

    @Test
    void nullTokenHeaderReturnsErrorResultInsteadOfThrowing() {
        // regression: header building happens inside the same try/catch as before the refactor
        AdditionlRequestsBuilder builder = new AdditionlRequestsBuilder(
            new MainConfigurations(),
            infrastructureConfigurations(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.approveAccessToEndPoint("token-id", null, "/some-end-point");

        assertFalse(requestResult.getSuccess());
    }

    @Test
    void nullJsonNodeIdReturnsErrorResultInsteadOfThrowing() {
        // regression: eager argument evaluation (id.asString()) must stay inside try/catch
        AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
            new MainConfigurations(),
            infrastructureConfigurations(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.fetchById((JsonNode) null, "test-db", "test-collection");

        assertFalse(requestResult.getSuccess());
    }

    @Test
    void nullJsonNodeContentReturnsErrorResultInsteadOfThrowing() {
        // regression: eager argument evaluation (content.toString()) must stay inside try/catch
        InfrastructureConfigurations configurations = new InfrastructureConfigurations(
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
            new MainConfigurations(),
            configurations,
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.replaceOwnedServiceReportContentById("report-id", (JsonNode) null);

        assertFalse(requestResult.getSuccess());
    }

    @Test
    void ownedEntityIdParamIsUrlEncoded() {
        OwnedEntitesRequestsBuilder builder = new OwnedEntitesRequestsBuilder(
            new MainConfigurations(),
            infrastructureConfigurations(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.fetchOwnedConfigById("cfg/1 2");

        assertTrue(requestResult.getSuccess());
        String uri = requestResult.getData().uri().toString();
        assertTrue(uri.contains("id=cfg%2F1+2"), "uri [" + uri + "]");
    }
}
