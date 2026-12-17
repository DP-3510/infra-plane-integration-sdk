# INFRASTRUCTURE_SERVER_HOST

## Name

`INFRASTRUCTURE_SERVER_HOST`

## Type

**String** — hostname or IP address; parsed by
`LxEnvironmentInt.parseString`.

## Category

Infrastructure configuration

## Required when

L1 bootstrap — when core `MAIN_MODULE_CORE_AUTO_START=true`. Required and
non-empty; a parse failure fails the whole `InfrastructureModule` build.

## Default

None — required. There is no fallback value.

## Purpose

Host of the infra-plane server. Folded into the derived
`INFRASTRUCTURE_SERVER_ADDR` used by every request builder.

## Example

```bash
export INFRASTRUCTURE_SERVER_HOST=infra-plane.internal
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureModuleBuilder` | `tryToLoad()` — `environment.parseString("INFRASTRUCTURE_SERVER_HOST")` at `builders/env/modules/InfrastructureModuleBuilder.java:36-37` |
| `InfrastructureModule` | constructor — folds into `INFRASTRUCTURE_SERVER_ADDR` |
| `InfrastructureStatusCommand` | displays in `$ infra-stats` |

## Stored in

`InfrastructureModule.INFRASTRUCTURE_SERVER_HOST` and the derived
`InfrastructureModule.INFRASTRUCTURE_SERVER_ADDR` (additional module
`"infrastructure-module"`)

## Related variables

- [INFRASTRUCTURE_SERVER_PROTOCOL.md](INFRASTRUCTURE_SERVER_PROTOCOL.md)
- [INFRASTRUCTURE_SERVER_PORT.md](INFRASTRUCTURE_SERVER_PORT.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
