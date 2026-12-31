package consumer_example;
// java
import java.util.HashMap;
import java.util.Map;
// mvn
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.VariablesModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
// sdk
import io.github.dp3510.infra_plane_integration_sdk.main.L1AppStarter;
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;
import io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.InfraPlaneAdapter;
import io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers.ResponseHandler;
// own

public class L1ConsumerBootstrapTest {

    @BeforeEach
    void setUp() {
        ModuleManager.resetForTests();
    }

    @AfterEach
    void tearDown() {
        ModuleManager.resetForTests();
    }

    private Map<String, String> consumerEnvironmentValues() {
        Map<String, String> values = new HashMap<>();
        values.put("MAIN_MODULE_CORE_AUTO_START", "true");
        values.put("MAIN_MODULE_APP_NAME", "consumer-example");
        values.put("MAIN_MODULE_IS_APP_ACTIVE", "false");
        values.put("FILE_LOGGING_ENABLED", "false");
        values.put("DEBUGGING_MODULE_INFO_OUT_PUT", "true");
        values.put("NETWORK_MODULE_SSL_ENABLED", "false");
        values.put("VAULT_MODULE_USE", "false");
        values.put("IS_SERVICE", "true");
        values.put("IS_SERVER", "false");
        values.put("IS_CONNECTED_TO_INFRASTRUCTURE", "true");
        values.put("INFRASTRUCTURE_SERVER_PROTOCOL", "http");
        values.put("INFRASTRUCTURE_SERVER_HOST", "localhost");
        values.put("INFRASTRUCTURE_SERVER_PORT", "8080");
        values.put("HAS_REMOTE_CONFIG", "false");
        values.put("REMOTE_CONFIG_NAME", "not-set");
        values.put("REMOTE_CONFIG_AUTO_LOAD", "false");
        values.put("HAS_REMOTE_SERVICE_REPORT", "false");
        values.put("REMOTE_SERVICE_REPORT_NAME", "not-set");
        values.put("APP_AUTH_CLEAR_KEY", "example-clear-key");
        values.put("APP_ACCESS_TOKEN", "example-access-token");
        return values;
    }

    @Test
    public void fullBootstrapRegistersDocumentedModuleKeys() {
        ProcessingResult<Boolean> l1StartResult =
            new L1AppStarter(VariablesModule.of(consumerEnvironmentValues())).processingWithResult();

        Assertions.assertNotNull(l1StartResult);
        Assertions.assertTrue(l1StartResult.getSuccess());
        Assertions.assertTrue(l1StartResult.getData());

        Assertions.assertTrue(
            ModuleManager.getAdditionalModules("infrastructure-module") instanceof InfrastructureModule);
        Assertions.assertTrue(
            ModuleManager.getAdditionalModules("infra-plane-adapter") instanceof InfraPlaneAdapter);
        Assertions.assertTrue(
            ModuleManager.getAdditionalModules("infra-plane-response-parser") instanceof ResponseHandler);
    }

    @Test
    public void autoStartDisabledCompletesWithoutL1Modules() {
        Map<String, String> values = consumerEnvironmentValues();
        values.put("MAIN_MODULE_CORE_AUTO_START", "false");

        ProcessingResult<Boolean> l1StartResult =
            new L1AppStarter(VariablesModule.of(values)).processingWithResult();

        Assertions.assertNotNull(l1StartResult);
        Assertions.assertTrue(l1StartResult.getSuccess());
        Assertions.assertTrue(l1StartResult.getData());

        Assertions.assertNull(ModuleManager.getAdditionalModules("infrastructure-module"));
        Assertions.assertNull(ModuleManager.getAdditionalModules("infra-plane-adapter"));
        Assertions.assertNull(ModuleManager.getAdditionalModules("infra-plane-response-parser"));
    }
}
