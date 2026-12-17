package io.github.dp3510.infra_plane_integration_sdk;
// java
import java.util.HashMap;
import java.util.Map;
// mvn
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.EnvironmentModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
// own
import io.github.dp3510.infra_plane_integration_sdk.builders.L1ModuleBuilderController;
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;
import io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers.ResponseHandler;

public class L1ModuleBuilderControllerTest {

    private static final String INFRASTRUCTURE_MODULE_KEY = "infrastructure-module";
    private static final String INFRA_PLANE_RESPONSE_PARSER_KEY = "infra-plane-response-parser";

    @BeforeEach
    void setUp() {
        ModuleManager.resetForTests();
    }

    @AfterEach
    void tearDown() {
        ModuleManager.resetForTests();
    }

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
    void buildsAdditionalModulesIntoModuleManager() {
        ProcessingResult<Boolean> buildResult = new L1ModuleBuilderController(EnvironmentModule.of(fullValues())).buildAdditionalModules();

        assertTrue(buildResult.getSuccess());
        assertTrue(ModuleManager.getAdditionalModules(INFRASTRUCTURE_MODULE_KEY) instanceof InfrastructureModule);
        assertTrue(ModuleManager.getAdditionalModules(INFRA_PLANE_RESPONSE_PARSER_KEY) instanceof ResponseHandler);
    }

    @Test
    void failsWhenEnvironmentVariablesAreMissing() {
        ProcessingResult<Boolean> buildResult = new L1ModuleBuilderController(EnvironmentModule.of(new HashMap<String, String>())).buildAdditionalModules();

        assertFalse(buildResult.getSuccess());
    }
}
