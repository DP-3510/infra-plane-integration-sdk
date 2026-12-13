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
import io.github.dp3510.infra_plane_integration_sdk.loaders.L1DataLoadController;

public class L1DataLoadControllerTest {

    @BeforeEach
    void setUp() {
        ModuleManager.setVaultConfigurations(new VaultConfigurations());

        SecretManager secretManager = ModuleManager.getSecretManager();

        if (secretManager.exist("APP_AUTH_CLEAR_KEY"))
            secretManager.remove("APP_AUTH_CLEAR_KEY");

        if (secretManager.exist("APP_ACCESS_TOKEN"))
            secretManager.remove("APP_ACCESS_TOKEN");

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

        if (ModuleManager.existAdditionalModules("infrastructure-configurations"))
            ModuleManager.replaceAdditionalModule("infrastructure-configurations", infrastructureConfigurations);
        else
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
    void loadEnvSecretsLoadsEnvironmentSecrets() {
        // regression: loadEnvSecrets must run the environment loader, not the remote Vault loader
        HashMap<String, String> values = new HashMap<>();
        values.put("APP_AUTH_CLEAR_KEY", "controller-clear-key");
        values.put("APP_ACCESS_TOKEN", "controller-access-token");

        ProcessingResult<Boolean> loadResult = new L1DataLoadController(Environment.of(values)).loadEnvSecrets();

        assertTrue(loadResult.getSuccess());
        assertEquals("controller-clear-key", new String(ModuleManager.getSecretManager().get("APP_AUTH_CLEAR_KEY")));
        assertEquals("controller-access-token", new String(ModuleManager.getSecretManager().get("APP_ACCESS_TOKEN")));
    }

    @Test
    void loadEnvSecretsFailsWhenSecretsAreMissing() {
        ProcessingResult<Boolean> loadResult = new L1DataLoadController(Environment.of(new HashMap<String, String>())).loadEnvSecrets();

        assertFalse(loadResult.getSuccess());
    }
}
