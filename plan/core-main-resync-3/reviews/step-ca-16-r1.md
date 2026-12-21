# Review — step `ca-16` (adoption audit, core delta `d8510f2..fb9c09e`)

- Step id: `ca-16`
- Stage: W1 audit (audit-only; no code change expected)
- Review round: r1
- Date: 2026-12-18
- Reviewer verdict: **APPROVED**

## Evidence inspected (independently produced)

1. **Delta scope — CONFIRMED.** `git -C core diff --stat d8510f2..fb9c09e` run by reviewer:
   exactly 12 env builders under `core/src/main/java/io/github/dp3510/core/builders/env/modules/`
   (+10 lines each), `ModulesIsCustomFlagTest.java` (+524), docker env examples,
   docs tree, CHANGELOG. **No other `core/src/main` changes** — no module/interface/API drift.
   Commit list confirmed: `dfe6bb8` (code) + `b25777f` (docs) + merge `fb9c09e`.
2. **IS_CUSTOM semantics — CONFIRMED.** Reviewer inspected the actual hunks:
   `SecurityModuleBuilder.java:52-58`, `ExecutionModuleBuilder.java:106-112`
   (identical pattern in all 12). `environment.parseBoolean("<NAME>_IS_CUSTOM", true)`;
   parse failure → `null` → `build()` returns error; `false` →
   `new XModuleBuilder(EnvironmentModule.of(Map.of())).tryToBuild()` — rebuild against empty env.
   **Default `true` confirmed:** `EnvironmentModule.parseBoolean(key, default)`
   (`EnvironmentModule.java:169-174`) → `Parse.toBoolean(key, get(key), default)`
   (`Parse.java:277-282`): null/empty value returns the default → empty env yields `true`
   → normal build with defaults. **Recursion terminates** (verified `EnvironmentModule.of(Map.of())`
   produces an empty map; no way for `IS_CUSTOM` to parse `false` on the second pass).
3. **SDK ca-13 wiring — CONFIRMED AUTOMATIC.** Reviewer inspected
   `infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/builders/L1ModuleBuilderController.java`:
   `SecurityModuleBuilder` (:70), `ProgressModuleBuilder` (:83), `ExecutionModuleBuilder` (:96),
   all `io.github.dp3510.core.builders.env.modules`, called via `build()` → `tryToBuild()`
   where the flag check runs first (`SecurityModuleBuilder.build()` :81-92 verified —
   null → `ProcessingResult.error`, propagates as L1 bootstrap failure).
   Exact env var names confirmed in core source:
   `SECURITY_MODULE_IS_CUSTOM` (SecurityModuleBuilder:52),
   `TERMINAL_PROGRESS_IS_CUSTOM` (ProgressModuleBuilder:95),
   `EXECUTION_MODULE_IS_CUSTOM` (ExecutionModuleBuilder:106).
   **L0 path:** `core/.../builders/ModuleBuilderControllerModule.java:341-355` registers all 12
   env builders in `createModuleBuildEntries` — L0 auto-build inherits every flag; L1's explicit
   upsert re-builds the 3 config modules under the same flags. Implementer's claim accurate.
4. **Docs recommendation — SOUND.** Reviewer inspected SDK docs state:
   `docs/reference/configuration/variables/core/` documents only
   `EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS.md` of the security/progress/execution
   groups; `core/README.md:33-39` and `variables/README.md:75` explicitly defer "all other core
   variables" to the core repo. `sdk-bootstrap.env.example` contains no `IS_CUSTOM` vars.
   IS_CUSTOM flags gate SDK-observable L1 bootstrap behavior (they are user-facing through the
   3 ca-13-wired builders), so documenting the 3 SDK-visible flags under
   `variables/core/` and deferring the other 9 to core matches the established docs policy.
   Correct scoping for `rp-docs-sdk-3`.
5. **Build verification — REPRODUCED BY REVIEWER.**
   `mvn -B -ntp -f infra-plane-integration-sdk/infra-plane-integration-sdk/pom.xml clean test`
   → **BUILD SUCCESS, Tests run: 96, Failures: 0, Errors: 0, Skipped: 0** (6.8s, 2026-12-18 20:01).
   SDK tree clean on `dev` before and after.

## Findings

None blocking. The implementer's audit conclusions are accurate on every check the reviewer
independently reproduced: delta scope, flag semantics (default true, empty-env rebuild,
terminating recursion, invalid value → module build error → L1 bootstrap error), SDK
inheritance path (no code change required), exact env var names, and the NEEDS-DOCS
disposition scoped to the 3 SDK-wired modules.

## Non-blocking observations

- The implementer's ca-15 note about the japicmp baseline silently degrading (baseline worktree
  jar assembly failed → empty compat diff) remains a ca-15 concern, not ca-16; recorded here
  only so it is not lost. The IS_CUSTOM change is purely additive (new env parse at top of
  `tryToBuild`), so BC risk is nil regardless.
- `git status` shows SDK tree clean; no stray files from the audit step.

## Follow-up

No further review pass required for ca-16. Remaining W2 work per STATUS: `rp-docs-sdk-3`
(docs for the 3 IS_CUSTOM flags) and `rp-changelog-3`.
