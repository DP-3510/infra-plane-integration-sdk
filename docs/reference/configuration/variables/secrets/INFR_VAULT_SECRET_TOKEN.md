# INFR_VAULT_SECRET_TOKEN

## Name

`INFR_VAULT_SECRET_TOKEN`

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

Vault token sent in the `X-Vault-Token` request header when
`InfrastructureSecretsLoader` fetches the infrastructure secrets document.
Paired with `INFR_VAULT_SECRET_PATH`; both entries are removed from the secret
store after a successful load (cleanup failure is a `LogStatus.WARNING`, not
fatal).

## Example

```bash
export INFR_VAULT_SECRET_TOKEN=REPLACE_ME
```

See
[expl/environment/vault-secrets.env.example](../../../../../expl/environment/vault-secrets.env.example)
and
[expl/environment/vault-mtls.env.example](../../../../../expl/environment/vault-mtls.env.example)
for the token-plus-mTLS variant.

## Used by

| Class | Method |
|-------|--------|
| `VaultSecretsEnvLoader` | `tryToLoad()` — `environment.parseCharArray("INFR_VAULT_SECRET_TOKEN")` at `loaders/env/secrets/VaultSecretsEnvLoader.java:59`, stored via `secretsManager.put` |
| `InfrastructureSecretsLoader` | `processing()` — existence gate, `VaultServerAdapterModule.fetchSecrets(client, secretManager, "INFR_VAULT_SECRET_PATH", "INFR_VAULT_SECRET_TOKEN")`, post-load `secretManager.remove` (`loaders/remote/secrets/InfrastructureSecretsLoader.java:96,109,128-133`) |

## Stored in

`LxSecretStoreInt` under key `"INFR_VAULT_SECRET_TOKEN"` — transient; removed
after the Vault fetch completes.

## Related variables

- [INFR_VAULT_SECRET_PATH.md](INFR_VAULT_SECRET_PATH.md) — KV-v2 path companion
- [APP_AUTH_CLEAR_KEY.md](APP_AUTH_CLEAR_KEY.md) /
  [APP_ACCESS_TOKEN.md](APP_ACCESS_TOKEN.md) — the secrets fetched through this path
- Core-owned `VAULT_USE`, `VAULT_HOST`, `VAULT_PORT`, `VAULT_PROTOCOL` and the
  mTLS variables — see [../core/README.md](../core/README.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
