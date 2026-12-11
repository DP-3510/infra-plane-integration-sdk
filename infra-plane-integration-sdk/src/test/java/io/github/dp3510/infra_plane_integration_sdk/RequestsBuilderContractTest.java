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
}
