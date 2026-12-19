# secrets.env — SDK secret variables

This preset needs **no secrets**: `IS_CONNECTED_TO_INFRASTRUCTURE=false`
disables both secret paths before any variable is read.

| Variable | Value | Why |
|---|---|---|
| `APP_AUTH_CLEAR_KEY` | — (absent) | Required only when connected AND `VAULT_USE=false`; the env loader is skipped while disconnected. |
| `APP_ACCESS_TOKEN` | — (absent) | Same condition as `APP_AUTH_CLEAR_KEY`. |
| `INFR_VAULT_SECRET_PATH` | — (absent) | Required only when connected AND `VAULT_USE=true`; skipped here. |
| `INFR_VAULT_SECRET_TOKEN` | — (absent) | Same pair requirement as `INFR_VAULT_SECRET_PATH`. |

Secret values are held as `char[]` and wiped after startup; they must never
appear in logs or committed files. See `env-secrets/secrets.md` and
`vault-secrets/secrets.md` for the presets that activate each path.
