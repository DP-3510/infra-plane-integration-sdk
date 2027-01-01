# Core main delta 531e5ad → 5eb98ff — feature characterization

All items are in the "Unreleased / 2.0.0-beta-01" Added+Changed sections of core `CHANGELOG.md`. Everything below is **opt-in via new flags** except the `.log` suffix normalization and the CORE-category console-gating tightening, which change default behavior.

---

## 1. `MAIN_MODULE_FAILSAFE_MODE`

- New optional **boolean, default `false`**, parsed in `MainModuleBuilder.tryToBuild()` → `environment.parseBoolean("MAIN_MODULE_FAILSAFE_MODE", false)` — `core/src/main/java/io/github/dp3510/core/builders/env/modules/MainModuleBuilder.java:41`, stored as new field `MainModule.FAILSAFE_MODE` (4-arg ctor; old 3-arg delegates with `false`) — `core/src/main/java/io/github/dp3510/core/modules/MainModule.java:16,30–51`. An unparsable value fails the MAIN_MODULE build (it's in the `getSuccess()` all-of check, line 43–47).
- Effect is **not** read from `MainModule` at failure time: `CoreBootstrapModule.tryFailsafeTerminalKeepAlive` re-parses the env var directly (`environment.parseBoolean(..., false)`, env may be `ModuleManager.getEnvironment()` default), so it applies even when MainModule itself failed to build — `core/.../core/CoreBootstrapModule.java:78–109`.
- On **any** bootstrap failure — the `CoreStarterModule` error path (`start()` lines 33–37) **and** the exception path (lines 52–56) — when the flag is true it calls `TerminalKeepAliveModule.ensureNonDaemonTerminalAlive()` which: inits the terminal **non-daemon** via `ModuleManager.initTerminal(false)` if absent, no-ops if a session is already active, otherwise `stopAndWait(5000ms)` + `ensureNonDaemon()` in-place upgrade (command registry survives), marks `ModuleManager.KEEP_ALIVE_TERMINAL_ENGAGED` **before** `start()`, then starts — `core/.../lifecycle/TerminalKeepAliveModule.java:36–86` (single-flight under `KEEP_ALIVE_LOCK`).
- The non-daemon input loop pins JVM exit; lifecycle stays `FAILED` (set inside `CoreStarterModule`, e.g. `CoreStarterModule.java:61,102,116,…,286`); the original failure `ProcessingResult` is returned unchanged; a WARNING is logged; keep-alive failure is logged+swallowed. Limitation: a caller that `System.exit()`s on the result still exits (comment lines 72–75).
- Failsafe also gates failure-status shutdowns — see §2.

## 2. `MAIN_MODULE_NEVER_TERMINATE_MODE` + survivable shutdown

- New optional **boolean, default `false`**. Not in MainModule; read at **shutdown-call time** by `ShutdownControllerModule.isShutdownModeFlagEnabled` via `ModuleManager.getEnvironment().parseBoolean(flag, false)` — `core/.../lifecycle/ShutdownControllerModule.java:220–242`.
- Suppression decision in `evaluateShutdownSuppression(status)` (lines 173–213), invoked for `status != 0` **before** the once-only latch is claimed (lines 100–133):
  - `NEVER_TERMINATE=true` → suppress **all** `status != 0` shutdowns for the app lifetime (evaluated first; subsumes failsafe in the message).
  - `FAILSAFE_MODE=true` **and** bootstrap window open (`isKeepAliveTerminalEngaged() || !isNormalTerminalSessionEstablished()`) → suppress.
  - Suppression additionally requires `TerminalKeepAliveModule.ensureNonDaemonTerminalAlive()` to succeed; if it fails the shutdown proceeds.
  - Suppressed call → `ProcessingResult.success(WARNING, "Shutdown for status [N] was suppressed by mode [FLAG=true]…", true)`; latch never claimed, `SHUTDOWN_RESULT` stays null, no lifecycle marks, no teardown, no `System.exit`.
  - `status == 0` (`$ terminate`, `stop()`, GracefulStop) is **never** suppressed (lines 94–99).
- Sticky markers in `ModuleManager.java:210–252`: `KEEP_ALIVE_TERMINAL_ENGAGED`, `NORMAL_TERMINAL_SESSION_ESTABLISHED` — volatile one-way latches, cleared only by test reset (lines 170–171).
- Terminal changes (`core/.../terminal/TerminalModule.java`): `daemonThread` now `volatile` ctor param (lines 41,53–75); thread `setDaemon(daemonThread)` at start (line 291); a real `start()` marks `NORMAL_TERMINAL_SESSION_ESTABLISHED` unless keep-alive engaged (lines 294–300); new `stopAndWait(long)` (336–354) and synchronized `ensureNonDaemon()` (363–380, rejected while thread alive, idempotent). `ModuleManager.initTerminal()` = daemon default; `initTerminal(false)` = non-daemon (`ModuleManager.java:1123–1143`).

## 3. `CORE_DEFAULT_PRESET_FALLBACK`

- **Global** boolean env var, default `false` — one flag, parsed once per group call in `ModuleBuilderControllerModule.parseDefaultPresetFallbackEnabled` — `core/.../builders/ModuleBuilderControllerModule.java:423–440` (used at 107 and 129 for basic + additional groups).
- `LxBuildableInt` gained `default ProcessingResult<T> buildDefaultPreset()` returning an "unsupported" error — BC-safe interface addition — `core/.../interfaces/modules/LxBuildableInt.java:41–43`.
- All **12 env module builders** override it identically: `new XBuilder(EnvironmentModule.of(Map.of())).build()` (empty env → pure defaults). Verified in DebuggingModuleBuilder:90, FileLoggingModuleBuilder:212, MainModuleBuilder:75, PerformanceModuleBuilder:82, PerformanceTuningModuleBuilder:272, ExecutionModuleBuilder:202, VaultModuleBuilder:102, NetworkModuleBuilder:155, ClientsModuleBuilder:325, RootProtectionModuleBuilder:107, SecurityModuleBuilder:95, ProgressModuleBuilder:162.
- Semantics in `buildRegisteredModules`/`tryPlaceDefaultPreset` (lines 462–509): on failed `build()` (null result / !success / null data), if flag on → call `buildDefaultPreset()`; on success place the default module and log WARNING `"fell back to the default preset"`, keeping the original ERROR logs; if no preset or preset fails → WARNING and the module still fails the group. HTTP-client builders have no preset → unchanged failure. Scope: the two core groups only; **no exclusions** — a `main-module` fallback yields `CORE_AUTO_START=false` degraded bootstrap; `vault-module`/`network-module` fallbacks weaken security defaults (CHANGELOG.md:236–249).

## 4. `.log` suffix ownership in file logging

- `FileLoggingModule.ensureLogFileSuffix(String)` (static, `FileLoggingModule.java:180–186`): null or already-`.log` (case-insensitive) → unchanged; otherwise appends `.log`. Applied in the full ctor (lines 158–161) to `FILE_LOGGING_ALL_IN_ONE_FILE_NAME`, `FILE_LOGGING_CORE_EVENT_FILE_NAME`, `FILE_LOGGING_TERMINAL_SESSION_FILE_NAME`.
- `FileLoggingModuleBuilder` normalizes before construction (lines 143–145) and validates: raw name validity (null/empty/`/`/`\`/`.`/`..`) but the differ-checks compare **normalized** names, so `"core"` vs `"core.log"` collide (lines 55–57, 69–87).
- **Default-changing**: an existing extensionless configured name now writes to `<name>.log`; old extensionless files are left behind (CHANGELOG:254–265). Motivation: audit/session scanners only match `*.log`. Not a new env var.

## 5. Console gating by per-status toggles

- `LogEventCategory` (new enum `ROUTINE`/`CORE`, `tools/debugging/LogEventCategory.java`) documents: console CORE events require BOTH `DEBUGGING_MODULE_CORE_EVENT_OUT_PUT` **and** the per-status `*_OUT_PUT` of the event's LogStatus (CORE-category INFO honors `INFO_OUT_PUT`, default `false`!); file side: CORE events bypass per-status toggles, gated only by `FILE_LOGGING_CORE_EVENT_OUT_PUT` into the core-event file.
- `LogEventRouterModule.route` line 127–128: `consoleOutput = isConsoleOutputEnabled(logStatus) && (category != CORE || isCoreEventConsoleOutputEnabled())`. `LogEventProcessorModule.java:38` also special-cases CORE.
- Emitters now tagging `LogEventCategory.CORE`: `CoreOperationEventEmitter.java:77`, `RegistryOperationEventEmitter.java:80`, `TokenOperationEventEmitter.java:81` — i.e., module-registry, shutdown-step, and token/security audit events.
- **Behavior change**: previously CORE events needed only the dedicated toggle; now a CORE event with a status whose per-status toggle is off (e.g. `INFO_OUT_PUT=false`, the default) is hidden from console. File behavior unchanged.

## 6. Perf null-dep platform defaults

- `MemoryCaptureModule.java:60–70`: `null` ctor deps resolve platform defaults (`MemoryMXBean`, buffer-pool + memory-pool MXBeans, allocation probe) — same as no-arg ctor; explicit empty list preserved.
- `GcMonitorModule.java:69–72`: same pattern — `null` `gcMxBeans` resolves platform GC beans.
- `AdaptivePolicyEngineModule`: ctors delegate `(null,…)` → engine default (`new AdaptivePolicyEngine()` line 104); input reads tolerate absent memory/GC engines (lines 339–378) — pressure defaults NORMAL, GC rate −1.
- Behavior: `null` now means "platform default" rather than an implicit empty/failure — a mild default-changing but convenience/hardening fix, no env var.

## 7. New/changed env vars in this delta

| Variable | Type | Default | Notes |
|---|---|---|---|
| `MAIN_MODULE_FAILSAFE_MODE` | bool | `false` | parsed by MainModuleBuilder:41 AND re-read at failure/shutdown-call time |
| `MAIN_MODULE_NEVER_TERMINATE_MODE` | bool | `false` | read at shutdown-call time only (ShutdownControllerModule:185) |
| `CORE_DEFAULT_PRESET_FALLBACK` | bool | `false` | global, read per module-group build (ModuleBuilderControllerModule:430) |
| 12× `*_IS_CUSTOM` | bool | `true` | `false` → rebuild module with pure defaults; invalid value fails build |
| `CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED`, `DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED` | bool | `true` | Vault remote-secret fallback-chain flags |
| `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` | bool | `false` | secure opt-in; insecure client no longer an implicit fallback — behavior change |
| `FILE_LOGGING_*_FILE_NAME` (3 vars) | string | unchanged | semantics changed: auto-`.log` suffix |

## 8. CHANGELOG entries

Added — per-module `*_IS_CUSTOM` switches, failsafe mode, failsafe shutdown suppression, never-terminate mode, default-preset fallback, `TerminalModule.ensureNonDaemon()` + volatile daemon flag, `.log` suffix ownership. Changed — HTTP-client fallback flags (trust-every-one no longer implicit fallback), plus unrelated items.

## Addendum — 5eb98ff → 540599f (merge #35, commit 315311e)

Docs/env-examples-only: `315311e` added the three survivable-mode vars
(`MAIN_MODULE_FAILSAFE_MODE`, `MAIN_MODULE_NEVER_TERMINATE_MODE`,
`CORE_DEFAULT_PRESET_FALLBACK`) with explanatory comments to core's
`docker/java-21/core-env/main{,.filled}.env.example` and `expl/environment/`
templates. No code changes; local core `dev` HEAD = `315311e`, tree identical
to `origin/main` (`540599f`). Confirms the resync-5 docs step: SDK
`expl/environment/*.env.example` files should carry the same three vars as
commented opt-ins, matching core's wording.
