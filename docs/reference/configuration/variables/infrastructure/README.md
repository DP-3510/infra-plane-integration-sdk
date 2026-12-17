# Infrastructure variables

The eleven variables parsed by
`io.github.dp3510.infra_plane_integration_sdk.builders.env.modules.InfrastructureModuleBuilder`
into `modules.InfrastructureModule` (registered as the additional module
`"infrastructure-module"`) during L1 bootstrap.

All eleven are **required and non-empty** when `MAIN_MODULE_CORE_AUTO_START=true`.
`tryToLoad()` collects every `ProcessingResult` first and builds the module
only when all eleven parses succeed; any failure returns `null` and
`processing()` reports `"Failed to build INFRASTRUCTURE_MODULE."` with
`LogStatus.ERROR` — the L1 layer does not start with a partial module.

## Variables

| Variable | Type | Stored field | File |
|----------|------|--------------|------|
| `IS_SERVICE` | Boolean | `IS_SERVICE` | [IS_SERVICE.md](IS_SERVICE.md) |
| `IS_SERVER` | Boolean | `IS_SERVER` | [IS_SERVER.md](IS_SERVER.md) |
| `IS_CONNECTED_TO_INFRASTRUCTURE` | Boolean | `IS_CONNECTED_TO_INFRASTRUCTURE` | [IS_CONNECTED_TO_INFRASTRUCTURE.md](IS_CONNECTED_TO_INFRASTRUCTURE.md) |
| `INFRASTRUCTURE_SERVER_PROTOCOL` | String | `INFRASTRUCTURE_SERVER_PROTOCOL` | [INFRASTRUCTURE_SERVER_PROTOCOL.md](INFRASTRUCTURE_SERVER_PROTOCOL.md) |
| `INFRASTRUCTURE_SERVER_HOST` | String | `INFRASTRUCTURE_SERVER_HOST` | [INFRASTRUCTURE_SERVER_HOST.md](INFRASTRUCTURE_SERVER_HOST.md) |
| `INFRASTRUCTURE_SERVER_PORT` | Port (integer) | `INFRASTRUCTURE_SERVER_PORT` | [INFRASTRUCTURE_SERVER_PORT.md](INFRASTRUCTURE_SERVER_PORT.md) |
| `HAS_REMOTE_CONFIG` | Boolean | `HAS_REMOTE_CONFIG` | [HAS_REMOTE_CONFIG.md](HAS_REMOTE_CONFIG.md) |
| `REMOTE_CONFIG_NAME` | String | `REMOTE_CONFIG_NAME` | [REMOTE_CONFIG_NAME.md](REMOTE_CONFIG_NAME.md) |
| `REMOTE_CONFIG_AUTO_LOAD` | Boolean | `REMOTE_CONFIG_AUTO_LOAD` | [REMOTE_CONFIG_AUTO_LOAD.md](REMOTE_CONFIG_AUTO_LOAD.md) |
| `HAS_REMOTE_SERVICE_REPORT` | Boolean | `HAS_REMOTE_SERVICE_REPORT` | [HAS_REMOTE_SERVICE_REPORT.md](HAS_REMOTE_SERVICE_REPORT.md) |
| `REMOTE_SERVICE_REPORT_NAME` | String | `REMOTE_SERVICE_REPORT_NAME` | [REMOTE_SERVICE_REPORT_NAME.md](REMOTE_SERVICE_REPORT_NAME.md) |

## Derived values

`INFRASTRUCTURE_SERVER_PROTOCOL`, `INFRASTRUCTURE_SERVER_HOST`, and
`INFRASTRUCTURE_SERVER_PORT` are folded into the derived field
`INFRASTRUCTURE_SERVER_ADDR` (`"<protocol>://<host>:<port>"`), which every
request builder uses as the base URL.

## Consumers

- `tools.adapters.infra_plane.request_builders.*` — endpoint URLs and the
  `HAS_REMOTE_*` / `REMOTE_*_NAME` gates.
- `tools.adapters.infra_plane.InfraPlaneAdapter` — `checkBeforeProcessing` gates.
- `commands.status.InfrastructureStatusCommand` — `$ infra-stats` output.
- `loaders.env.secrets.InfrastructureSecretsEnvLoader` /
  `loaders.remote.secrets.InfrastructureSecretsLoader` —
  `IS_CONNECTED_TO_INFRASTRUCTURE` gate.

## Related

- [../secrets/](../secrets/) — the secret variables loaded after this module
  is built.
- [../core/](../core/) — core-owned variables the SDK surfaces.
- [../../../../api/components/InfrastructureModuleBuilder.md](../../../../api/components/InfrastructureModuleBuilder.md)
  — component page for the parsing source.
- [../../../../api/components/InfrastructureModule.md](../../../../api/components/InfrastructureModule.md)
  — the module these variables populate.
- Frozen seed: [docs/2.0.0/arguments/infrastructure/](../../../../2.0.0/arguments/infrastructure/).

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
