# REMOTE_CONFIG_NAME

## Name

`REMOTE_CONFIG_NAME`

## Type

**String** — document id inside infra-plane; parsed by
`LxEnvironmentInt.parseString`.

## Category

Infrastructure configuration

## Required when

L1 bootstrap — when core `MAIN_MODULE_CORE_AUTO_START=true`. Required and
non-empty even when `HAS_REMOTE_CONFIG=false` (the builder has no conditional
parsing); use a placeholder such as `not-set` when unused.

## Default

None — required. There is no fallback value.

## Purpose

Id of the remote configuration document owned by this application. Used by
`OwnedEntitesRequestsBuilder.fetchOwnedConfigById()` and shown by the status
commands.

## Example

```bash
export REMOTE_CONFIG_NAME=my-app-config
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureModuleBuilder` | `tryToLoad()` — `environment.parseString("REMOTE_CONFIG_NAME")` at `builders/env/modules/InfrastructureModuleBuilder.java:44-45` |
| `OwnedEntitesRequestsBuilder` | `fetchOwnedConfigById()` — document id argument |
| `InfrastructureStatusCommand` | displays in `$ infra-stats` |

## Stored in

`InfrastructureModule.REMOTE_CONFIG_NAME` (additional module
`"infrastructure-module"`)

## Related variables

- [HAS_REMOTE_CONFIG.md](HAS_REMOTE_CONFIG.md) — enables the remote-config paths
- [REMOTE_CONFIG_AUTO_LOAD.md](REMOTE_CONFIG_AUTO_LOAD.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
