# INFRASTRUCTURE_SERVER_PORT

## Name

`INFRASTRUCTURE_SERVER_PORT`

## Type

**Port (integer)** — parsed by `LxEnvironmentInt.parsePort`; must be a valid
port number.

## Category

Infrastructure configuration

## Required when

L1 bootstrap — when core `MAIN_MODULE_CORE_AUTO_START=true`. Required and
non-empty; a parse failure fails the whole `InfrastructureModule` build.

## Default

None — required. There is no fallback value.

## Purpose

Port of the infra-plane server. Folded into the derived
`INFRASTRUCTURE_SERVER_ADDR` used by every request builder.

## Example

```bash
export INFRASTRUCTURE_SERVER_PORT=8443
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureModuleBuilder` | `tryToLoad()` — `environment.parsePort("INFRASTRUCTURE_SERVER_PORT")` at `builders/env/modules/InfrastructureModuleBuilder.java:39-40` |
| `InfrastructureModule` | constructor — folds into `INFRASTRUCTURE_SERVER_ADDR` |
| `InfrastructureStatusCommand` | displays in `$ infra-stats` |

## Stored in

`InfrastructureModule.INFRASTRUCTURE_SERVER_PORT` and the derived
`InfrastructureModule.INFRASTRUCTURE_SERVER_ADDR` (additional module
`"infrastructure-module"`)

## Related variables

- [INFRASTRUCTURE_SERVER_PROTOCOL.md](INFRASTRUCTURE_SERVER_PROTOCOL.md)
- [INFRASTRUCTURE_SERVER_HOST.md](INFRASTRUCTURE_SERVER_HOST.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
