# REMOTE_CONFIG_NAME

## Name

`REMOTE_CONFIG_NAME`

## Type

**String** — document id inside infra-plane.

## Category

Infrastructure configuration

## Required when

Phase 2 of the L1 start — when core `CORE_AUTO_START=true`.

## Purpose

Id of the remote configuration document owned by this application. Used by `OwnedEntitesRequestsBuilder.fetchOwnedConfigById()` and shown by the status commands.

## Example

```bash
export REMOTE_CONFIG_NAME=my-app-config
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureConfigurationsBuilder` | `tryToLoad()` — via `Parse` |
| `InfrastructureStatusCommand` | displays in `$ infrastructure-stats` / `$ infr-stats` |

## Stored in

`InfrastructureConfigurations.REMOTE_CONFIG_NAME` (additional module `"infrastructure-configurations"`)
