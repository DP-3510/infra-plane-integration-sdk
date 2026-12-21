package io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane;
// java
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
// jdk.httpserver
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
// mvn
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.interfaces.environment.LxSecretStoreInt;
import io.github.dp3510.core.modules.ClientsModule;
import io.github.dp3510.core.modules.MainModule;
import io.github.dp3510.core.secrets.SecretManagerModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;
import io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers.BinaryArtifactContent;

// end-to-end contract test: InfraPlaneAdapter against a stub infra-plane HTTP
// server (com.sun.net.httpserver). Proves the request shapes the server
// expects — auth headers, query params, octet-stream upload/download — and
// that binary payloads stream (the fetch path returns an InputStream, never
// a buffered String; the place path's publisher reports unknown length)
public class InfraPlaneAdapterBinaryContractTest {

    private HttpServer server;
    private InfraPlaneAdapter adapter;

    private final Map<String, AtomicReference<byte[]>> receivedBodies = new ConcurrentHashMap<>();
    private final Map<String, AtomicReference<String>> receivedContentTypes = new ConcurrentHashMap<>();
    private final AtomicReference<String> lastFetchMethod = new AtomicReference<>();
    private final AtomicReference<String> lastFetchAuthKey = new AtomicReference<>();

    private static final byte[] BINARY_PAYLOAD = new byte[512 * 1024];
    static {
        for (int i = 0; i < BINARY_PAYLOAD.length; i++)
            BINARY_PAYLOAD[i] = (byte) (i % 253);
    }

    private void sendJson(
        HttpExchange exchange,
        int status,
        String json
    ) throws java.io.IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendEnvelope(
        HttpExchange exchange,
        String message,
        String dataJson
    ) throws java.io.IOException {
        sendJson(exchange, 200,
            "{\"success\":true,\"logStatus\":\"INFO\",\"message\":\"" + message + "\",\"data\":" + dataJson + "}");
    }

    private byte[] readRequestBody(
        HttpExchange exchange
    ) throws java.io.IOException {
        try (InputStream in = exchange.getRequestBody();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            in.transferTo(out);
            return out.toByteArray();
        }
    }

    @BeforeEach
    void setUp() throws Exception {
        ModuleManager.resetForTests();

        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int port = server.getAddress().getPort();

        server.createContext("/infra-plane/universal/place-binary", exchange -> {
            receivedBodies.put("place-binary", new AtomicReference<>(readRequestBody(exchange)));
            receivedContentTypes.put("place-binary", new AtomicReference<>(
                exchange.getRequestHeaders().getFirst("Content-Type")));
            sendEnvelope(exchange, "placed", "\"art-1\"");
        });

        server.createContext("/infra-plane/universal/fetch-binary", exchange -> {
            lastFetchMethod.set(exchange.getRequestMethod());
            lastFetchAuthKey.set(exchange.getRequestHeaders().getFirst("Auth-Clear-Key"));

            String id = exchange.getRequestURI().getQuery();
            if (id != null && id.contains("id=missing")) {
                sendJson(exchange, 404,
                    "{\"success\":false,\"logStatus\":\"WARNING\",\"message\":\"Binary artifact not found.\",\"data\":null,\"stackTrace\":null}");
                return;
            }

            exchange.getResponseHeaders().set("Content-Type", "application/octet-stream");
            exchange.sendResponseHeaders(200, BINARY_PAYLOAD.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(BINARY_PAYLOAD);
            }
        });

        server.createContext("/infra-plane/universal/fetch-binary-metadata", exchange -> {
            receivedBodies.put("fetch-binary-metadata", new AtomicReference<>(readRequestBody(exchange)));
            sendEnvelope(exchange, "metadata", "{\"length\":524288,\"metadata\":{\"kind\":\"model-zip\"}}");
        });

        server.createContext("/infra-plane/universal/exist-binary-by-id", exchange -> {
            receivedBodies.put("exist-binary-by-id", new AtomicReference<>(readRequestBody(exchange)));
            sendEnvelope(exchange, "exists", "true");
        });

        server.createContext("/infra-plane/universal/remove-binary", exchange -> {
            receivedBodies.put("remove-binary", new AtomicReference<>(readRequestBody(exchange)));
            sendEnvelope(exchange, "removed", "\"art-1\"");
        });

        server.createContext("/infra-plane/universal/create-collection", exchange -> {
            receivedBodies.put("create-collection", new AtomicReference<>(readRequestBody(exchange)));
            sendEnvelope(exchange, "created", "\"test-collection\"");
        });

        server.createContext("/infra-plane/universal/upsert-by-id", exchange -> {
            receivedBodies.put("upsert-by-id", new AtomicReference<>(readRequestBody(exchange)));
            sendEnvelope(exchange, "upserted", "\"counter-1\"");
        });

        server.createContext("/infra-plane/universal/increment-field", exchange -> {
            receivedBodies.put("increment-field", new AtomicReference<>(readRequestBody(exchange)));
            sendEnvelope(exchange, "incremented", "42");
        });

        server.start();

        // core wiring the adapter needs: main module, infrastructure module
        // (server addr), secret store, object mapper, clients module (trySend
        // rejects a null CLIENTS_MODULE) and a default HttpClient
        ModuleManager.setMainModule(new MainModule(true, true, "contract-test-app"));
        ModuleManager.addAdditionalModule("infrastructure-module", new InfrastructureModule(
            true, false, true,
            "http", "127.0.0.1", port,
            true, "test-config", true,
            false, "test-report"
        ));

        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();
        if (secretManager == null) {
            secretManager = new SecretManagerModule();
            ModuleManager.addModule(LxSecretStoreInt.class, secretManager);
        }
        secretManager.put("APP_AUTH_CLEAR_KEY", "test-clear-key".toCharArray());
        secretManager.put("APP_ACCESS_TOKEN", "test-access-token".toCharArray());

        ModuleManager.setObjectMapper(new ObjectMapper());
        ModuleManager.setDefaultHttpClient(HttpClient.newHttpClient());
        ModuleManager.setClientsModule(new ClientsModule(
            0, "not-set", false,
            0, "not-set", false,
            0, "not-set", false,
            30000,
            ClientsModule.DEFAULT_HTTP_RESPONSE_MAX_BODY_BYTES,
            true, true, false
        ));

        adapter = new InfraPlaneAdapter();
    }

    @AfterEach
    void tearDown() {
        if (server != null)
            server.stop(0);
        ModuleManager.resetForTests();
    }

    @Test
    void placeBinaryArtifactStreamsPayloadAndReturnsEnvelopeData() throws Exception {
        byte[] payload = new byte[200 * 1024];
        for (int i = 0; i < payload.length; i++)
            payload[i] = (byte) (i % 241);

        ProcessingResult<JsonNode> result = adapter.placeBinaryArtifact(
            new java.io.ByteArrayInputStream(payload),
            "art-1",
            "application/zip",
            "abc123",
            null,
            false,
            "test-db",
            "test-collection"
        );

        assertTrue(result.getSuccess(), result.getMessage());
        assertEquals("art-1", result.getData().asString());

        // the server received the exact payload bytes and the octet-stream
        // content type — proof the upload streamed rather than being
        // wrapped in a JSON/String envelope
        assertArrayEquals(payload, receivedBodies.get("place-binary").get());
        assertEquals("application/octet-stream", receivedContentTypes.get("place-binary").get());
    }

    @Test
    void fetchBinaryArtifactReturnsStreamedContent() throws Exception {
        ProcessingResult<BinaryArtifactContent> result = adapter.fetchBinaryArtifact(
            "art-1", "test-db", "test-collection");

        assertTrue(result.getSuccess(), result.getMessage());
        assertEquals("GET", lastFetchMethod.get());
        assertEquals("test-clear-key", lastFetchAuthKey.get());

        try (InputStream content = result.getData().getContent()) {
            byte[] received = content.readAllBytes();
            assertArrayEquals(BINARY_PAYLOAD, received);
        }
        assertEquals(BINARY_PAYLOAD.length, result.getData().getContentLength());
        assertEquals("application/octet-stream", result.getData().getContentType());
    }

    @Test
    void fetchBinaryArtifactMissingIdPropagatesServerError() {
        ProcessingResult<BinaryArtifactContent> result = adapter.fetchBinaryArtifact(
            "missing", "test-db", "test-collection");

        assertFalse(result.getSuccess());
        assertEquals("Binary artifact not found.", result.getMessage());
    }

    @Test
    void fetchBinaryArtifactMetadataReturnsDocument() {
        ProcessingResult<JsonNode> result = adapter.fetchBinaryArtifactMetadata(
            "art-1", "test-db", "test-collection");

        assertTrue(result.getSuccess(), result.getMessage());
        assertEquals(524288, result.getData().get("length").asInt());
        // no request body on the wire for the metadata probe
        assertEquals(0, receivedBodies.get("fetch-binary-metadata").get().length);
    }

    @Test
    void existAndRemoveBinaryArtifactRoundTrip() {
        ProcessingResult<JsonNode> existResult = adapter.existBinaryArtifactById(
            "art-1", "test-db", "test-collection");
        assertTrue(existResult.getSuccess(), existResult.getMessage());
        assertTrue(existResult.getData().asBoolean());

        ProcessingResult<JsonNode> removeResult = adapter.removeBinaryArtifactById(
            "art-1", "test-db", "test-collection");
        assertTrue(removeResult.getSuccess(), removeResult.getMessage());
        assertEquals("art-1", removeResult.getData().asString());
    }

    @Test
    void jsonExtensionEndpointsRoundTrip() throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        ProcessingResult<JsonNode> createResult = adapter.createCollection(null, "test-db", "test-collection");
        assertTrue(createResult.getSuccess(), createResult.getMessage());
        assertEquals(0, receivedBodies.get("create-collection").get().length);

        JsonNode indexes = mapper.createArrayNode()
            .add(mapper.createObjectNode().putObject("keys").put("artifactId", 1));
        ProcessingResult<JsonNode> createWithIndexes = adapter.createCollection(indexes, "test-db", "test-collection");
        assertTrue(createWithIndexes.getSuccess(), createWithIndexes.getMessage());
        String indexesBody = new String(receivedBodies.get("create-collection").get(), StandardCharsets.UTF_8);
        assertTrue(indexesBody.contains("\"indexes\""), indexesBody);
        assertTrue(indexesBody.contains("artifactId"), indexesBody);

        JsonNode document = mapper.createObjectNode().put("_id", "counter-1").put("value", 41);
        ProcessingResult<JsonNode> upsertResult = adapter.upsertDocById(document, "test-db", "test-collection");
        assertTrue(upsertResult.getSuccess(), upsertResult.getMessage());
        String upsertBody = new String(receivedBodies.get("upsert-by-id").get(), StandardCharsets.UTF_8);
        assertTrue(upsertBody.contains("\"_id\":\"counter-1\""), upsertBody);

        JsonNode incrementRequest = mapper.createObjectNode()
            .put("id", "counter-1").put("field", "stats.hits").put("delta", 5);
        ProcessingResult<JsonNode> incrementResult = adapter.incrementDocField(incrementRequest, "test-db", "test-collection");
        assertTrue(incrementResult.getSuccess(), incrementResult.getMessage());
        assertEquals(42, incrementResult.getData().asInt());
        String incrementBody = new String(receivedBodies.get("increment-field").get(), StandardCharsets.UTF_8);
        assertTrue(incrementBody.contains("\"delta\":5"), incrementBody);
    }

    @Test
    void nullArtifactIdIsRejectedBeforeSending() {
        ProcessingResult<BinaryArtifactContent> result = adapter.fetchBinaryArtifact(
            null, "test-db", "test-collection");

        assertFalse(result.getSuccess());
    }

    @Test
    void nullStreamIsRejectedBeforeSending() {
        ProcessingResult<JsonNode> result = adapter.placeBinaryArtifact(
            (InputStream) null, "art-1", null, null, null, false, "test-db", "test-collection");

        assertFalse(result.getSuccess());
        // and the server never saw a place-binary call
        assertNull(receivedBodies.get("place-binary"));
    }
}
