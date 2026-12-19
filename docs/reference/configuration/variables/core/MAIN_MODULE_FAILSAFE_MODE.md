# MAIN_MODULE_FAILSAFE_MODE

## Name

`MAIN_MODULE_FAILSAFE_MODE`

## Type

**Boolean** — `true` or `false` (case-insensitive); core-owned, re-read from
the environment at failure time.

## Category

Core bootstrap / shutdown configuration — **pointer page** (canonical docs in
core).

## Default

`false` — an absent or empty variable behaves exactly like `false`.

## Purpose

Bootstrap-failure terminal keep-alive plus bootstrap-window shutdown
suppression. When `true`, a bootstrap failure keeps the process alive for
operator access:

- `L1AppStarter` honors the flag on **every** failure exit of the L1
  bootstrap — a failed core start (`CoreStarterModule` result or exception)
  and any failed L1 step inside the `l1-bootstrap` task — by delegating to
  core's `TerminalKeepAliveModule.ensureNonDaemonTerminalAlive()`: the
  `TERMINAL` module is initialized **non-daemon** (or an existing inactive
  terminal upgraded in place, preserving its command registry) and started, a
  `WARNING` is logged, and the original failure `ProcessingResult` is
  returned unchanged.
- Once the keep-alive engages, `ModuleManager.KEEP_ALIVE_TERMINAL_ENGAGED`
  latches one-way and later `ShutdownControllerModule.shutdown(status)`
  calls with `status != 0` are suppressed while the bootstrap window stays
  open — the same suppression core's own `CoreBootstrapModule` path applies.
  `status == 0` (`$ terminate`, `stop()`) is never suppressed.

## SDK relevance

The flag is read from the constructor-injected environment on the
`L1AppStarter` path (wired in ca-20), so it works for both core-start and
L1-step failures even though the SDK bypasses `CoreBootstrapModule`. Two
limitations apply:

- The keep-alive terminal carries **core built-in commands only** — L1
  commands (`$ infra-stats`, `$ ld-infr-sec`, …) are never registered on it
  because bootstrap failed before `L1CommandSetter` ran. Core built-ins
  suffice for operator access and shutdown control.
- A caller that invokes `System.exit()` on the failure result still kills
  the process; failsafe pins JVM exit only when the caller returns normally.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/main/MAIN_MODULE_FAILSAFE_MODE.md>
- Core parsing source: `core/CoreBootstrapModule.tryFailsafeTerminalKeepAlive`
  and `lifecycle/ShutdownControllerModule.evaluateShutdownSuppression`
- SDK consumer:
  [../../../../api/components/L1AppStarter.md](../../../../api/components/L1AppStarter.md)

## Related variables

- [MAIN_MODULE_NEVER_TERMINATE_MODE.md](MAIN_MODULE_NEVER_TERMINATE_MODE.md)
  — app-lifetime suppression of failure-status shutdowns
- [CORE_DEFAULT_PRESET_FALLBACK.md](CORE_DEFAULT_PRESET_FALLBACK.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-19
