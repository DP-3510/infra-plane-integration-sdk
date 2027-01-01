# Review — step-expl-consumer-maven (round 1)

- Step id: `expl-consumer-maven`
- Stage: expl
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED**

## Evidence inspected

### Files / artifacts

- `expl/consumer-maven/pom.xml` (new, 57 lines)
- `expl/consumer-maven/src/main/java/consumer_example/Main.java` (new, 69 lines)
- `expl/consumer-maven/src/test/java/consumer_example/L1ConsumerBootstrapTest.java` (new, 91 lines)
- `expl/README.md` (rewritten index, 160 lines)
- `expl/consumer-maven/target/` build output — confirmed gitignored (`.gitignore:29` `target/` matches `**/target/` rule)
- No `.md` files exist under `expl/consumer-maven/` — consistent with the step outputs (pom + Main + test only)

### Acceptance criteria vs plan (`sections/step-decomposition.md` `expl-consumer-maven`, `sections/repo-parity.md` §5)

1. **SDK SNAPSHOT installed first, then consumer `clean verify` compiles and tests pass.**
   - Reviewer independently ran `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml install -DskipTests` → BUILD SUCCESS (1.8 s, exit 0).
   - Reviewer independently ran `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify` → BUILD SUCCESS (2.2 s, exit 0); `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0`; jar `consumer-maven-example-1.0.0-SNAPSHOT.jar` built.
2. **Example uses only public SDK API + documented module keys; no secrets committed.**
   - `Main.java` uses `ModuleManager.initTerminal()`, `new L1AppStarter(EnvironmentModule.system()).processingWithResult()`, `ModuleManager.getAdditionalModules(...)`, `ModuleManager.getTerminal().start()`, `ProcessingResult.success/error` — all verified public in core (`ModuleManager.java:383,387,930`; `TerminalModule.java:245` `public synchronized ProcessingResult<Boolean> start()`; `EnvironmentModule.of(Map)` public static at `EnvironmentModule.java:55`).
   - Module keys verified against registration sites: `"infrastructure-module"` (`L1ModuleBuilderController.java:37`), `"infra-plane-response-parser"` (`L1ModuleBuilderController.java:40`), `"infra-plane-adapter"` (`L1AppStarter.java:87`).
   - `instanceof` checks in `Main.java`/test match the documented downstream contract (`expl/downstream/integration-expectations.md`).
   - Only credential-shaped strings are test placeholders `"example-clear-key"`/`"example-access-token"` — no real secrets.
3. **`expl/README.md` index covers ALL sibling examples; markdownlint-clean.**
   - Canonical-layout block lists all 8 example dirs present on disk (`consumer-maven`, `environment`, `downstream`, `vault`, `docker`, `remote-config`, `remote-report`, `access-policy`) plus `README.md` itself. Cross-checked against `find expl -type f`.
   - Every relative link target in the README resolves to a real file/dir; the repo-wide docs gate confirms it.
   - Reviewer ran `bash tools/docs/check-docs.sh` → exit 0 (markdownlint 64 files / 0 issues incl. `expl/README.md`; links OK with the single pre-existing frozen `docs/2.0.0` KNOWN-VIOLATION; mermaid 1 block OK; freshness 10 scanned / 0 warnings).
4. **Pom shape mirrors `core/expl/consumer-maven/pom.xml`.**
   - Diffed against core's example pom: identical structure; coordinates adapted (`consumer.example:consumer-maven-example:1.0.0-SNAPSHOT`), dependency `io.github.dp-3510:infra-plane-integration-sdk:2.0.0-beta-01-SNAPSHOT` matches SDK pom (`infra-plane-integration-sdk/pom.xml:8-9`); `junit-jupiter 6.1.3`, `maven-compiler-plugin 3.16.0`, `maven-surefire-plugin 3.6.1` + `useModulePath=false` identical to core.
   - Core SNAPSHOT resolves transitively through the SDK dependency (installed locally per ca-01); no `<repositories>` needed.
5. **Test validity / conventions.**
   - `L1ConsumerBootstrapTest` calls `ModuleManager.resetForTests()` in both `@BeforeEach` and `@AfterEach` — complies with the ca-04 post-reset reinstall convention (no `@BeforeAll`/field-initializer installs; no fakes needed since the real L1 layer is exercised).
   - Test 1 asserts full bootstrap registers all three documented module keys; test 2 asserts `MAIN_MODULE_CORE_AUTO_START=false` completes without L1 modules. Env map mirrors `expl/environment/sdk-bootstrap.env.example` values (verified var names against the template and `InfrastructureModuleBuilder` inventory from prior approved reviews).
   - Import headers follow house order (`// java`, `// mvn`, `// core`, `// sdk`, `// own`); no tabs/trailing whitespace in new files; `git diff --check` clean on `expl/README.md`.
6. **CI note honored.** No aggregator pom exists; `expl/consumer-maven/target/` is gitignored; local `final-gate` remains its only automated gate — as documented in the README itself.

### STATUS.md accuracy

- Row `expl-consumer-maven` state `IMPLEMENTED`, review `pending`, notes accurately describe the three files, the two tests, module-key assertions, `resetForTests()` placement, and the README index scope. No discrepancy found.

## Findings by severity

- **Blocking:** none.
- **Non-blocking observations:**
  1. `expl/README.md:82-86` build block mixes working-directory assumptions: `mvn -f core/pom.xml` is valid only inside the core checkout root, while `mvn -f infra-plane-integration-sdk/pom.xml` and `mvn -f expl/consumer-maven/pom.xml` assume the SDK repo root. The prose ("core from its own checkout") partially mitigates this, and the phrasing mirrors core's own `expl/README.md:224` convention. Cosmetic; docs-root-polish or a later polish pass may clarify if desired.
  2. Test class named `L1ConsumerBootstrapTest` rather than the §5-suggested `SdkBootstrapConsumerTest`; §5 marks sibling-file names as shape guidance and the step-decomposition outputs only require "consumer test". Acceptable naming discretion.
  3. `Main.java` is a single entry point; the optional second example (`SdkBootstrapExample.java`) from §5 was not created — explicitly optional in the plan.

## Commands run by reviewer (own evidence)

- `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml install -DskipTests` → exit 0
- `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify` → exit 0, 2 tests green
- `bash tools/docs/check-docs.sh` → exit 0
- `git status --short`, `git check-ignore`, `git diff --check`, targeted greps for API visibility/module keys/secrets/whitespace

## Another review pass required?

No. All acceptance criteria are satisfied with independently reproduced evidence. Step is ready for `DONE` marking by the orchestrator.
