package infra_plane_integration_sdk.commands.status;
// java
// mvn
// core
import core.interfaces.LxNonInteractiveCommandInt;
import core.terminal.available_commands.status.AllStatusCommand;
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
// own

public class L1AllCommandStatus implements LxNonInteractiveCommandInt {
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
