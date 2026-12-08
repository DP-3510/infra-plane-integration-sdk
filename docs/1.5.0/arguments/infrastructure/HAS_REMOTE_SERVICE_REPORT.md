# HAS_REMOTE_SERVICE_REPORT

## Name

`HAS_REMOTE_SERVICE_REPORT`

## Type

**Boolean** — `true` or `false` (case-insensitive).

## Category

Infrastructure configuration

## Required when

Phase 2 of the L1 start — when core `CORE_AUTO_START=true`.

## Purpose

Whether this application owns a remote service report document in infra-plane. NOTE: due to a known builder bug the stored value currently mirrors `HAS_REMOTE_CONFIG` — see [known-issues](../../known-issues.md).

## Example

```bash
export HAS_REMOTE_SERVICE_REPORT=false
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureConfigurationsBuilder` | `tryToLoad()` — via `Parse` |
| `InfrastructureStatusCommand` | displays in `$ infrastructure-stats` / `$ infr-stats` |

## Stored in

`InfrastructureConfigurations.HAS_REMOTE_SERVICE_REPORT` (additional module `"infrastructure-configurations"`)
