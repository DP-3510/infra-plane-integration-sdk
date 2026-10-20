package infra_plane_integration_sdk.main;
// java
// mvn
// core
import core.tools.debugging.ProcessingResult;
import core.tools.debugging.ProcessingResult.LogStatus;
import core.interfaces.LxAppStarterInt;
import core.main.CoreStarter;
import core.main.ModuleManager;
// own
import infra_plane_integration_sdk.builders.L1ModuleBuilderController;
import infra_plane_integration_sdk.loaders.L1DataLoadController;
import infra_plane_integration_sdk.setters.L1CommandSetter;
import infra_plane_integration_sdk.tools.infra_plane.main.InfraPlaneAdapter;

public class L1AppStarter implements LxAppStarterInt {
    
    public void processing() {
        try {
            CoreStarter coreStarter = new CoreStarter();
            coreStarter.processing();

            ProcessingResult.success(LogStatus.MESSAGE, "<=== L1 INFRA-PLANE-INTEGRATION-SDK STARTED ===>");

            if (ModuleManager.getMainConfigurations().CORE_AUTO_START) {
                new L1ModuleBuilderController().buildAdditionalConfigModules();
                new L1CommandSetter().processing();
                
                ModuleManager.addAdditionalModules("infra-plane-adapter", new InfraPlaneAdapter());

                L1DataLoadController l1DataLoadController = new L1DataLoadController();
                l1DataLoadController.loadEnvSecrets();
                l1DataLoadController.loadRemoteSecrets();

                ProcessingResult.success(LogStatus.MESSAGE, "<=== L1 INFRA-PLANE-INTEGRATION-SDK LAYER LOGS ENDS HERE ===>");
            }
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while starting L1AppStarter.", e);
        }
    }
}
