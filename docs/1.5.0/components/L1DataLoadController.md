# L1DataLoadController

`io.github.dp3510.infra_plane_integration_sdk.loaders.L1DataLoadController` — orchestrates infrastructure secret
loading:

| Method | Loaders run |
|--------|-------------|
| `loadEnvSecrets()` | `InfrastructureSecretsLoader` (remote; no-op without path/token in `SecretManager`) |
| `loadRemoteSecrets()` | `VaultSecretsEnvLoader` — reads `NTW_VAULT_SECRET_PATH` / `NTW_VAULT_SECRET_TOKEN` from env; then `InfrastructureSecretsLoader` — fetches `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` from Vault |

`InfrastructureSecretsEnvLoader` (called by `$ load-infrastructure-secrets` together with the two above)
reads both keys directly from env when `IS_CONNECTED_TO_INFRASTRUCTURE=true`, `SSL_ENABLED=true`
and core's `VAULT_USE=false`. Every loader checks its preconditions and returns with a
`SECURITY` warning when they are missing.
