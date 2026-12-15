# IS_SERVICE

## Name

`IS_SERVICE`

## Type

**Boolean** — `true` or `false` (case-insensitive).

## Category

Infrastructure configuration

## Required when

Phase 2 of the L1 start — when core `CORE_AUTO_START=true`.

## Purpose

Marks the application as a service. Informational for the infra-plane integration and shown by the status commands.

## Example

```bash
export IS_SERVICE=true
```

## Used by

| Class | Method |
|-------|--------|
| `InfrastructureModuleBuilder` | `tryToLoad()` — via `Parse` |
| `InfrastructureStatusCommand` | displays in `$ infra-stats` |

## Stored in

`InfrastructureModule.IS_SERVICE` (additional module `"infrastructure-module"`)
