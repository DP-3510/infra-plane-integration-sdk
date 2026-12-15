# Components

Class-by-class reference for SDK `2.0.0-beta-01-SNAPSHOT` (the `docs/2.0.0` tree documents the
unreleased `2.0.0` line).

| Component | Package | Role |
|-----------|---------|------|
| [L1AppStarter](L1AppStarter.md) | `...sdk.main` | L1 entry point — starts core, then the SDK layer |
| [L1ModuleBuilderController](L1ModuleBuilderController.md) | `...sdk.builders` | Builds the infrastructure module |
| [L1CommandSetter](L1CommandSetter.md) | `...sdk.setters` | Registers the L1 terminal commands |
| [L1DataLoadController](L1DataLoadController.md) | `...sdk.loaders` | Orchestrates infrastructure secret loading |
| [InfrastructureModule](InfrastructureModule.md) | `...sdk.modules` | The L1 infrastructure module |
| [EndPointModule](EndPointModule.md) | `...sdk.modules` | Static infra-plane REST end point constants |
| [InfraPlaneAdapter](InfraPlaneAdapter.md) | `...sdk.tools.infra_plane.main` | Facade over the infra-plane API |
| [Request builders](RequestBuilders.md) | `...sdk.tools.infra_plane.request_builders` | `HttpRequest` builders for all end points |
| [RequestBodyValidator](RequestBodyValidator.md) | `...sdk.tools.infra_plane.request_builders` | Null/empty check for request bodies |
| [DocumentsRecover](DocumentsRecover.md) | `...sdk.tools.infra_plane.recovery` | Extracts document ids from request bodies |
| [ResponseHandler](ResponseHandler.md) | `...sdk.tools.response_handlers` | Parses infra-plane responses into `ProcessingResult` |

## How they fit together

```
L1AppStarter
   ├─► CoreStarterModule (L0)
   ├─► TerminalProgressRunnerModule ──► six-step "l1-bootstrap" progress (after L0 finishes)
   ├─► L1ModuleBuilderController ──► InfrastructureModuleBuilder ──► ModuleManager
   ├─► L1CommandSetter ──► TerminalModule (replaces $ help / $ all-stats, adds L1 commands)
   ├─► L1DataLoadController ──► InfrastructureSecretsEnvLoader / VaultSecretsEnvLoader /
   │                             InfrastructureSecretsLoader ──► LxSecretStoreInt
   └─► ModuleManager.addAdditionalModule("infra-plane-adapter", InfraPlaneAdapter)

InfraPlaneAdapter ──► request builders ──► NetworkRequestSenderModule (core) ──► infra-plane
        │                                                            │
        └──► ResponseHandler ◄──────────── response ◄────────────────┘
```
