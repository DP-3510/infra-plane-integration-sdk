package infra_plane_integration_sdk.commands.status;
// java
// mvn
// core
import core.interfaces.LxCommandInt;
import core.terminal.available_commands.status.AllStatusCommand;
// own

public class L1AllCommandStatus implements LxCommandInt {
    public void processing() {
        new AllStatusCommand().processing();

        new InfrastructureStatusCommand().processing();
        new EndPointStatusCommand().processing();
    }
}
