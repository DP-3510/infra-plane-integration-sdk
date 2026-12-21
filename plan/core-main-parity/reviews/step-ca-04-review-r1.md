# Review — step ca-04 (round 1)

- Step id: ca-04
- Stage: tests
- Review round: r1
- Date: 2026-12-17
- Reviewer: independent subagent reviewer

## Verdict: APPROVED

## Evidence inspected

Plan/contract sources:

- `plan/core-main-parity/sections/step-decomposition.md` — ca-04 entry (lines 83–96): acceptance = `mvn test` green, `L1AppStarterTest` snapshot machinery removed or reduced with documented gap, no `ModuleManager` fake installed in `@BeforeAll`/field initializer (all fakes reinstalled post-reset inside `@BeforeEach`).
- `plan/core-main-parity/sections/core-adoption.md` §2.1 (lines 85–98) and §3.2 (lines 181–188): fixed-root caveat — `resetForTests()` clears typed AND keyed AND fixed-root entries; every fake must be (re)installed after each reset inside `@BeforeEach`; prescribed `L1AppStarterTest` order = reset → null HTTP clients → install `RecordingProgressController` → install log sink; `@AfterEach` = `resetSink()` → `resetForTests()`; keep `stopAppActivityWatchdog()`.
- `plan/core-main-parity/STATUS.md` — implementer notes and verification log for ca-04.

Core semantics (authorized read-only root `/home/main/Projects/Repositories/own/sdks/core`):

- `core/core/src/main/java/io/github/dp3510/core/core/ModuleManager.java:139-144` — `resetForTests()` delegates to `registry().resetForTests()` and resets facade statics `APP_VERSION`/`OUT_OF_MEMORY_DETECTED`.
- `core/.../core/ModuleManagerModule.java:557-570` — clears `MODULE_STORE` (typed + keyed, including fixed roots), builder and module-factory registries, then `seedDefaults()`; `seedDefaults()` (lines ~582-600) re-seeds `LxEnvironmentInt`, `MainModule`, `DebuggingModule`, `FileLoggingModule`, `PerformanceModule`, `ExecutionModule`, `CoreLifecycleStatus`, `LxSecretStoreInt` (fresh `SecretManagerModule`), `HttpClientModules` — and does **not** re-seed `ClientsModule`, `TerminalModule`, or the terminal progress-controller fixed root. Matches the plan's description exactly.

Implementation diff (working tree, uncommitted — ca-02/ca-03 changes also present and already APPROVED):

- `git diff -- infra-plane-integration-sdk/src/test` inspected in full (~940 diff lines). ca-04 changes confined to `src/test/java/**`; the production-file modifications in `git status` are ca-02's approved import migration (17 files, import-lines-only per `reviews/step-ca-02-review-r1.md`), not ca-04.
- All 10 test classes that reference `ModuleManager` (`HttpClientsFallbackHandlerTest`, `InfrastructureModuleBuilderTest`, `InfrastructureSecretsEnvLoaderTest`, `InfrastructureSecretsLoaderTest`, `L1AppStarterTest`, `L1CommandSetterTest`, `L1DataLoadControllerTest`, `L1ModuleBuilderControllerTest`, `ResponseHandlerTest`, `VaultSecretsEnvLoaderTest`) call `ModuleManager.resetForTests()` inside `@BeforeEach` and `@AfterEach` (`L1CommandSetterTest` has `@BeforeEach` only — it no longer mutates registry state itself; the reset guards against cross-class leakage in the same surefire fork). `RequestsBuilderContractTest`, `DocumentsRecoverTest`, `RequestBodyValidatorTest`, `FailingPutSecretStore` do not touch `ModuleManager` — correctly untouched by ca-04 (`RequestsBuilderContractTest`/`FailingPutSecretStore` diffs are ca-03 import rewrites only).
- `L1AppStarterTest`: all snapshot/restore machinery removed (`snapshotSharedState`, `snapshotTypedModules`, `snapshotAdditionalModules`, `snapshotAdditionalModule`, `snapshotSecrets`, `restoreSharedState`, `restoreTypedModules`, `restoreAdditionalModules`, `restoreSecrets`, `cleanupSharedState`, `restoreTypedModule`, all `previous*` fields, module-key constants). `@BeforeEach` order verified at `L1AppStarterTest.java:280-300`: `resetForTests()` → null three HTTP clients → `setTerminalProgressController(RecordingProgressController)` → `LogOutputModule.setSink` — exactly the §3.2 prescribed order. `@AfterEach` (`:302-307`): `stopAppActivityWatchdog()` → `resetSink()` → `resetForTests()` — matches §3.2 with the plan-sanctioned watchdog retention.
- Grep gates run by reviewer: `snapshotSharedState|restoreSharedState|previous[A-Z]|snapshotTyped|snapshotAdditional|snapshotSecrets|restoreTyped|restoreAdditional|restoreSecrets|cleanupSharedState` over `src/test` → no matches; `import io.github.dp3510.core.interfaces\.[A-Z]` → none; `@BeforeAll`/`@AfterAll` → none; field-initializer `ModuleManager` installs → none; in-test `try/finally` registry restores → none remaining.
- `git diff --check` → clean (exit 0).

Commands run by this reviewer (own evidence):

- `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean test` → **BUILD SUCCESS**, `Tests run: 72, Failures: 0, Errors: 0, Skipped: 0` (2026-12-17 00:38). Confirms implementer's claim independently.
- `git status --short` / `git diff --stat` / targeted greps as listed above.

## Findings by severity

### Blocking

None.

### Non-blocking observations

1. `L1CommandSetterTest` relies on post-reset `getTerminal() == null` to exercise the absent-terminal warning path; the dropped `ModuleManager.setTerminal(null)` calls are sound because `resetForTests()` clears the `TerminalModule` fixed root and `seedDefaults()` does not re-seed it — verified by the passing tests emitting `Terminal module is null` warnings. Within plan latitude (§3.2 audit clause).
2. In-test `try/finally` secret-manager restores and `@BeforeEach` secret-key cleanup blocks were removed in `InfrastructureSecretsEnvLoaderTest`, `InfrastructureSecretsLoaderTest`, `VaultSecretsEnvLoaderTest`, `L1DataLoadControllerTest`. Sound: `seedDefaults()` installs a fresh empty `SecretManagerModule` per reset, and `@AfterEach` reset covers mid-test `removeModule`/`storeModule` mutations. Implementer logged these judgment calls in `STATUS.md`; no documented gap required manual restore.
3. `HttpClientsFallbackHandlerTest` `tearDown` now delegates entirely to `resetForTests()` (previously nulled the three HTTP clients). Post-reset `HttpClientModules` is a fresh holder with null clients — equivalent coverage.
4. `L1AppStarterTest` import list dropped `LxEnvironmentInt`/`LxSecretStoreInt` (unused after machinery removal); compile with `-Werror` passed, so no unused-import issue.

## STATUS.md accuracy

The ca-04 evidence log entries (lines 70–71) accurately describe the change set: 10 mutating classes, `L1AppStarterTest` machinery removal, `stopAppActivityWatchdog()` retention, judgment calls, `mvn clean test` 72/0/0/0, and the test-file diff accounting for ca-03's two import-only edits. No discrepancy found.

## Another review pass required?

No — approval stands on independently reproduced evidence.
