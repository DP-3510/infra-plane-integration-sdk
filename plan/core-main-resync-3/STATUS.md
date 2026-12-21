# STATUS — core-main-resync-3

- Slug: `core-main-resync-3`
- STATUS: APPROVED (user directive "check core again, to the same pipeline" 2026-12-18; scope = micro-resync, same gates/flow as resync-2)
- Current stage: **EXECUTION COMPLETE** — all steps APPROVED incl. `ca-17` final gate r1; ready for publish (split commits → dev → CI → merge main) on user approval
- Steps:
  - `ca-15` rebuild+install core SNAPSHOT @ `fb9c09e` + SDK clean verify — IMPLEMENTED, REVIEWED **APPROVED** (r1, `reviews/step-ca-15-r1.md`)
    - Pre-checks (2026-12-18): `git -C core rev-parse origin/main` = `fb9c09e7617464c6710623741b91477da3eb4d73`; `git -C core diff origin/main dev --stat` = empty (trees content-identical); `git -C core status --porcelain` = clean; HEAD detached at `9ed22a4` == `dev` == `origin/dev`; SDK on `dev`, tree clean.
    - `mvn -B -ntp -f core/core/pom.xml clean install -DskipTests` → BUILD SUCCESS, installed `core-2.0.0-beta-01-SNAPSHOT.jar` to `~/.m2` (finished 20:00:27, 21.7s). NOTE: first attempt failed in testCompile with transient "bad class file / NoSuchFileException" errors on already-existing main classes; immediate clean re-run passed — recorded as build flake, no source state involved. Also `japicmp-baseline` goal logged a warning: baseline worktree (HEAD~1) jar assembly failed ("pom.xml isn't a file"), fell back to copying current jar → empty compat diff; no BC regression check actually ran (acceptable for additive-flags micro-resync; flagged for reviewer).
    - `mvn -B -ntp -f infra-plane-integration-sdk/infra-plane-integration-sdk/pom.xml clean verify` → BUILD SUCCESS, `Tests run: 96, Failures: 0, Errors: 0, Skipped: 0` (finished 20:00:41, 8.1s). SDK tree still clean post-build.
    - **REVIEW r1 (2026-12-18): APPROVED** — `reviews/step-ca-15-r1.md`. Reviewer independently re-verified: origin/main = fb9c09e, dev tree-identical (HEAD detached at 9ed22a4 == dev == origin/dev, content-identical merge twin — hygiene note), SNAPSHOT jar 1,005,966 B @ 20:00 contains IS_CUSTOM, SDK clean verify re-run green 96/0/0 (needed 3 attempts; same JDT-vs-Maven target/classes flake as core first build). japicmp empty-diff fallback judged ACCEPTABLE: `d8510f2..fb9c09e` has zero public/protected signature changes in main sources (method bodies only + test file), so no BC check was actually skipped.
  - `ca-16` adoption audit for core delta `d8510f2..fb9c09e` — **IMPLEMENTED** 2026-12-18 (dispositions in verification log below; no SDK code change required) — **REVIEW r1: APPROVED** (`reviews/step-ca-16-r1.md`; reviewer independently re-ran diff --stat, inspected builder hunks/Parse.toBoolean recursion-termination, L1ModuleBuilderController wiring, SDK docs policy, and reproduced `mvn clean test` → 96/0/0)
  - `rp-docs-sdk-3` pointer pages for the 3 SDK-visible `*_IS_CUSTOM` flags — IMPLEMENTED 2026-12-18. Files: new `docs/reference/configuration/variables/core/{SECURITY_MODULE_IS_CUSTOM,TERMINAL_PROGRESS_IS_CUSTOM,EXECUTION_MODULE_IS_CUSTOM}.md` (pointer-page shape per `EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS.md`, canonical links to `DP-3510/core` `docs/reference/configuration/variables/{security,progress,execution}/`, `Last verified: 2.0.0-beta-01-SNAPSHOT — 2026-12-18`); `variables/core/README.md` (intro bullet + policy wording + new "Module customization flags (IS_CUSTOM)" table); `variables/README.md` (3 pointer-table rows + "All other core variables" carve-out); `expl/environment/sdk-bootstrap.env.example` (commented block with the 3 vars = `true` — file already surfaces core module config groups). Other 9 IS_CUSTOM flags: index-level mention only, no pages. `bash tools/docs/check-docs.sh` → exit 0 (136 files, 0 issues); `git diff --check` clean. NOTE: `CHANGELOG.md` was modified in-tree during this step by the parallel `rp-changelog-3` step — not touched by this step. **REVIEW r1 (2026-12-18): APPROVED** — `reviews/step-rp-docs-sdk-3-r1.md`.
  - `ca-17` FINAL GATE (verification only, no edits) — **IMPLEMENTED** 2026-12-18. All gates green:
    - `npm ci --prefix tools/docs` → exit 0.
    - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` ×2 → BUILD SUCCESS both, `Tests run: 96, Failures: 0, Errors: 0, Skipped: 0` (20:04:59, 20:05:08; 6.6s/7.3s). No flake hit.
    - `bash tools/docs/check-docs.sh` → exit 0 (136 files, 0 issues; 1 known link violation excluded).
    - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean install -DskipTests` → BUILD SUCCESS (3.6s); `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify` → BUILD SUCCESS, `Tests run: 2, Failures: 0, Errors: 0` (2.9s).
    - `git diff --check` → clean (exit 0).
    - `git status --short` inventory = exactly expected: `M CHANGELOG.md`, `M docs/reference/configuration/variables/README.md`, `M docs/reference/configuration/variables/core/README.md`, `M expl/environment/sdk-bootstrap.env.example`, `??` 3 IS_CUSTOM pointer pages (`SECURITY_MODULE_IS_CUSTOM`, `TERMINAL_PROGRESS_IS_CUSTOM`, `EXECUTION_MODULE_IS_CUSTOM`). `plan/` not shown (gitignored). Nothing unexpected.
    - Ready for publish step (split commits → dev → CI → merge main) on user approval.
    - **REVIEW r1 (2026-12-18): APPROVED** — `reviews/step-ca-17-r1.md`. Reviewer independently re-ran all load-bearing gates: `clean verify` BUILD SUCCESS (96 tests / 0 failures, 6.985s), `check-docs.sh` exit 0 (136 files, 0 issues, 1 known frozen link violation excluded), `install -DskipTests` + consumer-maven `clean verify` BUILD SUCCESS (2 tests / 0 failures), `git diff --check` clean, `git status --short` = exactly 4 modified + 3 untracked, all mapped to approved steps (rp-changelog-3, rp-docs-sdk-3).
- Core baseline: `origin/main` `fb9c09e` (local core `dev` content-identical, verified)
- Last updated: 2026-12-18
- Steps continued:
  - `rp-changelog-3` CHANGELOG entries for the resync — **IMPLEMENTED** 2026-12-18
    - Files changed: `CHANGELOG.md` only (3 entries appended to `[2.0.0-beta-01-SNAPSHOT]` Changed group): (1) core SNAPSHOT resync `fb9c09e`, (2) per-module `*_IS_CUSTOM` flag semantics incl. the three SDK-wired flags and invalid-value bootstrap failure, (3) docs additions for the three IS_CUSTOM pointer pages + index/env-example updates (covers `rp-docs-sdk-3`, which had not yet landed at write time — flag for reviewer if it changes scope).
    - Verification: `bash tools/docs/check-docs.sh` → exit 0 ("docs checks: OK", 133 files); `git diff --check` → clean. No code/tests run (docs-only step).
    - **REVIEW r1 (2026-12-18): APPROVED** — `reviews/step-rp-changelog-3-r1.md`. Reviewer independently re-verified: `git diff CHANGELOG.md` (3 bullets, Changed group, correct placement); core `origin/main` = `fb9c09e`; flag names verbatim in core builders (`SecurityModuleBuilder.java:52`, `ProgressModuleBuilder.java:95`, `ExecutionModuleBuilder.java:106`); docs-scope claim matches `rp-docs-sdk-3`'s landed files exactly (3 pointer pages + 2 index READMEs + env example); re-ran `check-docs.sh` → exit 0 (136 files — +3 new pages since implementer's 133 count, consistent) and `git diff --check` → clean.

## Verification log — ca-16 adoption audit (core delta `d8510f2..fb9c09e`)

1. **Delta scope — CONFIRMED.** `git -C core diff --stat d8510f2..fb9c09e`: exactly 12 env builders
   (`core/src/main/java/io/github/dp3510/core/builders/env/modules/{Clients,Debugging,Execution,
   FileLogging,Main,Network,Performance,PerformanceTuning,Progress,RootProtection,Security,Vault}
   ModuleBuilder.java`, +10 lines each), `ModulesIsCustomFlagTest.java` (+524), env examples under
   `docker/` + `expl/`, docs tree, CHANGELOG. **No module/interface/API changes.** Commits:
   `dfe6bb8` (code) + `b25777f` (docs) + merge `fb9c09e`.
2. **IS_CUSTOM semantics — CONFIRMED.** Identical pattern in all builders, e.g.
   `SecurityModuleBuilder.java:52-58`, `ExecutionModuleBuilder.java:106-112`,
   `ClientsModuleBuilder.java:119-125`: `environment.parseBoolean("<NAME>_IS_CUSTOM", true)`;
   parse failure → `null` (module build error); `false` →
   `new XModuleBuilder(EnvironmentModule.of(Map.of())).tryToBuild()` — rebuild against an EMPTY
   environment = pure defaults, ALL sibling module vars ignored. Default `true` = unchanged behavior.
3. **SDK wiring — AUTOMATIC (no code change).**
   `L1ModuleBuilderController.buildCoreConfigModules()`
   (`infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/builders/
   L1ModuleBuilderController.java:67-113`) calls `build()` on the SAME core classes that gained the
   flag: `SecurityModuleBuilder` (:70), `ProgressModuleBuilder` (:83), `ExecutionModuleBuilder` (:96),
   all `io.github.dp3510.core.builders.env.modules`. `build()` delegates to `tryToBuild()` where the
   IS_CUSTOM check runs first (verified `SecurityModuleBuilder.build()` :81,
   `ProgressModuleBuilder.build()` :148, `ExecutionModuleBuilder.build()` :188). SDK inherits for free:
   `SECURITY_MODULE_IS_CUSTOM`, `TERMINAL_PROGRESS_IS_CUSTOM`, `EXECUTION_MODULE_IS_CUSTOM`.
   **L0 path — AUTOMATIC for all 12:** core `ModuleBuilderControllerModule` registers all 12 env
   builders (`core/.../builders/ModuleBuilderControllerModule.java:343-354`), so L0 auto-build honors
   every IS_CUSTOM flag; L1's explicit upsert then re-builds the 3 config modules under the same flags.
4. **Env var names (exact, for docs):** `SECURITY_MODULE_IS_CUSTOM`, `TERMINAL_PROGRESS_IS_CUSTOM`,
   `EXECUTION_MODULE_IS_CUSTOM`.
5. **Docs semantics to mirror (core `b25777f`):** Boolean, default `true`, absent/empty = `true`;
   `false` ignores ALL module-specific vars and builds pure defaults; invalid non-empty value fails the
   module build (→ L1 bootstrap fails via the `buildCoreConfigModules` error path).
6. **SDK env example/docs — NEEDS-DOCS (assigned to `rp-docs-sdk-3`).**
   `expl/environment/sdk-bootstrap.env.example` does NOT surface `SECURITY_TOKEN_*` /
   `TERMINAL_PROGRESS_*` / `EXECUTION_MODULE_*` vars today;
   `docs/reference/configuration/variables/core/` documents only
   `EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS` of these groups and explicitly defers the rest to
   core (`core/README.md` policy + `variables/README.md` "All other core variables" paragraph).
   Recommendation: add pointer page(s) for the 3 IS_CUSTOM flags under
   `docs/reference/configuration/variables/core/` — they gate SDK-observable L1 bootstrap behavior;
   update `core/README.md` + `variables/README.md` tables/policy bullets accordingly; optionally a
   commented block in `sdk-bootstrap.env.example`. The other 9 IS_CUSTOM flags are core-owned only —
   NO-IMPACT for SDK docs.
7. **Build check:** `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean test` →
   **BUILD SUCCESS, Tests run: 96, Failures: 0, Errors: 0, Skipped: 0** (2026-12-18 20:00). Baseline
   run while ca-15 was still installing; ca-15 has since completed (`mvn clean install` SUCCESS,
   20:00:27) and its own `clean verify` reported the same 96/0/0 — no discrepancy.
   Post-install spot-check: new `core-2.0.0-beta-01-SNAPSHOT.jar` (20:00) DOES contain
   `SECURITY_MODULE_IS_CUSTOM` (`javap` grep = 1 hit).

### ca-16 verdict

**NO-IMPACT on SDK code** — the delta is inherited automatically through unchanged core builder
classes. Remaining W2 work: docs (`rp-docs-sdk-3`, scope = the 3 SDK-wired modules' IS_CUSTOM flags)
and changelog (`rp-changelog-3`).

### Review evidence log — ca-16 r1 (2026-12-18)

- `git -C core diff --stat d8510f2..fb9c09e` re-run by reviewer: 12 builders +10 each,
  `ModulesIsCustomFlagTest.java` +524, docs/env examples/CHANGELOG only — matches claim.
- `SecurityModuleBuilder.java:52-58`, `ExecutionModuleBuilder.java:106-112` hunks inspected:
  `parseBoolean("<NAME>_IS_CUSTOM", true)`; `Parse.toBoolean` (`Parse.java:277-282`) returns the
  default on null/empty → empty env yields `true` → recursion terminates; invalid non-empty value
  → `null` → `build()` error (`SecurityModuleBuilder.java:81-92`).
- `L1ModuleBuilderController.java:70/83/96` calls the 3 core builders; env var names exact:
  `SECURITY_MODULE_IS_CUSTOM`, `TERMINAL_PROGRESS_IS_CUSTOM`, `EXECUTION_MODULE_IS_CUSTOM`.
  L0: `ModuleBuilderControllerModule.java:341-355` registers all 12 env builders.
- SDK docs state verified: `variables/core/` lacks the flags; `core/README.md:33-39` +
  `variables/README.md:75` defer other core vars to core → docs recommendation sound.
- Reviewer-run `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean test` →
  BUILD SUCCESS, Tests run: 96, Failures: 0, Errors: 0, Skipped: 0 (6.8s).

### Review evidence log — rp-docs-sdk-3 r1 (2026-12-18)

- Read all 3 new pointer pages; format matches sibling
  `EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS.md`; `Last verified`
  footer is last non-empty line on each.
- Semantics re-verified vs core source: `SecurityModuleBuilder.java:52-58`,
  `ExecutionModuleBuilder.java:106-112`, `ProgressModuleBuilder.java:95`
  (`parseBoolean("<NAME>_IS_CUSTOM", true)`; `false` → empty-env rebuild;
  invalid → build error); `Parse.java:216-235,277-282` (empty → default,
  non-boolean → error). Doc claims accurate.
- USER GATE: `find docs -name "*IS_CUSTOM*"` → exactly the 3 approved pages;
  other 9 core flags have no pages (index carve-out covers them via
  prefix list + "...").
- Index counts: `variables/README.md` pointer table 14 → 17 rows; both
  carve-outs updated consistently.
- Canonical links spot-checked: all 3 target pages exist under
  `core/docs/reference/configuration/variables/{security,progress,execution}/`;
  `docs/api/components/L1ModuleBuilderController.md` exists.
- Reviewer-run `bash tools/docs/check-docs.sh` → exit 0 (136 files, 0 issues);
  `git diff --check` → clean.
- Non-blocking nit recorded in verdict file: `core/README.md:34` wording
  "sibling `*_IS_CUSTOM`-gated variables" is slightly ambiguous.
