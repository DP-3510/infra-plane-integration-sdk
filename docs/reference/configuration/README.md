# Configuration

How an application configures `io.github.dp-3510:infra-plane-integration-sdk`
through environment variables, and which layer owns each variable.

## Layers

The SDK boots on top of core (`L0AppStarter` → core `CoreStarterModule` →
`L1AppStarter`). Environment variables are consumed at three points:

1. **Core bootstrap (L0)** — core builders parse core-owned variables when
   `MAIN_MODULE_CORE_AUTO_START=true`. The SDK adds no variables to this
   phase; the core-owned subset the SDK depends on is listed under
   [variables/core/](variables/core/).
2. **Infrastructure module build (L1, phase 2)** —
   `builders.env.modules.InfrastructureModuleBuilder` parses the eleven
   `infrastructure/` variables into `InfrastructureModule`, registered as the
   additional module `"infrastructure-module"`. All eleven are required and
   must be non-empty; any parse failure fails the whole build with
   `"Failed to build INFRASTRUCTURE_MODULE."`.
3. **Secret loading (L1, phase 2)** — `L1DataLoadController` runs
   `loadEnvSecrets()` (`InfrastructureSecretsEnvLoader`, skipped with an INFO
   success when `VAULT_USE=true`) and `loadRemoteSecrets()`
   (`VaultSecretsEnvLoader`, then `InfrastructureSecretsLoader`). Which
   `secrets/` variables are required depends on `VAULT_USE` and
   `IS_CONNECTED_TO_INFRASTRUCTURE` — see
   [variables/secrets/README.md](variables/secrets/README.md).

## Ownership split

| Group | Parsed by | Stored in | Index |
|-------|-----------|-----------|-------|
| `infrastructure/` (11 vars) | `InfrastructureModuleBuilder` | `InfrastructureModule` fields (`"infrastructure-module"`) | [variables/infrastructure/](variables/infrastructure/) |
| `secrets/` (4 vars) | `InfrastructureSecretsEnvLoader` / `VaultSecretsEnvLoader` / `InfrastructureSecretsLoader` | `LxSecretStoreInt` (`ModuleManager.getSecretManager()`) | [variables/secrets/](variables/secrets/) |
| `core/` (pointers) | core builders/loaders | core modules (`ClientsModule`, `ExecutionModule`, ...) | [variables/core/](variables/core/) |

## Runtime environment editing

Core keeps a runtime `LxEnvironmentInt` (`EnvironmentModule`) that starts from
the process environment; `$ env-edit` can override values at runtime, and the
SDK builders/loaders consume that same runtime environment through
`ModuleManager.getEnvironment()`. Core-owned variable semantics (redaction,
`$ env` / `$ env-var` inspection) are documented in the core repository — see
[variables/core/README.md](variables/core/README.md).

## Environment templates

Runnable `.env.example` templates covering the bootstrap, plain-HTTP,
Vault-secrets, Vault-mTLS, and remote-config/report scenarios live under
[expl/environment/](../../../expl/environment/).

## Related

- [variables/README.md](variables/README.md) — per-variable index
- [../README.md](../README.md) — reference area index
- [../../guides/](../../guides/) — consumer guides
- [../../operations/](../../operations/) — operator view of the same knobs

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
