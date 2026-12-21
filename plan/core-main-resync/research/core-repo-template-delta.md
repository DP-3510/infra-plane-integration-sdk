# Research: core-repo-template-delta

Initiative: `core-main-resync`
Mandate: analyze repo-level (non-code) template changes on core `origin/main` since baseline
`8aced6a` to plan SDK repo parity updates: CI workflows, build config, docs tree, tests infra,
`expl/`, root files.

## 0. Method caveat (resolved)

Researcher had no shell; evidence is the core working tree on `dev`, compared against the
prior parity record `plan/core-main-parity/research/core-repo-template.md` and
`sections/repo-parity.md` which describe the `8aced6a`-era state. Orchestrator verified
`git diff origin/main dev` is empty — dev tree ≡ origin/main @ `817ba0a`; findings are
valid for `origin/main`.

## 1. Mandate and scope

- Read-only root: `/home/main/Projects/Repositories/own/sdks/core`.
- Target repo: `/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk` on `dev`
  at `f66a1a4`.
- Prior parity work (already landed): evergreen `docs/` tree, `tools/docs/` gate,
  `.markdownlint-cli2.jsonc`, three-job CI with core-install prelude, `expl/` tree,
  `AGENTS.md`, Apache-2.0 relicensing, test-tier profiles, release/security-scan profiles,
  expanded `RELEASING.md`, dependabot fix, `.gitignore` parity. This report covers ONLY the
  new delta.

## 2. Confirmed facts

### 2.1 CI — `.github/workflows/ci.yml`: action SHA pinning is the delta

Core `ci.yml` is structurally identical to what the SDK already mirrored (verify + docs +
vulnerability-scan jobs, `[main, dev]` triggers, weekly cron `'0 5 * * 1'`,
`permissions: contents: read`, whitespace gate, Node 22, Trivy + NVD-keyed OWASP lane).
**NEW since parity:** every `uses:` is pinned to a full commit SHA with a `# vX` comment:

- `actions/checkout@11d5960a326750d5838078e36cf38b85af677262 # v4` (lines 26, 73, 101)
- `actions/setup-java@cf277c60eb25467037889841efdb72551f06f6c3 # v4` (lines 49, 142)
- `actions/upload-artifact@ea165f8d65b6e75b540449e92b4886f43607fa02 # v4` (line 59)
- `actions/setup-node@49933ea5288caeca8642d1e84afbd3f7d6820020 # v4` (line 76)
- `aquasecurity/trivy-action@ed142fd0673e97e23eac54620cfb913e5ce36c25 # v0.36.0` (line 109)

SDK `.github/workflows/ci.yml` still uses floating tags (`actions/checkout@v4`,
`setup-java@v4`, `setup-node@v4`, `upload-artifact@v4`, `trivy-action@v0.36.0`) at lines
26, 49, 55, 68, 82, 86, 110, 118, 151, 163. **Gap: pin the same 5 SHAs at all 9 SDK `uses:`
sites.** No other CI delta found.

### 2.2 Build — `core/core/pom.xml` deltas vs SDK `infra-plane-integration-sdk/pom.xml`

1. **Enforcer Java range widened:** core now `requireJavaVersion` `[21,)`
   (`core/core/pom.xml:169`); SDK still `[21,22)` (`infra-plane-integration-sdk/pom.xml:115`).
   Parity update: widen SDK to `[21,)`.
2. **New optional dependency:** `org.springframework.boot:spring-boot-starter-webmvc`
   `<optional>true</optional>` (`core/core/pom.xml:102-106`) — supports core's new HTTP/Spring
   surfaces. SDK does not need to declare it (optional, non-transitive) unless SDK code
   touches those surfaces; decision for planners.
3. **License block already Apache-2.0** in both poms — no delta.
4. **No katex override, no license plugin, no new dependencyManagement entries** —
   `jackson-bom 3.3.0` + `spring-boot-dependencies 4.2.0` unchanged in both.
5. **japicmp stays advisory-only** (`breakBuildOn*` all `false`, `core/pom.xml:313-319`) but
   `japicmp-baseline.sh` gained a strict mode: `JAPICMP_BASELINE_REQUIRED=1` fails the build
   on baseline-build failure, and `JAPICMP_BASELINE_REF` overrides the `HEAD~1` default
   (`core/core/japicmp-baseline.sh:13-18, 38-50`). SDK still has no japicmp wiring —
   parity decision still open (was deferred in `sections/repo-parity.md` §6).
6. **Profiles unchanged** vs parity record: `release`, `slow-tests`, `concurrency-tests`,
   `integration-tests`, `all-tests`, `benchmarks` (JMH), `mutation` (PIT), `jcstress`,
   `security-scan` (OWASP, `failBuildOnCVSS=7`). SDK already has all except
   `benchmarks`/`mutation`/`jcstress` — deliberate deferrals, no new delta.
7. JaCoCo: still report-only, no coverage thresholds (`core/pom.xml:263-269` comment
   "no coverage thresholds (decision D21)"). SDK matches.

### 2.3 Docs tree deltas

New evergreen content on core side (all under `docs/`, none under `docs/2.0.0/` which stays
frozen):

- **New variable group `docs/reference/configuration/variables/root-protection/`**:
  `ROOT_PROTECTION_MODE.md`, `ROOT_PROTECTION_MAX_ACTIVE_TOKENS.md` (+ README) — the new
  `RootProtectionModuleBuilder` env vars.
- **New clients var pages:** `HTTP_BODY_READER_POOL_SIZE.md`,
  `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS.md`, `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md`
  (docs/reference/configuration/variables/clients/).
- **New debugging var pages:** `DEBUGGING_MODULE_CORE_EVENT_OUT_PUT.md`,
  `DEBUGGING_MODULE_CORE_OUT_PUT.md`.
- **New file-logging var pages:** `FILE_LOGGING_CORE_EVENT_FILE_NAME.md`,
  `FILE_LOGGING_CORE_EVENT_OUT_PUT.md`, `FILE_LOGGING_CORE_OUT_PUT.md`.
- **New subsystem pages:** `docs/core/module-security.md`, `docs/core/universal-registry.md`,
  `docs/core/module-registry.md` (+ `module-registry/examples/custom-locked-store.md`),
  `docs/core/module-dependency-graphs.md`, `docs/core/network-request-sender.md`,
  `docs/core/secrets-management.md` + `.example.md`, `docs/core/http-clients.md`,
  `docs/core/output-and-progress-conventions.md`, `docs/core/bootstrap-and-lifecycle.md`,
  `docs/core/environment-and-module-builders.md`, `docs/core/logging/{audit,file-logging,
  per-task-logs}.md` + logging examples — a significant `docs/core/` expansion/restructure.
- **New API page:** `docs/api/interfaces/security.md` — the `interfaces.security` contract
  reference (`LxModuleSecInt`, `LxSecurityPolicyInt`, `LxTokenInt`, `LxTokenManagerInt`,
  `LxTokenScopeInt`, `LxTokenSecretInt`, `LxTokenTypeInt` + 3 enums).
- `tools/docs/` scripts (`check-docs.sh`, `check-freshness.py`, `check-links.py`,
  `check-mermaid.mjs`, `list-md-files.sh`) unchanged in shape — same 4-stage gate; SDK's port
  remains valid. `.markdownlint-cli2.jsonc` unchanged in rules; core keeps two extra
  file-scoped overrides (`docs/core/http-clients.md` MD004/MD032, `ProcessingResult.md`
  MD010) that have no SDK counterpart — no action.
- SDK-side doc gaps produced by this delta:
  - `docs/reference/configuration/variables/core/README.md` and its 12 pointer pages predate
    the new core vars — new core vars with SDK-relevant behavior
    (`TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`, `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`,
    `HTTP_BODY_READER_POOL_SIZE`, `DEBUGGING_MODULE_CORE_*`, `FILE_LOGGING_CORE_*`,
    `ROOT_PROTECTION_*`) have no pointer pages.
  - `docs/api/interfaces.md` (SDK pointer page) should gain a `interfaces.security` row.
  - Any SDK docs claiming trust-all client behavior must reflect the new **double opt-in**.

### 2.4 Test infra

No structural change since parity: same `src/test/java` package-mirroring, tag tiers
(`slow`, `concurrency`, `integration` excluded by default; re-included by `*-tests`
profiles + `all-tests`), `fault/` harness, `jcstress/` suite, `src/jmh` benchmarks,
PIT `mutation` profile, `ModuleManager.resetForTests()`. New test classes exist for the new
features (`RootProtectionModuleBuilderTest`, `RegistryBootstrapProtectionModeTest`,
`ModuleManagerSecurityTest`, `TokenManagerWiringTest`) — code-level, but confirms the
convention: every new module gets a colocated `*Test`. SDK test tree (14 test classes, flat
package) needs no infra change; tag-tier profiles already mirrored.

### 2.5 Root files

- `AGENTS.md`: now reads "PUBLIC under the **Apache License, Version 2.0**"
  (`core/AGENTS.md:3`). SDK `AGENTS.md` already Apache — verify identical wording.
- `LICENSE`: Apache-2.0 full text; `NOTICE` updated to "Licensed under the Apache License,
  Version 2.0". SDK already done at `f66a1a4`.
- `CHANGELOG.md`: new 2.0.0-beta-01 entries for token infra, root protection, CORE event
  category, retry/TLS hardening — **and a contradictory line at line ~205: "Repository
  re-licensed from Apache License 2.0 to the MIT License"** while LICENSE/pom/AGENTS/README
  all say Apache-2.0. Open question (see §4).
- `README.md`: rewritten feature index citing 122 env vars, new pages
  (`docs/core/module-security.md`, `universal-registry.md`), license footer "(Apache-2.0)",
  trust-all described as "double opt-in". SDK README shape already mirrors this pattern.
- `SECURITY.md` (`core/SECURITY.md:51-56`): trust-all client now requires
  `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true` in ADDITION to the build flag — "both flags are
  required in every environment". **SDK `SECURITY.md:24-29` documents only the fallback
  flag — stale, must add the OVERRIDE requirement.** Same correction needed anywhere SDK
  docs describe `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` / fallback chains (check
  `docs/guides/integration/secrets-and-vault.md`, `expl/environment/vault-mtls.env.example`,
  `docs/reference/configuration/variables/core/`).
- `.gitignore`: unchanged vs SDK's copy except core's extra
  `jcstress-results-*.bin.gz` line (only relevant if jcstress adopted — still deferred).
- `.github/dependabot.yml`, `ISSUE_TEMPLATE/*`, `PULL_REQUEST_TEMPLATE.md`, `CONTRIBUTING.md`,
  `CODE_OF_CONDUCT.md`: no observed delta.

### 2.6 `expl/` and `docker/`

- Core `expl/` unchanged in structure: `consumer-maven/`, `environment/*.env.example`,
  `docker/java-21-template-expectations.md`, `downstream/`, `vault/`. `expl/README.md`
  safety section now mentions the trust-all client as "insecure and opt-in only" (line 27) —
  SDK `expl/` may want matching wording (SDK `expl/environment/vault-mtls.env.example`
  likely lacks `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` if it sets the trust-all flags).
- Core `docker/java-21/` template unchanged; SDK `docker/` stub decision from parity stands.

## 3. Implementation implications for planners

Ordered delta steps (each independently shippable):

1. **CI SHA pinning** — replace all 9 floating-tag `uses:` in SDK `ci.yml` with core's exact
   SHAs (checkout x3 incl. OWASP-lane core checkout, setup-java x2, setup-node, upload-
   artifact, trivy-action). Zero-risk mechanical change; also sets the convention for future
   actions.
2. **Enforcer range** — SDK pom `[21,22)` → `[21,)` to match `core/pom.xml:169`.
3. **SECURITY.md + trust-all docs sweep** — add `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`
   double-opt-in requirement to SDK `SECURITY.md`, `secrets-and-vault.md`, core-vars pointer
   pages, and any `*.env.example` that enables trust-all.
4. **Core-vars pointer pages** — add SDK pages under
   `docs/reference/configuration/variables/core/` for the SDK-relevant new core vars
   (minimum: `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`,
   `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`, `HTTP_BODY_READER_POOL_SIZE`; decide on
   `DEBUGGING_MODULE_CORE_*`/`FILE_LOGGING_CORE_*`/`ROOT_PROTECTION_*` — either pointer
   pages or an explicit index note saying they are documented only in core). Update the
   group README table + `**Last verified:**` footers.
5. **Interfaces pointer** — add `interfaces.security` to SDK `docs/api/interfaces.md`.
6. **CHANGELOG** — SDK changelog entries for whatever SDK-side changes land (relicensing
   already recorded).
7. **Decisions to confirm:** japicmp adoption (core's script now has strict-mode env knobs —
   if SDK adopts, adapt artifact names `core-baseline.jar`→`infra-plane-integration-sdk-baseline.jar`
   and module dir `core`→`infra-plane-integration-sdk`); `spring-boot-starter-webmvc`
   optional dep (probably skip); jcstress-results `.gitignore` line (only with jcstress).
8. **Markdownlint discipline:** all touched/added `.md` must pass the existing
   `tools/docs/check-docs.sh` gate; new evergreen pages need `**Last verified:**` footers
   (core-vars pages are under `docs/`, so the freshness rule applies).

## 4. Contradictions, risks, open questions

- **CHANGELOG license contradiction:** `core/CHANGELOG.md` line ~205 says "re-licensed from
  Apache License 2.0 to the MIT License" yet LICENSE/NOTICE/pom/AGENTS/README are all
  Apache-2.0. Either a stale changelog line or a later reversal commit. SDK relicensing is
  already Apache — no action needed, but flag to user/maintainer as a possible core doc bug.
- **Working-tree vs origin/main:** resolved — dev tree verified identical to origin/main.
- Whether SDK should document `ROOT_PROTECTION_*`/`DEBUGGING_MODULE_CORE_*`/`FILE_LOGGING_CORE_*`
  pointer pages depends on whether the SDK surfaces any `LxModuleSecInt` modules or consumes
  the CORE-events channel — coordinate with the code-delta researcher.
- Could not diff `CONTRIBUTING.md`, `CODE_OF_CONDUCT.md`, issue/PR templates, `docker/`,
  `tools/docs/package*.json`, `check-freshness.py`/`check-links.py` contents — no visible
  change in structure, but a byte-level diff was impossible without git.

## 5. Sources inspected

Core: `.github/workflows/ci.yml`, `.github/dependabot.yml`, `core/pom.xml`,
`core/japicmp-baseline.sh`, `.gitignore`, `.markdownlint-cli2.jsonc`, `AGENTS.md`,
`CHANGELOG.md`, `README.md`, `SECURITY.md`, `LICENSE`, `NOTICE`, `RELEASING.md`,
`tools/docs/check-docs.sh`, `tools/docs/` listing, `docs/**` tree listing (all areas),
`expl/README.md` + listing, `docker/` listing, `docs/api/interfaces/security.md` head,
`src/test` + `src/jmh` tree listing.

SDK: `.github/workflows/ci.yml`, `.github/dependabot.yml`,
`infra-plane-integration-sdk/pom.xml`, `.gitignore`, `.markdownlint-cli2.jsonc`,
`README.md`, `SECURITY.md`, `docs/**` + `expl/**` + `tools/docs/**` listings,
`docs/reference/configuration/variables/core/README.md`, `plan/core-main-parity/PLAN.md`,
`plan/core-main-parity/research/core-repo-template.md`,
`plan/core-main-parity/sections/repo-parity.md`, `plan/core-main-resync/STATUS.md`.
