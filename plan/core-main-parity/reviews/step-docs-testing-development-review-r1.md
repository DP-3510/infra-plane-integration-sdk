# Review — step `docs-testing-development` (round 1)

- Step: `docs-testing-development` (stage: docs, wave W6)
- Review round: r1
- Date: 2026-12-17
- Verdict: **CHANGES_REQUESTED**

## Evidence inspected

- Step contract: `plan/core-main-parity/sections/step-decomposition.md:340-353`
  and `sections/repo-parity.md` §3.2 (`:212-215`) + step entry `:744-764`;
  PLAN.md D9 (`:174`).
- Artifacts created (all under `touches` = `docs/testing/**`,
  `docs/development/**`):
  - `docs/testing/README.md` (106 lines)
  - `docs/testing/guarantees-registry.md` (114 lines)
  - `docs/development/README.md` (23 lines)
  - `docs/development/onboarding.md` (199 lines)
  - `docs/development/versioning.md` (86 lines)
  - `docs/development/maintenance.md` (183 lines)
- Reviewer independently ran `bash tools/docs/check-docs.sh` → **exit 0**
  (markdownlint 123 files / 0 issues; links OK with 1 pre-existing frozen
  KNOWN-VIOLATION `docs/2.0.0/getting-started.md:108`; mermaid 1 block OK;
  freshness 69 scanned / 36 exemptions / 0 warnings).
- `git status --short docs/2.0.0` → empty; frozen docs untouched. All six new
  files are untracked additions only; no out-of-`touches` edits by this step.
- Technical spot-verification against sources:
  - `infra-plane-integration-sdk/pom.xml:52,154,298-321` —
    `test.excluded.groups=slow,concurrency,integration` and the four profiles
    (`slow-tests`→`concurrency,integration`; `concurrency-tests`→`slow,integration`;
    `integration-tests`→`slow,concurrency`; `all-tests`→empty) match the tier
    tables in `testing/README.md` and `development/onboarding.md` exactly.
  - `grep -rn '@Tag' src/test` → no test carries a tag; the "no test carries a
    JUnit tag yet" claim is accurate.
  - Test tree: `infra-plane-integration-sdk/src/test/java/io/github/dp3510/
    infra_plane_integration_sdk/` holds **14 files = 13 `*Test` classes + 1
    helper `FailingPutSecretStore`** (see finding F1).
  - `resetForTests()` appears in exactly 10 test classes
    (`@BeforeEach`/`@AfterEach`), matching the ca-04 convention and the
    registry's "all 10 mutating SDK test classes" row; `L1AppStarterTest.setUp()`
    (`:280-300`) does `resetForTests()` first, then reinstalls
    `setCustomHttpClient(null)`/`setDefaultHttpClient(null)`/
    `setTrustEveryOneHttpClient(null)`/`setTerminalProgressController(...)`/
    log sink — the README's "reference pattern" description is accurate.
  - `tools/docs/check-freshness.py:83-88` — `FOOTER_PENDING_PREFIXES = ()`
    (empty, as `maintenance.md:63-69` states) and
    `REGISTRY_STATUSES = {covered, partial, documented-limitation}` scoped to
    `docs/testing/guarantees-registry.md` 4-column tables whose last header cell
    is `Status` — exactly what `guarantees-registry.md` documents and uses.
    All guarantee-table Status cells are within the enum (verified by lint pass
    + manual scan).
  - Every cited test-method name in the registry was grep-verified against the
    test sources (e.g. `processingIsVoidAndProcessingWithResultReturnsBooleanResult`,
    `autoStartDisabledReturnsSuccessAfterFirstStep`, `usesTrustEveryOneClientOnlyWhenEnabled`,
    `appliesSecureDefaultsForNonConfiguredClientsModule`,
    `missingClearKeyPropagatesSecurityLogStatus`, all `ResponseHandlerTest`,
    `DocumentsRecoverTest` (7 tests), `RequestBodyValidatorTest` (9 tests),
    `InfrastructureSecretsEnvLoaderTest` (5), `VaultSecretsEnvLoaderTest` (7),
    `InfrastructureSecretsLoaderTest` (4), `InfrastructureModuleBuilderTest` (4),
    `L1DataLoadControllerTest` (2), `L1CommandSetterTest` (3),
    `L1ModuleBuilderControllerTest` (2)). Per-class test counts cited in the
    registry all match.
  - `onboarding.md` prerequisites verified: pom enforcer `[21,22)` Java /
    `[3.8,)` Maven (`pom.xml:114-119`); `-f infra-plane-integration-sdk/pom.xml`
    canonical form; core SNAPSHOT prelude matches `ci.yml`; CycloneDX
    `target/bom.{xml,json}` and JaCoCo paths match `build-release-engineering`
    outputs; `expl/consumer-maven` commands match that step's verified pom.
  - `versioning.md`/`maintenance.md` claims checked: frozen `docs/<digit>*/`
    and `docs/templates/` exemptions (`check-freshness.py:68-74`), 180d warn /
    365d fail thresholds (`:88-89`), frozen-page footer-parse exception
    (`:36-42`), `plan/` never linked from `docs/` — consistent with
    `check-freshness.py` and `list-md-files.sh` behavior.
  - Footer compliance: all six files end with
    `**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17` as the last
    non-empty line; freshness stage reports 0 warnings.
  - `docs/testing/README.md` mirror-as-suite-grows rule restates PLAN.md D9
    (`PLAN.md:174`) accurately, including the production subpackage list
    (`builders/ commands/ loaders/ modules/ setters/ tools/ main/`) which
    matches `src/main/java/.../infra_plane_integration_sdk/`.

## Findings

### Blocking

1. **F1 — Wrong test-class count in `docs/testing/README.md:24`.**
   The page states: *"The suite currently holds fourteen `*Test` classes plus
   one shared helper (`FailingPutSecretStore`)."* The actual suite holds
   **thirteen** `*Test` classes plus that one helper — 14 files total under
   `infra-plane-integration-sdk/src/test/java/io/github/dp3510/
   infra_plane_integration_sdk/` (`ls` verified: DocumentsRecoverTest,
   HttpClientsFallbackHandlerTest, InfrastructureModuleBuilderTest,
   InfrastructureSecretsEnvLoaderTest, InfrastructureSecretsLoaderTest,
   L1AppStarterTest, L1CommandSetterTest, L1DataLoadControllerTest,
   L1ModuleBuilderControllerTest, RequestBodyValidatorTest,
   RequestsBuilderContractTest, ResponseHandlerTest,
   VaultSecretsEnvLoaderTest + FailingPutSecretStore). The sentence as written
   claims 15 files. This is exactly the class of wrong-but-well-formed claim
   the docs gate cannot catch and that `maintenance.md` itself says review
   must spot-verify. Fix: change "fourteen" to "thirteen" (or reword, e.g.
   "thirteen `*Test` classes and one shared helper").

### Non-blocking observations

- `guarantees-registry.md` row "`$ all-stats` delegates to core
  `AllStatusCommand` ... plus the SDK `InfrastructureStatusCommand`" is
  honestly marked `partial` — appropriate, no action needed.
- `docs/development/README.md` links `guides/` as "skeleton; content pages
  planned" — consistent with the wave order (`docs-guides` is W7, this step
  W6); the annotation-convention rules in `maintenance.md` cover this.
- `onboarding.md` §2 documents the absolute in-place core path
  (`/home/main/Projects/...`) alongside the generic `../core-repo` clone
  path. It is accurate for this workspace but machine-specific; acceptable
  since it is explicitly framed as "the in-place core checkout used by this
  workspace" and CI uses the generic form.

## Verification commands run by reviewer

- `bash tools/docs/check-docs.sh` → exit 0 (fresh evidence, not reused).
- `git status --short docs/2.0.0` → empty.
- `find infra-plane-integration-sdk/src/test/java -type f` + per-class
  `grep 'void '` inventories → count and test-name verification above.
- `grep -n resetForTests|@BeforeEach|@AfterEach` across test sources → 10
  mutating classes confirmed.
- `grep` on `pom.xml` for tier profiles/property; `grep '@Tag'` → none.
- `grep` on `tools/docs/check-freshness.py` for enum, thresholds, exemptions,
  `FOOTER_PENDING_PREFIXES`.

## Disposition

CHANGES_REQUESTED — one blocking factual fix (F1) in
`docs/testing/README.md`. Everything else verified clean: file inventory
matches `touches`/`outputs` exactly, all three acceptance criteria's
substantive content is present and accurate, the docs gate passes, frozen
docs are untouched, and STATUS.md's step row is otherwise accurate.

A focused r2 re-check of the single corrected sentence is sufficient; no
full re-review is required.
