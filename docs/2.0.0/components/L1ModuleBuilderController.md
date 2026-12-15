# L1ModuleBuilderController

`io.github.dp3510.infra_plane_integration_sdk.builders.L1ModuleBuilderController` — builds the L1 additional
modules:

- `InfrastructureModuleBuilder.processing()` — on success the module is stored
  via `ModuleManager.addAdditionalModule("infrastructure-module", ...)`;
- registers `new ResponseHandler()` as `"infra-plane-response-parser"`.

A failed build leaves the additional module absent — consumers see `null` from
`ModuleManager.getAdditionalModules("infrastructure-module")`.
