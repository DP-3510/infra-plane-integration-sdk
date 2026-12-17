# INFRASTRUCTURE_SERVER_PROTOCOL

## Name

`INFRASTRUCTURE_SERVER_PROTOCOL`

## Type

**String** — expected values `http` or `https`; parsed by
`LxEnvironmentInt.parseString` (no enum validation at parse time).

## Category

Infrastructure configuration

## Required when

L1 bootstrap — when core `MAIN_MODULE_CORE_AUTO_START=true`. Required and
non-empty; a parse failure fails the whole `InfrastructureModule` build.

## Default

None — required. There is no fallback value.

## Purpose

Protocol of the infra-plane server. Folded with host and port into the
derived `INFRASTRUCTURE_SERVER_ADDR` (`"<protocol>://<host>:<port>"`) used by
every request builder as the base URL.

## Example

```bash
export INFRASTRUCTURE_SERVER_PROTOCOL=https
```

Plain-HTTP deployments set `http` and leave all TLS variables unset — see
[expl/environment/infrastructure-http.env.example](../../../../../expl/environment/infrastructure-http.env.example).

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureModuleBuilder` | `tryToLoad()` — `environment.parseString("INFRASTRUCTURE_SERVER_PROTOCOL")` at `builders/env/modules/InfrastructureModuleBuilder.java:33-34` |
| `InfrastructureModule` | constructor — folds into `INFRASTRUCTURE_SERVER_ADDR` |
| `InfrastructureStatusCommand` | displays in `$ infra-stats` |

## Stored in

`InfrastructureModule.INFRASTRUCTURE_SERVER_PROTOCOL` and the derived
`InfrastructureModule.INFRASTRUCTURE_SERVER_ADDR` (additional module
`"infrastructure-module"`)

## Related variables

- [INFRASTRUCTURE_SERVER_HOST.md](INFRASTRUCTURE_SERVER_HOST.md)
- [INFRASTRUCTURE_SERVER_PORT.md](INFRASTRUCTURE_SERVER_PORT.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
