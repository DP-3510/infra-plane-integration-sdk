package io.github.dp3510.infra_plane_integration_sdk.commands.modules_secrets_management;
// java
// mvn
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.core.ModuleManager;
// own

public class LoadInfrastructureSecretsCommandTest {

    @BeforeEach
    void setUp() {
        ModuleManager.resetForTests();
    }

    @Test
    void processingDelegatesToDataLoadControllerWithoutThrowing() {
        LoadInfrastructureSecretsCommand command = new LoadInfrastructureSecretsCommand();

        assertDoesNotThrow(() -> command.processing());
    }
}
