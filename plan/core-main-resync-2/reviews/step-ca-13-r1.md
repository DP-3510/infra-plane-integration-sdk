# Review — step `ca-13` (implementation), round r1

- Date: 2026-12-18
- Reviewer: independent review subagent
- Verdict: **APPROVED**

## Scope reviewed

Wire `SecurityModule` / `ProgressModule` / `ExecutionModule` explicitly in the SDK
bootstrap per the user gate "wire in SDK" (PLAN.md user-gate decisions). Acceptance:
safe faithful wiring with no duplicate/conflicting registry entries, ProcessingResult
discipline, style conformance, tests proving env-respect / idempotency /
invalid-env failure, no out-of-scope touches.

## Evidence inspected (all produced by this reviewer unless noted)

### SDK diff (`git diff infra-plane-integration-sdk/src`)

- `builders/L1ModuleBuilderController.java` (+98): new
  `buildCoreConfigModules()` builds the three modules via core's own env builders
  (`SecurityModuleBuilder` / `ProgressModuleBuilder` / `ExecutionModuleBuilder`,
  each `(LxEnvironmentInt)` ctor + `build()`) and registers each through private
  generic `placeCoreConfigModule(Class<T>, T)` which calls
  `ModuleManager.getModuleRegistry().storeModule(type, module)` and then verifies
  `ModuleManager.getModule(moduleType) == module` before reporting success.
  Per-module null/success/data checks; whole method wrapped in try/catch →
  `ProcessingResult.error(LogStatus.EXCEPTION, ...)`. Signature params one per
  line, `) {` on its own line. No lambdas/`var`/streams/enhanced-for. Section
  banner comment `// CORE CONFIG MODULES` documents the chosen semantics and the
  rejected alternatives.
- `main/L1AppStarter.java` (+16/-2): `l1-bootstrap` progress total 6→7; new step
  calls `buildCoreConfigModules()` BEFORE `buildAdditionalModules()` (correct —
  SDK modules/tools may consume execution/security/progress config), advances the
  step unconditionally, fails the bootstrap on `!getSuccess()`. Reuses one
  `L1ModuleBuilderController` instance for both build calls.
- `builders/L1ModuleBuilderControllerTest.java` (+62): 3 new tests.
- `main/L1AppStarterTest.java` (+25/-4): step counts 6→7 (success and failure
  paths), post-bootstrap `ARE_SET=true` assertions for all three modules.

### Core-side claims (evidence root `/home/main/Projects/Repositories/own/sdks/core` @ `d8510f2`)

- `storeModule` is the unconditional typed upsert:
  `core/.../interfaces/modules/LxModuleRegistryInt.java:201` (javadoc: "Unconditional
  typed upsert ... a null module removes the typed entry. Silently skips
  fixed-root types. Returns void — failures are logged, not reported") and impl
  `core/.../core/ModuleManagerModule.java:691-726` (`MODULE_STORE.replace(...)`).
- Same path as L0: `ModuleBuilderControllerModule.placeModuleByType` at
  `core/.../builders/ModuleBuilderControllerModule.java:479` calls exactly
  `ModuleManager.getModuleRegistry().storeModule(module.getClass(), module)`.
- Rejected alternatives confirmed correct: `addModule(Class,T)` is putIfAbsent —
  `ModuleManagerModule.java:293-310` (`if (this.MODULE_STORE.exists(type)) return false`);
  `replaceModule` fails when absent (interface javadoc :50-62). Since
  `ExecutionModule` is seeded at `ModuleManagerModule.java:796`
  (`seedBatch.addTypedReplace(..., ExecutionModule.class, new ExecutionModule())`)
  and all three are L0-built, only `storeModule` covers all cases uniformly.
- None of the three types is a fixed-root type — `FIXED_ROOT_PAIRS`
  (`ModuleManagerModule.java:100-105`) contains only ModuleManagerModule,
  TerminalModule, LxProgressControllerInt, LxNetworkClientInt, so `storeModule`
  cannot silently skip them.
- L0 auto-build registers all three via the SAME builders and env:
  `ModuleBuilderControllerModule.java:348` (Execution), `:353` (Security),
  `:354` (Progress). SDK upsert therefore replaces an equal-valued instance —
  single typed key per `Class`, so duplicate/conflicting entries are impossible
  by construction.
- Timing safety: consumers resolve lazily at call time via
  `ModuleManager.getModule(X.class)` — spot-checked
  `execution/ExecutionWorkerPoolModule.java:627` (`resolveExecutionModule`),
  `security/TokenSecretModule.java:152`, `security/TokenManagerModule.java:1506`,
  `tools/progress/TerminalProgressLineBuilderModule.java:39` et al. The L1 upsert
  runs inside bootstrap before any consumer use; even a hypothetically cached
  L0 instance is value-identical (same env object flows `L1AppStarter` →
  `CoreStarterModule` ctor arg at `L1AppStarter.java:42` and →
  `L1ModuleBuilderController` at `:72`).
- ARE_SET semantics: the env builders always use the modules' full constructors
  → `ARE_SET=true` whenever built (unset env vars fall back to `parseX` defaults,
  e.g. `SECURITY_TOKEN_SECRET_LENGTH_CHARS`→32, `EXECUTION_MODULE_MAX_CONCURRENCY`→
  `availableProcessors()` — `ExecutionModuleBuilder.java:105-121`,
  `SecurityModuleBuilder.java:50-51`). Identical env → identical values → the
  upsert is a semantic no-op vs the L0 instance; the only `ARE_SET=false`
  instance is the `new ExecutionModule()` seed, which L0/L1 both overwrite.
  No behavioral regression.

### Tests

- `buildsCoreConfigModulesIntoModuleManager`: proves env-respect — custom
  `SECURITY_TOKEN_SECRET_LENGTH_CHARS=48`, `TERMINAL_PROGRESS_DEFAULT_WIDTH=100`,
  `EXECUTION_MODULE_MAX_WORKLOADS=4` land in the registered modules (and default
  `SECURITY_TOKEN_ID_GENERATION_ATTEMPTS=16` confirms defaults path).
- `coreConfigModulesWiringIsIdempotent`: second `buildCoreConfigModules()`
  succeeds, registry holds a NEW instance (`assertNotSame`) with equal values —
  proves upsert-not-duplicate semantics.
- `failsCoreConfigModulesOnInvalidEnvironmentValue`: `SECURITY_TOKEN_SECRET_LENGTH_CHARS=8`
  (< builder min 16) → `getSuccess()==false`.
- `L1AppStarterTest`: totalSteps/advanceStepCalls updated 6→7 on both success and
  env-secrets-failure paths (failure path still advances all 7 steps because the
  combined `integrationStepsFailed` check runs after the last `advanceStep()` —
  verified against `L1AppStarter.java:78-113`); post-bootstrap ARE_SET assertions
  prove end-to-end wiring.

### Verification commands run by this reviewer

- `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` (from repo
  root; module pom path per ca-11 note) → **BUILD SUCCESS, Tests run: 96,
  Failures: 0, Errors: 0, Skipped: 0** (6.499 s). Independently reproduced the
  implementer's claim.
- `git diff --check` → clean (exit 0).
- `git status --porcelain` → only the 4 declared src files modified by this step;
  `pom.xml` and `.github/workflows/ci.yml` modifications belong to already-APPROVED
  sibling steps `rp-pom-sync-2` / `rp-ci-sha-pin-2`. No docs/plan/ci touches by
  ca-13. No commits made.

## Findings

None blocking.

## Non-blocking observations

1. `storeModule` bypasses the `emitModuleEvent(MODULE_REPLACED)` audit event that
   `ModuleManager.setExecutionModule`-style setters emit — but this is the exact
   same path core's own `placeModuleByType` uses for L0-built modules, so the SDK
   wiring is faithful to framework behavior. No action.
2. New core imports in `L1ModuleBuilderController` are not alphabetically ordered
   within the `// core` section (`builders.env`/`modules` after `interfaces`) —
   consistent with the file's pre-existing unordered core imports; cosmetic only.
3. `buildCoreConfigModules` failure aborts the whole L1 bootstrap. In practice
   unreachable for invalid env (L0's identical build fails first inside
   `CoreStarterModule`), so this is correct belt-and-suspenders behavior, not a
   defect.

## Conclusion

The chosen `storeModule` upsert path is verified sound against the actual core
contract: unconditional, idempotent, non-fixed-root, identical to the L0
registration path, with post-store verification compensating for its void
failures-logged-only signature. Timing, env, and ARE_SET semantics are all safe.
Tests genuinely prove the three required properties. **APPROVED.**

No further review pass required.
