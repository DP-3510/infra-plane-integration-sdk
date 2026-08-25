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

public class L1AppStarter implements LxAppStarterInt {
    
    public void processing() {
        ProcessingResult result;
        try {
            CoreStarter coreStarter = new CoreStarter();
            coreStarter.processing();

            result = ProcessingResult.success(LogStatus.INFO, "<==================== L1 INFRA-PLANE-INTEGRATION-SDK STARTED ====================>");
                if (!ModuleManager.getDebuggingConfigurations().INFO_OUT_PUT) System.out.println(result.getLog());

            if (ModuleManager.getMainConfigurations().CORE_AUTO_START) {
                L1ModuleBuilderController l1ModuleBuilderController = new L1ModuleBuilderController();
                L1DataLoadController l1DataLoadController = new L1DataLoadController();
                L1CommandSetter l1CommandSetter = new L1CommandSetter();
                
                l1ModuleBuilderController.buildAdditionalConfigModules();
                l1DataLoadController.loadEnvSecrets();
                l1DataLoadController.loadRemoteSecrets();

                l1CommandSetter.processing();
                ProcessingResult.success(LogStatus.WARNING, "<==================== L1 INFRA-PLANE-INTEGRATION-SDK LAYER LOGS ENDS HERE ====================>");
            }
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION, "Exception while starting L1AppStarter.", e);
        }
    }
}
