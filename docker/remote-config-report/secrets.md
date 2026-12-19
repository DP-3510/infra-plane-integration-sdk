# secrets.env — SDK secret variables

Active path: **env secrets** (same as `env-secrets` preset). With
`VAULT_USE=false` and `IS_CONNECTED_TO_INFRASTRUCTURE=true`,
`InfrastructureSecretsEnvLoader` requires both variables — a missing one is
a hard SECURITY error that fails the L1 bootstrap.

| Variable | Value | Why |
|---|---|---|
| `APP_AUTH_CLEAR_KEY` | `REPLACE_ME_APP_AUTH_CLEAR_KEY` | Sent as the `Auth-Clear-Key` header on every infra-plane request, including remote config/report fetches. **Operator must replace** with the credential issued by infra-plane. |
| `APP_ACCESS_TOKEN` | `REPLACE_ME_APP_ACCESS_TOKEN` | Bearer-style access token asserted by `InfraPlaneAdapter.checkBeforeProcessing`. **Operator must replace.** |
| `INFR_VAULT_SECRET_PATH` / `INFR_VAULT_SECRET_TOKEN` | — (absent) | Only parsed when `VAULT_USE=true`; ignored here. See `vault-secrets/secrets.md`. |

Secret values are held as `char[]` and wiped after startup; they must never
appear in logs or committed files.
