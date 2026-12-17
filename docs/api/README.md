# API Reference

Public surface of `io.github.dp-3510:infra-plane-integration-sdk`. This tree
documents the SDK's own classes — starters, controllers, modules, builders,
commands, tools, and request/response helpers — verified against the real
sources under
`infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/`.

> **Core contracts:** the SDK consumes core's `Lx*Int` interfaces
> (`LxAppStarterInt`, `LxSecretStoreInt`, `LxEnvironmentInt`, command and
> progress contracts, ...). Their canonical reference lives in the core
> repository's `docs/api/interfaces/` tree; the SDK's
> `api/interfaces.md` page is a pointer, not a copy.

## Pages

| Page | Covers |
|------|--------|
| [components/README.md](components/README.md) | Index of the component pages below |
| [components/L1AppStarter.md](components/L1AppStarter.md) | `main.L1AppStarter` — L1 bootstrap entry point |
| [components/L1ModuleBuilderController.md](components/L1ModuleBuilderController.md) | `builders.L1ModuleBuilderController` — L1 additional-module builder |
| [components/InfrastructureModule.md](components/InfrastructureModule.md) | `modules.InfrastructureModule` — infrastructure configuration snapshot |
| [components/InfrastructureModuleBuilder.md](components/InfrastructureModuleBuilder.md) | `builders.env.modules.InfrastructureModuleBuilder` — 11 infrastructure env vars |
| [components/EndPointModule.md](components/EndPointModule.md) | `modules.EndPointModule` — infra-plane endpoint constants |
| [components/L1DataLoadController.md](components/L1DataLoadController.md) | `loaders.L1DataLoadController` — secret-load orchestration |
| [components/L1CommandSetter.md](components/L1CommandSetter.md) | `setters.L1CommandSetter` — L1 terminal command registration |
| [components/Commands.md](components/Commands.md) | Command group: `L1HelpCommand`, `LoadInfrastructureSecretsCommand`, `InfrastructureStatusCommand`, `L1AllCommandStatus` |
| [components/SecretLoaders.md](components/SecretLoaders.md) | Secret-loader group: `BaseSecretsEnvLoader`, `InfrastructureSecretsEnvLoader`, `VaultSecretsEnvLoader`, `InfrastructureSecretsLoader` |
| [components/HttpClientsFallbackHandler.md](components/HttpClientsFallbackHandler.md) | `tools.network.HttpClientsFallbackHandler` — flag-gated HTTP client fallback |
| [components/InfraPlaneAdapter.md](components/InfraPlaneAdapter.md) | `tools.adapters.infra_plane.InfraPlaneAdapter` — infra-plane API facade |
| [components/RequestBuilders.md](components/RequestBuilders.md) | Request-builder group: `BaseRequestsBuilder`, `AnyDataRequestsBuilder`, `OwnedEntitesRequestsBuilder`, `AdditionlRequestsBuilder` |
| [components/RequestBodyValidator.md](components/RequestBodyValidator.md) | `tools.adapters.infra_plane.request_builders.RequestBodyValidator` |
| [components/ResponseHandler.md](components/ResponseHandler.md) | `tools.response_handlers.ResponseHandler` — response envelope parser |
| [components/DocumentsRecover.md](components/DocumentsRecover.md) | `tools.adapters.infra_plane.recovery.DocumentsRecover` — `_id` extraction |
| [interfaces.md](interfaces.md) | Pointer to core's `docs/api/interfaces/*` contract groups the SDK relies on |

Every public class in `src/main` is covered by a page or a group page
(`Commands.md`, `SecretLoaders.md`, `RequestBuilders.md`).

## How to read these pages

- **Contract** blocks list real method signatures copied from source — never
  guessed.
- **Usage** examples are compile-shaped against the real signatures and may
  elide unrelated boilerplate.
- Every public class in `src/main` gets a components page or is covered by a
  group page.

## Related

- [README.md](../README.md) — documentation index and information architecture
- [MIGRATION_MAP.md](../MIGRATION_MAP.md) — frozen `docs/2.0.0/components/`
  → `api/components/` mapping
- [DOCUMENTATION_STANDARDS.md](../DOCUMENTATION_STANDARDS.md) — doc rules

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
