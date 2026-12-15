# Environment Variables Index (Boot Contracts)

The SDK's own configuration — everything an application customizes on boot for the L1 layer.
Core's variables are documented in core's own documentation; the SDK adds the ones below.

All variables are **required** and must be **non-empty** when their builder runs
(`CORE_AUTO_START=true` on the core layer). Missing values fail the
`InfrastructureModule` build.

---

## Infrastructure configuration

| Variable | File |
|----------|------|
| `IS_SERVICE` | [infrastructure/IS_SERVICE.md](infrastructure/IS_SERVICE.md) |
| `IS_SERVER` | [infrastructure/IS_SERVER.md](infrastructure/IS_SERVER.md) |
| `IS_CONNECTED_TO_INFRASTRUCTURE` | [infrastructure/IS_CONNECTED_TO_INFRASTRUCTURE.md](infrastructure/IS_CONNECTED_TO_INFRASTRUCTURE.md) |
| `INFRASTRUCTURE_SERVER_PROTOCOL` | [infrastructure/INFRASTRUCTURE_SERVER_PROTOCOL.md](infrastructure/INFRASTRUCTURE_SERVER_PROTOCOL.md) |
| `INFRASTRUCTURE_SERVER_HOST` | [infrastructure/INFRASTRUCTURE_SERVER_HOST.md](infrastructure/INFRASTRUCTURE_SERVER_HOST.md) |
| `INFRASTRUCTURE_SERVER_PORT` | [infrastructure/INFRASTRUCTURE_SERVER_PORT.md](infrastructure/INFRASTRUCTURE_SERVER_PORT.md) |
| `HAS_REMOTE_CONFIG` | [infrastructure/HAS_REMOTE_CONFIG.md](infrastructure/HAS_REMOTE_CONFIG.md) |
| `REMOTE_CONFIG_NAME` | [infrastructure/REMOTE_CONFIG_NAME.md](infrastructure/REMOTE_CONFIG_NAME.md) |
| `REMOTE_CONFIG_AUTO_LOAD` | [infrastructure/REMOTE_CONFIG_AUTO_LOAD.md](infrastructure/REMOTE_CONFIG_AUTO_LOAD.md) |
| `HAS_REMOTE_SERVICE_REPORT` | [infrastructure/HAS_REMOTE_SERVICE_REPORT.md](infrastructure/HAS_REMOTE_SERVICE_REPORT.md) |
| `REMOTE_SERVICE_REPORT_NAME` | [infrastructure/REMOTE_SERVICE_REPORT_NAME.md](infrastructure/REMOTE_SERVICE_REPORT_NAME.md) |

**Loaded in:** Phase 2 of the L1 start (when core `CORE_AUTO_START=true`), stored as the
additional module `"infrastructure-module"`.

---

## Infrastructure secrets

Read from the environment into the `LxSecretStoreInt` secret store when the application is connected to the
infrastructure and Vault is not in use.

| Variable | File |
|----------|------|
| `APP_AUTH_CLEAR_KEY` | [secrets/APP_AUTH_CLEAR_KEY.md](secrets/APP_AUTH_CLEAR_KEY.md) |
| `APP_ACCESS_TOKEN` | [secrets/APP_ACCESS_TOKEN.md](secrets/APP_ACCESS_TOKEN.md) |
