# L1CommandSetter

`io.github.dp3510.infra_plane_integration_sdk.setters.L1CommandSetter` — registers the L1 terminal commands on
the terminal from `ModuleManager.getTerminal()`. Since 1.4.5 the registration is grouped like
core's `Command_Setter`. Since `1.5.1-beta-01-SNAPSHOT` it also exposes an additive result API:

```java
new L1CommandSetter().processing();            // void, kept for compatibility
new L1CommandSetter().processingWithResult();  // ProcessingResult<Boolean>
```

`processing()` delegates to `processingWithResult()`, which returns `true` when the commands
were registered and `false` when registration was skipped.

| Group method | Commands |
|--------------|----------|
| `setMainCommands` | replaces `$ help` with `L1HelpCommand` |
| `setStatusCommands` | replaces `$ all-stats` with `L1AllCommandStatus`, places `$ infrastructure-stats` / `$ infr-stats` |
| `setConfigurationsAndSecretsManagmentCommands` | places `$ load-infr-secrets` |

`L1HelpCommand` prints core's grouped help (fetched from core's `HelpCommand`) followed by the
SDK's own grouped section. `L1AllCommandStatus` chains core's `$ all-stats` with
`$ infrastructure-stats`.

A `null` terminal returns a `WARNING` result — `"Terminal module is null. L1 terminal command
registration was skipped."` — with `false` data, so the setter is safe to call before
`ModuleManager.initTerminal()` (e.g. in non-interactive environments). During L1 bootstrap this
skip is non-fatal: `L1AppStarter` treats it as a warning, not a failure.
