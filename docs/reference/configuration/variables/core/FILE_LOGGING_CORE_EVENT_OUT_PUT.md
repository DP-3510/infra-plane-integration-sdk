# FILE_LOGGING_CORE_EVENT_OUT_PUT

## Name

`FILE_LOGGING_CORE_EVENT_OUT_PUT`

## Type

**Boolean** — `true` or `false` (case-insensitive); core-owned, parsed by
core's `FileLoggingModuleBuilder`.

## Category

Core file-logging configuration — **pointer page** (canonical docs in
core).

## Default

`true` — an absent or empty variable behaves exactly like `true`.

## Purpose

Gates `LogEventCategory.CORE` events into the dedicated core-events file
channel (`FILE_LOGGING_CORE_EVENT_FILE_NAME`, default `core-events.log`).
The toggle is **orthogonal to the per-status `FILE_LOGGING_*_OUT_PUT`
toggles**: CORE-category events are written only to the dedicated file —
never mixed into `core.log` or the per-type files — regardless of
`FILE_LOGGING_MODE`, and are never gated by severity toggles. CORE file
writes flush immediately so audit events reach the file even when the
process dies before the buffered flush threshold. File output
additionally requires `FILE_LOGGING_ENABLED=true` and
`FILE_LOGGING_BASE_DIRECTORY`. An invalid non-empty value fails the
file-logging module build.

## SDK relevance

The SDK's env templates keep `FILE_LOGGING_ENABLED=false`, so this toggle
is inert until the consumer enables core file logging; when enabled, it
decides whether the core bootstrap/registry/token audit events produced
during `L1AppStarter` bootstrap are captured in the `core-events.log`
channel. Defaults preserve current behavior; the SDK env templates set it
to `true` next to `FILE_LOGGING_CORE_OUT_PUT`.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/file-logging/FILE_LOGGING_CORE_EVENT_OUT_PUT.md>
- Core parsing source: `core/builders/env/modules/FileLoggingModuleBuilder.java`
  (`FileLoggingModule.FILE_LOGGING_CORE_EVENT_OUT_PUT` field; consumed by
  `FileLogSinkModule.writeCoreEvent()`)

## Related variables

- `FILE_LOGGING_CORE_OUT_PUT` — `LogStatus.CORE` severity toggle
  (core-owned, not surfaced here)
- `FILE_LOGGING_CORE_EVENT_FILE_NAME` — dedicated audit file name
  (core-owned, not surfaced here)
- [DEBUGGING_MODULE_CORE_EVENT_OUT_PUT.md](DEBUGGING_MODULE_CORE_EVENT_OUT_PUT.md)
  — console-side category toggle

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-19
