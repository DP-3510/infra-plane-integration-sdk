# infrastructure.env — SDK (L1) connection surface

Consumed by `InfrastructureModuleBuilder`. All eleven variables are
required — unset or empty values fail the module build and the L1 bootstrap.

| Variable | Value | Why |
|---|---|---|
| `IS_SERVICE` | `true` | The consumer is a service of the ecosystem, not a standalone tool. Stored/displayed by `$ infra-stats`; no SDK code branches on it. |
| `IS_SERVER` | `false` | This preset does not expose infra-plane-serving behavior; paired with `IS_SERVICE=true` it describes a client role. |
| `IS_CONNECTED_TO_INFRASTRUCTURE` | `false` | Minimal profile: no infra-plane calls are made, so no endpoint or secrets are needed. Both secret loaders skip/reject and `InfraPlaneAdapter.checkBeforeProcessing` refuses calls — the module still builds. |
| `INFRASTRUCTURE_SERVER_PROTOCOL` | `https` | Must parse (`parseString`, non-empty); unused while disconnected. `https` is the production transport for the connected presets, kept consistent here. |
| `INFRASTRUCTURE_SERVER_HOST` | `localhost` | Must parse; unused while disconnected. `localhost` is a real, resolvable value — no operator edit needed for a boot smoke test. |
| `INFRASTRUCTURE_SERVER_PORT` | `8443` | `parsePort` range 1–65535; unused while disconnected. 8443 matches the connected presets' default infra-plane port. |
| `HAS_REMOTE_CONFIG` | `false` | No remote config document is fetched; `InfraPlaneAdapter.fetchOwnedConfigById()` stays gated off. |
| `REMOTE_CONFIG_NAME` | `not-set` | Required to parse even when the feature is off; `not-set` is the documented non-empty placeholder (empty fails `parseString`). |
| `REMOTE_CONFIG_AUTO_LOAD` | `false` | Advisory hint only — no SDK loader consumes it; consumers fetch explicitly via the adapter. |
| `HAS_REMOTE_SERVICE_REPORT` | `false` | No remote service report fetch/replace; gates `fetchOwnedReportById()` and `replaceOwnedReportContentById()`. |
| `REMOTE_SERVICE_REPORT_NAME` | `not-set` | Same required-to-parse rule as `REMOTE_CONFIG_NAME`. |
