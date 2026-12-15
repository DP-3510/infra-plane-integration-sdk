package io.github.dp3510.infra_plane_integration_sdk;
// java
// mvn
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.terminal.TerminalModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
// own
import io.github.dp3510.infra_plane_integration_sdk.setters.L1CommandSetter;

public class L1CommandSetterTest {

    private TerminalModule previousTerminal;

    @AfterEach
    void tearDown() {
        ModuleManager.setTerminal(this.previousTerminal);
    }

    @Test
    void absentTerminalIsWarningSkippedWithoutFailure() {
        this.previousTerminal = ModuleManager.getTerminal();
        ModuleManager.setTerminal(null);

        L1CommandSetter setter = new L1CommandSetter();
        ProcessingResult<Boolean> result = setter.processingWithResult();

        assertTrue(result.getSuccess());
        assertFalse(result.getData());
    }

    @Test
    void voidProcessingDelegatesWithoutThrowing() {
        this.previousTerminal = ModuleManager.getTerminal();
        ModuleManager.setTerminal(null);

        L1CommandSetter setter = new L1CommandSetter();

        assertDoesNotThrow(() -> setter.processing());
    }
}
