# TERMINAL_PROGRESS_IS_CUSTOM

## Name

`TERMINAL_PROGRESS_IS_CUSTOM`

## Type

**Boolean**; core-owned, parsed by core's progress module builder.

## Category

Core progress/terminal-rendering configuration — **pointer page** (canonical
docs in core).

## Default

`true` — an absent or empty variable behaves exactly like `true`.

## Purpose

Controls whether core's `ProgressModuleBuilder` parses the module's custom
environment variables (every `TERMINAL_PROGRESS_*` width, column-cap, blink,
and visible-row knob). When set to `false`, every sibling
`TERMINAL_PROGRESS_*` variable is ignored and the module is rebuilt with an
empty environment — pure defaults — exactly as if none of them were set. An
invalid non-empty value fails the module build.

## SDK relevance

The SDK's L1 bootstrap explicitly builds and registers core's
`ProgressModule` via `L1ModuleBuilderController.buildCoreConfigModules()` (see
[../../../../api/components/L1ModuleBuilderController.md](../../../../api/components/L1ModuleBuilderController.md)),
so this flag gates whether the `TERMINAL_PROGRESS_*` surface actually applies
to an SDK application's terminal progress rendering or pure defaults are
forced. Setting it to `false` silently ignores **all** sibling
`TERMINAL_PROGRESS_*` variables; an invalid value fails the module build and
therefore fails L1 bootstrap.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/progress/TERMINAL_PROGRESS_IS_CUSTOM.md>
- Core parsing source: `core/builders/env/modules/ProgressModuleBuilder.java`
  (`environment.parseBoolean("TERMINAL_PROGRESS_IS_CUSTOM", true)` in core's
  `ProgressModuleBuilder`)

## Related variables

- `TERMINAL_PROGRESS_*` group index:
  <https://github.com/DP-3510/core/tree/main/docs/reference/configuration/variables/progress>

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
