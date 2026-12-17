package io.github.dp3510.infra_plane_integration_sdk;
// java
import java.util.HashMap;
// mvn
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.modules.VaultModule;
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.interfaces.environment.LxSecretStoreInt;
import io.github.dp3510.core.tools.EnvironmentModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;
import io.github.dp3510.infra_plane_integration_sdk.loaders.L1DataLoadController;

public class L1DataLoadControllerTest {

    private static final String INFRASTRUCTURE_MODULE_KEY = "infrastructure-module";

    @BeforeEach
    void setUp() {
        ModuleManager.resetForTests();

        ModuleManager.setVaultModule(new VaultModule());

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
    }

    @AfterEach
    void tearDown() {
        ModuleManager.resetForTests();
    }

    @Test
    void loadEnvSecretsLoadsEnvironmentSecrets() {
        // regression: loadEnvSecrets must run the environment loader, not the remote Vault loader
        HashMap<String, String> values = new HashMap<>();
        values.put("APP_AUTH_CLEAR_KEY", "controller-clear-key");
        values.put("APP_ACCESS_TOKEN", "controller-access-token");

        ProcessingResult<Boolean> loadResult = new L1DataLoadController(EnvironmentModule.of(values)).loadEnvSecrets();

        assertTrue(loadResult.getSuccess());
        assertEquals("controller-clear-key", new String(ModuleManager.getSecretManager().get("APP_AUTH_CLEAR_KEY").getData()));
        assertEquals("controller-access-token", new String(ModuleManager.getSecretManager().get("APP_ACCESS_TOKEN").getData()));
    }

    @Test
    void loadEnvSecretsFailsWhenSecretsAreMissing() {
        ProcessingResult<Boolean> loadResult = new L1DataLoadController(EnvironmentModule.of(new HashMap<String, String>())).loadEnvSecrets();

        assertFalse(loadResult.getSuccess());
    }
}
