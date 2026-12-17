# REMOTE_CONFIG_AUTO_LOAD

## Name

`REMOTE_CONFIG_AUTO_LOAD`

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

Hints consuming applications that the remote configuration identified by
`REMOTE_CONFIG_NAME` should be loaded automatically on boot. Informational —
the SDK stores and displays the flag; the actual auto-load behavior belongs to
the consuming application.

## Example

```bash
export REMOTE_CONFIG_AUTO_LOAD=true
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureModuleBuilder` | `tryToLoad()` — `environment.parseBoolean("REMOTE_CONFIG_AUTO_LOAD")` at `builders/env/modules/InfrastructureModuleBuilder.java:47-48` |
| `InfrastructureStatusCommand` | displays in `$ infra-stats` |

## Stored in

`InfrastructureModule.REMOTE_CONFIG_AUTO_LOAD` (additional module
`"infrastructure-module"`)

## Related variables

- [HAS_REMOTE_CONFIG.md](HAS_REMOTE_CONFIG.md)
- [REMOTE_CONFIG_NAME.md](REMOTE_CONFIG_NAME.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
