# Core interface contracts the SDK relies on

The SDK does not define its own `Lx*Int` contracts — it **implements** and
**consumes** core's. The canonical reference for every contract lives in the
core repository's `docs/api/interfaces/` tree; this page is a pointer, not a
copy. Contract signatures below were verified against the SDK's imports under
`infra-plane-integration-sdk/src/main/java`.

## Contract groups used by `src/main`

| Core page (in `DP-3510/core`) | Package | SDK usage |
|-------------------------------|---------|-----------|
| [lifecycle.md](https://github.com/DP-3510/core/blob/main/docs/api/interfaces/lifecycle.md) | `interfaces.lifecycle` | `L1AppStarter implements LxAppStarterInt` |
| [environment.md](https://github.com/DP-3510/core/blob/main/docs/api/interfaces/environment.md) | `interfaces.environment` | `LxEnvironmentInt` (builders, controllers, loaders) and `LxSecretStoreInt` (secret loaders, `InfraPlaneAdapter`, request builders) |
| [progress.md](https://github.com/DP-3510/core/blob/main/docs/api/interfaces/progress.md) | `interfaces.progress` | `LxProgressControllerInt`, `LxProgressSessionInt`, `LxProgressTaskInt` — the six-step `l1-bootstrap` session in `L1AppStarter` |
| [commands.md](https://github.com/DP-3510/core/blob/main/docs/api/interfaces/commands.md) | `interfaces.commands` | `L1HelpCommand`, `InfrastructureStatusCommand`, `L1AllCommandStatus` implement `LxNonInteractiveCommandInt`; `LoadInfrastructureSecretsCommand` implements `LxCommandInt` |
| [logging.md](https://github.com/DP-3510/core/blob/main/docs/api/interfaces/logging.md) | `interfaces.logging` | `LxLogSinkInt` consumed by tests for log capture (not used by `src/main`) |

## Contract groups the SDK does not use

The remaining core groups — `modules`, `terminal`, `network`,
`configuration`, `execution`, `performance`, `registry` — are not imported by
SDK `src/main` classes. `ProcessingResult`/`LogStatus`, `Output`,
`ModuleManager`, and the HTTP/Vault adapter modules the SDK calls are concrete
core classes, not interfaces; their reference lives in core's
`docs/api/components/` and `docs/api/README.md` trees.

## Package-move note

Core split the flat `io.github.dp3510.core.interfaces` package into role
subpackages (lifecycle, environment, progress, commands, logging, execution,
configuration, performance, modules, network, registry, terminal). There are
**no forwarding stubs**: consumers on an older core line must rewrite their
`interfaces.*` imports when upgrading — see
[MIGRATION_MAP.md](../MIGRATION_MAP.md).

## Related

- [README.md](README.md) — SDK API index
- [components/README.md](components/README.md) — SDK component pages
- [MIGRATION_MAP.md](../MIGRATION_MAP.md) — interfaces-split migration note

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
