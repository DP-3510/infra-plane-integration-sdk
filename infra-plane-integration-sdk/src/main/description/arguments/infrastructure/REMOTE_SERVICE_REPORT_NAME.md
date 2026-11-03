# REMOTE_SERVICE_REPORT_NAME

## Name

`REMOTE_SERVICE_REPORT_NAME`

## Type

**String** — document id inside infra-plane.

## Category

Infrastructure configuration

## Required when

Phase 2 of the L1 start — when core `CORE_AUTO_START=true`.

## Purpose

Id of the remote service report document owned by this application.

## Example

```bash
export REMOTE_SERVICE_REPORT_NAME=my-app-report
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureConfigurationsBuilder` | `tryToLoad()` — via `Parse` |
| `InfrastructureStatusCommand` | displays in `$ infrastructure-stats` / `$ infr-stats` |

## Stored in

`InfrastructureConfigurations.REMOTE_SERVICE_REPORT_NAME` (additional module `"infrastructure-configurations"`)
