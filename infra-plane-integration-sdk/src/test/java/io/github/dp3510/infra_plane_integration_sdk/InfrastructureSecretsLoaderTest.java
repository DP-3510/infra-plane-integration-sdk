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
import io.github.dp3510.core.modules.ClientsModule;
import io.github.dp3510.core.modules.VaultModule;
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.interfaces.environment.LxSecretStoreInt;
import io.github.dp3510.core.secrets.SecretManagerModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;
import io.github.dp3510.infra_plane_integration_sdk.loaders.remote.secrets.InfrastructureSecretsLoader;

public class InfrastructureSecretsLoaderTest {

    private static final String INFRASTRUCTURE_MODULE_KEY = "infrastructure-module";

    private HttpServer vaultServer;
    private String vaultResponseBody;

    private VaultModule previousVaultModule;
    private ClientsModule previousClientsModule;
    private ObjectMapper previousObjectMapper;
    private HttpClient previousDefaultHttpClient;
    private boolean infrastructureModuleExisted;
    private Object previousInfrastructureModule;
    private LxSecretStoreInt previousSecretManager;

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

        this.previousVaultModule = ModuleManager.getVaultModule();
        this.previousClientsModule = ModuleManager.getClientsModule();
        this.previousObjectMapper = ModuleManager.getObjectMapper();
        this.previousDefaultHttpClient = ModuleManager.getDefaultHttpClient();
        this.infrastructureModuleExisted = ModuleManager.existAdditionalModules(INFRASTRUCTURE_MODULE_KEY);
        this.previousInfrastructureModule = ModuleManager.getAdditionalModules(INFRASTRUCTURE_MODULE_KEY);
        this.previousSecretManager = ModuleManager.getSecretManager();

        ModuleManager.setVaultModule(new VaultModule(
            true,
            "http",
            "127.0.0.1",
            this.vaultServer.getAddress().getPort()
        ));
        ModuleManager.setObjectMapper(new ObjectMapper());
        ModuleManager.setDefaultHttpClient(HttpClient.newHttpClient());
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
            30000
        ));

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
            false,
            "test-report"
        );

        if (ModuleManager.existAdditionalModules(INFRASTRUCTURE_MODULE_KEY))
            ModuleManager.replaceAdditionalModule(INFRASTRUCTURE_MODULE_KEY, infrastructureModule);
        else
            ModuleManager.addAdditionalModule(INFRASTRUCTURE_MODULE_KEY, infrastructureModule);

        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();
        secretManager.put("INFR_VAULT_SECRET_PATH", "secret/data/infra".toCharArray());
        secretManager.put("INFR_VAULT_SECRET_TOKEN", "vault-token".toCharArray());
    }

    @AfterEach
    void tearDown() {
        if (this.vaultServer != null)
            this.vaultServer.stop(0);

        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();

        if (secretManager != null) {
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

        ModuleManager.setDefaultHttpClient(this.previousDefaultHttpClient);
        ModuleManager.setObjectMapper(this.previousObjectMapper);
        ModuleManager.setClientsModule(this.previousClientsModule);
        ModuleManager.setVaultModule(this.previousVaultModule);
        restoreInfrastructureModule();
        restoreSecretManager();
    }

    private void restoreInfrastructureModule() {
        if (this.infrastructureModuleExisted)
            ModuleManager.replaceAdditionalModule(INFRASTRUCTURE_MODULE_KEY, this.previousInfrastructureModule);
        else
            ModuleManager.removeAdditionalModule(INFRASTRUCTURE_MODULE_KEY);
    }

    private void restoreSecretManager() {
        if (this.previousSecretManager == null)
            return;

        if (ModuleManager.getSecretManager() != this.previousSecretManager)
            ModuleManager.getModuleRegistry().storeModule(LxSecretStoreInt.class, this.previousSecretManager);
    }

    @Test
    void loadsSecretsFromVaultResponse() {
        ProcessingResult<Boolean> loadResult = new InfrastructureSecretsLoader().processing();

        assertTrue(loadResult.getSuccess());

        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();
        assertEquals("vault-clear-key", new String(secretManager.get("APP_AUTH_CLEAR_KEY").getData()));
        assertEquals("vault-access-token", new String(secretManager.get("APP_ACCESS_TOKEN").getData()));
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

        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();
        assertFalse(secretManager.exist("APP_AUTH_CLEAR_KEY"));
        assertFalse(secretManager.exist("APP_ACCESS_TOKEN"));
    }

    @Test
    void failsWithSecurityWhenSecretManagerIsMissing() {
        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();
        ModuleManager.removeModule(LxSecretStoreInt.class);

        try {
            ProcessingResult<Boolean> loadResult = new InfrastructureSecretsLoader().processing();

            assertFalse(loadResult.getSuccess());
            assertEquals(LogStatus.SECURITY, loadResult.getLogStatus());
        }
        finally {
            ModuleManager.getModuleRegistry().storeModule(LxSecretStoreInt.class, secretManager);
        }
    }

    @Test
    void failsWhenSecretPutFails() {
        // regression: put results were ignored, a failed secret store write was
        // reported as a successful vault load
        LxSecretStoreInt isolatedSecretManager = new SecretManagerModule();
        isolatedSecretManager.put("INFR_VAULT_SECRET_PATH", "secret/data/infra".toCharArray());
        isolatedSecretManager.put("INFR_VAULT_SECRET_TOKEN", "vault-token".toCharArray());

        ModuleManager.getModuleRegistry().storeModule(LxSecretStoreInt.class, new FailingPutSecretStore(isolatedSecretManager));

        try {
            ProcessingResult<Boolean> loadResult = new InfrastructureSecretsLoader().processing();

            assertFalse(loadResult.getSuccess());
        }
        finally {
            ModuleManager.getModuleRegistry().storeModule(LxSecretStoreInt.class, this.previousSecretManager);
        }
    }
}
