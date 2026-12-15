# Terminal Commands (L1)

The SDK adds its commands to core's terminal. They are registered in groups by
`L1CommandSetter`, and `$ help` prints core's grouped help followed by the SDK's own grouped
section.

## Command registry

The SDK-owned scope code is **`infr`** (infrastructure). Following core's command-naming
conventions (`docs/2.0.0/conventions/command-naming.md` in the core repository), SDK commands
are registered by `L1CommandSetter` and their registry rows live here.

| Command | Scope | Kind | Interactive | Class | Description |
|---------|-------|------|-------------|-------|-------------|
| `$ infra-stats` | `infr` | stats | no | `InfrastructureStatusCommand` | outputs the infrastructure module snapshot (role flags, server address, remote config / report ownership) |
| `$ ld-infr-sec` | `infr` | action | yes | `LoadInfrastructureSecretsCommand` | loads infrastructure secrets from environment or Vault, depending on modules |

The SDK also **replaces** two core global commands with its own implementations:

| Command | Scope | Kind | Interactive | Class | Description |
|---------|-------|------|-------------|-------|-------------|
| `$ help` | global | action | no | `L1HelpCommand` | core's grouped help plus the SDK's own grouped section |
| `$ all-stats` | global | stats | no | `L1AllCommandStatus` | core's `$ all-stats` output followed by `$ infra-stats` |

## Status commands

| Command | Description |
|---------|-------------|
| `$ all-stats` | output all modules, including infrastructure (replaces core's version) |
| `$ infra-stats` | output the infrastructure module |

## Modules & secrets management

| Command | Description |
|---------|-------------|
| `$ ld-infr-sec` | load infrastructure secrets from environment or Vault, depending on modules |

---

## What each command does

- **`$ infra-stats`** — prints the `InfrastructureModule` snapshot
  (role flags, server address, remote config / report ownership). When the module was not
  built it prints an `Infrastructure module` section with `INFRASTRUCTURE_MODULE => MISSING`.
- **`$ all-stats`** — runs core's `$ all-stats` first (main, debugging, network, vault, clients,
  secrets, additional modules) and then `$ infra-stats`.
- **`$ ld-infr-sec`** — runs `InfrastructureSecretsEnvLoader`,
  `VaultSecretsEnvLoader` and `InfrastructureSecretsLoader` in sequence; each skips itself with
  a `SECURITY` warning when its preconditions are not met.

Since core 1.4.6, commands do not run on the `terminal-thread` itself. Core starts each command on a
separate terminal-command thread, so the `> ` prompt remains available. L1 help and status commands are
non-interactive modules and can run while another input-consuming command is active. `$ ld-infr-sec`
is a regular exclusive command because secret loading can perform long-running network work; `$ interrupt`
requests interruption of its thread. Interruption remains cooperative, so blocking operations and loops
must respond to `InterruptedException` or the thread interrupted status.

Interactive commands read their parameters through `ModuleManager.getScanner()`. Core routes terminal
input lines without the `$` prefix into the active input-consuming command (see core's terminal
documentation).
