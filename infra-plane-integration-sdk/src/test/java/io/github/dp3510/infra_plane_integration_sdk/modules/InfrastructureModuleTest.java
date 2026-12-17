package io.github.dp3510.infra_plane_integration_sdk.modules;
// java
// mvn
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
// own

public class InfrastructureModuleTest {

    @Test
    void noArgConstructorSetsSecureDefaults() {
        InfrastructureModule module = new InfrastructureModule();

        assertFalse(module.IS_SERVICE);
        assertFalse(module.IS_SERVER);
        assertFalse(module.IS_CONNECTED_TO_INFRASTRUCTURE);

        assertEquals("not-set", module.INFRASTRUCTURE_SERVER_PROTOCOL);
        assertEquals("not-set", module.INFRASTRUCTURE_SERVER_HOST);
        assertEquals(0, module.INFRASTRUCTURE_SERVER_PORT);
        assertEquals("not-set://not-set:0", module.INFRASTRUCTURE_SERVER_ADDR);

        assertFalse(module.HAS_REMOTE_CONFIG);
        assertEquals("not-set", module.REMOTE_CONFIG_NAME);
        assertFalse(module.REMOTE_CONFIG_AUTO_LOAD);

        assertFalse(module.HAS_REMOTE_SERVICE_REPORT);
        assertEquals("not-set", module.REMOTE_SERVICE_REPORT_NAME);

        assertFalse(module.ARE_SET);
    }

    @Test
    void fullConstructorSetsAllFields() {
        InfrastructureModule module = new InfrastructureModule(
            true,
            true,
            true,
            "https",
            "infra.example.com",
            8443,
            true,
            "sdk-config",
            true,
            true,
            "sdk-report"
        );

        assertTrue(module.IS_SERVICE);
        assertTrue(module.IS_SERVER);
        assertTrue(module.IS_CONNECTED_TO_INFRASTRUCTURE);

        assertEquals("https", module.INFRASTRUCTURE_SERVER_PROTOCOL);
        assertEquals("infra.example.com", module.INFRASTRUCTURE_SERVER_HOST);
        assertEquals(8443, module.INFRASTRUCTURE_SERVER_PORT);
        assertEquals("https://infra.example.com:8443", module.INFRASTRUCTURE_SERVER_ADDR);

        assertTrue(module.HAS_REMOTE_CONFIG);
        assertEquals("sdk-config", module.REMOTE_CONFIG_NAME);
        assertTrue(module.REMOTE_CONFIG_AUTO_LOAD);

        assertTrue(module.HAS_REMOTE_SERVICE_REPORT);
        assertEquals("sdk-report", module.REMOTE_SERVICE_REPORT_NAME);

        assertTrue(module.ARE_SET);
    }

    @Test
    void serverAddrIsComposedFromProtocolHostAndPort() {
        InfrastructureModule module = new InfrastructureModule(
            false,
            false,
            false,
            "http",
            "localhost",
            8080,
            false,
            "not-set",
            false,
            false,
            "not-set"
        );

        assertEquals("http://localhost:8080", module.INFRASTRUCTURE_SERVER_ADDR);
    }
}
