package io.github.dp3510.infra_plane_integration_sdk.commands.status;
// java
// mvn
// core
import io.github.dp3510.core.terminal.available_commands.status.AllStatusCommand;
import io.github.dp3510.core.interfaces.commands.LxCommandInt;
import io.github.dp3510.core.terminal.invocation.TerminalCommandInvocation;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own

public class L1AllCommandStatus implements LxCommandInt {
    @Override
    public ProcessingResult<Boolean> processing(
        TerminalCommandInvocation invocation
    ) {
        processing();
        return ProcessingResult.success(LogStatus.INFO, "The terminal command was processed.", Boolean.TRUE);
    }

    public void processing() {
        try {
            new AllStatusCommand().processing(TerminalCommandInvocation.EMPTY);
            new InfrastructureStatusCommand().processing();
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while processing [L1AllCommandStatus].", e);
        }
    }
}
