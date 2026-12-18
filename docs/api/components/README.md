# API components

Class-by-class reference for the SDK's public surface under
`infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/`.
Every public class in `src/main` has a page here or is covered by a group
page (marked **group**).

## Bootstrap and modules

| Page | Classes | Role |
|------|---------|------|
| [L1AppStarter.md](L1AppStarter.md) | `main.L1AppStarter` | L1 entry point — starts core, then the SDK layer |
| [L1ModuleBuilderController.md](L1ModuleBuilderController.md) | `builders.L1ModuleBuilderController` | Wires the core config modules (`SecurityModule`/`ProgressModule`/`ExecutionModule`), builds `InfrastructureModule`, registers `"infra-plane-response-parser"` |
| [InfrastructureModule.md](InfrastructureModule.md) | `modules.InfrastructureModule` | The L1 infrastructure module (final fields, `ARE_SET`) |
| [InfrastructureModuleBuilder.md](InfrastructureModuleBuilder.md) | `builders.env.modules.InfrastructureModuleBuilder` | Parses the 11 infrastructure env vars into `InfrastructureModule` |
| [EndPointModule.md](EndPointModule.md) | `modules.EndPointModule` | Static infra-plane REST endpoint constants |
| [L1DataLoadController.md](L1DataLoadController.md) | `loaders.L1DataLoadController` | Orchestrates environment and remote secret loading |

## Terminal commands

| Page | Classes | Role |
|------|---------|------|
| [L1CommandSetter.md](L1CommandSetter.md) | `setters.L1CommandSetter` | Registers/replaces the L1 terminal commands |
| [Commands.md](Commands.md) | `commands.main.L1HelpCommand`, `commands.modules_secrets_management.LoadInfrastructureSecretsCommand`, `commands.status.InfrastructureStatusCommand`, `commands.status.L1AllCommandStatus` (**group**) | The four L1 command classes |

## Secrets

| Page | Classes | Role |
|------|---------|------|
| [SecretLoaders.md](SecretLoaders.md) | `loaders.env.secrets.BaseSecretsEnvLoader`, `InfrastructureSecretsEnvLoader`, `VaultSecretsEnvLoader`, `loaders.remote.secrets.InfrastructureSecretsLoader` (**group**) | Environment and Vault secret loading into `LxSecretStoreInt` |

## HTTP and infra-plane tools

| Page | Classes | Role |
|------|---------|------|
| [HttpClientsFallbackHandler.md](HttpClientsFallbackHandler.md) | `tools.network.HttpClientsFallbackHandler` | Flag-gated HTTP client fallback (custom → default → trust-all opt-in) |
| [InfraPlaneAdapter.md](InfraPlaneAdapter.md) | `tools.adapters.infra_plane.InfraPlaneAdapter` | Facade over the infra-plane REST API |
| [RequestBuilders.md](RequestBuilders.md) | `tools.adapters.infra_plane.request_builders.BaseRequestsBuilder`, `AnyDataRequestsBuilder`, `OwnedEntitesRequestsBuilder`, `AdditionlRequestsBuilder` (**group**) | `HttpRequest` builders for all endpoints |
| [RequestBodyValidator.md](RequestBodyValidator.md) | `tools.adapters.infra_plane.request_builders.RequestBodyValidator` | Null/empty guard for request bodies |
| [ResponseHandler.md](ResponseHandler.md) | `tools.response_handlers.ResponseHandler` | Parses infra-plane responses into `ProcessingResult` |
| [DocumentsRecover.md](DocumentsRecover.md) | `tools.adapters.infra_plane.recovery.DocumentsRecover` | Extracts document `_id`s from request bodies |

## How they fit together

```text
L1AppStarter
   ├─► CoreStarterModule (L0)
   ├─► TerminalProgressRunnerModule ──► seven-step "l1-bootstrap" progress
   ├─► L1ModuleBuilderController ──► core config modules (Security/Progress/Execution)
   │                                ──► InfrastructureModuleBuilder ──► ModuleManager
   ├─► L1CommandSetter ──► TerminalModule (replaces $ help / $ all-stats, adds L1 commands)
   ├─► L1DataLoadController ──► InfrastructureSecretsEnvLoader / VaultSecretsEnvLoader /
   │                             InfrastructureSecretsLoader ──► LxSecretStoreInt
   └─► ModuleManager.addAdditionalModule("infra-plane-adapter", InfraPlaneAdapter)

InfraPlaneAdapter ──► request builders ──► HttpClientsFallbackHandler ──► NetworkRequestSenderModule (core)
        │                                                                    │
        └──► ResponseHandler ◄──────────── response ◄────────────────────────┘
```

## Related

- [README.md](../README.md) — API index
- [interfaces.md](../interfaces.md) — pointer to core's `Lx*Int` contract reference
- [MIGRATION_MAP.md](../../MIGRATION_MAP.md) — frozen `docs/2.0.0/components/` → `api/components/` mapping
- [DOCUMENTATION_STANDARDS.md](../../DOCUMENTATION_STANDARDS.md) — doc rules

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
