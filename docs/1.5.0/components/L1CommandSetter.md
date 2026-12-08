# L1CommandSetter

`infra_plane_integration_sdk.setters.L1CommandSetter` — registers the L1 terminal commands on
the terminal from `ModuleManager.getTerminal()`. Since 1.4.5 the registration is grouped like
core's `Command_Setter`:

| Group method | Commands |
|--------------|----------|
| `setMainCommands` | replaces `$ help` with `L1HelpCommand` |
| `setStatusCommands` | replaces `$ all-stats` with `L1AllCommandStatus`, places `$ infrastructure-stats` / `$ infr-stats` |
| `setConfigurationsAndSecretsManagmentCommands` | places `$ load-infr-secrets` |

`L1HelpCommand` prints core's grouped help (fetched from core's `HelpCommand`) followed by the
SDK's own grouped section. `L1AllCommandStatus` chains core's `$ all-stats` with
`$ infrastructure-stats`.

A `null` terminal logs `"Terminal module is null."` and returns — so the setter is safe to call
before `ModuleManager.initTerminal()`.
