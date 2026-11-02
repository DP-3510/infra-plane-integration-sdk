# APP_AUTH_CLEAR_KEY

## Name

`APP_AUTH_CLEAR_KEY`

## Type

**Secret (char[])** — non-empty, loaded into `SecretManager`, never logged.

## Category

Infrastructure secrets

## Required when

Phase 2 — when `IS_CONNECTED_TO_INFRASTRUCTURE=true`, `SSL_ENABLED=true` and core's
`VAULT_USE=false`. With Vault in use the value comes from the Vault response instead.

## Purpose

Authentication key sent by every infra-plane request in the `Auth-Clear-Key` header.
Read it via `ModuleManager.getSecretManager().use(...)`.

## Example

```bash
export APP_AUTH_CLEAR_KEY=clear-key-value
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureSecretsEnvLoader` | `tryToLoad()` — via `Parse.toCharArray()` |
| `InfrastructureSecretsLoader` | `putSecrets()` — from Vault response |
| `AnyDataRequestsBuilder` / `AdditionlRequestsBuilder` / `OwnedEntitesRequestsBuilder` | every request — `Auth-Clear-Key` header |

## Stored in

`SecretManager` under key `"APP_AUTH_CLEAR_KEY"`
