package io.github.dp3510.infra_plane_integration_sdk;
// java
// mvn
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
// own
import io.github.dp3510.infra_plane_integration_sdk.commands.main.L1HelpCommand;
import io.github.dp3510.infra_plane_integration_sdk.setters.L1CommandSetter;

public class L1CommandSetterTest {

    @BeforeEach
    void setUp() {
        ModuleManager.resetForTests();
    }

    @Test
    void absentTerminalIsWarningSkippedWithoutFailure() {
        L1CommandSetter setter = new L1CommandSetter();
        ProcessingResult<Boolean> result = setter.processingWithResult();

        assertTrue(result.getSuccess());
        assertFalse(result.getData());
    }

    @Test
    void voidProcessingDelegatesWithoutThrowing() {
        L1CommandSetter setter = new L1CommandSetter();

        assertDoesNotThrow(() -> setter.processing());
    }

    @Test
    void helpCommandTextContainsCoreAndSdkSectionsWithoutRemovedAlias() {
        L1HelpCommand helpCommand = new L1HelpCommand();
        String commandText = helpCommand.fetchCommandText();

        assertNotNull(commandText);
        assertTrue(commandText.contains("=== CORE commands ==="));
        assertTrue(commandText.contains("[$ gc]"));
        assertTrue(commandText.contains("[$ prf-stats]"));
        assertTrue(commandText.contains("[$ exe-stats]"));
        assertTrue(commandText.contains("[$ exe-status]"));
        assertTrue(commandText.contains("[$ log-sessions]"));
        assertTrue(commandText.contains("INFRA-PLANE-INTEGRATION-SDK commands"));
        assertTrue(commandText.contains("outputs all modules, including infrastructure."));
        assertTrue(commandText.contains("[$ infra-stats]"));
        assertTrue(commandText.contains("[$ ld-infr-sec]"));
        assertFalse(commandText.contains("allsec-stats"));
    }
}
