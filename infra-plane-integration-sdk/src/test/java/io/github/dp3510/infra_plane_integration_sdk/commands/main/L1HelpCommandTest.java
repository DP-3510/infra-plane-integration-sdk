package io.github.dp3510.infra_plane_integration_sdk.commands.main;
// java
// mvn
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.core.ModuleManager;
// own

public class L1HelpCommandTest {

    @BeforeEach
    void setUp() {
        ModuleManager.resetForTests();
    }

    @Test
    void commandTextContainsSdkSectionAndRegisteredCommands() {
        L1HelpCommand helpCommand = new L1HelpCommand();
        String commandText = helpCommand.fetchCommandText();

        assertNotNull(commandText);
        assertTrue(commandText.contains("INFRA-PLANE-INTEGRATION-SDK commands"));
        assertTrue(commandText.contains("[$ infra-stats]"));
        assertTrue(commandText.contains("[$ ld-infr-sec]"));
    }

    @Test
    void commandTextDoesNotContainRemovedAlias() {
        L1HelpCommand helpCommand = new L1HelpCommand();
        String commandText = helpCommand.fetchCommandText();

        assertNotNull(commandText);
        assertFalse(commandText.contains("allsec-stats"));
    }

    @Test
    void processingPrintsCommandTextWithoutThrowing() {
        L1HelpCommand helpCommand = new L1HelpCommand();

        assertDoesNotThrow(() -> helpCommand.processing());
    }
}
