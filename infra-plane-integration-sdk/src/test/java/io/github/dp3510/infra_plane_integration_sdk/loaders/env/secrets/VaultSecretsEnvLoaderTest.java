package io.github.dp3510.infra_plane_integration_sdk.loaders.env.secrets;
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
import io.github.dp3510.infra_plane_integration_sdk.FailingPutSecretStore;
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;

public class VaultSecretsEnvLoaderTest {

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

        ModuleManager.removeModule(LxSecretStoreInt.class);

        ProcessingResult<Boolean> loadResult = new VaultSecretsEnvLoader(EnvironmentModule.of(vaultSecretsEnvironment())).processing();

        assertFalse(loadResult.getSuccess());
        assertEquals(LogStatus.SECURITY, loadResult.getLogStatus());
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

        ProcessingResult<Boolean> loadResult = new VaultSecretsEnvLoader(EnvironmentModule.of(vaultSecretsEnvironment())).processing();

        assertFalse(loadResult.getSuccess());
        assertEquals(LogStatus.SECURITY, loadResult.getLogStatus());
    }
}
