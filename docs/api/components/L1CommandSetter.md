# L1CommandSetter

**Source:** `io.github.dp3510.infra_plane_integration_sdk.setters` — `L1CommandSetter`
**Audience:** consumers embedding the SDK

## Purpose

Registers the L1 terminal commands on the terminal module obtained from
`ModuleManager.getTerminal()`. Registration is grouped like core's
`CommandSetterModule`.

## Contract

```java
public class L1CommandSetter {
    public void processing();
    public ProcessingResult<Boolean> processingWithResult();
}
```

`processing()` delegates to `processingWithResult()`.

## Registered commands

| Group method | Terminal call | Command class |
|--------------|---------------|---------------|
| `setMainCommands` | `terminal.replaceCommand("$ help", ...)` | `L1HelpCommand` |
| `setStatusCommands` | `terminal.replaceCommand("$ all-stats", ...)` | `L1AllCommandStatus` |
| `setStatusCommands` | `terminal.placeCommand("$ infra-stats", ...)` | `InfrastructureStatusCommand` |
| `setModulesAndSecretsManagementCommands` | `terminal.placeCommand("$ ld-infr-sec", ...)` | `LoadInfrastructureSecretsCommand` |

`$ help` and `$ all-stats` **replace** core's commands so the L1 variants
append SDK output; `$ infra-stats` and `$ ld-infr-sec` are new placements.

## Behavior notes

- A `null` terminal returns `ProcessingResult.success(..., false)` with a
  `WARNING` — `"Terminal module is null. L1 terminal command registration was
  skipped."` — so the setter is safe before `ModuleManager.initTerminal()`.
  During L1 bootstrap this skip is non-fatal.
- Any group failure returns `ERROR`; exceptions return `EXCEPTION` results.
- Command implementations are covered by [Commands.md](Commands.md).

## Related

- [Commands.md](Commands.md)
- [L1AppStarter.md](L1AppStarter.md) — invokes the setter during bootstrap
- Frozen seed: [../../2.0.0/components/L1CommandSetter.md](../../2.0.0/components/L1CommandSetter.md)
- Operations page: [../../operations/terminal.md](../../operations/terminal.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
