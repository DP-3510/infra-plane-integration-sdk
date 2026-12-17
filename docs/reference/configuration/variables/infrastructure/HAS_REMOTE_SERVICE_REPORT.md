# HAS_REMOTE_SERVICE_REPORT

## Name

`HAS_REMOTE_SERVICE_REPORT`

## Type

**Boolean** — `true` or `false` (case-insensitive), parsed by
`LxEnvironmentInt.parseBoolean`.

## Category

Infrastructure configuration

## Required when

L1 bootstrap — when core `MAIN_MODULE_CORE_AUTO_START=true`. Required and
non-empty; a parse failure fails the whole `InfrastructureModule` build.

## Default

None — required. There is no fallback value.

## Purpose

Whether this application owns a remote service report document in infra-plane.
With `true` the owned-entities request builders and `InfraPlaneAdapter`
service-report paths are enabled; with `false` they refuse with an error
(`"variable [infrastructureModule.HAS_REMOTE_SERVICE_REPORT] is false."`).

## Example

```bash
export HAS_REMOTE_SERVICE_REPORT=false
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureModuleBuilder` | `tryToLoad()` — `environment.parseBoolean("HAS_REMOTE_SERVICE_REPORT")` at `builders/env/modules/InfrastructureModuleBuilder.java:51-52` |
| `OwnedEntitesRequestsBuilder` | gates the service-report request builders |
| `InfraPlaneAdapter` | `checkBeforeProcessing`-adjacent gates on service-report calls |
| `InfrastructureStatusCommand` | displays in `$ infra-stats` |

## Stored in

`InfrastructureModule.HAS_REMOTE_SERVICE_REPORT` (additional module
`"infrastructure-module"`)

## Related variables

- [REMOTE_SERVICE_REPORT_NAME.md](REMOTE_SERVICE_REPORT_NAME.md) — document id used when this is `true`
- [HAS_REMOTE_CONFIG.md](HAS_REMOTE_CONFIG.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
