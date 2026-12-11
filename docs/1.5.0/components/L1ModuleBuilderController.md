# L1ModuleBuilderController

`io.github.dp3510.infra_plane_integration_sdk.builders.L1ModuleBuilderController` — builds the L1 additional
modules:

- `InfrastructureConfigurationsBuilder.processing()` — on success the configuration is stored
  via `ModuleManager.addAdditionalModules("infrastructure-configurations", ...)`;
- registers `new ResponseHandler()` as `"infra-plane-response-parser"`.

A failed build leaves the additional module absent — consumers see `null` from
`ModuleManager.getAdditionalModules("infrastructure-configurations")`.
