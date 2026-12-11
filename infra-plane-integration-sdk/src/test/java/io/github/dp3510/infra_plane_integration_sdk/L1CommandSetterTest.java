package io.github.dp3510.infra_plane_integration_sdk;
// java
// mvn
// core
import io.github.dp3510.core.main.ModuleManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
// own
import io.github.dp3510.infra_plane_integration_sdk.setters.L1CommandSetter;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class L1CommandSetterTest {

    @Test
    void absentTerminalIsWarningSkippedWithoutFailure() {
        ModuleManager.setTerminal(null);

        L1CommandSetter setter = new L1CommandSetter();
        ProcessingResult<Boolean> result = setter.processingWithResult();

        assertTrue(result.getSuccess());
        assertFalse(result.getData());
    }

    @Test
    void voidProcessingDelegatesWithoutThrowing() {
        ModuleManager.setTerminal(null);

        L1CommandSetter setter = new L1CommandSetter();

        assertDoesNotThrow(() -> setter.processing());
    }
}
