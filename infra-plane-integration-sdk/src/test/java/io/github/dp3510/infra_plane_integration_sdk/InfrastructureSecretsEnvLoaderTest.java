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
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;
import io.github.dp3510.infra_plane_integration_sdk.loaders.env.secrets.InfrastructureSecretsEnvLoader;

public class InfrastructureSecretsEnvLoaderTest {

    private static final String INFRASTRUCTURE_MODULE_KEY = "infrastructure-module";

    @BeforeEach
    void setUp() {
        ModuleManager.resetForTests();

        ModuleManager.setVaultModule(new VaultModule());
        setInfrastructureModule(connectedModule());
    }

    @AfterEach
    void tearDown() {
        ModuleManager.resetForTests();
    }

    private InfrastructureModule connectedModule() {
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

    private void setInfrastructureModule(
        InfrastructureModule infrastructureModule
    ) {
        if (ModuleManager.existAdditionalModules(INFRASTRUCTURE_MODULE_KEY))
            ModuleManager.replaceAdditionalModule(INFRASTRUCTURE_MODULE_KEY, infrastructureModule);
        else
            ModuleManager.addAdditionalModule(INFRASTRUCTURE_MODULE_KEY, infrastructureModule);
    }

    private HashMap<String, String> secretsEnvironment() {
        HashMap<String, String> values = new HashMap<>();
        values.put("APP_AUTH_CLEAR_KEY", "injected-clear-key");
        values.put("APP_ACCESS_TOKEN", "injected-access-token");
        return values;
    }

    @Test
    void loadsSecretsFromInjectedEnvironment() {
        // regression: in 1.4.0 the bootstrap path never invoked the environment loader
        ProcessingResult<Boolean> loadResult = new InfrastructureSecretsEnvLoader(EnvironmentModule.of(secretsEnvironment())).processing();

        assertTrue(loadResult.getSuccess());
        assertEquals("injected-clear-key", new String(ModuleManager.getSecretManager().get("APP_AUTH_CLEAR_KEY").getData()));
        assertEquals("injected-access-token", new String(ModuleManager.getSecretManager().get("APP_ACCESS_TOKEN").getData()));
    }

    @Test
    void failsWhenAuthClearKeyIsMissing() {
        ProcessingResult<Boolean> loadResult = new InfrastructureSecretsEnvLoader(EnvironmentModule.of(new HashMap<String, String>())).processing();

        assertFalse(loadResult.getSuccess());
    }

    @Test
    void failsWhenAccessTokenIsMissing() {
        // regression: only APP_AUTH_CLEAR_KEY was verified, a missing APP_ACCESS_TOKEN
        // passed silently and broke every authenticated request later
        HashMap<String, String> values = new HashMap<>();
        values.put("APP_AUTH_CLEAR_KEY", "injected-clear-key");

        ProcessingResult<Boolean> loadResult = new InfrastructureSecretsEnvLoader(EnvironmentModule.of(values)).processing();

        assertFalse(loadResult.getSuccess());
    }

    @Test
    void failsWithSecurityWhenSecretManagerIsMissing() {
        ModuleManager.removeModule(LxSecretStoreInt.class);

        ProcessingResult<Boolean> loadResult = new InfrastructureSecretsEnvLoader(EnvironmentModule.of(secretsEnvironment())).processing();

        assertFalse(loadResult.getSuccess());
        assertEquals(LogStatus.SECURITY, loadResult.getLogStatus());
    }

    @Test
    void failsWithSecurityWhenSecretPutFails() {
        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();
        ModuleManager.getModuleRegistry().storeModule(LxSecretStoreInt.class, new FailingPutSecretStore(secretManager));

        ProcessingResult<Boolean> loadResult = new InfrastructureSecretsEnvLoader(EnvironmentModule.of(secretsEnvironment())).processing();

        assertFalse(loadResult.getSuccess());
        assertEquals(LogStatus.SECURITY, loadResult.getLogStatus());
    }
}
