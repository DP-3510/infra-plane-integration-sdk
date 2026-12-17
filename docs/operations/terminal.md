# L1 terminal commands

Operator reference for the terminal commands the SDK registers on core's
shared terminal. The SDK adds its own commands and **replaces** two core
global commands so the L1 variants compose core output with SDK output.

**Source:** `io.github.dp3510.infra_plane_integration_sdk.setters.L1CommandSetter`,
`io.github.dp3510.infra_plane_integration_sdk.commands.*`
**Audience:** operators

## Command surface

| Command | Scope | Kind | Interactive | Class | Effect |
|---------|-------|------|-------------|-------|--------|
| `$ infra-stats` | `infr` | stats | no | `InfrastructureStatusCommand` | Prints the `"infrastructure-module"` snapshot: module integration, application role, connection, remote config, and remote service report rows |
| `$ ld-infr-sec` | `infr` | action | yes | `LoadInfrastructureSecretsCommand` | Loads infrastructure secrets from the environment or Vault, depending on the enabled modules |
| `$ help` | global | action | no | `L1HelpCommand` | **Replaces** core's `$ help`: prints core's grouped command list followed by the `INFRA-PLANE-INTEGRATION-SDK commands` section |
| `$ all-stats` | global | stats | no | `L1AllCommandStatus` | **Replaces** core's `$ all-stats`: runs core's `AllStatusCommand` and then appends `$ infra-stats` output |

Registration happens in `L1CommandSetter.processingWithResult()` during the L1
bootstrap, in three groups: main (`$ help` replace), status (`$ all-stats`
replace + `$ infra-stats` place), and modules & secrets management
(`$ ld-infr-sec` place). If `ModuleManager.getTerminal()` returns `null`, the
setter logs a `WARNING` result and skips registration instead of failing
bootstrap. A failed `replaceCommand`/`placeCommand` call aborts the remaining
groups with an `ERROR` result.

## `$ help` — replacement behavior

`L1HelpCommand` builds its text in the constructor:

1. `new HelpCommand().fetchCommandText()` produces core's grouped tables under
   the `=== CORE commands ===` header (Main, Status, Modules & secrets
   management).
2. `Output.formatSection("INFRA-PLANE-INTEGRATION-SDK commands", ...)` appends
   the SDK section with two groups — **Status** (`$ all-stats`, `$ infra-stats`)
   and **Module & secrets management** (`$ ld-infr-sec`).

`processing()` prints the composed text through
`LogOutputModule.getInstance().printCommandOutput(...)`, so the SDK section
always trails the core section. Because the core half is fetched live from
core's `HelpCommand`, **every command core registers — including commands added
in later core versions — appears in `$ help` automatically**; the SDK does not
maintain its own copy of the core command list.

## `$ all-stats` — replacement behavior

`L1AllCommandStatus` is a thin chain:

```java
new AllStatusCommand().processing();        // core's aggregate status
new InfrastructureStatusCommand().processing(); // SDK's $ infra-stats
```

Core's `AllStatusCommand` aggregates the core module sections (main, runtime,
debugging, network, vault, clients, secrets, additional modules, and the
performance/execution sections added in the `2.0.0-beta-01` line); the SDK
then appends the `Infrastructure module` section. There is no separate `$ infra-stats`
row inside core's table — it appears only through this composition and through
the dedicated `$ infra-stats` command.

## `$ infra-stats` — output shape

`InfrastructureStatusCommand` reads
`(InfrastructureModule) ModuleManager.getAdditionalModules("infrastructure-module")`
and renders it through core's `Output.printSection`. When the module was never
built (e.g. the app booted without `L1ModuleBuilderController`), it prints an
`Infrastructure module` section containing only
`INFRASTRUCTURE_MODULE => MISSING`.

When present, the section has five groups:

| Group | Rows |
|-------|------|
| Module integration | `INFRASTRUCTURE_MODULE` (`LOADED`), `SERVICE`, `SERVER`, `INFRASTRUCTURE_CONNECTION`, `REMOTE_CONFIG`, `REMOTE_SERVICE_REPORT` |
| Application role | `IS_SERVICE`, `IS_SERVER`, `IS_CONNECTED_TO_INFRASTRUCTURE` |
| Infrastructure connection | `INFRASTRUCTURE_SERVER_PROTOCOL`, `INFRASTRUCTURE_SERVER_HOST`, `INFRASTRUCTURE_SERVER_PORT`, `INFRASTRUCTURE_SERVER_ADDR` |
| Remote config | `HAS_REMOTE_CONFIG`, `REMOTE_CONFIG_AUTO_LOAD`, `REMOTE_CONFIG_NAME` |
| Remote service report | `HAS_REMOTE_SERVICE_REPORT`, `REMOTE_SERVICE_REPORT_NAME` |

In the **Module integration** group the boolean flags render as
`Output.OutputStatus` markers (`ACTIVE`, `DISABLED`, `INACTIVE`, `LOADED`,
`MISSING`); the other groups print the raw `boolean`/`String` values
(`true`/`false`/text) verbatim. The command is non-interactive
(`LxNonInteractiveCommandInt`), so it can run while another input-consuming
command is active.

## `$ ld-infr-sec` — secret loading

`LoadInfrastructureSecretsCommand` implements `LxCommandInt`, which makes it a
regular input-consuming (exclusive) command: it occupies the terminal until it
finishes, and `$ interrupt` requests cooperative interruption of its thread —
secret loading can perform long-running Vault/network work, so blocking calls
must respond to `InterruptedException` or the thread interrupted status.

The command runs `L1DataLoadController` in two phases:

1. `loadEnvSecrets()` — runs **only** `InfrastructureSecretsEnvLoader`. When
   `VAULT_USE=true` the loader skips with an `INFO` **success** result (Vault
   mode loads secrets through the Vault path instead); otherwise it reads
   `APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN` from the environment.
2. `loadRemoteSecrets()` — runs `VaultSecretsEnvLoader` **first**, then
   `InfrastructureSecretsLoader`. `VaultSecretsEnvLoader` is skipped with an
   `INFO` success when `VAULT_USE` is false or no `VaultModule` exists; when
   enabled it reads `INFR_VAULT_SECRET_PATH`/`INFR_VAULT_SECRET_TOKEN` from the
   environment, and **its failure aborts the command** before the remote loader
   runs (`"Cannot proceed, failed to load vault secrets."`).
   `InfrastructureSecretsLoader` then fetches `APP_AUTH_CLEAR_KEY` /
   `APP_ACCESS_TOKEN` from Vault when `VAULT_USE=true` and the application is
   connected to infrastructure; it is skipped with an `INFO` success when Vault
   is disabled.

Precondition failures inside `tryToLoad()` — null secret manager, missing
infrastructure module, not connected to infrastructure, missing required
secrets — return `LogStatus.SECURITY` **error** results, which are hard
failures, not skips: if either phase fails, the command logs an `ERROR` result
(`"Cannot proceed, infrastructure secrets loading failed."`).

## Core-provided commands

The SDK registers no other commands. Everything else on the terminal comes from
core and is documented in the core repository's operations docs
(`docs/operations/terminal.md` and `docs/operations/examples/terminal-session.md`
in `DP-3510/core`), including asynchronous command execution, `$ interrupt`,
and progress rendering.

The `2.0.0-beta-01` core line added the following commands; they surface
through `$ help` and the shared terminal automatically because `L1HelpCommand`
fetches core's help text live:

| Command | Description (from core `HelpCommand`) |
|---------|----------------------------------------|
| `$ gc` | Invokes the garbage collector and reports freed heap |
| `$ prf-stats` | Toggles the live performance metrics row |
| `$ exe-stats` | Outputs execution metrics stats |
| `$ exe-status` | Outputs live execution workload states |
| `$ log-sessions` | Lists auditable root log-session directories |
| `$ log-audit` | Interactively picks a log session and audits its log files |
| `$ env` | Lists environment variables visible to core |
| `$ env-var` | Inspects one environment variable in detail |
| `$ rb-modules` | Rebuilds core modules from environment (renamed from `$ rb-config`) |

Several other core commands already existed on the previous `1.5.1` core line
and are likewise visible through `$ help`: `$ rtm-stats`, `$ mod-stats`,
`$ ld-ntw-sec`, `$ rm-sec`, `$ rb-tools`, and `$ env-edit`.

Core's remaining commands (`$ help`, `$ clear`, `$ start`, `$ stop`,
`$ interrupt`, `$ terminate`, `$ all-stats`, `$ main-stats`, `$ dbg-stats`,
`$ ntw-stats`, `$ vlt-stats`, `$ cli-stats`, `$ sec-stats`) are unchanged and
covered by the core operations docs. The removed core alias `$ allsec-stats`
is gone — `$ sec-stats` remains; SDK code contains no reference to the removed
alias (verified by the `ca-06` command-surface test).

## Related

- API pages: [api/components/L1CommandSetter.md](../api/components/L1CommandSetter.md),
  [api/components/Commands.md](../api/components/Commands.md)
- Frozen seed: [docs/2.0.0/terminal/README.md](../2.0.0/terminal/README.md)
- Core terminal contract: `docs/operations/terminal.md` in `DP-3510/core`
- Runtime caveats the commands inherit: [known-issues.md](known-issues.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
