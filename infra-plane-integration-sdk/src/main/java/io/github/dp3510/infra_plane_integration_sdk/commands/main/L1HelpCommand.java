package io.github.dp3510.infra_plane_integration_sdk.commands.main;
// java
// mvn
// core
import io.github.dp3510.core.terminal.available_commands.main.HelpCommand;
import io.github.dp3510.core.interfaces.commands.LxCommandInt;
import io.github.dp3510.core.terminal.invocation.TerminalCommandDocs;
import io.github.dp3510.core.terminal.invocation.TerminalCommandInvocation;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own

// "$ help" overlay for the infra-plane-integration-sdk layer. Since core
// 2.x the core HelpCommand listing is fully registry-driven and
// layer-grouped: every registered command — including this SDK's
// infra-stats / ld-infr-sec / all-stats — is resolved to its source
// layer from the command instance's class package and listed under its
// own "<LAYER> / <category>" table automatically. This class therefore
// delegates EVERYTHING to the core implementation: the frozen static
// SDK section it used to concatenate is gone (it duplicated rows and
// silently dropped commands registered after boot), and "$ help
// <command>" now renders single-command docs through the shared
// CommandDocsFormatterModule like every other layer.
public class L1HelpCommand implements LxCommandInt {

    private final HelpCommand delegate = new HelpCommand();

    public L1HelpCommand() {
    }

    @Override
    public ProcessingResult<Boolean> processing(
        TerminalCommandInvocation invocation
    ) {
        return this.delegate.processing(invocation);
    }

    // legacy seam kept for upper-layer help overlays: consumer L1/L2
    // HelpCommand classes concatenate this text with their own sections.
    // The listing is rendered lazily by the core HelpCommand against the
    // live terminal registry, so the text always reflects the current
    // registry — including this SDK's own commands under IPI-SDK.
    public String fetchCommandText() {
        return this.delegate.fetchCommandText();
    }

    @Override
    public TerminalCommandDocs fetchCommandDocs() {
        return this.delegate.fetchCommandDocs();
    }
}
