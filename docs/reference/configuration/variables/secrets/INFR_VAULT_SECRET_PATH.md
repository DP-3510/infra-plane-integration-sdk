# INFR_VAULT_SECRET_PATH

## Name

`INFR_VAULT_SECRET_PATH`

## Type

**Secret (`char[]`)** — non-empty; loaded into the `LxSecretStoreInt` secret
store, never logged.

## Category

Infrastructure secrets (Vault addressing)

## Required when

`IS_CONNECTED_TO_INFRASTRUCTURE=true` **and** core `VAULT_USE=true` — parsed
from the environment by `VaultSecretsEnvLoader` during
`loadRemoteSecrets()`. When `VAULT_USE=false` the loader skips with an
INFO-success message and the variable is not read. Missing or unparsable
values fail with `"Failed load INFR_VAULT_SECRETS."` (`LogStatus.ERROR`).

## Default

None — required on the Vault path. There is no fallback value.

## Purpose

KV-v2 secret path of the document that holds this application's
infrastructure secrets (`APP_AUTH_CLEAR_KEY`, `APP_ACCESS_TOKEN`).
`InfrastructureSecretsLoader` passes the stored value to
`VaultServerAdapterModule.fetchSecrets` together with
`INFR_VAULT_SECRET_TOKEN`; after a successful load the SDK **removes** both
`INFR_VAULT_SECRET_*` entries from the secret store (cleanup failure is a
`LogStatus.WARNING`, not fatal).

## Example

```bash
export INFR_VAULT_SECRET_PATH=secret/data/apps/my-service/infrastructure
```

Do **not** place `APP_ACCESS_TOKEN` or `APP_AUTH_CLEAR_KEY` values in this
path's environment — they belong inside the Vault document. See
[expl/environment/vault-secrets.env.example](../../../../../expl/environment/vault-secrets.env.example).

## Used by

| Class | Method |
|-------|--------|
| `VaultSecretsEnvLoader` | `tryToLoad()` — `environment.parseCharArray("INFR_VAULT_SECRET_PATH")` at `loaders/env/secrets/VaultSecretsEnvLoader.java:58`, stored via `secretsManager.put` |
| `InfrastructureSecretsLoader` | `processing()` — existence gate, `VaultServerAdapterModule.fetchSecrets(client, secretManager, "INFR_VAULT_SECRET_PATH", "INFR_VAULT_SECRET_TOKEN")`, post-load `secretManager.remove` (`loaders/remote/secrets/InfrastructureSecretsLoader.java:96,109,128-133`) |

## Stored in

`LxSecretStoreInt` under key `"INFR_VAULT_SECRET_PATH"` — transient; removed
after the Vault fetch completes.

## Related variables

- [INFR_VAULT_SECRET_TOKEN.md](INFR_VAULT_SECRET_TOKEN.md) — Vault token companion
- [APP_AUTH_CLEAR_KEY.md](APP_AUTH_CLEAR_KEY.md) /
  [APP_ACCESS_TOKEN.md](APP_ACCESS_TOKEN.md) — the secrets fetched through this path
- Core-owned `VAULT_USE`, `VAULT_HOST`, `VAULT_PORT`, `VAULT_PROTOCOL` — see
  [../core/README.md](../core/README.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
