# SDK impact research — core main resync-5

## 1. Bootstrap failure semantics — `MAIN_MODULE_FAILSAFE_MODE` does NOT fire through the SDK path

**Key finding (gap):** `L1AppStarter` boots core via `CoreStarterModule` directly, not `CoreBootstrapModule`:

- `infra-plane-integration-sdk/.../main/L1AppStarter.java:42-43` — `new CoreStarterModule(null, environment).processingWithResult()`.
- The failsafe lives **only** in `CoreBootstrapModule.start()` → `tryFailsafeTerminalKeepAlive`.
- `CoreStarterModule` itself never reads `MAIN_MODULE_FAILSAFE_MODE` — it just emits `emitBootstrapResult(false, ...)` and returns.

Consequence: a consumer booting through `L1AppStarter` gets **no** keep-alive terminal on L0 failure, even with `MAIN_MODULE_FAILSAFE_MODE=true`. The flag silently does nothing on the SDK path. Also `L1AppStarter` itself never invokes the failsafe for **L1-step** failures (`buildCoreConfigModules`, secrets, adapter registration).

The SDK does rely on bootstrap-failure semantics: `coreStartResult.getSuccess()` → ERROR result (`L1AppStarter.java:45-46`), and `MainModule.CORE_AUTO_START=false` short-circuits to success (`L1AppStarter.java:69-70`). Both still hold.

**Options:** (a) document that `MAIN_MODULE_FAILSAFE_MODE` only applies via `CoreBootstrapModule`; (b) wire `TerminalKeepAliveModule.ensureNonDaemonTerminalAlive()` into `L1AppStarter`'s core-failure branch so the flag is honored on the L1 path too. Decision needed.

## 2. Shutdown / `NEVER_TERMINATE_MODE` / `TerminalKeepAliveModule`

- SDK `src/main` has **zero** references to `ShutdownControllerModule`, `System.exit`, `TerminalKeepAliveModule`, or `CoreBootstrapModule`.
- Suppression is implemented inside core `ShutdownControllerModule.shutdown`: `status != 0` suppressed under `MAIN_MODULE_NEVER_TERMINATE_MODE`, or under `MAIN_MODULE_FAILSAFE_MODE` while the bootstrap window is open.
- `expl/consumer-maven/src/main/java/consumer_example/Main.java:43,58` calls raw `System.exit(1)` — bypasses `ShutdownControllerModule` entirely, so neither survivable flag can suppress it. Core's own doc admits the same limitation for failsafe.
- L2 handoff docs already delegate lifecycle to the consumer (`expl/downstream/integration-expectations.md:6-9, 80-90`).
- No SDK code change needed; doc note recommended: the flags govern `ShutdownControllerModule.shutdown(...)`, not `System.exit`, and the SDK never calls either.

## 3. `CORE_DEFAULT_PRESET_FALLBACK` — unreachable on the SDK's direct-build path

- Fallback is implemented **only** inside `ModuleBuilderControllerModule.buildRegisteredModules`/`tryPlaceDefaultPreset` — the flag is parsed once per group call by L0's `buildBasicModules`/`buildAdditionalModules`.
- SDK `L1ModuleBuilderController.buildCoreConfigModules()` calls `builder.build()` directly on `SecurityModuleBuilder`/`ProgressModuleBuilder`/`ExecutionModuleBuilder` — `.build()` never consults the flag. A failed build still fails L1 bootstrap; **no fallback** applies.
- Indirect SDK-visible effect: if `CORE_DEFAULT_PRESET_FALLBACK=true` and the L0 `MainModule` build fails, core places the default preset with `CORE_AUTO_START=false`; `L1AppStarter` then reports a *successful* bootstrap while building **no** L1 modules. Worth documenting as a degraded-bootstrap caveat.
- IS_CUSTOM semantics unchanged for the SDK path. `buildDefaultPreset()` exists on the three builders but is only invoked by L0's controller.

## 4. `.log` suffix ownership — no behavioral break

- `FileLoggingModule` owns the suffix: `ensureLogSuffix` appends `.log` case-insensitively when absent; builder normalizes before validation so `"core"` and `"core.log"` collide intentionally.
- All five `expl/environment/*.env.example` templates set `FILE_LOGGING_ALL_IN_ONE_FILE_NAME=core.log` — still valid, resolved name unchanged.
- No SDK doc page documents literal log file names; no test asserts file names. **No updates strictly required**; optional comment refresh.

## 5. Console gating — two NEW env vars the SDK doesn't surface

New toggles (both default `true`):

- `DEBUGGING_MODULE_CORE_EVENT_OUT_PUT` → gates CORE-category events on the console channel (`LogEventRouterModule`).
- `FILE_LOGGING_CORE_EVENT_OUT_PUT` → gates the dedicated core-events file channel (`FileLogSinkModule`).

Impact on SDK: core bootstrap failure lines are now CORE-category and are suppressed from console when `DEBUGGING_MODULE_CORE_EVENT_OUT_PUT=false`. Defaults preserve current behavior; SDK env templates don't list either var yet.

## 6. Perf null-dep platform defaults

SDK has no `PerformanceModule`/`PERF_*` code dependency. Only doc mentions: `$ all-stats` aggregates core perf sections. No SDK impact; no test risk.

## 7. SDK tests — nothing breaks

- `L1AppStarterTest.missingAuthClearKeyFailsBootstrapWithoutInterruption`: asserts L1 failure. Failsafe can't engage (CoreBootstrapModule unused); captured sink invoked only when `consoleOutput==true`; `CORE_EVENT_OUT_PUT` defaults true and test sets `DEBUGGING_MODULE_INFO_OUT_PUT=true`. Safe.
- `L1ModuleBuilderControllerTest.failsCoreConfigModulesOnInvalidEnvironmentValue`: `SECURITY_TOKEN_SECRET_LENGTH_CHARS=8` still fails — fallback never applies to direct `.build()`. Safe.
- `L1ConsumerBootstrapTest` and `HttpClientsFallbackHandlerTest`: no new-var inputs, defaults hold.
- No test asserts file-logging file names or CORE-category console suppression. **No test changes required**; consider adding a regression test pinning "`.build()` ignores `CORE_DEFAULT_PRESET_FALLBACK`" once semantics are decided.

## 8. New core env vars the SDK should surface

Following the pointer-page pattern (`docs/reference/configuration/variables/core/`):

| Variable | SDK relevance |
|---|---|
| `MAIN_MODULE_FAILSAFE_MODE` | Currently **inert** on the `L1AppStarter` path — must be documented as such (or SDK wired to honor it). |
| `MAIN_MODULE_NEVER_TERMINATE_MODE` | Governs `ShutdownControllerModule.shutdown` only; SDK/L2 exit paths bypass it. Doc-only. |
| `CORE_DEFAULT_PRESET_FALLBACK` | Applies to L0 group builds; can yield `CORE_AUTO_START=false` degraded bootstrap which `L1AppStarter` reports as success. Does NOT rescue the SDK's direct Security/Progress/Execution builds. |
| `DEBUGGING_MODULE_CORE_EVENT_OUT_PUT` | Console visibility of core bootstrap/management events the consumer sees. |
| `FILE_LOGGING_CORE_EVENT_OUT_PUT` | File-logging channel for the same core events. |

## 9. Docs needing update

- `docs/reference/configuration/variables/core/README.md` — add the five vars; clarify `CORE_DEFAULT_PRESET_FALLBACK` does not reach `buildCoreConfigModules`.
- `docs/reference/configuration/variables/README.md` — same.
- `docs/guides/configuration.md:24-37` — counts/groups.
- `docs/api/components/L1AppStarter.md` — failsafe gap + degraded `CORE_AUTO_START=false` success caveat.
- `docs/api/components/L1ModuleBuilderController.md` — state explicitly that fallback is not applied to the three direct builds.
- `expl/environment/*.env.example` (5 files) — optionally add the new vars (commented or `=true`); fix stale `*_IS_CUSTOM` comment wording if desired.
- `expl/downstream/integration-expectations.md` — failure/termination contract note.
- `docs/testing/guarantees-registry.md` — optionally record that failsafe/fallback are not exercised by the SDK path.
- Frozen `docs/2.0.0/` — leave untouched.

## 10. Actions not performed

- The failsafe-wiring decision (§1: document inertness vs. wire `TerminalKeepAliveModule` into `L1AppStarter`) needs a user/orchestrator decision before any code change.
