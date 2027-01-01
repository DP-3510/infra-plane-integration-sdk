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
| [variables.md](https://github.com/DP-3510/core/blob/main/docs/api/interfaces/variables.md) | `interfaces.variables` | `LxVariablesInt` (builders, controllers, loaders) |
| [secrets.md](https://github.com/DP-3510/core/blob/main/docs/api/interfaces/secrets.md) | `interfaces.secrets` | `LxSecretStoreInt` (secret loaders, `InfraPlaneAdapter`, request builders) |
| [progress.md](https://github.com/DP-3510/core/blob/main/docs/api/interfaces/progress.md) | `interfaces.progress` | `LxProgressControllerInt`, `LxProgressSessionInt`, `LxProgressTaskInt` — the seven-step `l1-bootstrap` session in `L1AppStarter` |
| [commands.md](https://github.com/DP-3510/core/blob/main/docs/api/interfaces/commands.md) | `interfaces.commands` | `L1HelpCommand`, `InfrastructureStatusCommand`, `L1AllCommandStatus` implement `LxNonInteractiveCommandInt`; `LoadInfrastructureSecretsCommand` implements `LxCommandInt` |
| [logging.md](https://github.com/DP-3510/core/blob/main/docs/api/interfaces/logging.md) | `interfaces.logging` | `LxLogSinkInt` consumed by tests for log capture (not used by `src/main`) |

## Contract groups the SDK does not use

The remaining core groups — `modules`, `terminal`, `network`,
`configuration`, `execution`, `performance`, `registry`, `security` — are
not imported by SDK `src/main` classes. `ProcessingResult`/`LogStatus`,
`Output`, `ModuleManager`, and the HTTP/Vault adapter modules the SDK calls
are concrete core classes, not interfaces; their reference lives in core's
`docs/api/components/` and `docs/api/README.md` trees.

The `interfaces.security` group
([security.md](https://github.com/DP-3510/core/blob/main/docs/api/interfaces/security.md))
carries core's token infrastructure and root-protection contracts
(`LxModuleSecInt`, `LxSecurityPolicyInt`, `LxTokenManagerInt`, `LxTokenInt`,
`LxTokenScopeInt`, `LxTokenSecretInt`, `LxTokenTypeInt` plus the
`ModuleProtectionState`/`SecurityOperationKind`/`SecurityTokenState` enums).
The SDK neither implements nor consumes these contracts. Protection is
opt-in — policy-less objects default to `UNPROTECTED` and permit-all
`OpenSecurityPolicyModule` semantics — and SDK functional registration
never enters the protected `core-root` path, so SDK modules ship
unprotected and the SDK never mints or validates tokens.
The canonical reference for the security subsystem lives in core's
`docs/api/interfaces/security.md` and `docs/core/module-security.md`.

## Package-move note

Core split the flat `io.github.dp3510.core.interfaces` package into role
subpackages (lifecycle, environment, progress, commands, logging, execution,
configuration, performance, modules, network, registry, terminal, security).
There are
**no forwarding stubs**: consumers on an older core line must rewrite their
`interfaces.*` imports when upgrading — see
[MIGRATION_MAP.md](../MIGRATION_MAP.md).

## Related

- [README.md](README.md) — SDK API index
- [components/README.md](components/README.md) — SDK component pages
- [MIGRATION_MAP.md](../MIGRATION_MAP.md) — interfaces-split migration note

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-30
