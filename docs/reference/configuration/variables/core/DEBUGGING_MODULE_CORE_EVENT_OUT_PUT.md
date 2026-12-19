# DEBUGGING_MODULE_CORE_EVENT_OUT_PUT

## Name

`DEBUGGING_MODULE_CORE_EVENT_OUT_PUT`

## Type

**Boolean** — `true` or `false` (case-insensitive); core-owned, parsed by
core's `DebuggingModuleBuilder`.

## Category

Core debugging configuration — **pointer page** (canonical docs in core).

## Default

`true` — an absent or empty variable behaves exactly like `true`.

## Purpose

Gates `LogEventCategory.CORE` events — core-infrastructure
management/security audit events (registry operations,
root-protection mode selection, module-registry operations, lifecycle
state changes, shutdown steps, token lifecycle events) — on the **console**
channel. On console a CORE-category event prints only when **both** this
toggle and the per-status `DEBUGGING_MODULE_*_OUT_PUT` toggle for its
`LogStatus` are enabled: a CORE-category `INFO` line honors
`DEBUGGING_MODULE_INFO_OUT_PUT` (default `false` in the SDK templates), a
`WARNING` line honors `DEBUGGING_MODULE_WARNING_OUT_PUT`, and so on. It is
the category counterpart of `DEBUGGING_MODULE_CORE_OUT_PUT`, which gates
the `LogStatus.CORE` *severity* — the two `CORE` names are separate
dimensions. An invalid non-empty value fails the debugging module build.

## SDK relevance

Core bootstrap/registry/token audit events the consumer sees during L1
bootstrap are CORE-category: with this toggle `false`, or with a matching
per-status toggle off (e.g. `DEBUGGING_MODULE_INFO_OUT_PUT=false`), those
lines are suppressed from console even though the events still traverse
the interceptor chain. Defaults preserve current behavior; the SDK env
templates set it to `true` next to `DEBUGGING_MODULE_CORE_OUT_PUT`.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/debugging/DEBUGGING_MODULE_CORE_EVENT_OUT_PUT.md>
- Core parsing source: `core/builders/env/modules/DebuggingModuleBuilder.java`
  (`DebuggingModule.CORE_EVENT_OUT_PUT` field; consumed by
  `LogEventRouterModule.isCoreEventConsoleOutputEnabled()`)

## Related variables

- `DEBUGGING_MODULE_CORE_OUT_PUT` — `LogStatus.CORE` severity toggle
  (core-owned, not surfaced here)
- [FILE_LOGGING_CORE_EVENT_OUT_PUT.md](FILE_LOGGING_CORE_EVENT_OUT_PUT.md)
  — file-side category toggle

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-19
