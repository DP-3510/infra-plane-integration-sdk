package io.github.dp3510.infra_plane_integration_sdk.commands.status;
// java
import java.util.LinkedHashMap;
// mvn
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.Output;
import io.github.dp3510.core.interfaces.commands.LxCommandInt;
import io.github.dp3510.core.terminal.invocation.TerminalCommandInvocation;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule;

public class InfrastructureStatusCommand implements LxCommandInt {
    @Override
    public ProcessingResult<Boolean> processing(
        TerminalCommandInvocation invocation
    ) {
        processing();
        return ProcessingResult.success(LogStatus.INFO, "The terminal command was processed.", Boolean.TRUE);
    }

    public void processing() {
        try {
            InfrastructureModule infrastructureModule =
                (InfrastructureModule) ModuleManager.getAdditionalModules("infrastructure-module");

            if (infrastructureModule == null) {
                LinkedHashMap<String, Object> missingRows = new LinkedHashMap<>();
                missingRows.put("INFRASTRUCTURE_MODULE", Output.OutputStatus.MISSING);
                Output.printSection("Infrastructure module", missingRows);
                return;
            }

            LinkedHashMap<String, Object> moduleIntegrationRows = new LinkedHashMap<>();
            moduleIntegrationRows.put("INFRASTRUCTURE_MODULE", Output.OutputStatus.LOADED);
            moduleIntegrationRows.put("SERVICE", infrastructureModule.IS_SERVICE ? Output.OutputStatus.ACTIVE : Output.OutputStatus.DISABLED);
            moduleIntegrationRows.put("SERVER", infrastructureModule.IS_SERVER ? Output.OutputStatus.ACTIVE : Output.OutputStatus.DISABLED);
            moduleIntegrationRows.put("INFRASTRUCTURE_CONNECTION", infrastructureModule.IS_CONNECTED_TO_INFRASTRUCTURE ? Output.OutputStatus.ACTIVE : Output.OutputStatus.INACTIVE);
            moduleIntegrationRows.put("REMOTE_CONFIG", infrastructureModule.HAS_REMOTE_CONFIG ? Output.OutputStatus.ACTIVE : Output.OutputStatus.DISABLED);
            moduleIntegrationRows.put("REMOTE_SERVICE_REPORT", infrastructureModule.HAS_REMOTE_SERVICE_REPORT ? Output.OutputStatus.ACTIVE : Output.OutputStatus.DISABLED);

            LinkedHashMap<String, Object> roleRows = new LinkedHashMap<>();
            roleRows.put("IS_SERVICE", infrastructureModule.IS_SERVICE);
            roleRows.put("IS_SERVER", infrastructureModule.IS_SERVER);
            roleRows.put("IS_CONNECTED_TO_INFRASTRUCTURE", infrastructureModule.IS_CONNECTED_TO_INFRASTRUCTURE);

            LinkedHashMap<String, Object> connectionRows = new LinkedHashMap<>();
            connectionRows.put("INFRASTRUCTURE_SERVER_PROTOCOL", infrastructureModule.INFRASTRUCTURE_SERVER_PROTOCOL);
            connectionRows.put("INFRASTRUCTURE_SERVER_HOST", infrastructureModule.INFRASTRUCTURE_SERVER_HOST);
            connectionRows.put("INFRASTRUCTURE_SERVER_PORT", infrastructureModule.INFRASTRUCTURE_SERVER_PORT);
            connectionRows.put("INFRASTRUCTURE_SERVER_ADDR", infrastructureModule.INFRASTRUCTURE_SERVER_ADDR);

            LinkedHashMap<String, Object> remoteConfigRows = new LinkedHashMap<>();
            remoteConfigRows.put("HAS_REMOTE_CONFIG", infrastructureModule.HAS_REMOTE_CONFIG);
            remoteConfigRows.put("REMOTE_CONFIG_AUTO_LOAD", infrastructureModule.REMOTE_CONFIG_AUTO_LOAD);
            remoteConfigRows.put("REMOTE_CONFIG_NAME", infrastructureModule.REMOTE_CONFIG_NAME);

            LinkedHashMap<String, Object> remoteServiceReportRows = new LinkedHashMap<>();
            remoteServiceReportRows.put("HAS_REMOTE_SERVICE_REPORT", infrastructureModule.HAS_REMOTE_SERVICE_REPORT);
            remoteServiceReportRows.put("REMOTE_SERVICE_REPORT_NAME", infrastructureModule.REMOTE_SERVICE_REPORT_NAME);

            LinkedHashMap<String, Object> outputRows = new LinkedHashMap<>();
            outputRows.put("Module integration", moduleIntegrationRows);
            outputRows.put("Application role", roleRows);
            outputRows.put("Infrastructure connection", connectionRows);
            outputRows.put("Remote config", remoteConfigRows);
            outputRows.put("Remote service report", remoteServiceReportRows);

            Output.printSection("Infrastructure module", outputRows);
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while processing [InfrastructureStatusCommand].", e);
        }
    }
}
