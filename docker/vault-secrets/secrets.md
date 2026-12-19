# secrets.env — SDK secret variables

Active path: **Vault secrets**. Requires `VAULT_USE=true` on the core (L0)
side with a reachable Vault — with it enabled, `APP_*` env vars are ignored
and `VaultSecretsEnvLoader` requires the `INFR_VAULT_*` pair; a missing or
unreachable document is a hard L1 bootstrap error.

| Variable | Value | Why |
|---|---|---|
| `INFR_VAULT_SECRET_PATH` | `REPLACE_ME_VAULT_SECRET_PATH` | KV-v2 document path (must include the `/data/` segment) whose payload contains `APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN` — see `expl/vault/vault-expectations.md`. **Operator must set** the real path — deployment-specific. |
| `INFR_VAULT_SECRET_TOKEN` | `REPLACE_ME_VAULT_SECRET_TOKEN` | Vault token sent as the `X-Vault-Token` header when fetching the document. **Operator must set** a valid, scoped token. |
| `APP_AUTH_CLEAR_KEY` | — (absent) | Read from the Vault document, not env — setting it here would be ignored under `VAULT_USE=true`. |
| `APP_ACCESS_TOKEN` | — (absent) | Same as `APP_AUTH_CLEAR_KEY`. |

Both `INFR_VAULT_*` values are removed from the secret store after a
successful fetch. Secret values are held as `char[]` and wiped after
startup; they must never appear in logs or committed files.
