# IS_SERVER

## Name

`IS_SERVER`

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

Marks the application as a server for the infra-plane integration.
Informational for request building; displayed by `$ infra-stats`.

## Example

```bash
export IS_SERVER=false
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureModuleBuilder` | `tryToLoad()` — `environment.parseBoolean("IS_SERVER")` at `builders/env/modules/InfrastructureModuleBuilder.java:29` |
| `InfrastructureStatusCommand` | displays in `$ infra-stats` |

## Stored in

`InfrastructureModule.IS_SERVER` (additional module `"infrastructure-module"`)

## Related variables

- [IS_SERVICE.md](IS_SERVICE.md) — the complementary role flag
- [IS_CONNECTED_TO_INFRASTRUCTURE.md](IS_CONNECTED_TO_INFRASTRUCTURE.md) — master switch for secret loading

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
