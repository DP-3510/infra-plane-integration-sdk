# Review — step ca-08 (tests stage), round r1

- Step: `ca-08` — Test coverage parity audit (bounded to `sections/core-adoption.md` §4.4)
- Stage: tests
- Review round: r1
- Date: 2026-12-17
- Reviewer: independent reviewer subagent

## Verdict: APPROVED

All acceptance criteria satisfied with independently produced evidence.

## Acceptance criteria (PLAN.md ca-08)

1. `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` exits 0.
2. New tests match the §4.4 table exactly (≤4 files); every §4.4 exemption is recorded with rationale in `STATUS.md`; no public class silently untested.

## Evidence inspected (produced by reviewer, not reused)

- `git status --short` (repo root): the only **new** files under `src/test` are the two
  untracked dirs `commands/` and `modules/` containing exactly the 4 §4.4 files:
  `commands/main/L1HelpCommandTest.java`,
  `commands/modules_secrets_management/LoadInfrastructureSecretsCommandTest.java`,
  `modules/EndPointModuleTest.java`, `modules/InfrastructureModuleTest.java`.
  All other `M`/`RM` entries are prior-step work already reviewed (ca-03/ca-04
  package moves, `rp-*` files, sibling steps). `plan/` is gitignored (D2) —
  STATUS.md edits don't appear. No existing test or main source was modified
  by this step.
- Read all 4 new test files in full; read the 4 classes under test
  (`L1HelpCommand.java`, `EndPointModule.java`, `InfrastructureModule.java`,
  `LoadInfrastructureSecretsCommand.java`) and `L1DataLoadController.java`.
- `find src/test -name '*Test.java' | wc -l` → **17** (13 prior + 4 new);
  surefire reports → 17 files; `grep -h "Tests run:" target/surefire-reports/*.txt`
  → all 17 classes listed under their new mirrored packages.
- `find src/main -name '*.java' | wc -l` → **24** public top-level classes —
  matches §4.4's enumeration.
- Coverage accounting (reviewer-recomputed): 16 classes covered by the 13 prior
  test files (`RequestsBuilderContractTest`/`RequestBodyValidatorTest` cover the
  6 request-builder classes) + 4 new + 4 exemptions = **24/24 accounted**.
  No class silently untested; cap respected exactly (4 files, no overflow).
- Exemption spot-checks against actual code:
  - `BaseSecretsEnvLoader.java:13` → `public abstract class` with 4 abstract
    methods (lines 41–50) — abstract-base exemption confirmed.
  - `InfrastructureStatusCommand.java` / `L1AllCommandStatus.java` → thin
    `Output.printSection` / two-line delegate classes as claimed; registration
    covered by `L1CommandSetterTest`.
  - `InfraPlaneAdapter.java` (604 lines) → requires `ModuleManager.getMainModule()`,
    `getAdditionalModules("infrastructure-module")`, `getSecretManager()`
    (lines 54–57) and gates on `IS_CONNECTED_TO_INFRASTRUCTURE` (line 98) —
    full-bootstrap exemption confirmed plausible; send path covered by
    `RequestsBuilderContractTest` + `InfrastructureSecretsLoaderTest` +
    `HttpClientsFallbackHandlerTest` per §4.4.
- Conventions: new tests use JUnit 5, `// java // mvn // core // own` import
  sections, `@BeforeEach ModuleManager.resetForTests()` where ModuleManager state
  is touched — identical to existing tests (`L1AppStarterTest`,
  `L1DataLoadControllerTest`, etc.).
- Reviewer ran `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` →
  **BUILD SUCCESS** (3.808 s, finished 2026-12-17T22:10:01+01:00),
  **Tests run: 93, Failures: 0, Errors: 0, Skipped: 0** — matches implementer
  claim (81 green after ca-06 + 3 + 5 + 3 + 1 = 93 ✓).

## Test-content verification vs §4.4 scope

- `L1HelpCommandTest` (3 tests): asserts `fetchCommandText()` (public, line 45)
  contains `"INFRA-PLANE-INTEGRATION-SDK commands"` (built at
  `L1HelpCommand.java:33`), `"[$ infra-stats]"`, `"[$ ld-infr-sec]"`, and not
  `"allsec-stats"` — verbatim §4.4 scope. Real contract, non-vacuous.
- `EndPointModuleTest` (5 tests): §4.4 said "field defaults + getters/setters
  contract"; `EndPointModule` is constants-only (`public static final String`,
  no getters/setters/instance state). The test pins all 24 endpoint constant
  values instead — the only meaningful contract the class has. Reasonable
  adaptation, documented in the implementer's evidence.
- `InfrastructureModuleTest` (3 tests): asserts no-arg secure defaults
  (`ARE_SET=false`, `"not-set"` fields, composed `"not-set://not-set:0"` ADDR),
  full-ctor field assignment (11-arg ctor arg order verified against
  `InfrastructureModule.java:50-65`), and ADDR composition. Public `final`
  fields asserted directly — equivalent of the "getters/setters" scope since
  the class exposes fields, not accessors. Env parsing correctly NOT duplicated
  (owned by `InfrastructureModuleBuilderTest`) per §4.4.
- `LoadInfrastructureSecretsCommandTest` (1 test): asserts `processing()` does
  not throw under `resetForTests()`. The command (`LoadInfrastructureSecretsCommand.java:15-35`)
  instantiates `L1DataLoadController` and swallows all `ProcessingResult`s into
  logs — there is no observable seam to assert delegation without production
  changes, which §4.4 forbids ("thin, keep minimal"). Acceptable as scoped.

## Findings

None blocking.

## Non-blocking observations

1. `LoadInfrastructureSecretsCommandTest`'s sole assertion (`assertDoesNotThrow`)
   is nearly tautological — the command's catch-all converts every failure into
   a `ProcessingResult` log, so the test cannot fail short of a constructor/
   static-init crash. This is inherent to the §4.4 "thin delegate, keep minimal"
   scope; noted for the record, not a defect.
2. `EndPointModuleTest`/`InfrastructureModuleTest` interpret "getters/setters
   contract" as public-field assertions because both classes expose `public final`
   fields with no accessors — a faithful reading of intent; implementer recorded
   the adaptation.
3. STATUS.md evidence log states "13 prior + 4 new" surefire reports — verified:
   17 report files, 17 `*Test` classes.

## Second pass required?

No. No findings to remediate.
