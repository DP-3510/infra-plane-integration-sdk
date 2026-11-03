# INFRASTRUCTURE_SERVER_HOST

## Name

`INFRASTRUCTURE_SERVER_HOST`

## Type

**String** — hostname or IP.

## Category

Infrastructure configuration

## Required when

Phase 2 of the L1 start — when core `CORE_AUTO_START=true`.

## Purpose

Host of the infra-plane server. Folded into `INFRASTRUCTURE_SERVER_ADDR`.

## Example

```bash
export INFRASTRUCTURE_SERVER_HOST=infra-plane.internal
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureConfigurationsBuilder` | `tryToLoad()` — via `Parse` |
| `InfrastructureStatusCommand` | displays in `$ infrastructure-stats` / `$ infr-stats` |

## Stored in

`InfrastructureConfigurations.INFRASTRUCTURE_SERVER_HOST` (additional module `"infrastructure-configurations"`)
