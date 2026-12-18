# EXECUTION_MODULE_IS_CUSTOM

## Name

`EXECUTION_MODULE_IS_CUSTOM`

## Type

**Boolean**; core-owned, parsed by core's execution module builder.

## Category

Core execution configuration — **pointer page** (canonical docs in core).

## Default

`true` — an absent or empty variable behaves exactly like `true`.

## Purpose

Controls whether core's `ExecutionModuleBuilder` parses the module's custom
environment variables (every `EXECUTION_MODULE_*` ceiling, toggle, and
metrics knob). When set to `false`, every sibling `EXECUTION_MODULE_*`
variable is ignored and the module is rebuilt with an empty environment —
pure defaults — exactly as if none of them were set. An invalid non-empty
value fails the module build.

## SDK relevance

The SDK's L1 bootstrap explicitly builds and registers core's
`ExecutionModule` via `L1ModuleBuilderController.buildCoreConfigModules()` (see
[../../../../api/components/L1ModuleBuilderController.md](../../../../api/components/L1ModuleBuilderController.md)),
so this flag gates whether the `EXECUTION_MODULE_*` surface — including the
surfaced
[EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS](EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS.md)
— actually applies to an SDK application or pure defaults are forced.
Setting it to `false` silently ignores **all** sibling `EXECUTION_MODULE_*`
variables; an invalid value fails the module build and therefore fails L1
bootstrap.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/execution/EXECUTION_MODULE_IS_CUSTOM.md>
- Core parsing source: `core/builders/env/modules/ExecutionModuleBuilder.java`
  (`environment.parseBoolean("EXECUTION_MODULE_IS_CUSTOM", true)` in core's
  `ExecutionModuleBuilder`)

## Related variables

- [EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS.md](EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS.md)
  — the one surfaced sibling knob
- `EXECUTION_MODULE_*` group index:
  <https://github.com/DP-3510/core/tree/main/docs/reference/configuration/variables/execution>

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
