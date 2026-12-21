# Step decomposition — core-main-parity

Consolidated minimal-step machine merging `sections/core-adoption.md` §4 (steps `ca-01`..`ca-07`) and `sections/repo-parity.md` §8 (steps `repo-*`, `ci-*`, `docs-*`, `build-*`, `expl-*`). Step ids are stable across both sources. Publication is a later pipeline stage and is intentionally not a step.

Reconciliation notes (critic round 1 applied):

- `ca-01` builds core in place at `/home/main/Projects/Repositories/own/sdks/core/core/pom.xml` — PLAN.md D8 is canonical; temp clone only as fallback if a clean tree is explicitly required. Writes `target/` artifacts inside the authorized core root; no source edits (gated by `git status --short`).
- `expl-consumer-maven` depends on ALL sibling expl steps because it owns the `expl/README.md` index.
- `docs-guides` depends on `expl-consumer-maven` and `expl-sdk-domain` because it links/consumes their outputs.
- Oversized docs steps are split: `docs-api-operations` → `docs-api-components` + `docs-operations`; `docs-reference-testing-development` → `docs-reference-vars` + `docs-testing-development`.
- `ca-05` is approval-gated on PLAN.md D1; a recorded descope satisfies `ca-07`'s dependency trivially.
- `build-quality-profiles` is the canonical id for the pom quality-profiles step (owns `-Psecurity-scan`); no `build-security-scan` id exists.

## Cross-cutting conventions (apply to every step)

- **Lint-clean markdown**: once `tools/docs/check-docs.sh` exists, it lints EVERY committable `.md` repo-wide (root files, `expl/**`, `docs/**`) — not just `docs/`. Steps landing before `docs-tooling` (`repo-root-parity`, `expl-*`) cannot run the gate and must write markdownlint-clean proactively (house style, resolving relative links, no trailing whitespace); `docs-tooling` acceptance re-verifies the whole tree. Freshness footers apply only inside `docs/**` (outside `docs/<digit>*/` and `docs/templates/`). Source: `sections/repo-parity.md` §4.
- **Frozen docs**: never edit `docs/2.0.0/**` content; pre-existing lint violations there are resolved via justified `.markdownlint-cli2.jsonc` overrides with per-override comments, never content edits.
- **Post-reset fake reinstall**: `ModuleManager.resetForTests()` clears typed AND keyed AND fixed-root registry entries; every `ModuleManager`-installed fake must be (re)installed after each reset inside `@BeforeEach` — never `@BeforeAll`/field initializers (`sections/core-adoption.md` §2.1).

## Wave map

**Wave-execution semantics (decision, critic r2 finding 2 — option a):** steps within a wave execute **SEQUENTIALLY against the shared working tree** — "parallel" in this map denotes only earliest-start ordering freedom, never concurrent execution. Rationale: several acceptances run repo-wide gates (`mvn clean verify`, `bash tools/docs/check-docs.sh`) whose inputs include sibling steps' files; sequential execution makes each gate deterministic. Intra-wave order is implementer-chosen; a step's gate failure caused solely by an already-landed sibling's files is resolved by fixing that sibling first (or deferring to `docs-root-polish`/`final-gate` for repo-wide green), never by editing files outside the step's `touches`. Wave-final state is re-verified by the next wave's first gated step and ultimately by `final-gate`.

- **W0**: `ca-01`
- **W1**: `ca-02`
- **W2**: `ca-03`
- **W3** (sequential, disjoint `touches`): `ca-04`, `repo-root-parity`, `build-quality-profiles`, `ci-verify-parity`, `expl-environment-templates`, `expl-downstream-vault`
- **W4** (sequential): `ca-05`, `ca-06`, `docs-tooling`, `build-release-engineering`, `expl-sdk-domain`
- **W5** (sequential): `ca-07`, `docs-evergreen-skeleton`, `ci-docs-vuln-jobs`
- **W6** (sequential): `expl-consumer-maven`, `docs-api-components`, `docs-operations`, `docs-reference-vars`, `docs-testing-development`
- **W7**: `docs-guides`
- **W8** (sequential): `docs-root-polish`, `docs-area-readme-polish`
- **W9**: `final-gate`

Ordering invariants (all `depends_on` edges map to equal-or-earlier waves; within a wave, steps run sequentially per the execution-semantics decision above): compile fixes (`ca-02`, `ca-03`) precede every step whose acceptance runs `mvn verify`/`test`/`test-compile`; `docs-tooling` follows `repo-root-parity` so `.gitignore` covers `plan/` before `list-md-files.sh` runs; `ci-docs-vuln-jobs` follows `docs-tooling` + `build-quality-profiles` (docs gate and `-Psecurity-scan` profile must exist first); all docs content steps follow `docs-evergreen-skeleton`; `expl-consumer-maven` follows all sibling expl steps (it writes the `expl/README.md` index); `docs-guides` follows `expl-consumer-maven`; `final-gate` is last before publication.

---

### Step ca-01 — Install core `origin/main` SNAPSHOT for SDK builds
- id: ca-01
- stage: expl
- title: Build and install `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` from the local core checkout
- goal: A core SNAPSHOT containing the role-subpackage `interfaces.*` layout and all dev-wave behavior is present in `~/.m2` so SDK compilation tests the real target API.
- depends_on: []
- touches: [`~/.m2` snapshot artifact; `target/` build output inside `/home/main/Projects/Repositories/own/sdks/core/core/` only — build artifacts, not source edits]
- inputs: [`research/core-main-changes.md` §2.1-2.2`, authorized read-only root `/home/main/Projects/Repositories/own/sdks/core`, PLAN.md decision D8, `sections/core-adoption.md` §4 ca-01]
- outputs: [installed `core-2.0.0-beta-01-SNAPSHOT.jar` in `~/.m2`]
- acceptance:
  - `git -C /home/main/Projects/Repositories/own/sdks/core rev-parse HEAD` resolves to the local `dev` commit (`8aced6a`), which the orchestrator tree-verified equal to `origin/main` `1121ceb` — re-confirm before building.
  - `mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests` exits 0.
  - `git -C /home/main/Projects/Repositories/own/sdks/core status --short` shows no tracked modifications (only untracked `target/` and the pre-existing untracked `orch/`).
- size: one environment-preparation concern

### Step ca-02 — Migrate flat `interfaces.*` imports in SDK main sources
- id: ca-02
- stage: implementation
- title: Rewrite 23 flat core-interface imports to role subpackages in 17 main files
- goal: `src/main` compiles against the new core snapshot with zero flat `interfaces.*` imports remaining.
- depends_on: [ca-01]
- touches: [`infra-plane-integration-sdk/src/main/java/**` — the 17 files listed in `sections/core-adoption.md` §1.3 main table only; no other production edits]
- inputs: [`sections/core-adoption.md` §1.2-1.3`, `research/core-main-changes.md` §2.3`, DP-3510 style skill]
- outputs: [17 edited main files with `interfaces.lifecycle|environment|progress|commands` imports]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml compile` exits 0 (main only; test compile may still fail — that is ca-03).
  - `grep -rn "core.interfaces\.[A-Z]" --include="*.java" infra-plane-integration-sdk/src/main` prints nothing.
  - Import-header comment sections (`// java`, `// mvn`, `// core`, `// sdk`, `// own`) preserved in order.
- size: one mechanical migration concern (single mapping table)

### Step ca-03 — Migrate flat `interfaces.*` imports in SDK test sources
- id: ca-03
- stage: tests
- title: Rewrite 14 flat core-interface imports to role subpackages in 10 test files
- goal: Test sources compile against the new core snapshot.
- depends_on: [ca-02]
- touches: [`infra-plane-integration-sdk/src/test/java/**` — the 10 files listed in `sections/core-adoption.md` §1.3 test table only]
- inputs: [`sections/core-adoption.md` §1.2-1.3`]
- outputs: [10 edited test files]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test-compile` exits 0.
  - `grep -rn "core.interfaces\.[A-Z]" --include="*.java" infra-plane-integration-sdk/src/test` prints nothing.
- size: one mechanical migration concern

### Step ca-04 — Adopt `ModuleManager.resetForTests()` in SDK tests
- id: ca-04
- stage: tests
- title: Replace hand-rolled `ModuleManager` snapshot/restore with `resetForTests()`
- goal: Test isolation uses core's supported reset API; `L1AppStarterTest` snapshot machinery is removed or reduced to what `resetForTests()` does not cover.
- depends_on: [ca-03]
- touches: [`infra-plane-integration-sdk/src/test/java/**` — `L1AppStarterTest.java` plus any other test class that mutates `ModuleManager` shared state]
- inputs: [`sections/core-adoption.md` §2.1, §3.2`, `core/core/src/main/java/io/github/dp3510/core/core/ModuleManager.java:134-144`, `core/.../core/ModuleManagerModule.java:~547-570` (fixed-root clearing semantics)]
- outputs: [simplified test lifecycle methods; per-class `@BeforeEach`/`@AfterEach` using `ModuleManager.resetForTests()` with all `ModuleManager` fakes installed post-reset]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` exits 0 with all pre-existing tests green.
  - `L1AppStarterTest` no longer contains `snapshotSharedState`/`restoreSharedState`-style manual registry copying unless a documented gap required keeping it (deviation logged in `STATUS.md`).
  - No test installs a `ModuleManager` fake in `@BeforeAll` or a field initializer — every fake (progress controller fixed root included) is (re)installed after each `resetForTests()` call inside `@BeforeEach` (`sections/core-adoption.md` §2.1 fixed-root caveat).
- size: one test-isolation concern

### Step ca-05 — Align `HttpClientsFallbackHandler` with core fallback flags
- id: ca-05
- stage: implementation
- title: Gate HTTP client fallback candidates on `ClientsModule` `*_FALLBACK_ENABLED` flags (`ARE_SET`-guarded)
- goal: SDK HTTP fallback honors core's flag-gated policy (trust-all opt-in only, `ARE_SET`-guarded per `sections/core-adoption.md` §2.2) while keeping the pinned-`workingClient` fast path. **Approval-gated on PLAN.md decision D1** — if rejected, descope to "no production change; drop new flag tests" and record in `STATUS.md`; a recorded descope satisfies `ca-07`'s dependency trivially.
- depends_on: [ca-04]
- touches: [`infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/tools/clients/HttpClientsFallbackHandler.java`, `infra-plane-integration-sdk/src/test/java/io/github/dp3510/infra_plane_integration_sdk/HttpClientsFallbackHandlerTest.java`]
- inputs: [`sections/core-adoption.md` §2.2, §3.3`, `core/.../modules/ClientsModule.java:24-63,151-199,217-219`, `core/.../builders/env/modules/ClientsModuleBuilder.java:124-142`, `core/.../loaders/remote/secrets/NetworkSecretsLoaderModule.java:~28-55` (`ARE_SET`-guarded flag resolution), `core/.../core/ModuleManager.java:241-244,284-285` (`get/setClientsModule`), `infra-plane-integration-sdk/src/test/.../InfrastructureSecretsLoaderTest.java:60-75` (save/install/restore precedent)]
- outputs: [flag-gated (`ARE_SET`-guarded) candidate selection in `executeWithFallback`; updated trust-all-dependent tests installing an enabled `ClientsModule` with original assertions preserved; new flag on/off test cases]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test -Dtest=HttpClientsFallbackHandlerTest` exits 0 covering: trust-all skipped by default (null `ClientsModule` → secure defaults), trust-all used when enabled via installed `ClientsModule` (SECURITY notice), custom/default flags respected, non-`ARE_SET` `ClientsModule` → secure defaults.
  - The three previously trust-all-dependent tests (`fallsBackThroughClientsUntilOneSucceeds`, `reusesEstablishedClientWithoutReprobing`, `pinnedClientFailureClearsPinAndFallsBack`) still pass **with their original assertions** after installing an enabled `ClientsModule` via `ModuleManager.setClientsModule(new ClientsModule(..., true, true, true))` — assertion weakening is a review failure.
  - Test seam is verified: `ModuleManager.setClientsModule` is public and `InfrastructureSecretsLoaderTest.java:60-75` demonstrates the pattern; escalate only if the 14-arg `ClientsModule` constructor proves unwieldy for a needed flag combination.
  - If the §2.2 **[NEEDS-APPROVAL]** decision is rejected at review, this step is descoped to "no production change; drop new flag tests" and the outcome is recorded in `STATUS.md`.
- size: one class + its test

### Step ca-06 — Verify command surface against new core command set
- id: ca-06
- stage: tests
- title: Verify L1 help/all-stats delegation covers new core commands; add coverage test if absent
- goal: Confirm `$ help` (via `L1HelpCommand`), `$ all-stats` (via `L1AllCommandStatus`→`AllStatusCommand`), and command registration still work against core `1121ceb`, including new commands and the removed `$ allsec-stats` alias.
- depends_on: [ca-04]
- touches: [`infra-plane-integration-sdk/src/test/java/io/github/dp3510/infra_plane_integration_sdk/` — `L1CommandSetterTest.java`, `L1AppStarterTest.java` (assertion additions only); production files only if verification exposes a real defect (then escalate, do not patch silently)]
- inputs: [`sections/core-adoption.md` §2.3`, `core/.../terminal/available_commands/main/HelpCommand.java`, `core/.../terminal/available_commands/status/AllStatusCommand.java`]
- outputs: [test assertions or a verified no-change record]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test -Dtest='L1CommandSetterTest,L1AppStarterTest'` exits 0.
  - Inspection confirms no SDK reference to `allsec-stats` (`grep -rn "allsec" infra-plane-integration-sdk/src` empty) and `L1HelpCommand` still appends the SDK section.
- size: one verification concern

### Step ca-07 — Full SDK verification gate
- id: ca-07
- stage: tests
- title: Run the complete SDK Maven verify against the new core snapshot
- goal: Prove the whole module — compile, all tests, jar, jacoco — is green on the migrated codebase.
- depends_on: [ca-04, ca-05, ca-06] — note: if D1 is rejected, `ca-05`'s recorded descope ("no production change") satisfies this edge trivially.
- touches: [] (verification only; `target/` artifacts)
- inputs: [all prior step outputs, `infra-plane-integration-sdk/pom.xml`]
- outputs: [green `mvn verify` run recorded in `STATUS.md` verification log]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` exits 0.
  - JaCoCo report generated under `infra-plane-integration-sdk/target/site/jacoco/` (matches CI artifact path).
- size: one verification gate

### Step repo-root-parity — Root files: AGENTS.md, .gitignore, dependabot, STYLE_GUIDE
- id: repo-root-parity
- stage: implementation
- title: Port core root governance files with SDK adaptation
- goal: SDK root matches core's governance surface (AGENTS.md, gitignore coverage, dependabot fix, SDK-adapted style guide)
- depends_on: []
- touches: [AGENTS.md, .gitignore, .github/dependabot.yml, STYLE_GUIDE.md]
- inputs: [`research/core-repo-template.md` §2.1/§2.7, `research/sdk-current-state.md` §2.5, `core/AGENTS.md`, `core/.gitignore`, SDK `STYLE_GUIDE.md`, SDK `.github/dependabot.yml`, PLAN.md decision D2, `sections/repo-parity.md` §1 + §4 lint convention]
- outputs: [new AGENTS.md, updated .gitignore (incl. `plan/` entry), fixed dependabot.yml (`/infra-plane-integration-sdk`), rewritten STYLE_GUIDE.md]
- acceptance:
  - `grep -n 'directory' .github/dependabot.yml` shows `/infra-plane-integration-sdk` for maven.
  - `.gitignore` contains `**/target/`, `.env`, `*.env`, `plan/`, `node_modules/`, `__pycache__/`, `.m2/`.
  - STYLE_GUIDE.md contains no `mvn -f core/pom.xml` and its import-section bullets describe SDK semantics (`// core` = core imports, `// own` = infra_plane_integration_sdk imports).
  - New/edited `.md` files (AGENTS.md, STYLE_GUIDE.md) are written markdownlint-clean per the §4 convention — the gate does not exist yet at this step, so house style is applied proactively and re-verified by `docs-tooling`.
  - `git status --short` shows only intended files.
- size: one concern (root governance files)

### Step build-quality-profiles — Test tiers, JaCoCo formats, security-scan profile
- id: build-quality-profiles
- stage: implementation
- title: Add test-tier properties/profiles, JaCoCo formats, OWASP security-scan profile to pom
- goal: SDK pom gains core's opt-in quality profiles without changing default build behavior. Canonical id for the pom quality-profiles step — it owns the `-Psecurity-scan` profile that `ci-docs-vuln-jobs`' OWASP lane consumes.
- depends_on: []
- touches: [infra-plane-integration-sdk/pom.xml]
- inputs: [`core/core/pom.xml` properties/surefire/jacoco/security-scan blocks, `sections/repo-parity.md` §7]
- outputs: [pom.xml with `test.excluded.groups`, 4 tier profiles (`slow-tests`, `concurrency-tests`, `integration-tests`, `all-tests`), jacoco formats, `security-scan` profile]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` still passes unchanged.
  - pom inspection shows `<excludedGroups>${test.excluded.groups}</excludedGroups>` and the four profiles.
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml verify -Psecurity-scan -Dmaven.test.skip=true` resolves the dependency-check plugin (may be slow; if it requires `NVD_API_KEY`, acceptance is pom inspection + CI lane).
- size: one file, one concern

### Step ci-verify-parity — CI triggers, permissions, whitespace gate
- id: ci-verify-parity
- stage: implementation
- title: Bring ci.yml verify job to core trigger/gate parity (dev branch, whitespace check)
- goal: CI runs on dev pushes/PRs and enforces patch whitespace while keeping the core-install prelude. Independent of the `ca-*` chain per PLAN.md decision D3 (single-push publication means no intermediate red CI).
- depends_on: []
- touches: [.github/workflows/ci.yml (verify job + triggers + permissions only; docs/vuln jobs land in `ci-docs-vuln-jobs`)]
- inputs: [`core/.github/workflows/ci.yml`, SDK `.github/workflows/ci.yml`]
- outputs: [updated ci.yml verify job + triggers `[main, dev]` + `permissions: contents: read` + whitespace step]
- acceptance:
  - `grep -n 'branches' .github/workflows/ci.yml` shows `[main, dev]` for push and pull_request.
  - File contains `permissions: contents: read`, the "Check patch whitespace" step with `git diff --check`, `fetch-depth: 0`, and the core checkout/`mvn -B -ntp -f core-repo/core/pom.xml clean install -DskipTests` prelude unchanged.
- size: one file, one concern

### Step expl-environment-templates — Environment .example templates
- id: expl-environment-templates
- stage: expl
- title: Create expl/environment .env.example templates for SDK boot scenarios
- goal: operators have placeholder templates covering bootstrap, transport, vault, and remote-config/report modes (mirroring core's scenario coverage where SDK-relevant)
- depends_on: []
- touches: [expl/environment/**]
- inputs: [`docs/2.0.0/arguments/**` (seed content), `InfrastructureModuleBuilder` env parsing, `core/expl/environment/*.env.example` format, `sections/repo-parity.md` §5]
- outputs: [`expl/environment/sdk-bootstrap.env.example`, `infrastructure-http.env.example`, `vault-secrets.env.example`, `vault-mtls.env.example`, `remote-config-report.env.example` — `file-logging.env.example` explicitly deferred (core-runtime concern, §5 rationale)]
- acceptance:
  - Every SDK-owned env var (11 infrastructure + `APP_ACCESS_TOKEN` + `APP_AUTH_CLEAR_KEY`) appears in the appropriate template with placeholder values only.
  - Transport/vault variants mirror core's plain-http/vault-mtls coverage where SDK-relevant: `infrastructure-http` sets `INFRASTRUCTURE_SERVER_PROTOCOL=http` with TLS vars unset; `vault-mtls` combines `VAULT_USE` + `NTW_VAULT_*` keys + core mTLS vars (`KEY_STORE_*`/`TRUST_STORE_*`/`mTLS_ENABLED`).
  - `grep -riE 'password|token|secret' expl/environment` shows only placeholder text.
  - All template-adjacent markdown stays lint-clean per the cross-cutting convention (no freshness footer — `expl/` is outside `docs/`).
- size: one directory of templates

### Step expl-downstream-vault — Downstream integration + vault expectations + docker pointer
- id: expl-downstream-vault
- stage: expl
- title: Create expl/downstream and expl/vault expectation docs plus docker pointer
- goal: consumers understand L2 wiring, vault secret shape, and where container templates live
- depends_on: []
- touches: [expl/downstream/**, expl/vault/**, expl/docker/**]
- inputs: [`core/expl/downstream/*` + `expl/vault/*` + `expl/docker/*` shapes, SDK module keys and `VaultSecretsEnvLoader` contract, `sections/repo-parity.md` §5]
- outputs: [`integration-expectations.md`, `maven-dependency.example.xml`, `l2-service-wiring.example.java`, `vault-expectations.md`, `network-secret.example.json`, `java-21-template-expectations.md`]
- acceptance:
  - `maven-dependency.example.xml` artifactId/version match the pom (`infra-plane-integration-sdk` `2.0.0-beta-01-SNAPSHOT`).
  - `l2-service-wiring.example.java` is review-verified against public API (per decision D6, not compiled unless trivially folded into consumer-maven).
  - Docker pointer doc references the `docker-images` repo; no template duplicated.
  - All `.md` outputs are markdownlint-clean with resolving relative links per the cross-cutting convention — gate lands later via `docs-tooling`; applied proactively.
- size: one docs concern across three small directories

### Step docs-tooling — Port tools/docs gate + markdownlint config
- id: docs-tooling
- stage: implementation
- title: Port core documentation-check tooling and markdownlint configuration
- goal: `bash tools/docs/check-docs.sh` runs the 4-stage gate in the SDK repo
- depends_on: [repo-root-parity]
- touches: [tools/docs/**, .markdownlint-cli2.jsonc]
- inputs: [`core/tools/docs/*` (9 tracked files incl. README.md: check-docs.sh, list-md-files.sh, check-links.py, check-mermaid.mjs, check-freshness.py, puppeteer-config.json, package.json, package-lock.json, README.md), `core/.markdownlint-cli2.jsonc`, `sections/repo-parity.md` §4]
- outputs: [ported `tools/docs/` tree with SDK-adapted names/headers, regenerated `package-lock.json` via `npm install`, adapted `.markdownlint-cli2.jsonc`]
- acceptance:
  - `npm ci --prefix tools/docs` succeeds (Node 22).
  - `bash tools/docs/check-docs.sh` exits 0 on the current tree. Frozen `docs/2.0.0/**` gets only the block relaxations first; if pre-existing files fail, add justified SDK-scoped `overrides` in `.markdownlint-cli2.jsonc` (commented per-override) — never edit frozen content (`sections/repo-parity.md` §4 fallback).
  - The check is repo-wide: every `.md` already in the tree (root files from `repo-root-parity`, `expl/**` docs if landed, `docs/2.0.0/**`) passes the gate.
  - `git ls-files tools/docs` lists no `node_modules`.
- size: one tooling directory + one config file

### Step build-release-engineering — Release profile, central publishing, CycloneDX
- id: build-release-engineering
- stage: implementation
- title: Add release profile, central-publishing plugin, CycloneDX SBOM to pom
- goal: SDK pom mirrors core's release-readiness engineering (inert until maintainer publishes)
- depends_on: [build-quality-profiles]
- touches: [infra-plane-integration-sdk/pom.xml]
- inputs: [`core/core/pom.xml` release/central-publishing/cyclonedx blocks, `sections/repo-parity.md` §7]
- outputs: [pom.xml with `release` profile (sources/javadoc/GPG), `central-publishing-maven-plugin`, `cyclonedx-maven-plugin` makeAggregateBom]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` passes; CycloneDX SBOM generated under `infra-plane-integration-sdk/target/`.
  - `-Prelease` is NOT run locally (no GPG keys) — acceptance is pom inspection + default verify green.
  - No japicmp plugin/block added (deferred — PLAN.md decision D4).
- size: one file, one concern

### Step expl-sdk-domain — SDK-specific remote-config/report/access-policy examples
- id: expl-sdk-domain
- stage: expl
- title: Document SDK-domain examples core deliberately omits
- goal: remote-config, remote-report, and infra-plane access-policy usage is exemplified
- depends_on: [expl-environment-templates]
- touches: [expl/remote-config/**, expl/remote-report/**, expl/access-policy/**]
- inputs: [`docs/2.0.0/usage/*` + `arguments/infrastructure/*` seed content, `InfraPlaneAdapter` remote methods, `sections/repo-parity.md` §5]
- outputs: [README/env-snippet docs in `expl/remote-config`, `expl/remote-report`, `expl/access-policy`]
- acceptance:
  - Each directory explains the trigger env vars and links its `expl/environment` template.
  - Content verified against actual `InfraPlaneAdapter`/`InfrastructureModule` behavior — no invented endpoints.
  - `.md` outputs markdownlint-clean with resolving links per the cross-cutting convention.
- size: one concern (three small doc dirs)

### Step ci-docs-vuln-jobs — Add docs and vulnerability-scan CI jobs
- id: ci-docs-vuln-jobs
- stage: implementation
- title: Add blocking docs job and Trivy/OWASP vulnerability-scan job to ci.yml (OWASP lane includes core SNAPSHOT prelude)
- goal: CI enforces docs checks and vulnerability scanning per core parity
- depends_on: [ci-verify-parity, docs-tooling, build-quality-profiles]
- touches: [.github/workflows/ci.yml]
- inputs: [`core/.github/workflows/ci.yml` jobs `docs`+`vulnerability-scan`, `sections/repo-parity.md` §2]
- outputs: [ci.yml with `docs` job (setup-node 22, `npm ci --prefix tools/docs`, `bash tools/docs/check-docs.sh`) and `vulnerability-scan` job (Trivy ungated; NVD gate; OWASP `-Psecurity-scan` lane on schedule/dispatch only WITH the core checkout + `clean install -DskipTests` prelude gated by the same condition), weekly schedule cron `'0 5 * * 1'`]
- acceptance:
  - Workflow YAML contains both jobs; schedule cron present; verify/docs jobs carry `if: github.event_name != 'schedule'`.
  - The OWASP lane includes the SDK-specific core prelude: checkout `DP-3510/core` into `core-repo/` + `mvn -B -ntp -f core-repo/core/pom.xml clean install -DskipTests` + setup-java, all gated by `steps.nvd-key.outputs.available == 'true' && (github.event_name == 'schedule' || github.event_name == 'workflow_dispatch')` — REQUIRED because core `2.0.0-beta-01-SNAPSHOT` is unpublished (no `<repositories>`/`distributionManagement`) and `dependency-check-maven` cannot resolve the SDK's dependency tree without a locally installed core SNAPSHOT.
  - Core checkout/install prelude and `[main, dev]` triggers from `ci-verify-parity` preserved.
- size: one file, one concern

### Step docs-evergreen-skeleton — Evergreen docs tree skeleton + standards
- id: docs-evergreen-skeleton
- stage: docs
- title: Create evergreen docs/ skeleton, index, standards, templates, area READMEs
- goal: docs/ evergreen tree exists with standards enforced by the ported freshness lint
- depends_on: [docs-tooling]
- touches: [docs/README.md, docs/DOCUMENTATION_STANDARDS.md, docs/MIGRATION_MAP.md, docs/templates/subsystem-page.md, docs/{architecture,guides,api,operations,reference,testing,development}/README.md]
- inputs: [`core/docs/README.md`, `DOCUMENTATION_STANDARDS.md`, `MIGRATION_MAP.md`, `templates/subsystem-page.md` as format references, `sections/repo-parity.md` §3.2 tree]
- outputs: [skeleton files listed in touches — every page carries a valid `**Last verified:**` footer]
- acceptance:
  - `bash tools/docs/check-docs.sh` exits 0.
  - `git status` shows no modifications under `docs/2.0.0/`.
- size: one docs skeleton concern

### Step docs-api-components — API components area
- id: docs-api-components
- stage: docs
- title: Write api/components pages and api/interfaces pointer page
- goal: SDK public surface is documented in evergreen docs, including the new `ClientsModule` precondition for programmatic adapter use
- depends_on: [docs-evergreen-skeleton, ca-05] — `ca-05` precedes this step in wall-clock order anyway (W4 vs W6); the edge forces the implementer to check `STATUS.md` for the recorded D1 outcome before writing the fallback-behavior docs.
- touches: [docs/api/**]
- inputs: [`docs/2.0.0/components/*.md` as seed, SDK `src/main` classes, `sections/core-adoption.md` §2.5 advisory (`InfraPlaneAdapter`/`InfrastructureSecretsLoader` HTTP path requires a registered `ClientsModule` — the 2-arg `trySend` errors when it is null), ca-05 outcome per `STATUS.md` (flag-gated fallback adopted, or D1-rejected descope = unconditional trust-all retained)]
- outputs: [`api/README.md`, `api/components/*.md`, `api/interfaces.md` pointer page to core's `docs/api/interfaces/*`]
- acceptance:
  - Every public class in `infra-plane-integration-sdk/src/main/java` has a components page or is covered by a group page.
  - The infra-plane-adapter components page records the `ClientsModule`-registered precondition; it documents flag-honoring behavior **only if ca-05 was implemented** — if ca-05 was descoped per D1, the page instead documents the retained unconditional trust-all fallback as the adopted divergence (check `STATUS.md` for which outcome landed).
  - `bash tools/docs/check-docs.sh` exits 0.
- size: one docs area

### Step docs-operations — Operations area
- id: docs-operations
- stage: docs
- title: Write operations pages (terminal, known-issues, platform-support)
- goal: operator surface is documented in evergreen docs
- depends_on: [docs-evergreen-skeleton]
- touches: [docs/operations/**]
- inputs: [`docs/2.0.0/terminal/README.md` + `known-issues.md` as seed, SDK command classes, `research/core-main-changes.md` §2.5-2.6 (new core commands, OOM degraded mode, async file logging runtime caveat)]
- outputs: [`operations/{README,terminal,known-issues,platform-support}.md`]
- acceptance:
  - `operations/terminal.md` documents `$ infra-stats`, `$ ld-infr-sec`, `$ help`/`$ all-stats` replacement, and notes new core commands (`$ exe-stats`, `$ gc`, `$ env*`, etc.) come from core.
  - `known-issues.md` covers OOM degraded-mode behavior and the async-file-logging hard-kill tail-loss caveat (core runtime note).
  - `bash tools/docs/check-docs.sh` exits 0.
- size: one docs area

### Step docs-reference-vars — Reference variables area
- id: docs-reference-vars
- stage: docs
- title: Write reference/configuration/variables per-env-var pages and conventions
- goal: every SDK env var has an evergreen reference page; core-owned vars are pointer-documented
- depends_on: [docs-evergreen-skeleton]
- touches: [docs/reference/**]
- inputs: [`docs/2.0.0/arguments/**` seed, `InfrastructureModuleBuilder` + secrets loaders source, `core/docs/reference/configuration/variables/*` page format, `research/core-main-changes.md` §2.6]
- outputs: [`reference/README.md`, `reference/configuration/**`, `reference/configuration/variables/{infrastructure,secrets,core}/**` pages + README indexes, `reference/conventions/*`]
- acceptance:
  - One page per SDK-owned var (13 total: 11 infrastructure + `APP_ACCESS_TOKEN` + `APP_AUTH_CLEAR_KEY`); each cites its parsing source (`InfrastructureModuleBuilder`/`VaultSecretsEnvLoader`/`InfrastructureSecretsLoader`).
  - `reference/configuration/variables/core/` documents the new core vars (HTTP `*_FALLBACK_ENABLED` trio, `HTTP_REQUESTS_RETRY_*`, `HTTP_RESPONSE_*_MAX_BODY_BYTES`, `EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS`) as core-owned pointers.
  - `bash tools/docs/check-docs.sh` exits 0.
- size: one docs area

### Step docs-testing-development — Testing and development areas
- id: docs-testing-development
- stage: docs
- title: Write testing and development areas (test layout/tiers, guarantees registry, onboarding/versioning/maintenance)
- goal: test conventions and maintainer workflows are documented; guarantees registry feeds the freshness lint's Status-enum check
- depends_on: [docs-evergreen-skeleton]
- touches: [docs/testing/**, docs/development/**]
- inputs: [`core/docs/testing/*` + `core/docs/development/*` formats, SDK `pom.xml` test-tier profiles (from `build-quality-profiles`), `ca-04` `resetForTests()` adoption, `docs/testing/guarantees-registry.md` Status-enum contract in `check-freshness.py`]
- outputs: [`testing/{README,guarantees-registry}.md`, `development/{README,onboarding,versioning,maintenance}.md`]
- acceptance:
  - `testing/README.md` documents the flat-package convention, the four tier profiles, and the mirror-as-suite-grows rule (PLAN.md D9).
  - `testing/guarantees-registry.md` uses the covered/partial/documented-limitation Status enum (`check-freshness.py` validates it).
  - `bash tools/docs/check-docs.sh` exits 0.
- size: one docs area

### Step expl-consumer-maven — Runnable consumer example
- id: expl-consumer-maven
- stage: expl
- title: Create expl/consumer-maven compilable consumer of the SDK
- goal: consumers have a copy-and-adapt Maven example that boots the SDK L1 layer; owns the `expl/README.md` index covering ALL sibling examples
- depends_on: [ca-07, expl-environment-templates, expl-downstream-vault, expl-sdk-domain] — `ca-07` proves the migrated SDK builds; the expl deps ensure the README index covers every example directory.
- touches: [expl/consumer-maven/**, expl/README.md]
- inputs: [`core/expl/consumer-maven/*` shape, SDK `L1AppStarter`/`L1ModuleBuilderController` contracts, `sections/repo-parity.md` §5]
- outputs: [`expl/consumer-maven/pom.xml`, `Main.java`, consumer test, `expl/README.md` index update]
- acceptance:
  - SDK SNAPSHOT installed first: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml install -DskipTests` (core SNAPSHOT already installed by ca-01).
  - `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify` compiles and tests pass.
  - Example uses only public SDK API + documented module keys; no secrets committed.
  - `expl/README.md` and any `.md` under `expl/consumer-maven/` are markdownlint-clean per the cross-cutting convention.
  - Note: no root aggregator pom exists, so CI never builds `expl/consumer-maven` — local `final-gate` is its only automated verification (same shape as core).
- size: one example module

### Step docs-guides — Guides area content
- id: docs-guides
- stage: docs
- title: Write guides: getting-started, configuration, integration (remote-config/report/access-policy)
- goal: consumers can go from zero to a booted SDK and understand remote features
- depends_on: [docs-evergreen-skeleton, expl-consumer-maven, expl-sdk-domain] — inputs consume `expl/consumer-maven` and `expl-sdk-domain` outputs; the example module and remote-feature docs must exist before the guides link them.
- touches: [docs/guides/**]
- inputs: [`docs/2.0.0/getting-started.md` + `usage/*` as content seed, `expl/consumer-maven` outputs, `expl-sdk-domain` outputs, `expl-environment-templates` outputs (via expl-sdk-domain links)]
- outputs: [`getting-started.md`, `configuration.md`, `integration/README.md` (+ subpages as needed)]
- acceptance:
  - `bash tools/docs/check-docs.sh` exits 0.
  - Integration guide documents remote-config, remote-report, access-policy with env vars matching `reference/variables` names.
  - Getting-started links the verified `expl/consumer-maven` example.
- size: one docs area

### Step docs-root-polish — README/RELEASING/CONTRIBUTING/CHANGELOG final alignment
- id: docs-root-polish
- stage: docs
- title: Align root README, RELEASING, CONTRIBUTING, SECURITY, CHANGELOG with new structure
- goal: root docs point at evergreen tree, expl/, and new build commands; changelog records parity wave
- depends_on: [docs-guides, docs-api-components, docs-operations, docs-reference-vars, docs-testing-development, expl-consumer-maven, build-release-engineering]
- touches: [README.md, RELEASING.md, CONTRIBUTING.md, SECURITY.md, CHANGELOG.md, docs/README.md]
- inputs: [`sections/repo-parity.md` §1.5/§1.6/§1.7, `core/README.md` + `RELEASING.md` as format refs, completed `docs/**` area outputs, PLAN.md decisions D4/D7]
- outputs: [updated root markdown files; reconciled `docs/README.md` evergreen index]
- acceptance:
  - README build command is `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` (canonical `-f` form).
  - README docs index links `docs/README.md` evergreen index and keeps frozen `docs/2.0.0` link.
  - `docs/README.md` no longer lists completed areas as "planned"; it links the real evergreen pages produced by `docs-api-components`, `docs-operations`, `docs-reference-vars`, `docs-testing-development`, and `docs-guides`.
  - RELEASING.md contains the §1.7 section skeleton incl. japicmp deferral note (D4), coordinated-versioning note (D7), and the local-validation command set (core install prelude + SDK verify + docs check + `git diff --check`).
  - CHANGELOG `[2.0.0-beta-01-SNAPSHOT] - Unreleased` gains parity-wave entries under Added/Changed.
  - `bash tools/docs/check-docs.sh` exits 0 (root .md files are linted too).
- size: one docs-polish concern

### Step docs-area-readme-polish — Reconcile stale "planned" annotations in docs area READMEs
- id: docs-area-readme-polish
- stage: docs
- title: Remove stale skeleton/planned cross-references now that content areas are populated
- goal: docs area READMEs and nested index pages stop describing populated areas as planned/skeleton while preserving legitimately-planned `architecture/` content
- depends_on: [docs-root-polish]
- touches: [docs/architecture/README.md, docs/guides/README.md, docs/api/README.md, docs/operations/README.md, docs/reference/README.md, docs/reference/configuration/README.md, docs/testing/README.md, docs/development/README.md]
- inputs: [completed docs/** area outputs, `docs/README.md` reconciled index]
- outputs: [updated area README/index annotations]
- acceptance:
  - No area README describes a populated area (`guides`, `api`, `operations`, `reference`, `testing`, `development`) as "planned"/"skeleton; content pages planned".
  - `architecture/` may remain marked planned (no content step produced its pages).
  - `bash tools/docs/check-docs.sh` exits 0.
- size: one mechanical docs-consistency concern

### Step final-gate — Combined pre-publication verification
- id: final-gate
- stage: tests
- title: Run the full verification suite across build, tests, docs, examples, and whitespace
- goal: One green combined gate proves the entire parity wave before publication
- depends_on: [ca-07, build-release-engineering, ci-docs-vuln-jobs, docs-root-polish, docs-area-readme-polish, expl-consumer-maven]
- touches: [] (verification only)
- inputs: [all step outputs, `infra-plane-integration-sdk/pom.xml`, `.github/workflows/ci.yml`]
- outputs: [recorded verification evidence in `STATUS.md` verification log]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` exits 0.
  - `bash tools/docs/check-docs.sh` exits 0.
  - `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify` exits 0 (local-only gate — CI does not build it).
  - `git diff --check` clean on tracked changes; note it does not cover untracked new files — whitespace in new files is enforced post-commit by CI's `git diff --check "$base_sha...HEAD"`.
  - `git -C /home/main/Projects/Repositories/own/sdks/core status --short` shows no tracked modifications (research root untouched; `target/` artifacts permitted per D8).
- size: one verification gate

---

## Step count and session estimate

- 26 steps total by stage: implementation 8 (`ca-02`, `ca-05`, `repo-root-parity`, `build-quality-profiles`, `ci-verify-parity`, `ci-docs-vuln-jobs`, `build-release-engineering`, `docs-tooling`); tests 5 (`ca-03`, `ca-04`, `ca-06`, `ca-07`, `final-gate`); expl 5 (`ca-01`, `expl-environment-templates`, `expl-downstream-vault`, `expl-sdk-domain`, `expl-consumer-maven`); docs 8 (`docs-evergreen-skeleton`, `docs-api-components`, `docs-operations`, `docs-reference-vars`, `docs-testing-development`, `docs-guides`, `docs-root-polish`, `docs-area-readme-polish`).
- Waves: 10 (W0–W9); same-wave steps run sequentially in the shared working tree (see execution-semantics decision above).
- Estimated fresh-context subagent sessions: ~26 implementer sessions + ~26 independent reviews ≈ 52 sessions, plus orchestrator/critic overhead. Largest remaining steps: `docs-reference-vars` (13+ env-var pages), `docs-api-components` (every public class), `ca-02`/`ca-03` (mechanical but wide).
