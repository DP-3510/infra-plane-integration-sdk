# Review — build-release-engineering (round 1)

- Step id: `build-release-engineering`
- Stage: implementation
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED**

## Evidence inspected

- Plan contract: `plan/core-main-parity/sections/step-decomposition.md` (step `build-release-engineering`, lines 236-249) and `sections/repo-parity.md` §7 (lines 381-420, step entry lines 541-556).
- Target file: `infra-plane-integration-sdk/pom.xml` — new blocks at lines 201-230 (`central-publishing-maven-plugin` 0.12.0 + `cyclonedx-maven-plugin` 2.9.3 `makeAggregateBom` at `package`) and lines 234-291 (`release` profile: source 3.4.0 `jar-no-fork`, javadoc 3.12.0 `jar` with `doclint=none`, gpg 3.2.8 `sign` at `verify`).
- Core reference: `/home/main/Projects/Repositories/own/sdks/core/core/pom.xml` lines 353-380 (central-publishing + CycloneDX) and lines 382-438 (`release` profile) — read-only.
- Reviewer-produced verification (independent of implementer report):
  - `mvn -B -ntp clean verify` in `infra-plane-integration-sdk/` → **BUILD SUCCESS**, `Tests run: 78, Failures: 0, Errors: 0, Skipped: 0`; CycloneDX ran `cyclonedx:2.9.3:makeAggregateBom (make-aggregate-bom)` writing `target/bom.xml` and `target/bom.json` (BOM 1.6, 4 components), attached as `infra-plane-integration-sdk-2.0.0-beta-01-SNAPSHOT-cyclonedx.{xml,json}`.
  - `ls target/ | grep -iE 'bom|cdx'` → `bom.json` (13948 B), `bom.xml` (12554 B), timestamps from reviewer's own run.
  - `grep -c japicmp infra-plane-integration-sdk/pom.xml` → `0`.
  - `git diff --check -- infra-plane-integration-sdk/pom.xml` → clean.
  - `git diff --numstat` for pom.xml = `171 0` cumulative (82 lines belong to already-approved `build-quality-profiles`; ~89 to this step, consistent with implementer claim).

## Acceptance criteria check

1. `clean verify` passes + CycloneDX SBOM under `target/` — **verified by reviewer run** (`bom.xml`, `bom.json` present). PASS.
2. `-Prelease` NOT run locally — confirmed: no `-Prelease` in evidence; GPG plugin correctly confined to the `release` profile so default verify is unaffected. PASS.
3. No japicmp plugin/block — **verified**, zero matches in pom. PASS.
4. Scope: `touches` = `infra-plane-integration-sdk/pom.xml` only — verified via diff grep; additions are exactly the central-publishing plugin, CycloneDX plugin, and `release` profile. PASS.

## Conformance to plan/§7

- Plugin versions/goals are verbatim copies of core: `central-publishing-maven-plugin:0.12.0` with `extensions=true` + `publishingServerId=central`; `cyclonedx-maven-plugin:2.9.3` `makeAggregateBom` execution id `make-aggregate-bom` at `package`; `release` profile plugin versions/executions identical to core (source `jar-no-fork`@package, javadoc `jar`@package + `doclint=none`, gpg `sign`@verify).
- Core-internal references (`mat-10`, `D27`) correctly dropped/adapted in comments — consistent with the `build-quality-profiles` precedent and §7's "adapt comments" instruction.
- `release` profile is the first `<profiles>` entry, ahead of the test-tier profiles from `build-quality-profiles` — matches core's ordering (release profile precedes test-tier profiles there too).
- japicmp deferral matches §7 DEFER decision (D4) and acceptance.

## Findings by severity

- **Blocking:** none.
- **Non-blocking observations:**
  1. CycloneDX emits two benign schema-validation warnings (`Unknown keyword meta:enum`, `Unknown keyword deprecated`) during `makeAggregateBom`. These come from the plugin's own validator vs BOM 1.6 schema and are identical in nature to upstream plugin behavior; build does not fail (report-only per design). No action required.
  2. The CycloneDX comment in the SDK pom no longer carries the `mat-10 (D27)` provenance tag present in core. This matches the established adaptation precedent; purely informational.

## STATUS.md accuracy

Implementer's step-table row and verification-evidence entry are accurate: file scope (`pom.xml` only), +89-line step delta claim consistent with cumulative +171 minus approved +82, plugin versions/goals correct, test count 78 matches reviewer run, SBOM artifacts confirmed, `git diff --check` clean, no deviations claimed and none found.

## Another review pass required?

No. Verdict APPROVED; step may proceed to the next wave item.
