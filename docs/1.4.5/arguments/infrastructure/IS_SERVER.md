# IS_SERVER

## Name

`IS_SERVER`

## Type

**Boolean** — `true` or `false` (case-insensitive).

## Category

Infrastructure configuration

## Required when

Phase 2 of the L1 start — when core `CORE_AUTO_START=true`.

## Purpose

Marks the application as a server. Informational for the infra-plane integration and shown by the status commands.

## Example

```bash
export IS_SERVER=false
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureConfigurationsBuilder` | `tryToLoad()` — via `Parse` |
| `InfrastructureStatusCommand` | displays in `$ infrastructure-stats` / `$ infr-stats` |

## Stored in

`InfrastructureConfigurations.IS_SERVER` (additional module `"infrastructure-configurations"`)
