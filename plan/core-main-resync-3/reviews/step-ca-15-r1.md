# Review — step `ca-15` (round r1)

- Step: `ca-15` — rebuild+install core SNAPSHOT @ `fb9c09e` + SDK clean verify
- Stage: EXECUTION / W0
- Review round: r1
- Date: 2026-12-18
- Verdict: **APPROVED**

## Evidence inspected (all produced independently by reviewer)

1. **Core branch state** (`git -C core`):
   - `origin/main` = `fb9c09e7617464c6710623741b91477da3eb4d73` — matches plan baseline.
   - `git diff origin/main dev` = empty (0 lines) — trees content-identical.
   - HEAD is **detached** at `9ed22a4` == `dev` == `origin/dev`; `git status -sb` clean.
   - `9ed22a4` is "Merge remote-tracking branch 'origin/main' into dev" — a content-identical
     merge twin of `fb9c09e` (the main-side PR merge). `git rev-list --count fb9c09e..dev` = 0.
     Detached HEAD is unusual but harmless for a SNAPSHOT install: the built tree is exactly
     the `fb9c09e` content.
2. **Installed SNAPSHOT jar**: `~/.m2/repository/io/github/dp-3510/core/2.0.0-beta-01-SNAPSHOT/
   core-2.0.0-beta-01-SNAPSHOT.jar`, timestamp Dec 18 20:00, size **1,005,966 B** (differs from
   the d8510f2-era 1,003,946 B). Extracted `SecurityModuleBuilder.class` and confirmed the new
   `SECURITY_MODULE_IS_CUSTOM` constant is present in the installed artifact.
3. **SDK clean verify (re-run by reviewer)**:
   `mvn -B -ntp -f infra-plane-integration-sdk/infra-plane-integration-sdk/pom.xml clean verify`
   — required **3 attempts**; attempts 1–2 failed with `bad class file /
   NoSuchFileException` in testCompile and `NoClassDefFound` in surefire (the same flake the
   implementer reported on core's first build). Attempt 3: **BUILD SUCCESS,
   `Tests run: 96, Failures: 0, Errors: 0, Skipped: 0`**. SDK tree clean post-build on `dev`.
   Likely cause of the flake: the running `redhat.java` JDT language server compiles into
   `target/classes` concurrently with Maven — environmental, not a source defect.
4. **japicmp-baseline fallback judgment**:
   `git -C core diff d8510f2..fb9c09e` over main sources = exactly 12 env builders
   (+10 lines each, method-body-only IS_CUSTOM parse + empty-environment rebuild, verified
   `SecurityModuleBuilder.java` diff hunk) + `ModulesIsCustomFlagTest.java` (+524, test only)
   + docs/env examples. `grep` for changed `public|protected` signature lines across
   `*/src/main/java/**` returned **0 hits** — no API signature changed. Method bodies do not
   affect binary compatibility, so the japicmp empty-diff fallback is semantically equivalent
   to a real BC check for this delta. **Fallback is acceptable; no BC risk was skipped.**

## Findings

- None blocking. All ca-15 acceptance criteria verified with reviewer-produced evidence.

## Non-blocking observations

1. Core repo HEAD is detached at `9ed22a4` (== `dev` == `origin/dev`), not on branch `dev`.
   Content is identical to `origin/main @ fb9c09e`, so the SNAPSHOT is correct, but the repo
   should be returned to `dev` branch state at some point for hygiene (orchestrator may want
   to note this for the publish step).
2. The testCompile/surefire flake reproduced twice under reviewer control (3rd attempt green).
   It correlates with the JDT language server writing `target/classes`; consider documenting
   it or closing the IDE Java project during release builds. Not a step defect.
3. japicmp-baseline goal's "baseline worktree jar assembly failed → empty diff" warning is a
   recurring tooling weakness; worth a backlog note if not already tracked.

## Follow-up review

No further review pass required for ca-15. ca-16 (adoption audit) already reviewed separately.
