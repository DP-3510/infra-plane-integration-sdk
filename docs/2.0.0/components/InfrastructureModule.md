# InfrastructureModule

`io.github.dp3510.infra_plane_integration_sdk.modules.InfrastructureModule` — the L1 infrastructure module,
same pattern as core's modules (final fields, no-arg defaults, `ARE_SET`).

| Field | Meaning |
|-------|---------|
| `IS_SERVICE` / `IS_SERVER` | application role markers |
| `IS_CONNECTED_TO_INFRASTRUCTURE` | master switch for secret loading and infra-plane communication |
| `INFRASTRUCTURE_SERVER_PROTOCOL` / `HOST` / `PORT` | folded into the computed `INFRASTRUCTURE_SERVER_ADDR` |
| `HAS_REMOTE_CONFIG`, `REMOTE_CONFIG_NAME`, `REMOTE_CONFIG_AUTO_LOAD` | remote configuration document ownership |
| `HAS_REMOTE_SERVICE_REPORT`, `REMOTE_SERVICE_REPORT_NAME` | remote service report document ownership |

Stored as the additional module `"infrastructure-module"` and printed by
`$ infra-stats`.

See [known-issues](../known-issues.md) for the history of this module, including the
`HAS_REMOTE_SERVICE_REPORT` parse fix.
