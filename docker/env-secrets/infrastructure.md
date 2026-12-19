# infrastructure.env — SDK (L1) connection surface

Consumed by `InfrastructureModuleBuilder`. All eleven variables are
required — unset or empty values fail the module build and the L1 bootstrap.

| Variable | Value | Why |
|---|---|---|
| `IS_SERVICE` / `IS_SERVER` | `true` / `false` | The consumer is an infra-plane service client, not a server. Stored/displayed by `$ infra-stats`; no SDK code branches on it. |
| `IS_CONNECTED_TO_INFRASTRUCTURE` | `true` | This preset exists to connect — the adapter refuses all calls while false, so the flag must be on for any real use. |
| `INFRASTRUCTURE_SERVER_PROTOCOL` | `https` | Production transport to infra-plane; `http` is acceptable only for trusted local/dev links. |
| `INFRASTRUCTURE_SERVER_HOST` | `REPLACE_ME_INFRA_PLANE_HOST` | **Operator must set the real endpoint** — deployment-specific, cannot be a real value in a committed preset. |
| `INFRASTRUCTURE_SERVER_PORT` | `8443` | `parsePort` range 1–65535; 8443 is the conventional infra-plane TLS port — adjust if the deployment differs. |
| `HAS_REMOTE_CONFIG` | `false` | No remote config document is fetched in this profile; use `remote-config`/`remote-config-report` presets to enable. |
| `REMOTE_CONFIG_NAME` | `not-set` | Required to parse even when the feature is off; `not-set` is the documented non-empty placeholder (empty fails `parseString`). |
| `REMOTE_CONFIG_AUTO_LOAD` | `false` | Advisory hint only — no SDK loader consumes it; consumers fetch explicitly via the adapter. |
| `HAS_REMOTE_SERVICE_REPORT` | `false` | No remote service report fetch/replace in this profile. |
| `REMOTE_SERVICE_REPORT_NAME` | `not-set` | Same required-to-parse rule as `REMOTE_CONFIG_NAME`. |
