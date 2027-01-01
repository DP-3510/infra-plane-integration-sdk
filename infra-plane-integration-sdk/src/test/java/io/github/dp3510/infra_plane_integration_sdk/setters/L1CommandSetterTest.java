package io.github.dp3510.infra_plane_integration_sdk.setters;
// java
// mvn
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
// core
import io.github.dp3510.core.core.LayerDescriptorRegistry;
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
// own
import io.github.dp3510.infra_plane_integration_sdk.commands.main.L1HelpCommand;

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
    void helpCommandTextListsSdkCommandsUnderIpiSdkLayer() {
        // the L1 help overlay delegates to the core registry-driven,
        // layer-grouped listing: with a live terminal and the L1 commands
        // registered, this SDK's commands surface under IPI-SDK tables
        io.github.dp3510.core.core.ModuleManager.setTerminal(
            new io.github.dp3510.core.terminal.TerminalModule());

        // mirror real bootstrap order: CoreStarterModule seeds the core
        // layer descriptor before any SDK setter runs
        LayerDescriptorRegistry coreSeed = new LayerDescriptorRegistry();
        coreSeed.register(new LayerDescriptorRegistry.Descriptor("core", "CORE", "cyan"));
        ModuleManager.addAdditionalModule(LayerDescriptorRegistry.ADDITIONAL_MODULE_KEY, coreSeed);

        new L1CommandSetter().processingWithResult();

        L1HelpCommand helpCommand = new L1HelpCommand();
        // layer titles are SGR-styled by default — strip escapes before
        // asserting on text
        String commandText = helpCommand.fetchCommandText()
            .replaceAll("\\u001B\\[[0-9;]*m", "");

        assertNotNull(commandText);
        assertTrue(commandText.contains("=== IPI-SDK / "));
        assertTrue(commandText.contains("[$ infra-stats]"));
        assertTrue(commandText.contains("[$ ld-infr-sec]"));
        assertFalse(commandText.contains("allsec-stats"));
    }
}
