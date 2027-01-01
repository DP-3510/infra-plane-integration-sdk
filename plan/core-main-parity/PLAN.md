# core-main-parity

- created: 2026-12-16
- last-updated: 2026-12-17 (critic round-2 reconciliation)
- STATUS: IN_REVIEW

## Goal and outcome

Bring `infra-plane-integration-sdk` to full parity with the latest core `main` branch features and organize the SDK repository to mirror core's documentation, testing, examples, and engineering structure as closely as SDK scope allows. The one-sentence outcome is a verified SDK `dev` branch that consumes and documents the latest core APIs/patterns and matches core's repository quality shape.

## Confirmed scope and explicit non-goals

### Confirmed scope (intake decisions, preserved)

- Full adoption audit: every core `main` change relevant to SDK consumption is catalogued (`research/core-main-changes.md`).
- Adopt every compatible core feature/API/pattern needed by the SDK; document deferrals for irrelevant ones.
- Mirror core repository organization for tests, docs, examples, CI/configuration, and release engineering where applicable to a Maven library SDK.
- Work on SDK branch `dev`; prior uncommitted SDK leftovers were explicitly purged before intake.
- Publish as logically split commits pushed once to `origin/dev`; no `main` promotion, no PR without explicit request.

### Explicit non-goals

- No merge or promotion to `main`; no pull request unless explicitly requested later.
- No core **source/history** writes and no writes to any other repository. Exception per decision D8: step `ca-01` runs `mvn clean install` inside the authorized core root, which writes `target/` build artifacts there — accepted, gated by `git status --short` proving no tracked modifications; a temp clone remains the fallback if a clean tree is ever explicitly required.
- No adoption of core features irrelevant to the SDK without a recorded deferral rationale (log interceptors, registry stores, execution/perf framework, JMH/jcstress/PIT/fault-injection harnesses — all deferred, see `sections/core-adoption.md` §2.7–2.8 and `sections/repo-parity.md` §7). All remaining core dev-wave changes carry explicit INHERIT dispositions in `sections/core-adoption.md` §2.8 (including async file logging `AsyncFileLogSinkModule` — core-internal, no SDK surface).
- No docker image/template duplication — `docker/` stays a pointer stub to the `docker-images` repo (`sections/repo-parity.md` §6).
- No edits to frozen `docs/2.0.0/**` content.

## Current-state constraints (with evidence)

- SDK `dev` == `origin/dev` at `1c72aab` (`Merged 2.0.0-beta-01.`); working tree clean after intake purge (`STATUS.md` verification log).
- SDK depends on `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT`; SDK version is also `2.0.0-beta-01-SNAPSHOT` (`infra-plane-integration-sdk/pom.xml:7-9,71-75`).
- Core `origin/main` = `1121ceb`; contains the dev wave through `8aced6a` plus same-day hotfixes (`research/core-main-changes.md` §2.1-2.2). Orchestrator verified `git diff --name-only 02cb6de..7b8207a` = 0 and `8aced6a..1121ceb` = merge only.
- **Core snapshot source decision (D8):** the orchestrator verified core `origin/main` tree equals local core `dev` tree (`8aced6a`/`1121ceb`). Therefore the canonical local path is `mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests` — in-place build, no temp clone; a temp clone at `1121ceb` is only the fallback if a step explicitly requires a clean tree.
- **Compile break is mandatory-first:** commit `384e1b9` split flat `io.github.dp3510.core.interfaces` into role subpackages with no forwarding stubs; the SDK has 37 flat imports across 27 files (23 main / 14 test) that fail against a fresh core snapshot (`research/core-main-changes.md` §2.3; exact mapping in `sections/core-adoption.md` §1.2-1.3).
- SDK compiles today only because `~/.m2` may still hold a pre-split snapshot — stale-artifact risk (`sections/core-adoption.md` §6).
- `.github/dependabot.yml` watches `directory: /core`, which does not exist in this repo — confirmed defect (`research/sdk-current-state.md` §2.5).
- SDK CI triggers on `main` only, never `dev`, contradicting the dev-first repo rule (`research/sdk-current-state.md` §2.5).
- Core quality layers absent in SDK: docs gate, evergreen docs tree, `expl/` content, test tiers/profiles, release/japicmp/SBOM/security-scan engineering (`research/core-repo-template.md` §2.6).

## Conventions that implementation must follow

- DP-3510 Java style and coding concepts skills are authoritative (`/home/main/.codex/skills/dp3510-java-style/SKILL.md`, `/home/main/.codex/skills/dp3510-coding-concepts/SKILL.md`).
- SDK remains public GPLv2; all changes first on `dev`; no `main` merge until green `dev` CI and explicit user decision.
- Almost every operational production method returns `ProcessingResult<T>`; exceptions use `LogStatus.EXCEPTION`; no logger library or checked `throws`; validators return `boolean` after logging their own `ProcessingResult.error`.
- Preserve existing public identifiers including known misspellings (`AdditionlRequestsBuilder`, `OwnedEntitesRequestsBuilder`, `checkExistanceById`-style names) — no unrequested renames.
- Import-header sections `// java // mvn // core // sdk // own` stay in fixed order; for THIS repo `// core` carries `io.github.dp3510.core.*` imports and `// own` carries `io.github.dp3510.infra_plane_integration_sdk.*` (`sections/repo-parity.md` §1.4).
- Maven Java 21 (enforcer `[21,22)`), Maven ≥ 3.8; the Maven project is the nested `infra-plane-integration-sdk/pom.xml` — there is no root aggregator pom; use the `-f` form from repo root.
- Keep `LogStatus.MESSAGE` for L1 `<=== ... ===>` banner lines; `LogStatus.CORE` is core-reserved (`sections/core-adoption.md` §2.3).
- New evergreen docs pages must carry the `**Last verified:** <version> — <YYYY-MM-DD>` footer or the freshness lint fails (`sections/repo-parity.md` §3.3).
- **Lint-clean markdown is repo-wide**: once `tools/docs/check-docs.sh` exists it lints every committable `.md` (root files, `expl/**`, `docs/**`), not just `docs/`. Steps landing before `docs-tooling` must write lint-clean proactively; `docs-tooling` acceptance re-verifies the whole tree. Frozen `docs/2.0.0/**` is never edited — pre-existing violations are resolved via justified `.markdownlint-cli2.jsonc` overrides (`sections/repo-parity.md` §4).
- **Post-reset fake reinstall**: `ModuleManager.resetForTests()` clears typed, keyed, AND fixed-root registry entries — every `ModuleManager`-installed fake must be (re)installed after each reset inside `@BeforeEach`, never `@BeforeAll`/field initializers (`sections/core-adoption.md` §2.1).

## Proposed structure

Master summary — details live in the section files; do not duplicate them here.

**Source/test changes** (`sections/core-adoption.md`):
- 17 main files + 10 test files: rewrite 37 flat `interfaces.*` imports to role subpackages (`lifecycle|environment|progress|commands|logging`). Main+test halves land as ONE commit (they are mutually dependent — no split ordering compiles).
- `L1AppStarterTest` + mutating test classes: adopt `ModuleManager.resetForTests()` with post-reset fake reinstall.
- `tools/clients/HttpClientsFallbackHandler.java` + its test: `ARE_SET`-guarded flag-gated fallback candidates honoring `ClientsModule` `*_FALLBACK_ENABLED` flags; three existing trust-all-dependent tests updated to install an enabled `ClientsModule` via the verified `ModuleManager.setClientsModule` seam with original assertions preserved (pending approval-gate decision D1).
- Test additions only where verification exposes a real gap; flat test package kept this wave.

**Repository parity** (`sections/repo-parity.md`):
- Root: new `AGENTS.md`; `.gitignore` additions (`**/target/`, `.env`, `*.env`, `plan/`, `node_modules/`, `__pycache__/`, `.m2/`); dependabot `directory` fix; SDK-adapted `STYLE_GUIDE.md`.
- CI `.github/workflows/ci.yml`: `[main, dev]` triggers, `permissions: contents: read`, whitespace gate (`git diff --check`, `fetch-depth: 0`), new blocking `docs` job (Node 22 + `tools/docs/check-docs.sh`) and `vulnerability-scan` job (Trivy ungated + OWASP `-Psecurity-scan` lane gated on `NVD_API_KEY`, schedule/dispatch only — the OWASP lane MUST repeat the core checkout + `clean install -DskipTests` prelude because core `2.0.0-beta-01-SNAPSHOT` is unpublished and `dependency-check-maven` cannot resolve it otherwise); KEEP the core checkout + `clean install -DskipTests` prelude in `verify`.
- Docs: frozen `docs/2.0.0/` untouched; new evergreen `docs/` tree (`architecture, guides, api, operations, reference, testing, development, templates` + `README.md`, `DOCUMENTATION_STANDARDS.md`, `MIGRATION_MAP.md`); `tools/docs/` 4-stage gate ported + `.markdownlint-cli2.jsonc` adapted.
- `expl/`: compilable `consumer-maven/` example (owns the `expl/README.md` index; verified locally only — no aggregator pom means CI never builds it); `environment/` `.env.example` templates (`sdk-bootstrap`, `infrastructure-http`, `vault-secrets`, `vault-mtls`, `remote-config-report`; `file-logging` deferred as core-runtime); `downstream/` + `vault/` + `docker/` expectation docs; SDK-domain `remote-config/`, `remote-report/`, `access-policy/` doc+env examples.
- `infra-plane-integration-sdk/pom.xml`: test-tier properties + 4 profiles, JaCoCo explicit formats, `security-scan` profile, `release` profile, central-publishing plugin, CycloneDX SBOM. Deferred: japicmp, JMH, jcstress, PIT, fault-injection.
- `README.md`, `RELEASING.md` (expanded to core's skeleton), `CONTRIBUTING.md`/`SECURITY.md` verify-only, `CHANGELOG.md` parity-wave entries under `[2.0.0-beta-01-SNAPSHOT] - Unreleased`.

## Ecosystem integration plan

- **core**: consumed as `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` built locally from `/home/main/Projects/Repositories/own/sdks/core/core/pom.xml` (tree-verified equal to `origin/main` `1121ceb`). CI keeps checking out `DP-3510/core` and installing with `-DskipTests`. No core writes.
- **infra-plane**: not an authorized research root; SDK's infra-plane coupling is via env vars, vault secrets, and `InfraPlaneAdapter` HTTP calls — documented in `expl/` and `docs/` pages, no code dependency changes.
- **Sibling services / L2 consumers**: `expl/downstream/` documents the L2 wiring contract (module keys `"infrastructure-module"`, `"infra-plane-adapter"`, `"infra-plane-response-parser"`); no sibling-repo changes.
- **Cross-repository effects**: none beyond the local `~/.m2` core SNAPSHOT refresh.

## Data contracts

- No SDK data-contract changes: request/response builders, `LxSecretStoreInt` usage, and `ProcessingResult` flows are signature-compatible after the import migration (`research/core-main-changes.md` §2.4).
- Inherited core behavior (no SDK code): HTTP retry knobs (`HTTP_REQUESTS_RETRY_*`), body caps (`HTTP_RESPONSE_*_MAX_BODY_BYTES`), flag-gated client fallback, secret-store hardening, OOM shed guards — all documented in evergreen `docs/reference/configuration/variables/core/` as core-owned pointers (`sections/repo-parity.md` §3.2).
- Remote-config / remote-report: SDK-domain concepts (`REMOTE_CONFIG_NAME`, `REMOTE_CONFIG_AUTO_LOAD`, `HAS_REMOTE_SERVICE_REPORT`, `REMOTE_SERVICE_REPORT_NAME`) get `expl/remote-config/`, `expl/remote-report/`, `expl/access-policy/` examples and `docs/guides/integration/` pages; content verified against `InfraPlaneAdapter`/`InfrastructureModule`, no invented endpoints.
- **New consumer precondition (advisory, verified)**: since core `adbb204`, the 2-arg `NetworkRequestSenderModule.trySend` used by `InfraPlaneAdapter.sendRequest` hard-requires a registered `ClientsModule` — programmatic adapter/secrets-loader use outside a full core bootstrap now fails every request. No SDK code change; documented in `docs/api/components` and `docs/guides/integration` (`sections/core-adoption.md` §2.5).

## Deployment plan

Not relevant as an image/deployable concern: the SDK is a library and ships no container (`docker/README.md` is accurate). Parity is preserved via `expl/docker/java-21-template-expectations.md` pointing consumers at the `docker-images` repo template (`sections/repo-parity.md` §6). Release engineering (release profile, SBOM, central-publishing metadata) is build-config work covered in the step decomposition.

## Control and operational surface

- Terminal commands unchanged: `$ help` (replaced by `L1HelpCommand`, auto-includes new core commands), `$ all-stats` (replaced by `L1AllCommandStatus` → core `AllStatusCommand`, aggregates `$ exe-stats`, `$ prf-stats`, etc.), `$ infra-stats`, `$ ld-infr-sec` (`sections/core-adoption.md` §2.3).
- Removed core alias `$ allsec-stats` — SDK never referenced it; verified by grep gate.
- New core commands (`$ gc`, `$ exe-stats`, `$ exe-status`, `$ log-sessions`, `$ log-audit`, `$ env`, `$ env-var`, `$ env-edit`) surface through core's terminal automatically; documented in `docs/operations/terminal.md`.
- Logs: SDK keeps `LogStatus.MESSAGE` banners; `LogStatus.CORE` reserved for core. HTTP fallback trust-all use emits `LogStatus.SECURITY` (reachable only when flag-enabled under decision D1).
- Stats/status output verified by `ca-06`; operator docs in `docs/operations/`.

## Step decomposition

Consolidated minimal-step machine: `sections/step-decomposition.md` (26 steps, 10 waves W0–W9, wave map + cross-cutting conventions included). **Wave-execution semantics (recorded decision):** steps within a wave execute sequentially against the shared working tree — "parallel" denotes only earliest-start ordering freedom, never concurrent execution — because several acceptances run repo-wide gates (`mvn clean verify`, `check-docs.sh`) whose inputs include sibling files; intra-wave order is implementer-chosen and wave-final green is re-verified by the next gated step and `final-gate`. Stage summary:

- **expl/env**: `ca-01` core SNAPSHOT install (in-place core build per D8); `expl-environment-templates`, `expl-downstream-vault`, `expl-sdk-domain`, `expl-consumer-maven` (owns the `expl/README.md` index — depends on all sibling expl steps).
- **implementation**: `ca-02` main import migration; `ca-05` HTTP fallback flag-gating (`ARE_SET`-guarded; approval-gated D1); `repo-root-parity`; `ci-verify-parity`; `docs-tooling`; `ci-docs-vuln-jobs` (incl. OWASP core-prelude); `build-quality-profiles`; `build-release-engineering`.
- **tests**: `ca-03` test import migration; `ca-04` `resetForTests()` adoption (post-reset fake reinstall); `ca-06` command-surface verification; `ca-07` full verify gate; `final-gate` combined verify + docs + example + whitespace gate.
- **docs**: `docs-evergreen-skeleton` → `docs-api-components`, `docs-operations`, `docs-reference-vars`, `docs-testing-development` (same wave W6, sequential) → `docs-guides` (depends on `expl-consumer-maven` + `expl-sdk-domain`) → `docs-root-polish` → `docs-area-readme-polish` (added during execution to reconcile stale "planned" annotations).

Ordering invariants: `ca-01 → ca-02 → ca-03 → ca-04 → {ca-05, ca-06} → ca-07`; `repo-root-parity → docs-tooling → docs-evergreen-skeleton → docs content steps → docs-root-polish → docs-area-readme-polish`; `ci-verify-parity + docs-tooling + build-quality-profiles → ci-docs-vuln-jobs`; `build-quality-profiles → build-release-engineering`; `expl-environment-templates → expl-sdk-domain`; all expl steps + `ca-07 → expl-consumer-maven → docs-guides`; everything → `final-gate`. Publication is a later pipeline stage, not a step.

## Verification plan

Exact commands (discovered from `.github/workflows/ci.yml`, poms, and `tools/docs` — see `sections/core-adoption.md` §5 and `sections/repo-parity.md` §9):

```bash
# Core SNAPSHOT (local path; tree-verified == origin/main 1121ceb)
mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests

# SDK gates (repo root = .../infra-plane-integration-sdk)
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml compile
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test-compile
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test -Dtest=HttpClientsFallbackHandlerTest
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test -Dtest='L1CommandSetterTest,L1AppStarterTest'
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify

# Static gates
grep -rn "core.interfaces\.[A-Z]" --include="*.java" infra-plane-integration-sdk/src   # empty post ca-03
grep -rn "allsec" infra-plane-integration-sdk/src                                     # empty
git diff --check

# Docs gate (after tools/docs port; Node 22, python3 required)
npm ci --prefix tools/docs
bash tools/docs/check-docs.sh

# Consumer example (after SDK snapshot installed)
mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify
```

Not run: `-Prelease` (no GPG keys), `-Psecurity-scan` locally without `NVD_API_KEY` (pom inspection + CI lane is acceptance), japicmp/JMH/jcstress/PIT (deferred). Do not run `mvn test` without `-f` from repo root — no aggregator pom exists.

Additional verification notes:

- `expl/consumer-maven` is verified only locally (`final-gate`); no aggregator pom means CI never builds it — same shape as core.
- `git diff --check` does not cover untracked new files; whitespace in new files is enforced post-commit by CI's `git diff --check "$base_sha...HEAD"`.
- `bash tools/docs/check-docs.sh` lints every committable `.md` repo-wide (root, `expl/**`, `docs/**`); pre-existing `docs/2.0.0/**` violations are resolved via justified `.markdownlint-cli2.jsonc` overrides, never content edits.
- CI OWASP lane additionally requires the core checkout + `clean install -DskipTests` prelude (unpublished SNAPSHOT); see `ci-docs-vuln-jobs` step.

## Publication plan

- Work branch: `dev` (repo rule: changes first on `dev`; never `main`).
- Commit split (logically separated, ordered so earlier commits provide what later ones use). Each commit must be independently coherent; intermediate commits are not required to pass full CI because publication is a single push (D3), but no commit may knowingly break compilation of the tree at that point:
  1. `fix:`/implementation — **`interfaces.*` import migration as ONE commit covering BOTH `src/main` and `src/test`** (the halves are mutually dependent; no split ordering compiles — recorded decision, not a deviation).
  2. `feat:`/implementation — `resetForTests()` adoption, HTTP fallback `ARE_SET`-guarded flag-gating (if D1 approved), command-surface test coverage.
  3. `chore:`/configuration — root governance files (AGENTS.md, `.gitignore`, dependabot, STYLE_GUIDE), CI workflow verify-job parity.
  4. `build:`/configuration — pom quality/release profiles + CycloneDX/central-publishing AND `tools/docs` + `.markdownlint-cli2.jsonc` AND the CI docs/vuln jobs — these three must land together (or CI jobs in a commit that already contains `tools/docs` and the `-Psecurity-scan` profile) so no commit references tooling/profiles that do not yet exist.
  5. `docs:` — evergreen docs tree + README/RELEASING/CHANGELOG alignment.
  6. `feat:`/examples — `expl/` tree (consumer-maven last within the group so `expl/README.md` indexes complete siblings).
  7. Test-tier/profile adoption notes fold into commits 2/4 — there is no separate vague "tests" commit.
  (Exact split finalized at publication; each commit a short capitalized sentence ending with a period per house style.)
- Push: once at the end to `origin/dev` after all steps APPROVED and `final-gate` green.
- No `main` promotion or PR without explicit user request; green `dev` CI is the precondition for any later promotion discussion.

## Open questions and approval-gate decisions

Confirmed decisions (planner resolutions, flagged for review sign-off):

- **D1 — HTTP fallback flag-gating [NEEDS-APPROVAL]**: recommend ADOPT core policy — `HttpClientsFallbackHandler` honors `ClientsModule` `*_FALLBACK_ENABLED` flags **with core's `ARE_SET` guard** (flags honored only when `clientsModule != null && clientsModule.ARE_SET`; otherwise secure defaults `custom=true, default=true, trustEveryOne=false`), keeping the pinned-`workingClient` fast path. Three existing trust-all-dependent tests are updated to install an enabled `ClientsModule` via the verified `ModuleManager.setClientsModule` seam with original assertions preserved. This is a real behavior change; alternative is "keep unconditional trust-all, document divergence" which descopes `ca-05` (a recorded descope satisfies `ca-07`'s dependency trivially). Default plan assumes adoption.
- **D2 — `plan/` gitignore**: follow core — add `plan/` to `.gitignore`; plan tree stays a local working artifact, not committed. (Ordering: `.gitignore` entry must land before/with `docs-tooling` or `list-md-files.sh` will lint plan markdown.)
- **D3 — CI core checkout ref/ordering**: no `ref:` pin needed. Publication is a single push to `origin/dev`, so intermediate commits never trigger CI individually; the final tree contains the import migration before CI first runs on `dev`. Keep the existing core checkout (default branch = `main` = `1121ceb`, correct target). `ci-verify-parity` is marked independent of the ca-chain for this reason.
- **D4 — japicmp**: DEFER until the first published `2.0.0-beta-01` tag exists; noted in RELEASING.md and here for maintainer confirmation.
- **D5 — npm dependabot entry**: NO — mirror core (maven + github-actions only); `tools/docs` lockfile updates ride the maven/github-actions cadences. Revisit later if wanted.
- **D6 — expl compilability**: `expl/consumer-maven/` is fully compilable (`mvn clean verify`); `remote-config/`, `remote-report/`, `access-policy/` stay doc+env-snippet style; `l2-service-wiring.example.java` is review-verified, not compiled (unless trivially folded into consumer-maven).
- **D7 — version/changelog**: NO version bump; parity-wave entries go under existing `[2.0.0-beta-01-SNAPSHOT] - Unreleased`.
- **D8 — core snapshot source**: in-place build of `/home/main/Projects/Repositories/own/sdks/core/core/pom.xml` (orchestrator-verified tree equality with `origin/main`); temp clone only if a clean tree is explicitly required.
- **D9 — test package mirroring**: keep the 14 flat test classes this wave; mirror-as-suite-grows convention documented in `docs/testing/README.md`.

Remaining open questions (non-blocking, recorded for orchestrator/user):

1. D1 approval is the only behavior-changing decision; everything else is structure/docs.
2. `resetForTests()` coverage gaps may force narrow manual restore retention in `L1AppStarterTest` — escalation path defined in `sections/core-adoption.md` §2.1/§6. The fixed-root clearing semantics are verified; ordering (all fakes reinstalled post-reset in `@BeforeEach`) is load-bearing.
3. ~~`ClientsModule` test seam~~ — RESOLVED: `ModuleManager.setClientsModule`/`getClientsModule` are public and `InfrastructureSecretsLoaderTest.java:60-75` already demonstrates save/install/restore; `new ClientsModule(...)` constructors accept the three flag booleans. Residual: only if the 14-arg constructor proves unwieldy for a needed flag combination.
4. Whether plan artifacts should ever be committed publicly (D2 assumes no, matching core).
5. `NVD_API_KEY` repo-secret presence on the SDK repo is unverified — if absent, the OWASP lane is latent; the core-prelude fix in `ci-docs-vuln-jobs` is still required before the secret is added.

## Cost scale (for approval gate)

- 26 steps total (`sections/step-decomposition.md`), stage split: 8 implementation, 5 tests, 5 expl, 8 docs; 10 waves (W0–W9), same-wave steps sequential in the shared working tree.
- Estimated fresh-context subagent sessions: ~26 implementer sessions + ~26 independent reviews ≈ 52 agent sessions total, plus orchestrator/critic overhead. Sequential same-wave execution means ~26 critical-path sessions; independent reviews may still run in parallel per completed step. Largest remaining steps: `docs-reference-vars` (13+ env-var pages), `docs-api-components` (every public class), `ca-02`/`ca-03` mechanical migrations.
