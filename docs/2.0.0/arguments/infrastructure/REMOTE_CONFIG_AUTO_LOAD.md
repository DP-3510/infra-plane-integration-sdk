# REMOTE_CONFIG_AUTO_LOAD

## Name

`REMOTE_CONFIG_AUTO_LOAD`

## Type

**Boolean** — `true` or `false` (case-insensitive).

## Category

Infrastructure configuration

## Required when

Phase 2 of the L1 start — when core `CORE_AUTO_START=true`.

## Purpose

Hints consuming applications that the remote configuration should be loaded automatically on boot.

## Example

```bash
export REMOTE_CONFIG_AUTO_LOAD=true
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureModuleBuilder` | `tryToLoad()` — via `Parse` |
| `InfrastructureStatusCommand` | displays in `$ infra-stats` |

## Stored in

`InfrastructureModule.REMOTE_CONFIG_AUTO_LOAD` (additional module `"infrastructure-module"`)
