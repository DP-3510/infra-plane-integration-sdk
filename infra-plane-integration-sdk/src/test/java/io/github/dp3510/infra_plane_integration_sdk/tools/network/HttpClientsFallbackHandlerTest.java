package io.github.dp3510.infra_plane_integration_sdk.tools.network;
// java
import java.net.http.HttpClient;
import java.util.ArrayList;
// mvn
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.interfaces.logging.LxLogSinkInt;
import io.github.dp3510.core.modules.ClientsModule;
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.debugging.LogOutputModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own

public class HttpClientsFallbackHandlerTest {

    private HttpClient customClient;
    private HttpClient defaultClient;
    private HttpClient trustEveryOneClient;

    private ArrayList<HttpClient> invocationOrder;
    private final StringBuilder capturedLog = new StringBuilder();

    @BeforeEach
    void setUp() {
        ModuleManager.resetForTests();

        customClient = HttpClient.newBuilder().build();
        defaultClient = HttpClient.newBuilder().build();
        trustEveryOneClient = HttpClient.newBuilder().build();

        invocationOrder = new ArrayList<>();

        LogOutputModule.getInstance().setSink(new LxLogSinkInt() {
            @Override
            public void print(
                String output,
                boolean isErrorStream
            ) {
                HttpClientsFallbackHandlerTest.this.capturedLog.append(output);
            }
        });
    }

    @AfterEach
    void tearDown() {
        LogOutputModule.getInstance().resetSink();
        ModuleManager.resetForTests();
    }

    private void installClientsModule(
        boolean customFallbackEnabled,
        boolean defaultFallbackEnabled,
        boolean trustEveryOneFallbackEnabled
    ) {
        ModuleManager.setClientsModule(new ClientsModule(
            0,
            "not-set",
            false,
            0,
            "not-set",
            false,
            0,
            "not-set",
            false,
            30000,
            ClientsModule.DEFAULT_HTTP_RESPONSE_MAX_BODY_BYTES,
            customFallbackEnabled,
            defaultFallbackEnabled,
            trustEveryOneFallbackEnabled
        ));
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
        installClientsModule(true, true, true);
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
        installClientsModule(true, true, true);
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
        installClientsModule(true, true, true);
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

    @Test
    void skipsTrustEveryOneClientByDefault() {
        // secure defaults: a missing CLIENTS_MODULE leaves the insecure fallback disabled
        ModuleManager.setCustomHttpClient(customClient);
        ModuleManager.setDefaultHttpClient(defaultClient);
        ModuleManager.setTrustEveryOneHttpClient(trustEveryOneClient);

        ProcessingResult<String> result = new HttpClientsFallbackHandler().executeWithFallback(failingUntil(trustEveryOneClient));

        assertFalse(result.getSuccess());
        assertEquals(2, invocationOrder.size());
        assertSame(customClient, invocationOrder.get(0));
        assertSame(defaultClient, invocationOrder.get(1));
    }

    @Test
    void usesTrustEveryOneClientOnlyWhenEnabled() {
        installClientsModule(true, true, true);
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
        assertTrue(capturedLog.toString().contains("TRUST_EVERY_ONE_HTTP_CLIENT"));
    }

    @Test
    void skipsDisabledCustomClient() {
        installClientsModule(false, true, false);
        ModuleManager.setCustomHttpClient(customClient);
        ModuleManager.setDefaultHttpClient(defaultClient);
        ModuleManager.setTrustEveryOneHttpClient(trustEveryOneClient);

        ProcessingResult<String> result = new HttpClientsFallbackHandler().executeWithFallback(failingUntil(defaultClient));

        assertTrue(result.getSuccess());
        assertEquals(1, invocationOrder.size());
        assertSame(defaultClient, invocationOrder.get(0));
    }

    @Test
    void skipsDisabledDefaultClient() {
        installClientsModule(true, false, false);
        ModuleManager.setCustomHttpClient(customClient);
        ModuleManager.setDefaultHttpClient(defaultClient);
        ModuleManager.setTrustEveryOneHttpClient(trustEveryOneClient);

        ProcessingResult<String> result = new HttpClientsFallbackHandler().executeWithFallback(failingUntil(customClient));

        assertTrue(result.getSuccess());
        assertEquals(1, invocationOrder.size());
        assertSame(customClient, invocationOrder.get(0));
    }

    @Test
    void skipsDisabledTrustEveryOneClient() {
        // mirror of core's NetworkSecretsLoaderModule: under an ARE_SET module the
        // trust-every-one candidate is gated only by TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED;
        // TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE is enforced by core's builder at build time
        installClientsModule(true, true, false);
        ModuleManager.setCustomHttpClient(customClient);
        ModuleManager.setDefaultHttpClient(defaultClient);
        ModuleManager.setTrustEveryOneHttpClient(trustEveryOneClient);

        ProcessingResult<String> result = new HttpClientsFallbackHandler().executeWithFallback(failingUntil(trustEveryOneClient));

        assertFalse(result.getSuccess());
        assertEquals(2, invocationOrder.size());
        assertSame(customClient, invocationOrder.get(0));
        assertSame(defaultClient, invocationOrder.get(1));
    }

    @Test
    void appliesSecureDefaultsForNonConfiguredClientsModule() {
        // a ClientsModule without ARE_SET (the no-arg constructor) must not enable
        // the insecure trust-every-one fallback
        ModuleManager.setClientsModule(new ClientsModule());
        ModuleManager.setCustomHttpClient(customClient);
        ModuleManager.setDefaultHttpClient(defaultClient);
        ModuleManager.setTrustEveryOneHttpClient(trustEveryOneClient);

        ProcessingResult<String> result = new HttpClientsFallbackHandler().executeWithFallback(failingUntil(trustEveryOneClient));

        assertFalse(result.getSuccess());
        assertEquals(2, invocationOrder.size());
        assertSame(customClient, invocationOrder.get(0));
        assertSame(defaultClient, invocationOrder.get(1));
    }
}
