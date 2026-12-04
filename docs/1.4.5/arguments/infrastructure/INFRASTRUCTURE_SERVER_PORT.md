# INFRASTRUCTURE_SERVER_PORT

## Name

`INFRASTRUCTURE_SERVER_PORT`

## Type

**Port (Integer)** — a number between 1 and 65535.

## Category

Infrastructure configuration

## Required when

Phase 2 of the L1 start — when core `CORE_AUTO_START=true`.

## Purpose

Port of the infra-plane server. Folded into `INFRASTRUCTURE_SERVER_ADDR`.

## Example

```bash
export INFRASTRUCTURE_SERVER_PORT=8443
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureConfigurationsBuilder` | `tryToLoad()` — via `Parse` |
| `InfrastructureStatusCommand` | displays in `$ infrastructure-stats` / `$ infr-stats` |

## Stored in

`InfrastructureConfigurations.INFRASTRUCTURE_SERVER_PORT` (additional module `"infrastructure-configurations"`)
