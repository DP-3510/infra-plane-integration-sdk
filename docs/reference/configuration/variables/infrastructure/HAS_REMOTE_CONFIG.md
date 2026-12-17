# HAS_REMOTE_CONFIG

## Name

`HAS_REMOTE_CONFIG`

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

Whether this application owns a remote configuration document stored in
infra-plane. With `true` the owned-entities request builders can fetch it by
`REMOTE_CONFIG_NAME`; with `false` the remote-config paths refuse with an
error.

## Example

```bash
export HAS_REMOTE_CONFIG=true
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureModuleBuilder` | `tryToLoad()` — `environment.parseBoolean("HAS_REMOTE_CONFIG")` at `builders/env/modules/InfrastructureModuleBuilder.java:42` |
| `OwnedEntitesRequestsBuilder` / `InfraPlaneAdapter` | gate remote-config requests on the stored flag |
| `InfrastructureStatusCommand` | displays in `$ infra-stats` |

## Stored in

`InfrastructureModule.HAS_REMOTE_CONFIG` (additional module
`"infrastructure-module"`)

## Related variables

- [REMOTE_CONFIG_NAME.md](REMOTE_CONFIG_NAME.md) — document id used when this is `true`
- [REMOTE_CONFIG_AUTO_LOAD.md](REMOTE_CONFIG_AUTO_LOAD.md) — consumer hint
- [HAS_REMOTE_SERVICE_REPORT.md](HAS_REMOTE_SERVICE_REPORT.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
