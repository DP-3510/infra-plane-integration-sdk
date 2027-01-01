# core-main-resync-5 — resync SDK to core `main` @ 540599f

## Goal

Core `main` advanced `531e5ad` → `540599f` (merges #32–#35). Delta is
behavior-bearing: survivable shutdown modes, bootstrap failsafe, default
preset fallback, `.log` suffix ownership, console gating, IS_CUSTOM flags,
perf null-dep defaults. Local core `dev` tree is content-identical to
`origin/main` (verified `git diff HEAD origin/main` empty).

## User decisions (locked)

- **D1:** Wire `MAIN_MODULE_FAILSAFE_MODE` into `L1AppStarter` — honor the
  flag on core-failure AND L1-step failure branches via
  `TerminalKeepAliveModule.ensureNonDaemonTerminalAlive()`.
- **D2:** `CORE_DEFAULT_PRESET_FALLBACK` stays L0-only — document that it
  does not reach `buildCoreConfigModules`' direct `.build()` calls.
- **D3:** `MAIN_MODULE_NEVER_TERMINATE_MODE` — doc-only (governs
  `ShutdownControllerModule.shutdown`; SDK/L2 exit paths bypass it).

## Steps

| # | Step | Wave | Type |
|---|------|------|------|
| 1 | `ca-19` core SNAPSHOT rebuild — `mvn clean install` core from dev tree (≡ origin/main), then SDK `clean verify` baseline **plus fresh-snapshot resolution check** (e.g. `mvn -U` or dependency:build-classpath timestamp / compile canary referencing `TerminalKeepAliveModule` — a stale cached SNAPSHOT still compiles) | W0 | build |
| 2 | `ca-20` failsafe wiring — `L1AppStarter`: private `tryFailsafeTerminalKeepAlive(String failureMessage)` mirroring `CoreBootstrapModule` — parses `MAIN_MODULE_FAILSAFE_MODE` via **`this.environment`** (not `ModuleManager.getEnvironment()`), calls `TerminalKeepAliveModule.ensureNonDaemonTerminalAlive()` (public static, self-initializing), WARNING on both outcomes, keep-alive failure logged+swallowed, **original result returned unchanged**. Fires on ALL failure exits: `coreStartResult` failure, `progressController == null`, the `progressRunner.processing` **result** evaluated once after the runner returns (covers all in-task failures: mainModule null, buildCoreConfigModules, buildAdditionalModules, integrationStepsFailed, inner catch — runner returns taskResult unchanged), and the outer catch. NOT on the `CORE_AUTO_START=false` early-success path. **L1-command gap (documented, not fixed):** keep-alive terminal carries core built-ins only — `L1CommandSetter` already ran with null terminal, so L1 commands are absent; document in `L1AppStarter.md` + `integration-expectations.md`. **Tests (mandatory harness per core precedent):** `System.setIn` substitution (empty/piped stream) so the non-daemon `terminal-thread` blocks deterministically; `@AfterEach`/`tearDown` extended to `terminal.stopAndWait(5000)` BEFORE `ModuleManager.resetForTests()` (reset alone orphans the thread → surefire JVM hang). Cases: flag-on × {core-fail via `TLS_VERSION=TLSv1.0`, L1-fail via missing `APP_AUTH_CLEAR_KEY`, exception path}, flag-off → no terminal, unparsable flag → treated off, `CORE_AUTO_START=false` → no keep-alive. Assert `ModuleManager.isKeepAliveTerminalEngaged()`, terminal non-null/non-daemon, original failure message preserved | W1 | code |
| 3 | `ca-21` audit remaining delta — `.log` suffix (verify SDK templates/docs unaffected), console gating (`DEBUGGING_MODULE_CORE_EVENT_OUT_PUT`, `FILE_LOGGING_CORE_EVENT_OUT_PUT` — doc surface), IS_CUSTOM flags (already covered), perf null-deps (no SDK code), `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` default-false change (verify SDK handler docs still accurate — flag already documented). **Disposition: add regression test pinning `.build()` ignores `CORE_DEFAULT_PRESET_FALLBACK`** (cheap, closes the semantics question). Docker presets verified unaffected (all new vars are L0/core-owned) — record in STATUS | W1 | audit |
| 4 | `rp-docs-resync-5` — pointer pages for `MAIN_MODULE_FAILSAFE_MODE`, `MAIN_MODULE_NEVER_TERMINATE_MODE`, `CORE_DEFAULT_PRESET_FALLBACK`, `DEBUGGING_MODULE_CORE_EVENT_OUT_PUT`, `FILE_LOGGING_CORE_EVENT_OUT_PUT` under `docs/reference/configuration/variables/core/`; update `variables/core/README.md`, `variables/README.md`, `docs/guides/configuration.md` counts; `L1AppStarter.md` (failsafe now honored on L1 path incl. all failure exits + L1-command gap on keep-alive terminal + env asymmetry note: flag read via `this.environment` for keep-alive but `ModuleManager.getEnvironment()` for shutdown suppression + degraded `CORE_AUTO_START=false` caveat), `L1ModuleBuilderController.md` (fallback not applied to direct builds), `expl/environment/*.env.example` — **concrete**: add `DEBUGGING_MODULE_CORE_EVENT_OUT_PUT` + `FILE_LOGGING_CORE_EVENT_OUT_PUT` to the existing per-status toggle blocks of all 5 files; the 3 mode vars (`MAIN_MODULE_FAILSAFE_MODE`, `MAIN_MODULE_NEVER_TERMINATE_MODE`, `CORE_DEFAULT_PRESET_FALLBACK`) as commented opt-ins; `expl/downstream/integration-expectations.md` (failure/termination contract incl. latch consequence: engaged keep-alive also suppresses later `shutdown(status!=0)` under FAILSAFE_MODE, and flags don't govern `System.exit`); `docs/testing/guarantees-registry.md` if needed; `Last verified` footers; `check-docs.sh` green | W2 | docs |
| 5 | `rp-changelog-5` — CHANGELOG entries | W3 | docs |
| 6 | `ca-22` final gate — `mvn clean verify` ×2, `check-docs.sh`, consumer-maven verify, `git diff --check` | W4 | gate |

## Publication

Split commits on `dev` → push → green CI → merge `main` (standing instruction).
Commit split: (1) failsafe wiring + tests, (2) docs, (3) changelog.

## Critic round 1

Both critics CHANGES (minor). Incorporated: all-four-failure-exits failsafe
spec + single runner-result evaluation point, `this.environment` parsing,
mandatory test harness (System.in substitution + stopAndWait-before-reset
to avoid surefire JVM pin), L1-command-registry gap documented, unparsable
flag + CORE_AUTO_START no-op + exception-branch test cases, ca-19 fresh-
snapshot resolution check, concrete env-template edits, latch-consequence
doc note, fallback regression test disposition (added to ca-21), docker
presets verified unaffected.

## Status

See `STATUS.md`.
