# APP_ACCESS_TOKEN

## Name

`APP_ACCESS_TOKEN`

## Type

**Secret (char[])** — non-empty, loaded into `SecretManager`, never logged.

## Category

Infrastructure secrets

## Required when

Phase 2 — when `IS_CONNECTED_TO_INFRASTRUCTURE=true` and core's `VAULT_USE=false`.
With Vault in use the value comes from the Vault response instead; the loader now fails fast
when the key is missing from either source.

## Purpose

Access token for the infra-plane service. Kept in `SecretManager` next to
`APP_AUTH_CLEAR_KEY` for the request builders.

## Example

```bash
export APP_ACCESS_TOKEN=access-token-value
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureSecretsEnvLoader` | `tryToLoad()` — via `Parse.toCharArray()` |
| `InfrastructureSecretsLoader` | `putSecrets()` — from Vault response |

## Stored in

`SecretManager` under key `"APP_ACCESS_TOKEN"`
