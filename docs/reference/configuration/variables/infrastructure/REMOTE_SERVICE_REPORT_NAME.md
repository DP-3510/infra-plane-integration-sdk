# REMOTE_SERVICE_REPORT_NAME

## Name

`REMOTE_SERVICE_REPORT_NAME`

## Type

**String** — document id inside infra-plane; parsed by
`LxEnvironmentInt.parseString`.

## Category

Infrastructure configuration

## Required when

L1 bootstrap — when core `MAIN_MODULE_CORE_AUTO_START=true`. Required and
non-empty even when `HAS_REMOTE_SERVICE_REPORT=false` (the builder has no
conditional parsing); use a placeholder such as `not-set` when unused.

## Default

None — required. There is no fallback value.

## Purpose

Id of the remote service report document owned by this application. Used by
the service-report request builders and shown by the status commands.

## Example

```bash
export REMOTE_SERVICE_REPORT_NAME=my-app-report
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureModuleBuilder` | `tryToLoad()` — `environment.parseString("REMOTE_SERVICE_REPORT_NAME")` at `builders/env/modules/InfrastructureModuleBuilder.java:54-55` |
| `OwnedEntitesRequestsBuilder` / `InfraPlaneAdapter` | service-report document id |
| `InfrastructureStatusCommand` | displays in `$ infra-stats` |

## Stored in

`InfrastructureModule.REMOTE_SERVICE_REPORT_NAME` (additional module
`"infrastructure-module"`)

## Related variables

- [HAS_REMOTE_SERVICE_REPORT.md](HAS_REMOTE_SERVICE_REPORT.md) — enables the service-report paths
- [REMOTE_CONFIG_NAME.md](REMOTE_CONFIG_NAME.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
