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
import io.github.dp3510.infra_plane_integration_sdk.loaders.env.secrets.VaultSecretsEnvLoader;

public class VaultSecretsEnvLoaderTest {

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

        if (secretManager.exist("INFR_VAULT_SECRET_PATH"))
            secretManager.remove("INFR_VAULT_SECRET_PATH");

        if (secretManager.exist("INFR_VAULT_SECRET_TOKEN"))
            secretManager.remove("INFR_VAULT_SECRET_TOKEN");
    }

    @AfterEach
    void tearDown() {
        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();

        if (secretManager != null) {
            if (secretManager.exist("INFR_VAULT_SECRET_PATH"))
                secretManager.remove("INFR_VAULT_SECRET_PATH");

            if (secretManager.exist("INFR_VAULT_SECRET_TOKEN"))
                secretManager.remove("INFR_VAULT_SECRET_TOKEN");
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

    private HashMap<String, String> vaultSecretsEnvironment() {
        HashMap<String, String> values = new HashMap<>();
        values.put("INFR_VAULT_SECRET_PATH", "secret/data/infra");
        values.put("INFR_VAULT_SECRET_TOKEN", "vault-token");
        return values;
    }

    @Test
    void skipsLoadingWhenVaultModuleIsMissing() {
        ModuleManager.setVaultModule(null);

        ProcessingResult<Boolean> loadResult = new VaultSecretsEnvLoader(EnvironmentModule.of(new HashMap<String, String>())).processing();

        assertTrue(loadResult.getSuccess());
    }

    @Test
    void skipsLoadingWhenVaultUseIsFalse() {
        ProcessingResult<Boolean> loadResult = new VaultSecretsEnvLoader(EnvironmentModule.of(vaultSecretsEnvironment())).processing();

        assertTrue(loadResult.getSuccess());
        assertFalse(ModuleManager.getSecretManager().exist("INFR_VAULT_SECRET_PATH"));
        assertFalse(ModuleManager.getSecretManager().exist("INFR_VAULT_SECRET_TOKEN"));
    }

    @Test
    void loadsVaultSecretsWhenVaultIsEnabled() {
        ModuleManager.setVaultModule(new VaultModule(
            true,
            "http",
            "127.0.0.1",
            8200
        ));

        ProcessingResult<Boolean> loadResult = new VaultSecretsEnvLoader(EnvironmentModule.of(vaultSecretsEnvironment())).processing();

        assertTrue(loadResult.getSuccess());
        assertEquals("secret/data/infra", new String(ModuleManager.getSecretManager().get("INFR_VAULT_SECRET_PATH").getData()));
        assertEquals("vault-token", new String(ModuleManager.getSecretManager().get("INFR_VAULT_SECRET_TOKEN").getData()));
    }

    @Test
    void failsWhenApplicationIsNotConnectedToInfrastructure() {
        ModuleManager.setVaultModule(new VaultModule(
            true,
            "http",
            "127.0.0.1",
            8200
        ));

        InfrastructureModule disconnectedModule = new InfrastructureModule(
            true,
            false,
            false,
            "http",
            "localhost",
            8080,
            true,
            "test-config",
            true,
            false,
            "test-report"
        );

        setInfrastructureModule(disconnectedModule);

        ProcessingResult<Boolean> loadResult = new VaultSecretsEnvLoader(EnvironmentModule.of(vaultSecretsEnvironment())).processing();

        assertFalse(loadResult.getSuccess());
    }

    @Test
    void failsWhenVaultSecretsAreMissingFromEnvironment() {
        ModuleManager.setVaultModule(new VaultModule(
            true,
            "http",
            "127.0.0.1",
            8200
        ));

        ProcessingResult<Boolean> loadResult = new VaultSecretsEnvLoader(EnvironmentModule.of(new HashMap<String, String>())).processing();

        assertFalse(loadResult.getSuccess());
    }

    @Test
    void failsWithSecurityWhenSecretManagerIsMissing() {
        ModuleManager.setVaultModule(new VaultModule(
            true,
            "http",
            "127.0.0.1",
            8200
        ));

        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();
        ModuleManager.removeModule(LxSecretStoreInt.class);

        try {
            ProcessingResult<Boolean> loadResult = new VaultSecretsEnvLoader(EnvironmentModule.of(vaultSecretsEnvironment())).processing();

            assertFalse(loadResult.getSuccess());
            assertEquals(LogStatus.SECURITY, loadResult.getLogStatus());
        }
        finally {
            ModuleManager.getModuleRegistry().storeModule(LxSecretStoreInt.class, secretManager);
        }
    }

    @Test
    void failsWithSecurityWhenSecretPutFails() {
        ModuleManager.setVaultModule(new VaultModule(
            true,
            "http",
            "127.0.0.1",
            8200
        ));

        LxSecretStoreInt secretManager = ModuleManager.getSecretManager();
        ModuleManager.getModuleRegistry().storeModule(LxSecretStoreInt.class, new FailingPutSecretStore(secretManager));

        try {
            ProcessingResult<Boolean> loadResult = new VaultSecretsEnvLoader(EnvironmentModule.of(vaultSecretsEnvironment())).processing();

            assertFalse(loadResult.getSuccess());
            assertEquals(LogStatus.SECURITY, loadResult.getLogStatus());
        }
        finally {
            ModuleManager.getModuleRegistry().storeModule(LxSecretStoreInt.class, secretManager);
        }
    }
}
