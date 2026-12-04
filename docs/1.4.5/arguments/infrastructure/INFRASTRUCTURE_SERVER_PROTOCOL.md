# INFRASTRUCTURE_SERVER_PROTOCOL

## Name

`INFRASTRUCTURE_SERVER_PROTOCOL`

## Type

**String** — `http` or `https`.

## Category

Infrastructure configuration

## Required when

Phase 2 of the L1 start — when core `CORE_AUTO_START=true`.

## Purpose

Protocol of the infra-plane server. Folded into `INFRASTRUCTURE_SERVER_ADDR` used by every request builder.

## Example

```bash
export INFRASTRUCTURE_SERVER_PROTOCOL=https
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureConfigurationsBuilder` | `tryToLoad()` — via `Parse` |
| `InfrastructureStatusCommand` | displays in `$ infrastructure-stats` / `$ infr-stats` |

## Stored in

`InfrastructureConfigurations.INFRASTRUCTURE_SERVER_PROTOCOL` (additional module `"infrastructure-configurations"`)
