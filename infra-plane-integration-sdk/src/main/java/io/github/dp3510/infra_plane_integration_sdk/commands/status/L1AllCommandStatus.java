package io.github.dp3510.infra_plane_integration_sdk.commands.status;
// java
// mvn
// core
import io.github.dp3510.core.interfaces.commands.LxNonInteractiveCommandInt;
import io.github.dp3510.core.terminal.available_commands.status.AllStatusCommand;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own

public class L1AllCommandStatus implements LxNonInteractiveCommandInt {
    @Override
    public void processing() {
        try {
            new AllStatusCommand().processing();
            new InfrastructureStatusCommand().processing();
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while processing [L1AllCommandStatus].", e);
        }
    }
}
