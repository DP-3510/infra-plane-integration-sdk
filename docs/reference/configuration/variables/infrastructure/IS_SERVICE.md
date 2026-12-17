# IS_SERVICE

## Name

`IS_SERVICE`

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

Marks the application as a service for the infra-plane integration.
Informational for request building; displayed by `$ infra-stats`.

## Example

```bash
export IS_SERVICE=true
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureModuleBuilder` | `tryToLoad()` — `environment.parseBoolean("IS_SERVICE")` at `builders/env/modules/InfrastructureModuleBuilder.java:28` |
| `InfrastructureStatusCommand` | displays in `$ infra-stats` |

## Stored in

`InfrastructureModule.IS_SERVICE` (additional module `"infrastructure-module"`)

## Related variables

- [IS_SERVER.md](IS_SERVER.md) — the complementary role flag
- [IS_CONNECTED_TO_INFRASTRUCTURE.md](IS_CONNECTED_TO_INFRASTRUCTURE.md) — master switch for secret loading

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
