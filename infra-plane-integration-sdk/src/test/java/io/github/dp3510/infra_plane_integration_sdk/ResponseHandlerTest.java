package io.github.dp3510.infra_plane_integration_sdk;
// java
import java.net.URI;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;
// mvn
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers.ResponseHandler;

public class ResponseHandlerTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final ResponseHandler responseHandler = new ResponseHandler();

    private ObjectMapper previousObjectMapper;

    @BeforeEach
    void setUp() {
        this.previousObjectMapper = ModuleManager.getObjectMapper();
        ModuleManager.setObjectMapper(this.mapper);
    }

    @AfterEach
    void tearDown() {
        ModuleManager.setObjectMapper(this.previousObjectMapper);
    }

    private HttpResponse<String> response(
        int statusCode,
        String body
    ) {
        return new HttpResponse<String>() {
            @Override
            public int statusCode() {
                return statusCode;
            }

            @Override
            public HttpRequest request() {
                return null;
            }

            @Override
            public Optional<HttpResponse<String>> previousResponse() {
                return Optional.empty();
            }

            @Override
            public HttpHeaders headers() {
                return HttpHeaders.of(java.util.Map.of(), (a, b) -> true);
            }

            @Override
            public String body() {
                return body;
            }

            @Override
            public URI uri() {
                return URI.create("http://localhost/test-end-point");
            }

            @Override
            public java.net.http.HttpClient.Version version() {
                return java.net.http.HttpClient.Version.HTTP_1_1;
            }

            @Override
            public java.util.Optional<javax.net.ssl.SSLSession> sslSession() {
                return Optional.empty();
            }
        };
    }

    @Test
    void successfulEnvelopeReturnsDataNode() {
        String body = "{\"success\":true,\"logStatus\":\"INFO\",\"message\":\"All good.\",\"data\":{\"answer\":42}}";

        ProcessingResult<JsonNode> result = this.responseHandler.handle(this.response(200, body));

        assertTrue(result.getSuccess());
        assertEquals("All good.", result.getMessage());
        assertEquals(42, result.getData().get("answer").asInt());
    }

    @Test
    void failedEnvelopeWithoutStackTraceReturnsError() {
        String body = "{\"success\":false,\"logStatus\":\"ERROR\",\"message\":\"Something failed.\",\"data\":null,\"stackTrace\":null}";

        ProcessingResult<JsonNode> result = this.responseHandler.handle(this.response(200, body));

        assertFalse(result.getSuccess());
        assertEquals("Something failed.", result.getMessage());
    }

    @Test
    void failedEnvelopeWithStackTraceIsCarried() {
        String body = "{\"success\":false,\"logStatus\":\"ERROR\",\"message\":\"Boom.\",\"data\":null,\"stackTrace\":\"java.lang.RuntimeException: boom\"}";

        ProcessingResult<JsonNode> result = this.responseHandler.handle(this.response(200, body));

        assertFalse(result.getSuccess());
        assertEquals("Boom.", result.getMessage());
        assertTrue(result.getStackTrace().contains("RuntimeException"));
    }

    @Test
    void nonSuccessStatusCodeFailsBeforeParsing() {
        String body = "{\"success\":true,\"logStatus\":\"INFO\",\"message\":\"Ignored.\",\"data\":null}";

        ProcessingResult<JsonNode> result = this.responseHandler.handle(this.response(500, body));

        assertFalse(result.getSuccess());
    }

    @Test
    void nonSuccessStatusCodeIncludesResponseBody() {
        String body = "{\"error\":\"database exploded\",\"detail\":\"collection lock timeout\"}";

        ProcessingResult<JsonNode> result = this.responseHandler.handle(this.response(500, body));

        assertFalse(result.getSuccess());
        assertTrue(result.getMessage().contains("500"));
        assertTrue(result.getMessage().contains("database exploded"));
    }

    @Test
    void nonEnvelopeBodyProducesMeaningfulError() {
        ProcessingResult<JsonNode> result = this.responseHandler.handle(this.response(200, "{\"unexpected\":\"shape\"}"));

        assertFalse(result.getSuccess());
        assertTrue(result.getMessage().contains("not a valid result envelope"));
        assertTrue(result.getMessage().contains("unexpected"));
    }

    @Test
    void missingObjectMapperReturnsErrorResult() {
        ModuleManager.setObjectMapper(null);

        String body = "{\"success\":true,\"logStatus\":\"INFO\",\"message\":\"Hi.\",\"data\":null}";

        ProcessingResult<JsonNode> result = this.responseHandler.handle(this.response(200, body));

        assertFalse(result.getSuccess());
        assertEquals(LogStatus.ERROR, result.getLogStatus());
    }

    @Test
    void unknownLogStatusReturnsErrorResult() {
        // regression: LogStatus.valueOf threw IllegalArgumentException which
        // surfaced as an EXCEPTION instead of a handled ERROR
        String body = "{\"success\":true,\"logStatus\":\"NOT_A_LOG_STATUS\",\"message\":\"Hi.\",\"data\":null}";

        ProcessingResult<JsonNode> result = this.responseHandler.handle(this.response(200, body));

        assertFalse(result.getSuccess());
        assertEquals(LogStatus.ERROR, result.getLogStatus());
        assertTrue(result.getMessage().contains("NOT_A_LOG_STATUS"));
    }
}
