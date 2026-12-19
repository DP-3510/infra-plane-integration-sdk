# MAIN_MODULE_NEVER_TERMINATE_MODE

## Name

`MAIN_MODULE_NEVER_TERMINATE_MODE`

## Type

**Boolean** — `true` or `false` (case-insensitive); core-owned, read at
shutdown-call time.

## Category

Core shutdown configuration — **pointer page** (canonical docs in core).

## Default

`false` — an absent or empty variable behaves exactly like `false`.

## Purpose

Suppresses every **failure-status** shutdown
(`ShutdownControllerModule.shutdown(status)` with `status != 0`) for the
whole application lifetime, so the process stays alive for operator access
instead of tearing down. A suppressed call returns a `WARNING`
`ProcessingResult` naming the flag; it never claims the shutdown latch,
never marks the lifecycle, never runs teardown, and never invokes the
`SHUTDOWN_HANDLER`. `status == 0` (`$ terminate`, `stop()`,
`GracefulStop`) is **never** suppressed. Every suppressed call re-invokes
the terminal keep-alive and suppresses only when it succeeds; when both
survivable flags are set this flag is evaluated first and subsumes failsafe
for `status != 0`.

## SDK relevance

The flag governs **only** `ShutdownControllerModule.shutdown(...)`. SDK
and L2 exit paths bypass it entirely: `L1AppStarter` returns a
`ProcessingResult` and never calls `System.exit`, so a consumer that exits
with raw `System.exit(1)` on a failure result is unaffected by this flag.
The SDK never invokes `ShutdownControllerModule` itself — suppression only
helps consumers that route failures through core's shutdown controller.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/main/MAIN_MODULE_NEVER_TERMINATE_MODE.md>
- Core parsing source: `core/lifecycle/ShutdownControllerModule`
  (`isShutdownModeFlagEnabled` / `evaluateShutdownSuppression`)

## Related variables

- [MAIN_MODULE_FAILSAFE_MODE.md](MAIN_MODULE_FAILSAFE_MODE.md)
  — bootstrap-window-scoped suppression of failure-status shutdowns
- [CORE_DEFAULT_PRESET_FALLBACK.md](CORE_DEFAULT_PRESET_FALLBACK.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-19
