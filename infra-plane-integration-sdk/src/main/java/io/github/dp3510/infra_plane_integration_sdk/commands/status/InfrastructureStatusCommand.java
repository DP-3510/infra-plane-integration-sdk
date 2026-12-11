package io.github.dp3510.infra_plane_integration_sdk.commands.status;
// java
import java.util.LinkedHashMap;
// mvn
// core
import io.github.dp3510.core.interfaces.LxNonInteractiveCommandInt;
import io.github.dp3510.core.main.ModuleManager;
import io.github.dp3510.core.tools.Output;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.configs.InfrastructureConfigurations;

public class InfrastructureStatusCommand implements LxNonInteractiveCommandInt {
    @Override
    public void processing() {
        try {
            InfrastructureConfigurations infrastructureConfigurations =
            (InfrastructureConfigurations) ModuleManager.getAdditionalModules("infrastructure-configurations");

            if (infrastructureConfigurations == null) {
                LinkedHashMap<String, Object> missingRows = new LinkedHashMap<>();
                missingRows.put("INFRASTRUCTURE_CONFIGURATIONS", Output.OutputStatus.MISSING);
                Output.printSection("Infrastructure configurations", missingRows);
                return;
            }

            LinkedHashMap<String, Object> moduleIntegrationRows = new LinkedHashMap<>();
            moduleIntegrationRows.put("INFRASTRUCTURE_CONFIGURATIONS", Output.OutputStatus.LOADED);
            moduleIntegrationRows.put("SERVICE", infrastructureConfigurations.IS_SERVICE ? Output.OutputStatus.ACTIVE : Output.OutputStatus.DISABLED);
            moduleIntegrationRows.put("SERVER", infrastructureConfigurations.IS_SERVER ? Output.OutputStatus.ACTIVE : Output.OutputStatus.DISABLED);
            moduleIntegrationRows.put("INFRASTRUCTURE_CONNECTION", infrastructureConfigurations.IS_CONNECTED_TO_INFRASTRUCTURE ? Output.OutputStatus.ACTIVE : Output.OutputStatus.INACTIVE);
            moduleIntegrationRows.put("REMOTE_CONFIG", infrastructureConfigurations.HAS_REMOTE_CONFIG ? Output.OutputStatus.ACTIVE : Output.OutputStatus.DISABLED);
            moduleIntegrationRows.put("REMOTE_SERVICE_REPORT", infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT ? Output.OutputStatus.ACTIVE : Output.OutputStatus.DISABLED);

            LinkedHashMap<String, Object> roleRows = new LinkedHashMap<>();
            roleRows.put("IS_SERVICE", infrastructureConfigurations.IS_SERVICE);
            roleRows.put("IS_SERVER", infrastructureConfigurations.IS_SERVER);
            roleRows.put("IS_CONNECTED_TO_INFRASTRUCTURE", infrastructureConfigurations.IS_CONNECTED_TO_INFRASTRUCTURE);

            LinkedHashMap<String, Object> connectionRows = new LinkedHashMap<>();
            connectionRows.put("INFRASTRUCTURE_SERVER_PROTOCOL", infrastructureConfigurations.INFRASTRUCTURE_SERVER_PROTOCOL);
            connectionRows.put("INFRASTRUCTURE_SERVER_HOST", infrastructureConfigurations.INFRASTRUCTURE_SERVER_HOST);
            connectionRows.put("INFRASTRUCTURE_SERVER_PORT", infrastructureConfigurations.INFRASTRUCTURE_SERVER_PORT);
            connectionRows.put("INFRASTRUCTURE_SERVER_ADDR", infrastructureConfigurations.INFRASTRUCTURE_SERVER_ADDR);

            LinkedHashMap<String, Object> remoteConfigRows = new LinkedHashMap<>();
            remoteConfigRows.put("HAS_REMOTE_CONFIG", infrastructureConfigurations.HAS_REMOTE_CONFIG);
            remoteConfigRows.put("REMOTE_CONFIG_AUTO_LOAD", infrastructureConfigurations.REMOTE_CONFIG_AUTO_LOAD);
            remoteConfigRows.put("REMOTE_CONFIG_NAME", infrastructureConfigurations.REMOTE_CONFIG_NAME);

            LinkedHashMap<String, Object> remoteServiceReportRows = new LinkedHashMap<>();
            remoteServiceReportRows.put("HAS_REMOTE_SERVICE_REPORT", infrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT);
            remoteServiceReportRows.put("REMOTE_SERVICE_REPORT_NAME", infrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME);

            LinkedHashMap<String, Object> outputRows = new LinkedHashMap<>();
            outputRows.put("Module integration", moduleIntegrationRows);
            outputRows.put("Application role", roleRows);
            outputRows.put("Infrastructure connection", connectionRows);
            outputRows.put("Remote config", remoteConfigRows);
            outputRows.put("Remote service report", remoteServiceReportRows);

            Output.printSection("Infrastructure configurations", outputRows);
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while processing [InfrastructureStatusCommand].", e);
        }
    }
}
