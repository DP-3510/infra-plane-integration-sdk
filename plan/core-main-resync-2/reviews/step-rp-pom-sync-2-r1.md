# Review — step `rp-pom-sync-2` (round r1)

- Step: `rp-pom-sync-2` — sync SDK pom plugin/dependency versions to core `origin/main` @ `d8510f2`.
- Stage: W1 review. Review round: r1. Date: 2026-12-18.
- Target repo: `infra-plane-integration-sdk` (branch `dev`; worktree changes uncommitted).
- Reference: `/home/main/Projects/Repositories/own/sdks/core/core/pom.xml` at `dev` ≡ `origin/main` `d8510f2` (verified by ca-11 evidence in STATUS.md).
- Plan spec (PLAN.md W1): "`rp-pom-sync-2` (jackson-bom 3.3.1, surefire 3.7.0, dependency-check 13.1.0 in SDK pom)".

## Verdict: APPROVED

## Evidence inspected (all produced by reviewer independently)

1. `git diff -- infra-plane-integration-sdk/pom.xml` — exactly 3 single-line version changes and nothing else:
   - `tools.jackson:jackson-bom` 3.3.0 → 3.3.1 (pom.xml:60, dependencyManagement import)
   - `maven-surefire-plugin` 3.6.1 → 3.7.0 (pom.xml:151)
   - `dependency-check-maven` 13.0.0 → 13.1.0 (pom.xml:339, `security-scan` profile)
2. Systematic version comparison, all 14 shared artifacts — SDK vs core, every value byte-identical:

   | artifact | SDK | core |
   |---|---|---|
   | jackson-bom | 3.3.1 | 3.3.1 |
   | spring-boot-dependencies (`${spring-boot.version}` = 4.2.0 in both) | 4.2.0 | 4.2.0 |
   | maven-enforcer-plugin | 3.7.0 | 3.7.0 |
   | maven-resources-plugin | 3.5.0 | 3.5.0 |
   | maven-compiler-plugin | 3.16.0 | 3.16.0 |
   | maven-surefire-plugin | 3.7.0 | 3.7.0 |
   | maven-jar-plugin | 3.5.1 | 3.5.1 |
   | jacoco-maven-plugin | 0.8.16 | 0.8.16 |
   | central-publishing-maven-plugin | 0.12.0 | 0.12.0 |
   | cyclonedx-maven-plugin | 2.9.3 | 2.9.3 |
   | maven-source-plugin | 3.4.0 | 3.4.0 |
   | maven-javadoc-plugin | 3.12.0 | 3.12.0 |
   | maven-gpg-plugin | 3.2.8 | 3.2.8 |
   | dependency-check-maven | 13.1.0 | 13.1.0 |

   The 14/14 parity claim is confirmed; all 3 bumped versions match core exactly.
3. Core-only tooling correctly absent: `grep -cE 'pitest|build-helper|japicmp|jmh|jcstress' infra-plane-integration-sdk/pom.xml` → **0** matches. Core pom contains build-helper-maven-plugin 3.9.0, pitest-maven 1.31.0, pitest-junit5-plugin 1.2.3, exec-maven-plugin 3.8.0, japicmp-maven-plugin 0.28.0, jmh-core/jmh-generator-annprocess/jcstress-core — none belong in the SDK (no extra test-source roots, no mutation testing, no API-compat or JMH/jcstress harnesses). Implementer's "not added" decision is correct.
4. Properties parity: `spring-boot.version` = 4.2.0 and default `test.excluded.groups` = `slow,concurrency,integration` identical in both poms; profile-specific `test.excluded.groups` overrides present in both (4 profiles each).
5. `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` (re-run by reviewer) → **BUILD SUCCESS**, exit 0. Tests run: 93, Failures: 0, Errors: 0, Skipped: 0. Total time 5.938 s. JaCoCo 0.8.16, surefire 3.7.0, cyclonedx 2.9.3, jar 3.5.1 all resolved from the synced pom.
6. `git diff --check` → clean (exit 0). Uncommitted `.github/workflows/ci.yml` change is parallel step `rp-ci-sha-pin-2`, correctly out of scope.

## Findings

- **Blocking: none.**
- Non-blocking observations:
  - SDK-only `io.github.dp-3510:core` `2.0.0-beta-01-SNAPSHOT` dependency version parity is a ca-11/core-snapshot concern, not this step — correctly untouched.
  - `dependency-check-maven` sits inside the `security-scan` profile (not executed by default `verify`); its version bump is still required for parity and was verified by inspection, not by a profile run.

## Conclusion

All acceptance criteria satisfied: exactly the three core-bumped versions changed, all 14 shared plugin/dependency versions now match core @ `d8510f2`, core-only tooling correctly absent, `clean verify` green (93 tests, independently re-run), `git diff --check` clean. No further review pass required for this step.
