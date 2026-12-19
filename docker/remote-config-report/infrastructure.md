# infrastructure.env — SDK (L1) connection surface

Consumed by `InfrastructureModuleBuilder`. All eleven variables are
required — unset or empty values fail the module build and the L1 bootstrap.

| Variable | Value | Why |
|---|---|---|
| `IS_SERVICE` / `IS_SERVER` | `true` / `false` | The consumer is an infra-plane service client, not a server. Stored/displayed by `$ infra-stats`; no SDK code branches on it. |
| `IS_CONNECTED_TO_INFRASTRUCTURE` | `true` | Remote config and report both travel over the infra-plane connection — the flag must be on. |
| `INFRASTRUCTURE_SERVER_PROTOCOL` | `https` | Production transport to infra-plane; `http` is acceptable only for trusted local/dev links. |
| `INFRASTRUCTURE_SERVER_HOST` | `REPLACE_ME_INFRA_PLANE_HOST` | **Operator must set the real endpoint** — deployment-specific. |
| `INFRASTRUCTURE_SERVER_PORT` | `8443` | `parsePort` range 1–65535; conventional infra-plane TLS port — adjust if the deployment differs. |
| `HAS_REMOTE_CONFIG` | `true` | Enables `InfraPlaneAdapter.fetchOwnedConfigById()` — part of this preset's purpose. |
| `REMOTE_CONFIG_NAME` | `REPLACE_ME_REMOTE_CONFIG_NAME` | **Operator must set** the config document id on infra-plane (see `expl/remote-config/README.md`). |
| `REMOTE_CONFIG_AUTO_LOAD` | `true` | Advisory hint documenting intent — **no SDK loader consumes it**; consumers still fetch explicitly via the adapter. |
| `HAS_REMOTE_SERVICE_REPORT` | `true` | Enables `fetchOwnedReportById()` and `replaceOwnedReportContentById()` — the second half of this preset. |
| `REMOTE_SERVICE_REPORT_NAME` | `REPLACE_ME_REMOTE_SERVICE_REPORT_NAME` | **Operator must set** the report document id on infra-plane (see `expl/remote-report/README.md`). |
