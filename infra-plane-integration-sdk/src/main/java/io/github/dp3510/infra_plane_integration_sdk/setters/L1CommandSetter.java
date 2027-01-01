package io.github.dp3510.infra_plane_integration_sdk.setters;
// java
// mvn
// core
import io.github.dp3510.core.core.LayerDescriptorRegistry;
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.terminal.TerminalModule;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.core.tools.debugging.ProcessingResult.LogStatus;
// own
import io.github.dp3510.infra_plane_integration_sdk.commands.status.*;
import io.github.dp3510.infra_plane_integration_sdk.commands.modules_secrets_management.*;
import io.github.dp3510.infra_plane_integration_sdk.commands.main.*;

public class L1CommandSetter {

    // layer id matches the package-derived id core's LayerOutput resolves
    // for io.github.dp3510.infra_plane_integration_sdk.* (underscores fold
    // to dashes); displayName is the $ help section label
    private static final LayerDescriptorRegistry.Descriptor IPI_LAYER_DESCRIPTOR =
        new LayerDescriptorRegistry.Descriptor("infra-plane-integration-sdk", "IPI-SDK", null);

    public void processing() {
        processingWithResult();
    }

    public ProcessingResult<Boolean> processingWithResult() {
        try {
            TerminalModule terminal = ModuleManager.getTerminal();

            if (terminal == null)
                return ProcessingResult.success(LogStatus.WARNING, "Terminal module is null. L1 terminal command registration was skipped.", false);

            registerLayerDescriptor();

            // main
            ProcessingResult<Boolean> mainCommandsResult = setMainCommands(terminal);

            if (mainCommandsResult == null || !mainCommandsResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to register L1 main commands.");

            // status
            ProcessingResult<Boolean> statusCommandsResult = setStatusCommands(terminal);

            if (statusCommandsResult == null || !statusCommandsResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to register L1 status commands.");

            // modules & secrets management
            ProcessingResult<Boolean> modulesCommandsResult = setModulesAndSecretsManagementCommands(terminal);

            if (modulesCommandsResult == null || !modulesCommandsResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to register L1 modules and secrets management commands.");

            return ProcessingResult.success(LogStatus.INFO, "L1 terminal commands were registered.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while setting L1 terminal commands.", e);
        }
    }

    private ProcessingResult<Boolean> setMainCommands(
        TerminalModule terminal
    ) {
        try {
            ProcessingResult<Boolean> helpCommandResult = terminal.replaceCommand("$ help", new L1HelpCommand());

            if (helpCommandResult == null || !helpCommandResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Failed to register the [$ help] command.");

            return ProcessingResult.success(LogStatus.INFO, "L1 main commands were registered.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while registering L1 main commands.", e);
        }
    }

    private ProcessingResult<Boolean> setStatusCommands(
        TerminalModule terminal
    ) {
        try {
            ProcessingResult<Boolean> allStatsCommandResult = terminal.replaceCommand("$ all-stats", new L1AllCommandStatus());

            if (allStatsCommandResult == null || !allStatsCommandResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Failed to register the [$ all-stats] command.");

            ProcessingResult<Boolean> infraStatsCommandResult = terminal.placeCommand("$ infra-stats", new InfrastructureStatusCommand());

            if (infraStatsCommandResult == null || !infraStatsCommandResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Failed to register the [$ infra-stats] command.");

            return ProcessingResult.success(LogStatus.INFO, "L1 status commands were registered.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while registering L1 status commands.", e);
        }
    }

    private ProcessingResult<Boolean> setModulesAndSecretsManagementCommands(
        TerminalModule terminal
    ) {
        try {
            ProcessingResult<Boolean> loadSecretsCommandResult = terminal.placeCommand("$ ld-infr-sec", new LoadInfrastructureSecretsCommand());

            if (loadSecretsCommandResult == null || !loadSecretsCommandResult.getSuccess())
                return ProcessingResult.error(LogStatus.ERROR, "Failed to register the [$ ld-infr-sec] command.");

            return ProcessingResult.success(LogStatus.INFO, "L1 modules and secrets management commands were registered.", true);
        }
        catch (Exception e) {
            return ProcessingResult.error(LogStatus.EXCEPTION, "Exception while registering L1 modules and secrets management commands.", e);
        }
    }

    // layer-descriptor registration (core layer-aware $ help contract):
    // resolve-first — an absent registry is created, seeded and latched.
    // A lost latch race re-resolves and upserts into the winner's registry
    // so concurrent SDK bootstraps cannot drop each other's descriptors.
    // Deliberately non-fatal: failures only degrade $ help display names
    // and layer styling to the generic package id
    private void registerLayerDescriptor() {
        try {
            LayerDescriptorRegistry registry = LayerDescriptorRegistry.resolve();

            if (registry == null) {
                LayerDescriptorRegistry seeded = new LayerDescriptorRegistry();

                ProcessingResult<Boolean> seedResult = seeded.register(IPI_LAYER_DESCRIPTOR);

                if (seedResult == null || !seedResult.getSuccess()) {
                    ProcessingResult.error(LogStatus.WARNING,
                        "Infra-plane SDK bootstrap could not seed the [infra-plane-integration-sdk] layer descriptor; layer styling falls back to built-in defaults."
                            + (seedResult != null && seedResult.getMessage() != null ? " Cause: " + seedResult.getMessage() : ""));
                    return;
                }

                if (ModuleManager.addAdditionalModule(
                    LayerDescriptorRegistry.ADDITIONAL_MODULE_KEY, seeded))
                    return;

                // lost a latch race — upsert into the registry the winner
                // latched instead of dropping this descriptor silently
                registry = LayerDescriptorRegistry.resolve();

                if (registry == null) {
                    ProcessingResult.error(LogStatus.WARNING,
                        "Infra-plane SDK bootstrap could not latch the [layer-output] LayerDescriptorRegistry; layer styling falls back to built-in defaults.");
                    return;
                }
            }

            ProcessingResult<Boolean> upsertResult = registry.register(IPI_LAYER_DESCRIPTOR);

            if (upsertResult == null || !upsertResult.getSuccess())
                ProcessingResult.error(LogStatus.WARNING,
                    "Infra-plane SDK bootstrap could not upsert the [infra-plane-integration-sdk] layer descriptor into the existing [layer-output] registry."
                        + (upsertResult != null && upsertResult.getMessage() != null ? " Cause: " + upsertResult.getMessage() : ""));
        }
        catch (Exception e) {
            ProcessingResult.error(LogStatus.EXCEPTION,
                "Exception while registering the infra-plane SDK layer descriptor.", e);
        }
    }
}
