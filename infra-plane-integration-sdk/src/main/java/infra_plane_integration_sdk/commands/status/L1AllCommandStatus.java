package infra_plane_integration_sdk.commands.status;
// java
// mvn
// core
import core.interfaces.LxCommandInt;
import core.terminal.available_commands.status.AllStatusCommand;
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
// own

public class L1AllCommandStatus implements LxCommandInt {
    public void processing() {
        try {
            new AllStatusCommand().processing();
            new InfrastructureStatusCommand().processing();
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while trying to processing [L1AllCommandStatus]", e);
        }
    }
}
