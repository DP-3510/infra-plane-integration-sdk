package io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers;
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

public class ResponseHandlerTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final ResponseHandler responseHandler = new ResponseHandler();

    @BeforeEach
    void setUp() {
        ModuleManager.resetForTests();
        ModuleManager.setObjectMapper(this.mapper);
    }

    @AfterEach
    void tearDown() {
        ModuleManager.resetForTests();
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

    private HttpResponse<java.io.InputStream> binaryResponse(
        int statusCode,
        java.io.InputStream body,
        java.util.Map<String, java.util.List<String>> headers
    ) {
        return new HttpResponse<java.io.InputStream>() {
            @Override
            public int statusCode() {
                return statusCode;
            }

            @Override
            public HttpRequest request() {
                return null;
            }

            @Override
            public Optional<HttpResponse<java.io.InputStream>> previousResponse() {
                return Optional.empty();
            }

            @Override
            public HttpHeaders headers() {
                return HttpHeaders.of(headers, (a, b) -> true);
            }

            @Override
            public java.io.InputStream body() {
                return body;
            }

            @Override
            public URI uri() {
                return URI.create("http://localhost/infra-plane/universal/fetch-binary");
            }

            @Override
            public java.net.http.HttpClient.Version version() {
                return java.net.http.HttpClient.Version.HTTP_1_1;
            }

            @Override
            public Optional<javax.net.ssl.SSLSession> sslSession() {
                return Optional.empty();
            }
        };
    }

    @Test
    void binarySuccessReturnsOpenStream() throws Exception {
        // contract: 200 streams raw octet-stream — the handler must return the
        // InputStream untouched (never buffered into a String)
        byte[] payload = "gridfs-payload".getBytes(java.nio.charset.StandardCharsets.UTF_8);

        ProcessingResult<BinaryArtifactContent> result = this.responseHandler.handleBinary(
            this.binaryResponse(200, new java.io.ByteArrayInputStream(payload),
                java.util.Map.of(
                    "Content-Length", java.util.List.of(String.valueOf(payload.length)),
                    "Content-Type", java.util.List.of("application/octet-stream")))
        );

        assertTrue(result.getSuccess());
        assertEquals(payload.length, result.getData().getContentLength());
        assertEquals("application/octet-stream", result.getData().getContentType());
        assertArrayEquals(payload, result.getData().getContent().readAllBytes());
    }

    @Test
    void binaryErrorEnvelopeMapsToErrorResult() throws Exception {
        // contract: non-2xx fetch-binary responses carry the JSON
        // ProcessingResult envelope — it must be parsed like handle()
        String body = "{\"success\":false,\"logStatus\":\"WARNING\",\"message\":\"Binary artifact not found.\",\"data\":null,\"stackTrace\":null}";

        ProcessingResult<BinaryArtifactContent> result = this.responseHandler.handleBinary(
            this.binaryResponse(404, new java.io.ByteArrayInputStream(body.getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                java.util.Map.of("Content-Type", java.util.List.of("application/json")))
        );

        assertFalse(result.getSuccess());
        assertEquals("Binary artifact not found.", result.getMessage());
        assertEquals(LogStatus.WARNING, result.getLogStatus());
    }

    @Test
    void binaryNonEnvelopeErrorBodyStillFails() {
        ProcessingResult<BinaryArtifactContent> result = this.responseHandler.handleBinary(
            this.binaryResponse(500, new java.io.ByteArrayInputStream("upstream exploded".getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                java.util.Map.of())
        );

        assertFalse(result.getSuccess());
    }

    @Test
    void binaryNullResponseReturnsErrorResult() {
        ProcessingResult<BinaryArtifactContent> result = this.responseHandler.handleBinary(null);

        assertFalse(result.getSuccess());
    }
}
