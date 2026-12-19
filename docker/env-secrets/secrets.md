# secrets.env — SDK secret variables

Active path: **env secrets**. With `VAULT_USE=false` (core/L0 flag) and
`IS_CONNECTED_TO_INFRASTRUCTURE=true`, `InfrastructureSecretsEnvLoader`
requires both variables — a missing one is a hard SECURITY error that fails
the L1 bootstrap.

| Variable | Value | Why |
|---|---|---|
| `APP_AUTH_CLEAR_KEY` | `REPLACE_ME_APP_AUTH_CLEAR_KEY` | Sent as the `Auth-Clear-Key` header on every infra-plane request (`BaseRequestsBuilder`). **Operator must replace** with the credential issued by infra-plane — a committed preset can only carry a placeholder. |
| `APP_ACCESS_TOKEN` | `REPLACE_ME_APP_ACCESS_TOKEN` | Bearer-style access token asserted by `InfraPlaneAdapter.checkBeforeProcessing` before any call. **Operator must replace** — same reason. |
| `INFR_VAULT_SECRET_PATH` | — (absent) | Only parsed when `VAULT_USE=true`; setting it here would be ignored. See `vault-secrets/secrets.md`. |
| `INFR_VAULT_SECRET_TOKEN` | — (absent) | Same condition as `INFR_VAULT_SECRET_PATH`. |

Secret values are held as `char[]` and wiped after startup; they must never
appear in logs or committed files.
