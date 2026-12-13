package io.github.dp3510.infra_plane_integration_sdk;
// java
import java.util.HashMap;
// mvn
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.configs.VaultConfigurations;
import io.github.dp3510.core.main.ModuleManager;
import io.github.dp3510.core.secrets.SecretManager;
import io.github.dp3510.core.tools.Environment;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
// own
import io.github.dp3510.infra_plane_integration_sdk.configs.InfrastructureConfigurations;
import io.github.dp3510.infra_plane_integration_sdk.loaders.env.secrets.InfrastructureSecretsEnvLoader;

public class InfrastructureSecretsEnvLoaderTest {

    @BeforeEach
    void setUp() {
        ModuleManager.setVaultConfigurations(new VaultConfigurations());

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
    }

    @AfterEach
    void tearDown() {
        SecretManager secretManager = ModuleManager.getSecretManager();

        if (secretManager.exist("APP_AUTH_CLEAR_KEY"))
            secretManager.remove("APP_AUTH_CLEAR_KEY");

        if (secretManager.exist("APP_ACCESS_TOKEN"))
            secretManager.remove("APP_ACCESS_TOKEN");
    }

    @Test
    void loadsSecretsFromInjectedEnvironment() {
        // regression: in 1.4.0 the bootstrap path never invoked the environment loader
        HashMap<String, String> values = new HashMap<>();
        values.put("APP_AUTH_CLEAR_KEY", "injected-clear-key");
        values.put("APP_ACCESS_TOKEN", "injected-access-token");

        ProcessingResult<Boolean> loadResult = new InfrastructureSecretsEnvLoader(Environment.of(values)).processing();

        assertTrue(loadResult.getSuccess());
        assertEquals("injected-clear-key", new String(ModuleManager.getSecretManager().get("APP_AUTH_CLEAR_KEY")));
        assertEquals("injected-access-token", new String(ModuleManager.getSecretManager().get("APP_ACCESS_TOKEN")));
    }

    @Test
    void failsWhenAuthClearKeyIsMissing() {
        ProcessingResult<Boolean> loadResult = new InfrastructureSecretsEnvLoader(Environment.of(new HashMap<String, String>())).processing();

        assertFalse(loadResult.getSuccess());
    }

    @Test
    void failsWhenAccessTokenIsMissing() {
        // regression: only APP_AUTH_CLEAR_KEY was verified, a missing APP_ACCESS_TOKEN
        // passed silently and broke every authenticated request later
        HashMap<String, String> values = new HashMap<>();
        values.put("APP_AUTH_CLEAR_KEY", "injected-clear-key");

        ProcessingResult<Boolean> loadResult = new InfrastructureSecretsEnvLoader(Environment.of(values)).processing();

        assertFalse(loadResult.getSuccess());
    }
}
