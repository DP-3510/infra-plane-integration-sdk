# Terminal Commands (L1)

The SDK adds its commands to core's terminal. Since 1.4.5 they are registered in groups by
`L1CommandSetter`, and `$ help` prints core's grouped help followed by the SDK's own grouped
section.

**Status**

| Command | Description |
|---------|-------------|
| `$ all-stats` | output all configurations, including infrastructure (replaces core's version) |
| `$ infrastructure-stats`, `$ infr-stats` | output infrastructure configurations |

**Configurations & secrets management**

| Command | Description |
|---------|-------------|
| `$ load-infr-secrets` | load infrastructure secrets from environment or Vault, depending on configurations |

---

## What each command does

- **`$ infrastructure-stats` / `$ infr-stats`** — prints `InfrastructureConfigurations`
  (role flags, server address, remote config / report ownership). When the module was not
  built it prints `Infrastructure configurations were not loaded yet.`
- **`$ all-stats`** — runs core's `$ all-stats` first (main, debugging, network, vault, clients,
  secrets, additional modules) and then `$ infrastructure-stats`.
- **`$ load-infr-secrets`** — runs `InfrastructureSecretsEnvLoader`,
  `VaultSecretsEnvLoader` and `InfrastructureSecretsLoader` in sequence; each skips itself with
  a `SECURITY` warning when its preconditions are not met.

Since core 1.4.6, commands do not run on the `terminal-thread` itself. Core starts each command on a
separate terminal-command thread, so the `> ` prompt remains available. L1 help and status commands are
non-interactive modules and can run while another input-consuming command is active. `$ load-infr-secrets`
is a regular exclusive command because secret loading can perform long-running network work; `$ interrupt`
requests interruption of its thread. Interruption remains cooperative, so blocking operations and loops
must respond to `InterruptedException` or the thread interrupted status.

Interactive commands read their parameters through `ModuleManager.getScanner()`. Core routes terminal
input lines without the `$` prefix into the active input-consuming command (see core's terminal
documentation).
