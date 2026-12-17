# IS_CONNECTED_TO_INFRASTRUCTURE

## Name

`IS_CONNECTED_TO_INFRASTRUCTURE`

## Type

**Boolean** — `true` or `false` (case-insensitive), parsed by
`LxEnvironmentInt.parseBoolean`.

## Category

Infrastructure configuration

## Required when

L1 bootstrap — when core `MAIN_MODULE_CORE_AUTO_START=true`. Required and
non-empty; a parse failure fails the whole `InfrastructureModule` build.

## Default

None — required. There is no fallback value.

## Purpose

Master switch of the SDK integration: with `false` both secret loaders refuse
to run (`LogStatus.SECURITY` errors — "this application is not signed as
connected to infrastructure") and no infra-plane communication is intended.
With `true` the secret loaders read the infrastructure secrets (environment
or Vault) and the request builders may talk to the infra-plane server.

## Example

```bash
export IS_CONNECTED_TO_INFRASTRUCTURE=true
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureModuleBuilder` | `tryToLoad()` — `environment.parseBoolean("IS_CONNECTED_TO_INFRASTRUCTURE")` at `builders/env/modules/InfrastructureModuleBuilder.java:31` |
| `InfrastructureSecretsEnvLoader` | `tryToLoad()` — SECURITY gate before reading `APP_*` env vars |
| `InfrastructureSecretsLoader` | `processing()` — SECURITY gate before the Vault fetch |
| `InfrastructureStatusCommand` | displays in `$ infra-stats` |

## Stored in

`InfrastructureModule.IS_CONNECTED_TO_INFRASTRUCTURE` (additional module
`"infrastructure-module"`)

## Related variables

- [secrets/APP_AUTH_CLEAR_KEY.md](../secrets/APP_AUTH_CLEAR_KEY.md) and
  [secrets/APP_ACCESS_TOKEN.md](../secrets/APP_ACCESS_TOKEN.md) — required
  when this is `true` and `VAULT_USE=false`
- [secrets/INFR_VAULT_SECRET_PATH.md](../secrets/INFR_VAULT_SECRET_PATH.md)
  and [secrets/INFR_VAULT_SECRET_TOKEN.md](../secrets/INFR_VAULT_SECRET_TOKEN.md)
  — required when this is `true` and `VAULT_USE=true`
- Core-owned `VAULT_USE` — see [../core/](../core/) policy note

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
