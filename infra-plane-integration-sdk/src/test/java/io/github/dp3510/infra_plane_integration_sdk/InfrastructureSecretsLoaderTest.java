package io.github.dp3510.infra_plane_integration_sdk;
// java
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
// mvn
import com.sun.net.httpserver.HttpServer;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.configs.VaultConfigurations;
import io.github.dp3510.core.main.ModuleManager;
import io.github.dp3510.core.secrets.SecretManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
// own
import io.github.dp3510.infra_plane_integration_sdk.configs.InfrastructureConfigurations;
import io.github.dp3510.infra_plane_integration_sdk.loaders.remote.secrets.InfrastructureSecretsLoader;

public class InfrastructureSecretsLoaderTest {

    private HttpServer vaultServer;
    private String vaultResponseBody;

    @BeforeEach
    void setUp() throws IOException {
        this.vaultResponseBody = "{\"data\":{\"data\":{\"APP_AUTH_CLEAR_KEY\":\"vault-clear-key\",\"APP_ACCESS_TOKEN\":\"vault-access-token\"}}}";

        this.vaultServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        this.vaultServer.createContext("/v1/secret/data/infra", exchange -> {
            byte[] responseBytes = this.vaultResponseBody.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, responseBytes.length);

            try (OutputStream responseBody = exchange.getResponseBody()) {
                responseBody.write(responseBytes);
            }
        });
        this.vaultServer.start();

        ModuleManager.setVaultConfigurations(new VaultConfigurations(
            true,
            "http",
            "127.0.0.1",
            this.vaultServer.getAddress().getPort()
        ));
        ModuleManager.setObjectMapper(new ObjectMapper());
        ModuleManager.setDefaultHttpClient(HttpClient.newHttpClient());

        InfrastructureConfigurations infrastructureConfigurations = new InfrastructureConfigurations(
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

        if (!ModuleManager.existAdditionalModules("infrastructure-configurations"))
            ModuleManager.addAdditionalModule("infrastructure-configurations", infrastructureConfigurations);

        SecretManager secretManager = ModuleManager.getSecretManager();
        secretManager.put("INFR_VAULT_SECRET_PATH", "secret/data/infra".toCharArray());
        secretManager.put("INFR_VAULT_SECRET_TOKEN", "vault-token".toCharArray());
    }

    @AfterEach
    void tearDown() {
        if (this.vaultServer != null)
            this.vaultServer.stop(0);

        ModuleManager.setDefaultHttpClient(null);
        ModuleManager.setObjectMapper(null);

        SecretManager secretManager = ModuleManager.getSecretManager();

        String[] keys = new String[] {
            "APP_AUTH_CLEAR_KEY",
            "APP_ACCESS_TOKEN",
            "INFR_VAULT_SECRET_PATH",
            "INFR_VAULT_SECRET_TOKEN"
        };

        for (int i = 0; i < keys.length; i++) {
            if (secretManager.exist(keys[i]))
                secretManager.remove(keys[i]);
        }
    }

    @Test
    void loadsSecretsFromVaultResponse() {
        ProcessingResult<Boolean> loadResult = new InfrastructureSecretsLoader().processing();

        assertTrue(loadResult.getSuccess());

        SecretManager secretManager = ModuleManager.getSecretManager();
        assertEquals("vault-clear-key", new String(secretManager.get("APP_AUTH_CLEAR_KEY")));
        assertEquals("vault-access-token", new String(secretManager.get("APP_ACCESS_TOKEN")));
        assertFalse(secretManager.exist("INFR_VAULT_SECRET_PATH"));
        assertFalse(secretManager.exist("INFR_VAULT_SECRET_TOKEN"));
    }

    @Test
    void abortsBeforePuttingSecretsWhenKeyIsMissing() {
        // regression: requireText returned "" on a missing key, so a partial Vault
        // response silently overwrote secrets with empty values
        this.vaultResponseBody = "{\"data\":{\"data\":{\"APP_AUTH_CLEAR_KEY\":\"vault-clear-key\"}}}";

        ProcessingResult<Boolean> loadResult = new InfrastructureSecretsLoader().processing();

        assertFalse(loadResult.getSuccess());

        SecretManager secretManager = ModuleManager.getSecretManager();
        assertFalse(secretManager.exist("APP_AUTH_CLEAR_KEY"));
        assertFalse(secretManager.exist("APP_ACCESS_TOKEN"));
    }
}
