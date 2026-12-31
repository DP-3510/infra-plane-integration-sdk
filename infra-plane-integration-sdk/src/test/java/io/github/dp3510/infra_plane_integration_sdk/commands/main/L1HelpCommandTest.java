package io.github.dp3510.infra_plane_integration_sdk.commands.main;
// java
// mvn
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.terminal.TerminalModule;
import io.github.dp3510.core.terminal.invocation.TerminalCommandInvocation;
// own
import io.github.dp3510.infra_plane_integration_sdk.setters.L1CommandSetter;

public class L1HelpCommandTest {

    @BeforeEach
    void setUp() {
        ModuleManager.resetForTests();

        // the delegated core listing is registry-driven: a live terminal
        // with the L1 commands registered is required for a meaningful
        // fetchCommandText()
        ModuleManager.setTerminal(new TerminalModule());
        new L1CommandSetter().processingWithResult();
    }

    @Test
    void commandTextListsSdkCommandsUnderIpiSdkLayer() {
        L1HelpCommand helpCommand = new L1HelpCommand();
        String commandText = helpCommand.fetchCommandText();

        assertNotNull(commandText);
        // layer-grouped output: CORE first, then the IPI-SDK section
        assertTrue(commandText.contains("=== CORE / "));
        assertTrue(commandText.contains("=== IPI-SDK / "));
        assertTrue(commandText.indexOf("=== CORE /") < commandText.indexOf("=== IPI-SDK /"),
            "CORE must be listed before IPI-SDK.");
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

        assertDoesNotThrow(() -> helpCommand.processing(TerminalCommandInvocation.EMPTY));
    }
}
