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

    private VaultModule previousVaultModule;
    private boolean infrastructureModuleExisted;
    private Object previousInfrastructureModule;
    private LxSecretStoreInt previousSecretManager;

    @BeforeEach
    void setUp() {
        this.previousVaultModule = ModuleManager.getVaultModule();
        this.infrastructureModuleExisted = ModuleManager.existAdditionalModules(INFRASTRUCTURE_MODULE_KEY);
        this.previousInfrastructureModule = ModuleManager.getAdditionalModules(INFRASTRUCTURE_MODULE_KEY);
        this.previousSecretManager = ModuleManager.getSecretManager();

        ModuleManager.setVaultModule(new VaultModule());
        setInfrastructureModule(connectedModule());

        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();

        if (secretManager.exist("APP_AUTH_CLEAR_KEY"))
            secretManager.remove("APP_AUTH_CLEAR_KEY");

        if (secretManager.exist("APP_ACCESS_TOKEN"))
            secretManager.remove("APP_ACCESS_TOKEN");
    }

    @AfterEach
    void tearDown() {
        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();

        if (secretManager != null) {
            if (secretManager.exist("APP_AUTH_CLEAR_KEY"))
                secretManager.remove("APP_AUTH_CLEAR_KEY");

            if (secretManager.exist("APP_ACCESS_TOKEN"))
                secretManager.remove("APP_ACCESS_TOKEN");
        }

        ModuleManager.setVaultModule(this.previousVaultModule);
        restoreInfrastructureModule();
        restoreSecretManager();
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
        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();
        ModuleManager.removeModule(LxSecretStoreInt.class);

        try {
            ProcessingResult<Boolean> loadResult = new InfrastructureSecretsEnvLoader(EnvironmentModule.of(secretsEnvironment())).processing();

            assertFalse(loadResult.getSuccess());
            assertEquals(LogStatus.SECURITY, loadResult.getLogStatus());
        }
        finally {
            ModuleManager.getModuleRegistry().storeModule(LxSecretStoreInt.class, secretManager);
        }
    }

    @Test
    void failsWithSecurityWhenSecretPutFails() {
        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();
        ModuleManager.getModuleRegistry().storeModule(LxSecretStoreInt.class, new FailingPutSecretStore(secretManager));

        try {
            ProcessingResult<Boolean> loadResult = new InfrastructureSecretsEnvLoader(EnvironmentModule.of(secretsEnvironment())).processing();

            assertFalse(loadResult.getSuccess());
            assertEquals(LogStatus.SECURITY, loadResult.getLogStatus());
        }
        finally {
            ModuleManager.getModuleRegistry().storeModule(LxSecretStoreInt.class, secretManager);
        }
    }
}
