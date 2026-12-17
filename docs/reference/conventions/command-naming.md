# Command naming conventions

Canonical rules for every `$` terminal command the SDK registers on top of
core's terminal. Commands owned by core are registered by core's
`CommandSetterModule` and governed by core's own
`docs/reference/conventions/command-naming.md` — this page covers only the
SDK layer (`setters.L1CommandSetter`).

Commands are placed on the shared `TerminalModule`; names are normalized to
lowercase before lookup, so `$ Infra-Stats` and `$ infra-stats` resolve to the
same command.

## SDK command registry

Every command registered by `L1CommandSetter.processing()`
(`setters/L1CommandSetter.java`):

| Command | Kind | Interactive | Class | Registration |
|---------|------|-------------|-------|--------------|
| `$ help` | action | no | `commands.main.L1HelpCommand` | `replaceCommand` — core `HelpCommand` output plus the `INFRA-PLANE-INTEGRATION-SDK commands` section |
| `$ all-stats` | stats | no | `commands.status.L1AllCommandStatus` | `replaceCommand` — delegates to core `AllStatusCommand`, appends `InfrastructureStatusCommand` output |
| `$ infra-stats` | stats | no | `commands.status.InfrastructureStatusCommand` | `placeCommand` — infrastructure module + secret-metadata snapshot |
| `$ ld-infr-sec` | action | yes | `commands.modules_secrets_management.LoadInfrastructureSecretsCommand` | `placeCommand` — runs `L1DataLoadController.loadEnvSecrets()` then `loadRemoteSecrets()` |

Kind vocabulary follows core's R3 rules: `stats` = point-in-time snapshot,
`action` = command/operation. The two `replaceCommand` entries preserve core
command names while extending their output — the SDK never invents a
parallel name for a core command.

## Rules

- **R1. Format**: `$ <kebab-case>`, lowercase ASCII, `-` separators only.
- **R2. Scope**: SDK commands use the `infra`/`infr` scope stem
  (`infra-stats`, `ld-infr-sec`); new SDK commands keep the same stem family
  rather than inventing new prefixes.
- **R3. `load` vs `reload`**: `ld-*` loads secrets once from the configured
  sources; core's `$ rb-modules` remains the rebuild boundary — the SDK adds
  no `rb-*` alias.
- **R4. No aliases**: new commands ship without hidden aliases (core R7/R9 —
  no deprecation shims in command names).
- **R5. Help coverage**: every new SDK command must appear in the
  `L1HelpCommand` SDK section and, where it produces stats, be reachable
  through the `$ all-stats` composition in `L1AllCommandStatus`.
- **R6. Core commands are not re-registered**: the SDK overrides only `$ help`
  and `$ all-stats` via `replaceCommand`; all other core commands
  (`$ gc`, `$ exe-stats`, `$ env*`, `$ ld-ntw-sec`, ...) come from core
  unchanged.

## Adding a command — checklist

1. Implement `LxCommandInt` (interactive, scanner input) or
   `LxNonInteractiveCommandInt` (snapshot/table) — match core's R8 split.
2. Register in `L1CommandSetter.processing()` via
   `terminal.placeCommand("$ <kebab-name>", new XCommand())` after a
   null-check on `ModuleManager.getTerminal()`.
3. Add the command row to the registry table above and to the
   `L1HelpCommand` SDK section.
4. Keep `ProcessingResult` semantics per
   [result-statuses.md](result-statuses.md).

## Related

- [../../api/components/L1CommandSetter.md](../../api/components/L1CommandSetter.md)
  — registration mechanics
- [../../api/components/Commands.md](../../api/components/Commands.md) — the four
  command classes
- [../../operations/terminal.md](../../operations/terminal.md) — operator view
- Core canonical registry:
  <https://github.com/DP-3510/core/blob/main/docs/reference/conventions/command-naming.md>

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
