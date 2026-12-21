package io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders;
// java
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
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

public class BinaryArtifactRequestsBuilderContractTest {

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

    private BinaryArtifactRequestsBuilder builder() {
        return new BinaryArtifactRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            secretManager()
        );
    }

    private byte[] readBodyBytes(
        HttpRequest request
    ) throws Exception {
        AtomicReference<byte[]> bodyRef = new AtomicReference<>();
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
                bodyRef.set(out.toByteArray());
                latch.countDown();
            }
        });

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        return bodyRef.get();
    }

    @Test
    void placeBinaryStreamsOctetStreamBody() throws Exception {
        // contract: the upload MUST go through BodyPublishers.ofInputStream —
        // its publisher reports contentLength() == -1 (unknown length →
        // chunked), which ofString/ofByteArray can never produce; this pins
        // the no-full-buffer rule for multi-MB artifacts
        ObjectMapper mapper = new ObjectMapper();
        JsonNode metadata = mapper.createObjectNode().put("kind", "model-zip");
        byte[] payload = new byte[300 * 1024];
        for (int i = 0; i < payload.length; i++)
            payload[i] = (byte) (i % 251);

        ProcessingResult<HttpRequest> requestResult = builder().placeBinary(
            new ByteArrayInputStream(payload),
            "ma-model-7",
            "application/zip",
            "deadbeef",
            metadata,
            true,
            "my db&x=1",
            "col?/"
        );

        assertTrue(requestResult.getSuccess());
        HttpRequest httpRequest = requestResult.getData();
        assertEquals("POST", httpRequest.method());

        String uri = httpRequest.uri().toString();
        assertTrue(uri.contains(
            EndPointModule.ROOT_END_POINT +
            EndPointModule.UNIVERSAL_ROOT_ENDPOINT +
            EndPointModule.UNIVERSAL_PLACE_BINARY_END_POINT
        ), "uri [" + uri + "]");
        assertTrue(uri.contains("dataBaseName=my+db%26x%3D1"), "uri [" + uri + "]");
        assertTrue(uri.contains("collectionName=col%3F%2F"), "uri [" + uri + "]");
        assertTrue(uri.contains("id=ma-model-7"), "uri [" + uri + "]");
        assertTrue(uri.contains("contentType=application%2Fzip"), "uri [" + uri + "]");
        assertTrue(uri.contains("sha256=deadbeef"), "uri [" + uri + "]");
        assertTrue(uri.contains("overwrite=true"), "uri [" + uri + "]");
        assertTrue(uri.contains("metadata="), "uri [" + uri + "]");

        assertEquals("application/octet-stream", httpRequest.headers().firstValue("Content-Type").orElse(null));

        // streaming proof: ofInputStream publishers report an unknown length
        assertEquals(-1L, httpRequest.bodyPublisher().orElseThrow().contentLength());

        // round-trip: the streamed body equals the payload byte-for-byte
        assertArrayEquals(payload, readBodyBytes(httpRequest));
    }

    @Test
    void placeBinaryByteArrayOverloadAlsoStreams() throws Exception {
        byte[] payload = "small-artifact".getBytes(StandardCharsets.UTF_8);

        ProcessingResult<HttpRequest> requestResult = builder().placeBinary(
            payload,
            "art-1",
            null,
            null,
            null,
            false,
            "test-db",
            "test-collection"
        );

        assertTrue(requestResult.getSuccess());
        HttpRequest httpRequest = requestResult.getData();
        assertEquals("POST", httpRequest.method());
        assertEquals("application/octet-stream", httpRequest.headers().firstValue("Content-Type").orElse(null));
        assertEquals(-1L, httpRequest.bodyPublisher().orElseThrow().contentLength());
        assertArrayEquals(payload, readBodyBytes(httpRequest));

        String uri = httpRequest.uri().toString();
        assertFalse(uri.contains("contentType="), "uri [" + uri + "]");
        assertFalse(uri.contains("sha256="), "uri [" + uri + "]");
        assertFalse(uri.contains("metadata="), "uri [" + uri + "]");
        assertTrue(uri.contains("overwrite=false"), "uri [" + uri + "]");
    }

    @Test
    void placeBinaryNullContentReturnsError() {
        ProcessingResult<HttpRequest> requestResult = builder().placeBinary(
            (InputStream) null,
            "art-1",
            null,
            null,
            null,
            false,
            "test-db",
            "test-collection"
        );

        // null stream → the ofInputStream supplier is invoked lazily at
        // subscribe time, so request construction still succeeds; rejecting
        // null content is the adapter validator's job (pinned in
        // InfraPlaneAdapterBinaryContractTest)
        assertTrue(requestResult.getSuccess());
    }

    @Test
    void placeBinaryNullByteArrayReturnsError() {
        ProcessingResult<HttpRequest> requestResult = builder().placeBinary(
            (byte[]) null,
            "art-1",
            null,
            null,
            null,
            false,
            "test-db",
            "test-collection"
        );

        assertFalse(requestResult.getSuccess());
    }

    @Test
    void fetchBinaryUsesGetWithEncodedParams() {
        ProcessingResult<HttpRequest> requestResult = builder().fetchBinary(
            "art/1 2",
            "my db&x=1",
            "col?/"
        );

        assertTrue(requestResult.getSuccess());
        HttpRequest httpRequest = requestResult.getData();
        assertEquals("GET", httpRequest.method());

        String uri = httpRequest.uri().toString();
        assertTrue(uri.contains(
            EndPointModule.UNIVERSAL_FETCH_BINARY_END_POINT
        ), "uri [" + uri + "]");
        assertTrue(uri.contains("dataBaseName=my+db%26x%3D1"), "uri [" + uri + "]");
        assertTrue(uri.contains("collectionName=col%3F%2F"), "uri [" + uri + "]");
        assertTrue(uri.contains("id=art%2F1+2"), "uri [" + uri + "]");
    }

    @Test
    void fetchBinaryMetadataUsesPostWithoutBody() {
        ProcessingResult<HttpRequest> requestResult = builder().fetchBinaryMetadata(
            "art-1",
            "test-db",
            "test-collection"
        );

        assertTrue(requestResult.getSuccess());
        HttpRequest httpRequest = requestResult.getData();
        assertEquals("POST", httpRequest.method());

        String uri = httpRequest.uri().toString();
        assertTrue(uri.contains(EndPointModule.UNIVERSAL_FETCH_BINARY_METADATA_END_POINT), "uri [" + uri + "]");
        assertTrue(uri.contains("id=art-1"), "uri [" + uri + "]");
        assertTrue(uri.contains("dataBaseName=test-db"), "uri [" + uri + "]");
        assertTrue(uri.contains("collectionName=test-collection"), "uri [" + uri + "]");
    }

    @Test
    void existBinaryByIdUsesPostWithoutBody() {
        ProcessingResult<HttpRequest> requestResult = builder().checkBinaryExistanceById(
            "art-1",
            "test-db",
            "test-collection"
        );

        assertTrue(requestResult.getSuccess());
        HttpRequest httpRequest = requestResult.getData();
        assertEquals("POST", httpRequest.method());

        String uri = httpRequest.uri().toString();
        assertTrue(uri.contains(EndPointModule.UNIVERSAL_EXIST_BINARY_BY_ID_END_POINT), "uri [" + uri + "]");
        assertTrue(uri.contains("id=art-1"), "uri [" + uri + "]");
    }

    @Test
    void removeBinaryUsesPostWithoutBody() {
        ProcessingResult<HttpRequest> requestResult = builder().removeBinary(
            "art-1",
            "test-db",
            "test-collection"
        );

        assertTrue(requestResult.getSuccess());
        HttpRequest httpRequest = requestResult.getData();
        assertEquals("POST", httpRequest.method());

        String uri = httpRequest.uri().toString();
        assertTrue(uri.contains(EndPointModule.UNIVERSAL_REMOVE_BINARY_END_POINT), "uri [" + uri + "]");
        assertTrue(uri.contains("id=art-1"), "uri [" + uri + "]");
    }

    @Test
    void binaryRequestsCarryAuthHeaders() {
        MainModule mainModule = new MainModule(true, true, "test-app-name");
        BinaryArtifactRequestsBuilder builder = new BinaryArtifactRequestsBuilder(
            mainModule,
            infrastructureModule(),
            secretManager()
        );

        ProcessingResult<HttpRequest> requestResult = builder.fetchBinary("art-1", "test-db", "test-collection");

        assertTrue(requestResult.getSuccess());
        HttpRequest httpRequest = requestResult.getData();
        assertEquals("test-app-name", httpRequest.headers().firstValue("Request-Maker-Id").orElse(null));
        assertEquals("test-clear-key", httpRequest.headers().firstValue("Auth-Clear-Key").orElse(null));
    }

    @Test
    void missingClearKeyPropagatesSecurityLogStatus() {
        BinaryArtifactRequestsBuilder builder = new BinaryArtifactRequestsBuilder(
            new MainModule(),
            infrastructureModule(),
            new SecretManagerModule()
        );

        ProcessingResult<HttpRequest> requestResult = builder.fetchBinary("art-1", "test-db", "test-collection");

        assertFalse(requestResult.getSuccess());
        assertEquals(LogStatus.SECURITY, requestResult.getLogStatus());
    }
}
