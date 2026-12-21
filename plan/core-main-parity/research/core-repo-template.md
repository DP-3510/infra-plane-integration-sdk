# Research: core-repo-template

Initiative: `core-main-parity`
Mandate: identify exactly how the `DP-3510/core` repository is organized and which parts the `infra-plane-integration-sdk` should mirror to satisfy "organize the SDK as same as core, in sense of tests, docs, and etc".

## 1. Mandate and scope

- Read-only evidence root: `/home/main/Projects/Repositories/own/sdks/core`.
- Target repository (comparison only): `/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk`.
- Questions answered: core root layout, docs tree and conventions, `expl/` examples, test architecture and Maven profiles, build/release/CI engineering, generic versus application-specific elements, and the current SDK parity gap.

## 2. Confirmed facts

### 2.1 Core repository root layout

Core is a single-Maven-project repository: the Maven project lives in nested `core/` (`core/pom.xml`). Root-level tracked files:

- `README.md` — project README covering positioning, versioning, feature highlights, requirements, canonical build command `mvn -B -ntp -f core/pom.xml clean verify`, install, bootstrap/upper-layer integration examples, security notes, documentation index, GPLv2 license.
- `AGENTS.md` — public GPLv2, dev-first workflow.
- `CHANGELOG.md` — Keep-a-Changelog, `## [2.0.0-beta-01] - Unreleased` top section.
- `CODE_OF_CONDUCT.md`, `CONTRIBUTING.md`, `LICENSE` (GPLv2), `NOTICE`, `RELEASING.md`, `SECURITY.md`, `STYLE_GUIDE.md`.
- `.gitignore` — Java defaults plus `*.env`, `plan/`, `jcstress-results-*.bin.gz`, `node_modules/`, `__pycache__/`.
- `.markdownlint-cli2.jsonc` — markdownlint config with global relaxations and per-area overrides.
- `.github/` — `workflows/ci.yml`, `dependabot.yml`, `PULL_REQUEST_TEMPLATE.md`, `ISSUE_TEMPLATE/{bug_report,feature_request,config}.yml`.
- No tracked `.vscode/`; `.vscode/` is gitignored.

### 2.2 Core docs tree and conventions

Two-tier documentation architecture:

- Evergreen top-level tree — `docs/{architecture,core,api,guides,operations,testing,reference,development,templates}/` describes the current development line. Index: `docs/README.md`.
- Frozen versioned snapshot — `docs/2.0.0/` is a point-in-time archive, not edited after freeze except link fixes.
- Meta pages: `docs/DOCUMENTATION_STANDARDS.md`, `docs/MIGRATION_MAP.md`, `docs/templates/subsystem-page.md`.

Evergreen content areas:

- `docs/guides/` — getting-started, configuration, execution-quickstart, logging-and-diagnostics, migration, output-and-modules, performance-tuning, progress-and-messages, examples, integration.
- `docs/api/` — components, interfaces by contract area, SPI.
- `docs/core/` — per-module deep-dives with examples.
- `docs/operations/` — terminal, known-issues, platform-support, examples.
- `docs/reference/` — consolidated configuration reference plus one page per env var and conventions.
- `docs/testing/` — README and guarantees registry.
- `docs/development/` — onboarding, versioning, maintenance.

Documentation standards:

- Every evergreen page ends with `**Last verified:** <version> — <YYYY-MM-DD>`; enforced by freshness lint.
- No invented behavior; real defaults copied from modules/builders with source citations; Mermaid for diagrams; relative links; no deprecated stubs.
- Frozen `docs/<version>/` trees are exempt from footer presence/staleness; `docs/templates/` fully exempt.

Blocking docs gate: `tools/docs/check-docs.sh` runs markdownlint, internal link check, mermaid syntax check, and freshness lint. `tools/docs/package.json`/`package-lock.json` pin `markdownlint-cli2` and `@mermaid-js/mermaid-cli`; CI installs with Node 22 and runs the script as a required `docs` job.

### 2.3 Core `expl/` structure

`expl/` = concrete copy-and-adapt examples for consumers, with a detailed operator README:

- `expl/consumer-maven/` — canonical compilable consumer with `pom.xml`, `Main.java`, `TerminalProgressExample.java`, and `CoreBootstrapConsumerTest.java`.
- `expl/environment/` — `basic-bootstrap`, `plain-http`, `file-logging`, `vault-mtls` `.env.example` templates.
- `expl/docker/java-21-template-expectations.md` — points at real `docker/java-21/` template.
- `expl/downstream/` — integration expectations, Maven dependency fragment, Spring import example.
- `expl/vault/` — Vault KV-v2 response shape and expectations.
- Explicit "not present" list: remote-config example, remote-report example, databases/collections, infra-plane access policy — all irrelevant for L0 core and deliberately absent. These categories ARE relevant for the SDK.

### 2.4 Core test architecture

All tests live in `core/src/test/java/io/github/dp3510/core/**`; organization is by package + JUnit tags + opt-in Maven profiles:

- Tag tiers: default surefire excludes `@Tag("slow")`, `@Tag("concurrency")`, `@Tag("integration")`; profiles `-Pslow-tests`, `-Pconcurrency-tests`, `-Pintegration-tests`, `-Pall-tests` re-include.
- Fault-injection harness under `src/test/java/.../fault/`.
- JCStress tests under `src/test/java/.../jcstress/` driven by `org.openjdk.jcstress.Main` under `-Pjcstress`.
- JMH benchmarks under `src/jmh/java` compiled as test sources, executed only via `-Pbenchmarks`.
- Mutation testing via opt-in `-Pmutation` PIT profile.
- Security scan via opt-in `-Psecurity-scan` OWASP dependency-check.
- JaCoCo 0.8.16 prepare-agent + report HTML/XML/CSV.
- API compatibility via `japicmp-baseline.sh` + `japicmp-maven-plugin`, report-only.
- Test support includes `TestSupport.java`, `ModuleManager.resetForTests()`, recording renderers/fakes.

### 2.5 Core build/release engineering

- `core/pom.xml`: `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT`, jar packaging, full Central metadata.
- Enforcer Java `[21,22)`, Maven `[3.8,)`; compiler `-Xlint:all -Werror` with `-Xlint:-processing` for testCompile; resources filtered; `Automatic-Module-Name`.
- BOM imports: jackson-bom 3.3.0 + spring-boot-dependencies 4.2.0.
- `central-publishing-maven-plugin`, CycloneDX SBOM at package, `release` profile with sources/javadoc/GPG.
- `RELEASING.md` documents manual maintainer-only publication and artifact checklist.
- CI: push/PR to `main`+`dev`, weekly schedule, dispatch; jobs `verify` (whitespace gate + Maven verify + JaCoCo), `docs` (blocking docs checks), `vulnerability-scan` (Trivy always; OWASP only schedule/dispatch with `NVD_API_KEY`).
- `dependabot.yml`: maven at `/core` + github-actions weekly.
- Docker: `docker/java-21/` template for consuming applications; core itself ships no image.
- Versioning: coordinated `2.0.0-beta-01-SNAPSHOT`; Keep-a-Changelog.

### 2.6 Current SDK state (comparison baseline)

Already present in SDK: root community files, `.github` basics, `docs/2.0.0/` versioned tree, style guide, Maven basics mirroring core enforcer/compiler/jar/jacoco.

Confirmed SDK divergences/gaps vs core:

1. `.github/dependabot.yml` watches `/core`, which does not exist in SDK — should be `/infra-plane-integration-sdk`.
2. CI triggers only on `main`; core triggers `main`+`dev`.
3. `STYLE_GUIDE.md` is a verbatim core copy with core-specific references needing SDK adaptation.
4. `.gitignore` lacks core additions (`*.env`, `plan/`, `**/target/`, `jcstress-results-*`, `node_modules/`, `__pycache__/`).
5. No `AGENTS.md`.
6. No `.markdownlint-cli2.jsonc`, `tools/docs/`, or docs CI job.
7. No evergreen `docs/` tree: only `docs/2.0.0/`; missing index/standards/templates/freshness.
8. `expl/` is a stub; SDK-specific remote-config/report/access-policy examples are in scope.
9. `docker/` is a stub README; core has consuming-app template.
10. No test tiers/profiles/harness; no release/japicmp/SBOM/security-scan engineering.
11. `RELEASING.md` is much thinner than core's.
12. README build/docs links use older/local conventions vs core's `-f` command form and evergreen docs index.

### 2.7 Generic vs application-specific elements

Generic practices that transfer:

- Root community files, `.github` templates, dependabot shape with corrected directory, markdownlint + `tools/docs` gate, `Last verified` doc convention, evergreen-vs-frozen docs split, per-env-var reference pages, `expl/` copy-and-adapt philosophy, env `.example` workflow, JUnit tag tiers + opt-in profiles, `-Xlint:all -Werror`, JaCoCo, `git diff --check` CI, Trivy/OWASP scan lanes, release profile + RELEASING checklist, `Automatic-Module-Name`, SBOM, `.gitignore` additions, `AGENTS.md`.

Core-specific, should not be copied blindly:

- JMH benchmark classes and jcstress tests unless SDK has justified hot/race surfaces.
- Core's 114 env-var doc content; SDK needs its own variable set.
- Core's `docker/java-21/` compose template and env scenarios; SDK's current pointer to `docker-images` may remain correct.
- Core's `expl/` "not present" list does not apply: remote-config, remote-report, infra-plane access policy are SDK domain.
- japicmp baseline script references core artifact names; SDK needs adapted naming and a baseline decision.
- central-publishing/GPG release profile mirrors are maintainer release decisions.

## 3. Implementation implications for planners

1. Quick wins: dependabot fix, CI `dev` triggers, `.gitignore` parity, `AGENTS.md`, STYLE_GUIDE SDK adaptation.
2. Docs gate parity: adapt `tools/docs/` + `.markdownlint-cli2.jsonc`, add docs CI job, add freshness footers only to new evergreen pages.
3. Docs tree parity: keep `docs/2.0.0/` frozen; build evergreen `docs/` tree with SDK-appropriate areas (`guides`, `api`, `sdk`/`components`, `operations`, `reference`, `testing`, `development`, `templates`).
4. `expl/` parity: consumer-maven example, environment templates, downstream integration artifacts, vault expectations, and SDK-specific remote-config/report/access-policy examples.
5. Test parity: JUnit tag tiers + profiles, package-mirrored tests as suite grows, JaCoCo explicit formats, optional fault harness if justified.
6. Build parity: release profile, CycloneDX SBOM, central-publishing, security-scan profile, CI vulnerability scan; japicmp only if baseline strategy is defined.
7. CI parity: `main`+`dev` triggers, permissions, whitespace gate, docs job, vulnerability scan; keep SDK's core-install prelude.
8. New files must follow DP-3510 style; docs/tooling exempt from Java rules but must pass markdownlint if adopted.

## 4. Contradictions, risks, and open questions

- Dependabot bug confirmed.
- CI trigger contradiction with dev-first rule.
- STYLE_GUIDE drift needs SDK-specific correction.
- Whether `plan/` is committable or should be gitignored needs decision; core gitignores it.
- Docker scope likely remains a stub/pointer; document deferral.
- Freshness lint scope means no backfill of `docs/2.0.0/` footers.
- japicmp may be premature pre-release.
- Versioned docs naming: treat `docs/2.0.0/` as frozen archive and build evergreen tree above it.

## 5. Sources inspected

Core: `README.md`, `AGENTS.md`, `CHANGELOG.md`, `CONTRIBUTING.md`, `RELEASING.md`, `SECURITY.md`, `STYLE_GUIDE.md`, `NOTICE`, `.gitignore`, `.markdownlint-cli2.jsonc`, `.github/**`, `core/pom.xml`, `core/japicmp-baseline.sh`, `docs/**`, `expl/**`, `docker/**`, `tools/docs/**`, `core/src/test/**`, `core/src/jmh/**`.

SDK: `README.md`, `CHANGELOG.md`, `CONTRIBUTING.md`, `RELEASING.md`, `SECURITY.md`, `STYLE_GUIDE.md`, `.gitignore`, `expl/README.md`, `docker/README.md`, `.github/**`, `infra-plane-integration-sdk/pom.xml`, `docs/2.0.0/**`, `plan/core-main-parity/PLAN.md`.
