package your.service;
// java
// mvn
import tools.jackson.databind.JsonNode;
// core
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.interfaces.lifecycle.LxAppStarterInt;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// sdk
import io.github.dp3510.infra_plane_integration_sdk.main.L1AppStarter;
import io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.InfraPlaneAdapter;
// own

/**
 * Copy-and-adapt wiring example for an L2 service consuming
 * io.github.dp-3510:infra-plane-integration-sdk.
 *
 * The SDK ships no L2 starter: the consuming service implements core's
 * LxAppStarterInt, starts the L1 layer through L1AppStarter, and then uses the
 * shared modules L1 registered in ModuleManager. This file is documentation,
 * not compiled example code; adapt package, class name, and service logic.
 */
public class L2ServiceWiringExample implements LxAppStarterInt {

    private InfraPlaneAdapter infraPlaneAdapter;

    @Override
    public void processing() {
        // L0 + L1 bootstrap: CoreStarterModule, InfrastructureModule,
        // terminal commands, environment and remote secrets, and the
        // "infra-plane-adapter" registration all happen inside L1AppStarter.
        ProcessingResult<Boolean> l1StartResult = new L1AppStarter().processingWithResult();

        if (l1StartResult == null || !l1StartResult.getSuccess())
            return; // L1 already logged the failure; the L2 layer must not continue.

        // L1 registered the adapter under this documented module key.
        Object registeredAdapter = ModuleManager.getAdditionalModules("infra-plane-adapter");

        if (!(registeredAdapter instanceof InfraPlaneAdapter)) {
            ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, [infra-plane-adapter] was not registered by the L1 layer.");
            return;
        }

        this.infraPlaneAdapter = (InfraPlaneAdapter) registeredAdapter;

        runServiceLogic();
    }

    private void runServiceLogic() {
        try {
            // Owned-entity call: uses REMOTE_CONFIG_NAME from the
            // InfrastructureModule built from the IS_*/INFRASTRUCTURE_SERVER_*/
            // HAS_REMOTE_CONFIG environment variables.
            ProcessingResult<JsonNode> ownedConfigResult = this.infraPlaneAdapter.fetchOwnedConfigById();

            if (ownedConfigResult == null || !ownedConfigResult.getSuccess()) {
                ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to fetch the owned remote config.");
                return;
            }

            // Universal data call: document bodies and ids are Jackson 3
            // JsonNode values (tools.jackson.databind), aligned with core.
            JsonNode documentId = ModuleManager.getObjectMapper().readTree("\"example-document-id\"");
            JsonNode reportContent = ModuleManager.getObjectMapper().readTree("{\"status\":\"ok\"}");

            ProcessingResult<JsonNode> reportResult =
                this.infraPlaneAdapter.replaceOwnedReportContentById(reportContent);

            if (reportResult == null || !reportResult.getSuccess())
                ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to replace the owned service report content.");

            ProcessingResult<JsonNode> documentResult =
                this.infraPlaneAdapter.existDocById(documentId, "example-database", "example-collection");

            if (documentResult == null || !documentResult.getSuccess())
                ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to check document existence.");
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while running L2 service logic.", e);
        }
    }
}
