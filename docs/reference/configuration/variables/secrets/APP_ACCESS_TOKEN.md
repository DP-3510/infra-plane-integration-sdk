# APP_ACCESS_TOKEN

## Name

`APP_ACCESS_TOKEN`

## Type

**Secret (`char[]`)** — non-empty; loaded into the `LxSecretStoreInt` secret
store, never logged.

## Category

Infrastructure secrets

## Required when

- `IS_CONNECTED_TO_INFRASTRUCTURE=true` **and** `VAULT_USE=false` → read from
  the environment by `InfrastructureSecretsEnvLoader`.
- `IS_CONNECTED_TO_INFRASTRUCTURE=true` **and** `VAULT_USE=true` → read from
  the Vault response by `InfrastructureSecretsLoader` (the env var is **not**
  consulted in this mode).

Missing in either source is a hard failure: the loaders end with
`"Cannot proceed, secret [APP_ACCESS_TOKEN] is missing."`
(`LogStatus.SECURITY`).

## Default

None — required on the active secret path. There is no fallback value.

## Purpose

Access token for the infra-plane service, kept in the `LxSecretStoreInt`
secret store next to `APP_AUTH_CLEAR_KEY`. The SDK enforces its **presence**
before adapter use (`InfraPlaneAdapter.checkBeforeProcessing` refuses with a
`LogStatus.SECURITY` error when the key is absent); the token value itself is
part of the application/infra-plane access contract.

## Example

```bash
export APP_ACCESS_TOKEN=access-token-value
```

For Vault deployments the value lives at the `APP_ACCESS_TOKEN` key inside
the secret document addressed by `INFR_VAULT_SECRET_PATH` — see
[expl/vault/vault-expectations.md](../../../../../expl/vault/vault-expectations.md).

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureSecretsEnvLoader` | `tryToLoad()` — `environment.parseCharArray("APP_ACCESS_TOKEN")` at `loaders/env/secrets/InfrastructureSecretsEnvLoader.java:72`, stored via `secretsManager.put` |
| `InfrastructureSecretsLoader` | `requireText(dataNode, "APP_ACCESS_TOKEN")` + `putSecrets()` — from the Vault response (`loaders/remote/secrets/InfrastructureSecretsLoader.java:58-74,121`) |
| `InfraPlaneAdapter` | `checkBeforeProcessing` — presence gate (`tools/adapters/infra_plane/InfraPlaneAdapter.java:113-114`) |

## Stored in

`LxSecretStoreInt` under key `"APP_ACCESS_TOKEN"`

## Related variables

- [APP_AUTH_CLEAR_KEY.md](APP_AUTH_CLEAR_KEY.md) — the companion secret sent as `Auth-Clear-Key`
- [INFR_VAULT_SECRET_PATH.md](INFR_VAULT_SECRET_PATH.md) /
  [INFR_VAULT_SECRET_TOKEN.md](INFR_VAULT_SECRET_TOKEN.md) — Vault addressing
  when `VAULT_USE=true`
- Core-owned `VAULT_USE` — see [../core/README.md](../core/README.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
