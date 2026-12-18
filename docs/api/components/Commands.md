# L1 terminal commands

**Source:** `io.github.dp3510.infra_plane_integration_sdk.commands.*` — group page covering `L1HelpCommand`, `LoadInfrastructureSecretsCommand`, `InfrastructureStatusCommand`, `L1AllCommandStatus`
**Audience:** operators

## Purpose

The four terminal command classes the SDK registers (see
[L1CommandSetter.md](L1CommandSetter.md)). All implement core's command
contracts — `LxNonInteractiveCommandInt` or `LxCommandInt` — and keep the
`void processing()` signature fixed by those interfaces.

## Command inventory

| Class | Package | Contract | Registered as | Behavior |
|-------|---------|----------|---------------|----------|
| `L1HelpCommand` | `commands.main` | `LxNonInteractiveCommandInt` | replaces `$ help` | Prints core's grouped help text (fetched from core's `HelpCommand`) followed by the `INFRA-PLANE-INTEGRATION-SDK commands` section listing `$ all-stats`, `$ infra-stats`, `$ ld-infr-sec`. New core commands (`$ gc`, `$ prf-stats`, `$ exe-stats`, `$ exe-status`, `$ log-sessions`, `$ log-audit`, `$ env*`, `$ rtm-stats`, `$ mod-stats`, `$ ld-ntw-sec`, `$ rm-sec`, `$ rb-*`) appear automatically through the core section |
| `L1AllCommandStatus` | `commands.status` | `LxNonInteractiveCommandInt` | replaces `$ all-stats` | Runs core's `AllStatusCommand` (which aggregates core's new perf/execution sections) and then `InfrastructureStatusCommand` |
| `InfrastructureStatusCommand` | `commands.status` | `LxNonInteractiveCommandInt` | `$ infra-stats` | Prints the `"infrastructure-module"` snapshot: module integration, application role, connection, remote config, and remote service report rows via core `Output.printSection`; prints `INFRASTRUCTURE_MODULE = MISSING` when the module was never built |
| `LoadInfrastructureSecretsCommand` | `commands.modules_secrets_management` | `LxCommandInt` | `$ ld-infr-sec` | Runs `L1DataLoadController.loadEnvSecrets()` then `loadRemoteSecrets()`; logs an `ERROR` result when either fails |

## Usage

Commands are invoked through the core terminal — see
[L1CommandSetter.md](L1CommandSetter.md) for registration and
[../../operations/terminal.md](../../operations/terminal.md) for operator documentation.

## Behavior notes

- `L1HelpCommand` builds its text in the constructor via
  `new HelpCommand().fetchCommandText() + Output.formatSection(...)`;
  `processing()` prints it through `LogOutputModule.getInstance().printCommandOutput`.
  `fetchCommandText()` exposes the composed text for tests.
- `L1AllCommandStatus` is a thin chain: `new AllStatusCommand().processing()`
  then `new InfrastructureStatusCommand().processing()`.
- `InfrastructureStatusCommand` reads
  `(InfrastructureModule) ModuleManager.getAdditionalModules("infrastructure-module")`
  and renders boolean flags as `Output.OutputStatus` markers
  (`ACTIVE`/`DISABLED`/`INACTIVE`/`LOADED`/`MISSING`).
- All four wrap their bodies in try/catch and report failures through
  `ProcessingResult.error(LogStatus.EXCEPTION, ...)`.

## Related

- [L1CommandSetter.md](L1CommandSetter.md)
- [L1DataLoadController.md](L1DataLoadController.md)
- [InfrastructureModule.md](InfrastructureModule.md)
- Core command-contract reference: [../interfaces.md](../interfaces.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
