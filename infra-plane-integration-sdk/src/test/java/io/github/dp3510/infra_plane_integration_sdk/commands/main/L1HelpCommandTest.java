package io.github.dp3510.infra_plane_integration_sdk.commands.main;
// java
// mvn
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.core.LayerDescriptorRegistry;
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

        // mirror real bootstrap order: CoreStarterModule seeds the core
        // layer descriptor before any SDK setter runs — the $ help
        // listing resolves section display names from that registry
        LayerDescriptorRegistry coreSeed = new LayerDescriptorRegistry();
        coreSeed.register(new LayerDescriptorRegistry.Descriptor("core", "CORE", "cyan"));
        ModuleManager.addAdditionalModule(LayerDescriptorRegistry.ADDITIONAL_MODULE_KEY, coreSeed);

        new L1CommandSetter().processingWithResult();
    }

    @Test
    void commandTextListsSdkCommandsUnderIpiSdkLayer() {
        L1HelpCommand helpCommand = new L1HelpCommand();
        // layer titles are SGR-styled by default (TERMINAL_OUTPUT_
        // STYLING_ENABLED) — strip escapes before asserting on text
        String commandText = helpCommand.fetchCommandText()
            .replaceAll("\\u001B\\[[0-9;]*m", "");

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
