package io.github.dp3510.infra_plane_integration_sdk.commands.modules_secrets_management;
// java
// mvn
// core
import io.github.dp3510.core.interfaces.commands.LxCommandInt;
import io.github.dp3510.core.terminal.invocation.TerminalCommandInvocation;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// sdk
// own
import io.github.dp3510.infra_plane_integration_sdk.loaders.L1DataLoadController;

public class LoadInfrastructureSecretsCommand implements LxCommandInt {

    @Override
    public ProcessingResult<Boolean> processing(
        TerminalCommandInvocation invocation
    ) {
        processing();
        return ProcessingResult.success(LogStatus.INFO, "The terminal command was processed.", Boolean.TRUE);
    }

    @Override
    public boolean fetchInteractiveInput() {
        return true;
    }

    public void processing() {
        try {
            L1DataLoadController dataLoadController = new L1DataLoadController();

            ProcessingResult<Boolean> envSecretsResult = dataLoadController.loadEnvSecrets();
            ProcessingResult<Boolean> remoteSecretsResult = dataLoadController.loadRemoteSecrets();

            boolean loadingFailed =
                envSecretsResult == null ||
                !envSecretsResult.getSuccess() ||

                remoteSecretsResult == null ||
                !remoteSecretsResult.getSuccess();

            if (loadingFailed)
                ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, infrastructure secrets loading failed.");
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while processing [LoadInfrastructureSecretsCommand].", e);
        }
    }

}
