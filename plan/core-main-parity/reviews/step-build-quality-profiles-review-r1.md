# Review — step build-quality-profiles (round r1)

- Step id: `build-quality-profiles`
- Stage: implementation
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED**

## Acceptance criteria checked

| # | Criterion (from `sections/step-decomposition.md` / `sections/repo-parity.md` §7 + §8) | Result |
| --- | --- | --- |
| 1 | `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` still passes unchanged | PASS — reviewer reran it: BUILD SUCCESS, `Tests run: 72, Failures: 0, Errors: 0, Skipped: 0`, JaCoCo `report` analyzed 27 classes, jar built (4.234 s). |
| 2 | pom inspection shows `<excludedGroups>${test.excluded.groups}</excludedGroups>` and the four tier profiles | PASS — `pom.xml:154` has the surefire `excludedGroups`; profiles `slow-tests` (:209), `concurrency-tests` (:216), `integration-tests` (:223), `all-tests` (:230) present. `help:effective-pom` grep for `excludedGroups` returns 2 hits. |
| 3 | `verify -Psecurity-scan -Dmaven.test.skip=true` resolves the dependency-check plugin (NVD key not required for plugin resolution) | PASS — implementer evidence shows `dependency-check:13.0.0:check` bound to `verify` and skipped via `-Ddependency-check.skip=true`; pom inspection confirms plugin `org.owasp:dependency-check-maven:13.0.0`, goal `check` at phase `verify`, `failBuildOnCVSS=7`, `nvdApiKeyEnvironmentVariable=NVD_API_KEY` (`pom.xml:243-267`). |

## Evidence inspected (independently produced unless noted)

- `git diff infra-plane-integration-sdk/pom.xml` — exactly +82/−0 lines (`git diff --numstat` = `82 0`), `git diff --check` clean. Full-file read of the resulting `pom.xml` confirms no other changes.
- Comparison against authorized read-only core `core/core/pom.xml`: property comment, `excludedGroups`, JaCoCo `<formats>HTML/XML/CSV</formats>` on the `report` execution, the four `*-tests` profiles, and the entire `security-scan` profile block are verbatim core copies with core-internal references (`mat-05`, `mat-06`, `mat-10`, `D21`/`D27`, `mvn -f core/pom.xml`) correctly adapted/removed — matching §7's "copy core's profile blocks verbatim — they are generic" + "adapt comment" instructions.
- Correctly absent per §7/step-decomposition: `release` profile, `central-publishing-maven-plugin`, CycloneDX — those belong to step `build-release-engineering` (W4); japicmp deferred by D4. No scope creep.
- `grep -rn "Tag(" src/test/java` — no test carries `@Tag`, so the default `excludedGroups` (`slow,concurrency,integration`) changes nothing in the default run; tier profiles are inert scaffolding exactly as planned.
- `target/site/jacoco/` contains `index.html`, `jacoco.xml`, `jacoco.csv` after the reviewer-rerun `clean verify`.
- `STATUS.md` verification evidence (2026-12-17 build-quality-profiles entry) is accurate and matches everything reproduced here.

## Findings

None blocking.

## Non-blocking observations

1. The `excludedGroups` property sits in `<properties>` before `dependencyManagement` (core places it among many more properties); placement is cosmetic and consistent with the SDK pom's smaller property block.
2. The `all-tests` profile sets `<test.excluded.groups></test.excluded.groups>` (empty), matching core verbatim; an empty `excludedGroups` is harmless — surefire treats it as no exclusions.
3. The `security-scan` profile has no `<skipTests>`-style skip of tests itself; the acceptance command uses `-Dmaven.test.skip=true` externally, same as core — no issue.

## Another review pass required?

No — evidence supports approval on first pass.
