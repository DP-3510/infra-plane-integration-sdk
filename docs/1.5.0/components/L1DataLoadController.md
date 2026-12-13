# L1DataLoadController

`io.github.dp3510.infra_plane_integration_sdk.loaders.L1DataLoadController` — orchestrates infrastructure secret
loading:

| Method | Loaders run |
|--------|-------------|
| `loadEnvSecrets()` | `InfrastructureSecretsEnvLoader` — reads `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` from env |
| `loadRemoteSecrets()` | `VaultSecretsEnvLoader` — reads `INFR_VAULT_SECRET_PATH` / `INFR_VAULT_SECRET_TOKEN` from env into `SecretManager`; then `InfrastructureSecretsLoader` — fetches `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` from Vault |

Both environment loaders extend `BaseSecretsEnvLoader`, which owns the shared vault gate
(`ModuleManager.getVaultConfigurations().VAULT_USE`), the `infrastructure-configurations`
lookup and the exception wrapper; each loader keeps only its skip rule and `tryToLoad`.
`InfrastructureSecretsEnvLoader` is skipped while Vault usage is enabled, and
`VaultSecretsEnvLoader` is skipped while it is disabled or the configurations module is
missing. `InfrastructureSecretsEnvLoader` (called by `$ load-infrastructure-secrets` together
with the two above) reads both keys directly from env when
`IS_CONNECTED_TO_INFRASTRUCTURE=true`. Every loader checks its preconditions and returns with
a `SECURITY` warning when they are missing.
