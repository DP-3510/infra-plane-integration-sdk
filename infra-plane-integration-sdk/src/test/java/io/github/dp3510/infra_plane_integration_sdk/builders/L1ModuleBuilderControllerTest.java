package io.github.dp3510.infra_plane_integration_sdk.builders;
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
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;
import io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers.ResponseHandler;
// core modules
import io.github.dp3510.core.modules.ExecutionModule;
import io.github.dp3510.core.modules.ProgressModule;
import io.github.dp3510.core.modules.SecurityModule;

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

    @Test
    void buildsCoreConfigModulesIntoModuleManager() {
        Map<String, String> values = fullValues();
        values.put("SECURITY_TOKEN_SECRET_LENGTH_CHARS", "48");
        values.put("TERMINAL_PROGRESS_DEFAULT_WIDTH", "100");
        values.put("EXECUTION_MODULE_MAX_WORKLOADS", "4");

        ProcessingResult<Boolean> buildResult = new L1ModuleBuilderController(EnvironmentModule.of(values)).buildCoreConfigModules();

        assertTrue(buildResult.getSuccess());

        SecurityModule securityModule = ModuleManager.getModule(SecurityModule.class);
        assertNotNull(securityModule);
        assertTrue(securityModule.ARE_SET);
        assertEquals(48, securityModule.SECURITY_TOKEN_SECRET_LENGTH_CHARS);
        assertEquals(16, securityModule.SECURITY_TOKEN_ID_GENERATION_ATTEMPTS);

        ProgressModule progressModule = ModuleManager.getModule(ProgressModule.class);
        assertNotNull(progressModule);
        assertTrue(progressModule.ARE_SET);
        assertEquals(100, progressModule.TERMINAL_PROGRESS_DEFAULT_WIDTH);

        ExecutionModule executionModule = ModuleManager.getModule(ExecutionModule.class);
        assertNotNull(executionModule);
        assertTrue(executionModule.ARE_SET);
        assertEquals(4, executionModule.EXECUTION_MODULE_MAX_WORKLOADS);
    }

    @Test
    void coreConfigModulesWiringIsIdempotent() {
        L1ModuleBuilderController controller = new L1ModuleBuilderController(EnvironmentModule.of(fullValues()));

        assertTrue(controller.buildCoreConfigModules().getSuccess());
        SecurityModule firstSecurityModule = ModuleManager.getModule(SecurityModule.class);
        assertNotNull(firstSecurityModule);

        // a repeated bootstrap upserts a fresh env-derived instance over
        // the previously stored one instead of failing on the duplicate
        assertTrue(controller.buildCoreConfigModules().getSuccess());
        SecurityModule secondSecurityModule = ModuleManager.getModule(SecurityModule.class);

        assertNotNull(secondSecurityModule);
        assertNotSame(firstSecurityModule, secondSecurityModule);
        assertEquals(firstSecurityModule.SECURITY_TOKEN_SECRET_LENGTH_CHARS, secondSecurityModule.SECURITY_TOKEN_SECRET_LENGTH_CHARS);
        assertEquals(firstSecurityModule.SECURITY_TOKEN_ID_GENERATION_ATTEMPTS, secondSecurityModule.SECURITY_TOKEN_ID_GENERATION_ATTEMPTS);
    }

    @Test
    void failsCoreConfigModulesOnInvalidEnvironmentValue() {
        Map<String, String> values = fullValues();
        // below the builder minimum of 16 chars
        values.put("SECURITY_TOKEN_SECRET_LENGTH_CHARS", "8");

        ProcessingResult<Boolean> buildResult = new L1ModuleBuilderController(EnvironmentModule.of(values)).buildCoreConfigModules();

        assertFalse(buildResult.getSuccess());
    }

    @Test
    void coreDefaultPresetFallbackDoesNotRescueDirectBuilds() {
        Map<String, String> values = fullValues();
        // below the builder minimum of 16 chars — build() fails
        values.put("SECURITY_TOKEN_SECRET_LENGTH_CHARS", "8");
        // L0-only flag: parsed inside core's ModuleBuilderControllerModule,
        // which this direct builder.build() path never reaches — pins that
        // the fallback can never rescue the SDK's direct builds
        values.put("CORE_DEFAULT_PRESET_FALLBACK", "true");

        ProcessingResult<Boolean> buildResult = new L1ModuleBuilderController(EnvironmentModule.of(values)).buildCoreConfigModules();

        assertFalse(buildResult.getSuccess());
        assertNull(ModuleManager.getModule(SecurityModule.class));
    }
}
