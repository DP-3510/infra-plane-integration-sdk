# IS_CONNECTED_TO_INFRASTRUCTURE

## Name

`IS_CONNECTED_TO_INFRASTRUCTURE`

## Type

**Boolean** — `true` or `false` (case-insensitive).

## Category

Infrastructure configuration

## Required when

Phase 2 of the L1 start — when core `CORE_AUTO_START=true`.

## Purpose

Master switch of the SDK: with `false` the infrastructure secret loaders skip themselves and no infra-plane communication is intended. With `true` the loaders read the infrastructure secrets from env (or Vault).

## Example

```bash
export IS_CONNECTED_TO_INFRASTRUCTURE=true
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureConfigurationsBuilder` | `tryToLoad()` — via `Parse` |
| `InfrastructureStatusCommand` | displays in `$ infrastructure-stats` / `$ infr-stats` |

## Stored in

`InfrastructureConfigurations.IS_CONNECTED_TO_INFRASTRUCTURE` (additional module `"infrastructure-configurations"`)
