# HAS_REMOTE_CONFIG

## Name

`HAS_REMOTE_CONFIG`

## Type

**Boolean** — `true` or `false` (case-insensitive).

## Category

Infrastructure configuration

## Required when

Phase 2 of the L1 start — when core `CORE_AUTO_START=true`.

## Purpose

Whether this application owns a remote configuration document stored in infra-plane. With `true` the owned-entities request builder can fetch it by `REMOTE_CONFIG_NAME`.

## Example

```bash
export HAS_REMOTE_CONFIG=true
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureConfigurationsBuilder` | `tryToLoad()` — via `Parse` |
| `InfrastructureStatusCommand` | displays in `$ infrastructure-stats` / `$ infr-stats` |

## Stored in

`InfrastructureConfigurations.HAS_REMOTE_CONFIG` (additional module `"infrastructure-configurations"`)
