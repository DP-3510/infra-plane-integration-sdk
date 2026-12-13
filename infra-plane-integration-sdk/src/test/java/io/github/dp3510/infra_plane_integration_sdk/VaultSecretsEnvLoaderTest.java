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
import io.github.dp3510.infra_plane_integration_sdk.loaders.env.secrets.VaultSecretsEnvLoader;

public class VaultSecretsEnvLoaderTest {

    @BeforeEach
    void setUp() {
        ModuleManager.setVaultConfigurations(new VaultConfigurations());

        SecretManager secretManager = ModuleManager.getSecretManager();

        if (secretManager.exist("INFR_VAULT_SECRET_PATH"))
            secretManager.remove("INFR_VAULT_SECRET_PATH");

        if (secretManager.exist("INFR_VAULT_SECRET_TOKEN"))
            secretManager.remove("INFR_VAULT_SECRET_TOKEN");

        setInfrastructureConfigurations(connectedConfigurations());
    }

    @AfterEach
    void tearDown() {
        SecretManager secretManager = ModuleManager.getSecretManager();

        if (secretManager.exist("INFR_VAULT_SECRET_PATH"))
            secretManager.remove("INFR_VAULT_SECRET_PATH");

        if (secretManager.exist("INFR_VAULT_SECRET_TOKEN"))
            secretManager.remove("INFR_VAULT_SECRET_TOKEN");

        ModuleManager.setVaultConfigurations(new VaultConfigurations());
        setInfrastructureConfigurations(connectedConfigurations());
    }

    private InfrastructureConfigurations connectedConfigurations() {
        return new InfrastructureConfigurations(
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

    private void setInfrastructureConfigurations(
        InfrastructureConfigurations infrastructureConfigurations
    ) {
        if (ModuleManager.existAdditionalModules("infrastructure-configurations"))
            ModuleManager.replaceAdditionalModule("infrastructure-configurations", infrastructureConfigurations);
        else
            ModuleManager.addAdditionalModule("infrastructure-configurations", infrastructureConfigurations);
    }

    @Test
    void skipsLoadingWhenVaultConfigurationsAreMissing() {
        ModuleManager.setVaultConfigurations(null);

        ProcessingResult<Boolean> loadResult = new VaultSecretsEnvLoader(Environment.of(new HashMap<String, String>())).processing();

        assertTrue(loadResult.getSuccess());
    }

    @Test
    void skipsLoadingWhenVaultUseIsFalse() {
        HashMap<String, String> values = new HashMap<>();
        values.put("INFR_VAULT_SECRET_PATH", "secret/data/infra");
        values.put("INFR_VAULT_SECRET_TOKEN", "vault-token");

        ProcessingResult<Boolean> loadResult = new VaultSecretsEnvLoader(Environment.of(values)).processing();

        assertTrue(loadResult.getSuccess());
        assertFalse(ModuleManager.getSecretManager().exist("INFR_VAULT_SECRET_PATH"));
        assertFalse(ModuleManager.getSecretManager().exist("INFR_VAULT_SECRET_TOKEN"));
    }

    @Test
    void loadsVaultSecretsWhenVaultIsEnabled() {
        ModuleManager.setVaultConfigurations(new VaultConfigurations(
            true,
            "http",
            "127.0.0.1",
            8200
        ));

        HashMap<String, String> values = new HashMap<>();
        values.put("INFR_VAULT_SECRET_PATH", "secret/data/infra");
        values.put("INFR_VAULT_SECRET_TOKEN", "vault-token");

        ProcessingResult<Boolean> loadResult = new VaultSecretsEnvLoader(Environment.of(values)).processing();

        assertTrue(loadResult.getSuccess());
        assertEquals("secret/data/infra", new String(ModuleManager.getSecretManager().get("INFR_VAULT_SECRET_PATH")));
        assertEquals("vault-token", new String(ModuleManager.getSecretManager().get("INFR_VAULT_SECRET_TOKEN")));
    }

    @Test
    void failsWhenApplicationIsNotConnectedToInfrastructure() {
        ModuleManager.setVaultConfigurations(new VaultConfigurations(
            true,
            "http",
            "127.0.0.1",
            8200
        ));

        InfrastructureConfigurations disconnectedConfigurations = new InfrastructureConfigurations(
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

        setInfrastructureConfigurations(disconnectedConfigurations);

        HashMap<String, String> values = new HashMap<>();
        values.put("INFR_VAULT_SECRET_PATH", "secret/data/infra");
        values.put("INFR_VAULT_SECRET_TOKEN", "vault-token");

        ProcessingResult<Boolean> loadResult = new VaultSecretsEnvLoader(Environment.of(values)).processing();

        assertFalse(loadResult.getSuccess());
    }

    @Test
    void failsWhenVaultSecretsAreMissingFromEnvironment() {
        ModuleManager.setVaultConfigurations(new VaultConfigurations(
            true,
            "http",
            "127.0.0.1",
            8200
        ));

        ProcessingResult<Boolean> loadResult = new VaultSecretsEnvLoader(Environment.of(new HashMap<String, String>())).processing();

        assertFalse(loadResult.getSuccess());
    }
}
