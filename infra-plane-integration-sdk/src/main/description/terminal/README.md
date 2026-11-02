# Terminal Commands (L1)

The SDK adds its commands to core's terminal. Since 1.4.0 they are registered in groups by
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
| `$ load-infr-secrets` | load infrastructure secrets from env or Vault, depending on configurations |

---

## What each command does

- **`$ infrastructure-stats` / `$ infr-stats`** — prints `InfrastructureConfigurations`
  (role flags, server address, remote config / report ownership). When the module was not
  built it prints `Infrastructure configurations weren't load yet.`
- **`$ all-stats`** — runs core's `$ all-stats` first (main, debugging, network, vault, clients,
  secrets, additional modules) and then `$ infrastructure-stats`.
- **`$ load-infr-secrets`** — runs `InfrastructureSecretsEnvLoader`,
  `VaultSecretsEnvLoader` and `InfrastructureSecretsLoader` in sequence; each skips itself with
  a `SECURITY` warning when its preconditions are not met.

All commands run on the `terminal-thread` of core's terminal, wrapped in try/catch — a failing
command logs an `EXCEPTION` result and the loop continues. Interactive commands read their
parameters via `ModuleManager.getScanner()`, hidden behind the core console stream
(see core's terminal documentation).
