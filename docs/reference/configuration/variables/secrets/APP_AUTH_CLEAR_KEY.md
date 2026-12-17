# APP_AUTH_CLEAR_KEY

## Name

`APP_AUTH_CLEAR_KEY`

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
`"Cannot proceed, secret [APP_AUTH_CLEAR_KEY] is missing."`
(`LogStatus.SECURITY`).

## Default

None — required on the active secret path. There is no fallback value.

## Purpose

Authentication key sent by every infra-plane request in the
`Auth-Clear-Key` header. Read it via
`ModuleManager.getSecretManager().get("APP_AUTH_CLEAR_KEY")` — the request
builders do this internally.

## Example

```bash
export APP_AUTH_CLEAR_KEY=clear-key-value
```

For Vault deployments the value lives at the `APP_AUTH_CLEAR_KEY` key inside
the secret document addressed by `INFR_VAULT_SECRET_PATH` — see
[expl/vault/vault-expectations.md](../../../../../expl/vault/vault-expectations.md).

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureSecretsEnvLoader` | `tryToLoad()` — `environment.parseCharArray("APP_AUTH_CLEAR_KEY")` at `loaders/env/secrets/InfrastructureSecretsEnvLoader.java:62`, stored via `secretsManager.put` |
| `InfrastructureSecretsLoader` | `requireText(dataNode, "APP_AUTH_CLEAR_KEY")` + `putSecrets()` — from the Vault response (`loaders/remote/secrets/InfrastructureSecretsLoader.java:56-74,120`) |
| `BaseRequestsBuilder` | every infra-plane request — `Auth-Clear-Key` header (`tools/adapters/infra_plane/request_builders/BaseRequestsBuilder.java:51-59`) |
| `InfraPlaneAdapter` | `checkBeforeProcessing` — refuses adapter use when the secret is absent (`tools/adapters/infra_plane/InfraPlaneAdapter.java:108-109`) |

## Stored in

`LxSecretStoreInt` under key `"APP_AUTH_CLEAR_KEY"`

## Related variables

- [APP_ACCESS_TOKEN.md](APP_ACCESS_TOKEN.md) — the companion secret
- [INFR_VAULT_SECRET_PATH.md](INFR_VAULT_SECRET_PATH.md) /
  [INFR_VAULT_SECRET_TOKEN.md](INFR_VAULT_SECRET_TOKEN.md) — Vault addressing
  when `VAULT_USE=true`
- Core-owned `VAULT_USE` — see [../core/README.md](../core/README.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
