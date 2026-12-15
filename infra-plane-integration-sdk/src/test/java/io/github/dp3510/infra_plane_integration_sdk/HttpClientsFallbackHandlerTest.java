package io.github.dp3510.infra_plane_integration_sdk;
// java
import java.net.http.HttpClient;
import java.util.ArrayList;
// mvn
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.tools.clients.HttpClientsFallbackHandler;

public class HttpClientsFallbackHandlerTest {

    private HttpClient customClient;
    private HttpClient defaultClient;
    private HttpClient trustEveryOneClient;

    private ArrayList<HttpClient> invocationOrder;

    @BeforeEach
    void setUp() {
        customClient = HttpClient.newBuilder().build();
        defaultClient = HttpClient.newBuilder().build();
        trustEveryOneClient = HttpClient.newBuilder().build();

        invocationOrder = new ArrayList<>();
    }

    @AfterEach
    void tearDown() {
        ModuleManager.setCustomHttpClient(null);
        ModuleManager.setDefaultHttpClient(null);
        ModuleManager.setTrustEveryOneHttpClient(null);
    }

    private HttpClientsFallbackHandler.ClientOperationInt<String> failingUntil(
        HttpClient successfulClient
    ) {
        return new HttpClientsFallbackHandler.ClientOperationInt<String>() {
            @Override
            public ProcessingResult<String> execute(HttpClient client) {
                invocationOrder.add(client);

                if (client == successfulClient)
                    return ProcessingResult.success(LogStatus.INFO, "Success.", "done");

                return ProcessingResult.error(LogStatus.ERROR, "Failure.");
            }
        };
    }

    @Test
    void fallsBackThroughClientsUntilOneSucceeds() {
        // regression: in sdk 1.4.5 the first non-null client was used without fallback,
        // so an untrusted vault certificate on the default client blocked the trust-everyone client
        ModuleManager.setCustomHttpClient(customClient);
        ModuleManager.setDefaultHttpClient(defaultClient);
        ModuleManager.setTrustEveryOneHttpClient(trustEveryOneClient);

        ProcessingResult<String> result = new HttpClientsFallbackHandler().executeWithFallback(failingUntil(trustEveryOneClient));

        assertTrue(result.getSuccess());
        assertEquals("done", result.getData());
        assertEquals(3, invocationOrder.size());
        assertSame(customClient, invocationOrder.get(0));
        assertSame(defaultClient, invocationOrder.get(1));
        assertSame(trustEveryOneClient, invocationOrder.get(2));
    }

    @Test
    void reusesEstablishedClientWithoutReprobing() {
        ModuleManager.setDefaultHttpClient(defaultClient);
        ModuleManager.setTrustEveryOneHttpClient(trustEveryOneClient);

        HttpClientsFallbackHandler handler = new HttpClientsFallbackHandler();

        ProcessingResult<String> firstResult = handler.executeWithFallback(failingUntil(trustEveryOneClient));
        assertTrue(firstResult.getSuccess());
        assertEquals(2, invocationOrder.size());

        invocationOrder.clear();

        ProcessingResult<String> secondResult = handler.executeWithFallback(failingUntil(trustEveryOneClient));
        assertTrue(secondResult.getSuccess());
        assertEquals(1, invocationOrder.size());
        assertSame(trustEveryOneClient, invocationOrder.get(0));
    }

    @Test
    void doesNotDuplicateClientsSharedBetweenModules() {
        ModuleManager.setDefaultHttpClient(defaultClient);
        ModuleManager.setTrustEveryOneHttpClient(defaultClient);

        ProcessingResult<String> result = new HttpClientsFallbackHandler().executeWithFallback(failingUntil(defaultClient));

        assertTrue(result.getSuccess());
        assertEquals(1, invocationOrder.size());
    }

    @Test
    void failsWhenNoClientIsAvailable() {
        ProcessingResult<String> result = new HttpClientsFallbackHandler().executeWithFallback(failingUntil(null));

        assertFalse(result.getSuccess());
        assertEquals(0, invocationOrder.size());
    }

    @Test
    void reportsMissingClients() {
        assertFalse(new HttpClientsFallbackHandler().existClients());

        ModuleManager.setTrustEveryOneHttpClient(trustEveryOneClient);

        assertTrue(new HttpClientsFallbackHandler().existClients());
    }

    @Test
    void thrownExceptionFallsThroughToNextClient() {
        // regression: a thrown exception from operation.execute aborted the whole
        // fallback loop instead of trying the next client
        ModuleManager.setCustomHttpClient(customClient);
        ModuleManager.setDefaultHttpClient(defaultClient);

        HttpClientsFallbackHandler.ClientOperationInt<String> throwingOnCustom =
        new HttpClientsFallbackHandler.ClientOperationInt<String>() {
            @Override
            public ProcessingResult<String> execute(HttpClient client) {
                invocationOrder.add(client);

                if (client == customClient)
                    throw new RuntimeException("simulated client failure");

                return ProcessingResult.success(LogStatus.INFO, "Success.", "done");
            }
        };

        ProcessingResult<String> result = new HttpClientsFallbackHandler().executeWithFallback(throwingOnCustom);

        assertTrue(result.getSuccess());
        assertEquals("done", result.getData());
        assertEquals(2, invocationOrder.size());
        assertSame(customClient, invocationOrder.get(0));
        assertSame(defaultClient, invocationOrder.get(1));
    }

    @Test
    void pinnedClientFailureClearsPinAndFallsBack() {
        ModuleManager.setDefaultHttpClient(defaultClient);
        ModuleManager.setTrustEveryOneHttpClient(trustEveryOneClient);

        HttpClientsFallbackHandler handler = new HttpClientsFallbackHandler();

        // first call succeeds through defaultClient and pins it
        ProcessingResult<String> firstResult = handler.executeWithFallback(failingUntil(defaultClient));
        assertTrue(firstResult.getSuccess());

        invocationOrder.clear();

        // second call: pinned defaultClient now fails, trust-everyone takes over
        ProcessingResult<String> secondResult = handler.executeWithFallback(failingUntil(trustEveryOneClient));
        assertTrue(secondResult.getSuccess());
        assertEquals(2, invocationOrder.size());
        assertSame(defaultClient, invocationOrder.get(0));
        assertSame(trustEveryOneClient, invocationOrder.get(1));

        invocationOrder.clear();

        // third call: the new working client is pinned again
        ProcessingResult<String> thirdResult = handler.executeWithFallback(failingUntil(trustEveryOneClient));
        assertTrue(thirdResult.getSuccess());
        assertEquals(1, invocationOrder.size());
        assertSame(trustEveryOneClient, invocationOrder.get(0));
    }
}
