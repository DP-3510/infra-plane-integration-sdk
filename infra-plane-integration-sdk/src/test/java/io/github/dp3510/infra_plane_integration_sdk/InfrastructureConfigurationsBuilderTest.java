package io.github.dp3510.infra_plane_integration_sdk;
// java
import java.util.HashMap;
import java.util.Map;
// mvn
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.main.ModuleManager;
import io.github.dp3510.core.tools.Environment;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
// own
import io.github.dp3510.infra_plane_integration_sdk.builders.env.configurations.InfrastructureConfigurationsBuilder;
import io.github.dp3510.infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class InfrastructureConfigurationsBuilderTest {

    private Map<String, String> fullValues() {
        HashMap<String, String> values = new HashMap<>();

        values.put("IS_SERVICE", "true");
        values.put("IS_SERVER", "false");
        values.put("IS_CONNECTED_TO_INFRASTRUCTURE", "true");
        values.put("INFRASTRUCTURE_SERVER_PROTOCOL", "http");
        values.put("INFRASTRUCTURE_SERVER_HOST", "localhost");
        values.put("INFRASTRUCTURE_SERVER_PORT", "8080");
        values.put("HAS_REMOTE_CONFIG", "true");
        values.put("REMOTE_CONFIG_NAME", "test-config");
        values.put("REMOTE_CONFIG_AUTO_LOAD", "true");
        values.put("HAS_REMOTE_SERVICE_REPORT", "false");
        values.put("REMOTE_SERVICE_REPORT_NAME", "test-report");

        return values;
    }

    @Test
    void buildsConfigurationsFromInjectedEnvironment() {
        Environment environment = Environment.of(fullValues());

        ProcessingResult<InfrastructureConfigurations> buildResult = new InfrastructureConfigurationsBuilder(environment).processing();

        assertTrue(buildResult.getSuccess());
        assertNotNull(buildResult.getData());
        assertTrue(buildResult.getData().IS_CONNECTED_TO_INFRASTRUCTURE);
        assertEquals("http://localhost:8080", buildResult.getData().INFRASTRUCTURE_SERVER_ADDR);
    }

    @Test
    void remoteServiceReportDoesNotMirrorRemoteConfig() {
        // regression: 1.4.0 passed hasRemoteConfigResult into the HAS_REMOTE_SERVICE_REPORT constructor parameter
        Environment environment = Environment.of(fullValues());

        ProcessingResult<InfrastructureConfigurations> buildResult = new InfrastructureConfigurationsBuilder(environment).processing();

        assertTrue(buildResult.getSuccess());
        assertTrue(buildResult.getData().HAS_REMOTE_CONFIG);
        assertFalse(buildResult.getData().HAS_REMOTE_SERVICE_REPORT);
        assertEquals("test-report", buildResult.getData().REMOTE_SERVICE_REPORT_NAME);
    }

    @Test
    void buildsConfigurationsFromRuntimeEnvironment() {
        Environment previousEnvironment = ModuleManager.getEnvironment();
        ModuleManager.setEnvironment(Environment.of(fullValues()));

        try {
            ProcessingResult<InfrastructureConfigurations> buildResult = new InfrastructureConfigurationsBuilder().processing();

            assertTrue(buildResult.getSuccess());
            assertNotNull(buildResult.getData());
            assertEquals("http://localhost:8080", buildResult.getData().INFRASTRUCTURE_SERVER_ADDR);
        }
        finally {
            ModuleManager.setEnvironment(previousEnvironment);
        }
    }

    @Test
    void failsWhenVariablesAreMissing() {
        Environment environment = Environment.of(new HashMap<String, String>());

        ProcessingResult<InfrastructureConfigurations> buildResult = new InfrastructureConfigurationsBuilder(environment).processing();

        assertFalse(buildResult.getSuccess());
    }
}
