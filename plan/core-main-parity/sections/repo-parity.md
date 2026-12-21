# Section: repository parity (docs, expl, tests/repo engineering, CI/build/release)

Initiative: `core-main-parity` — scope owned by this section: repository organization parity for
`infra-plane-integration-sdk`: root files, CI/CD, evergreen docs, `expl/` examples, Docker decision,
and Maven build/test/release engineering. Source-code parity (import migration, API adoption) is owned
by other sections; this section only consumes their outputs where noted.

Evidence base: `research/core-repo-template.md`, `research/sdk-current-state.md`,
`research/core-main-changes.md`, plus direct reads of `core/tools/docs/*`, `core/.github/workflows/ci.yml`,
`core/core/pom.xml`, `core/.gitignore`, `core/.markdownlint-cli2.jsonc`, `core/japicmp-baseline.sh`,
`core/RELEASING.md`, SDK `.github/workflows/ci.yml`, `SDK .github/dependabot.yml`, `SDK .gitignore`,
`SDK STYLE_GUIDE.md`, `SDK infra-plane-integration-sdk/pom.xml`, `SDK docs/2.0.0/**`, `SDK expl/README.md`,
`SDK docker/README.md`.

## 1. Root repository parity

### 1.1 `AGENTS.md` (new file)

Core's `AGENTS.md` is a 10-line GPLv2 dev-first rule block. Port it verbatim except the repository name
in the parenthetical: `(DP-3510/infra-plane-integration-sdk)`. Content: public GPLv2, all changes first on
`dev`, no `main` merge until green `dev` CI, merge only after green CI and explicit decision. This file
is required because the repo rule already exists as a Devin rule but the public repo should carry it
like core does.

### 1.2 `.gitignore`

SDK `.gitignore` currently lacks core's additions. Adopt core's additions verbatim:

- `**/target/` (replace bare `target/` — needed because `expl/consumer-maven/` will be a nested Maven
  project producing `expl/consumer-maven/target/`).
- `.m2/`, `.env`, `*.env` (local env/secrets).
- `node_modules/`, `__pycache__/` (required by `tools/docs` port).
- `plan/` — DECISION: follow core and gitignore `plan/`. The plan tree stays a local working artifact;
  see Open questions if the orchestrator wants plan artifacts committed instead.
- `jcstress-results-*.bin.gz` — SKIP for now (only needed if jcstress is adopted; deferred, see §6).

### 1.3 `.github/dependabot.yml` (bug fix)

Confirmed defect (`research/sdk-current-state.md` §2.5): maven entry has `directory: /core`, which does
not exist in this repo. Change to `directory: /infra-plane-integration-sdk`. Keep the
`github-actions` entry at `directory: /` unchanged. Core's dependabot has the same two ecosystems
(maven + github-actions); no npm entry exists in core even though `tools/docs` has a lockfile — mirror
core and do not add one (open question if wanted later).

### 1.4 `STYLE_GUIDE.md` (SDK adaptation, not verbatim copy)

Current file is a verbatim core copy with core-specific drift. Required adaptations:

- Title `# Core Style Guide` → `# Infra Plane Integration SDK Style Guide` (or similar SDK name).
- Line 3 already names the SDK correctly; fix remaining "core codebase"/"core output" phrasing
  (lines 13, 28) to refer to this repository's own codebase/output conventions.
- Section 5 import headers: for THIS repo the semantics invert vs core — `// core` carries
  `io.github.dp3510.core.*` imports (the SDK's main dependency), `// sdk` is normally empty, `// own`
  carries `io.github.dp3510.infra_plane_integration_sdk.*`. Rewrite the "Section meanings" bullets
  (lines 135-139) accordingly; keep the fixed `// java // mvn // core // sdk // own` order.
- Section 9 verification command: replace `mvn -B -ntp -f core/pom.xml clean verify` with
  `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` (canonical root-level form; the
  current README uses `cd infra-plane-integration-sdk && mvn clean verify` — align both).
- Section 10 skeleton: package `io.github.dp3510.core.tools.example` → an SDK package such as
  `io.github.dp3510.infra_plane_integration_sdk.tools.example`; imports of
  `io.github.dp3510.core.tools.debugging.*` stay in the `// core` section (they are core imports from
  the SDK's perspective); `// own` import example should show an SDK class.
- Keep all style rules themselves unchanged — they already describe the DP-3510 house style the SDK
  follows.

### 1.5 README.md updates (deferred to docs-complete step)

- Build section (line ~107): canonicalize to root-level
  `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify`, matching core README's `-f` form.
- Documentation index (lines ~150-156): currently links only `docs/2.0.0/`. After the evergreen tree
  exists, mirror core README's pattern: link `docs/README.md` evergreen index first, keep a frozen
  `docs/2.0.0/README.md` link, and update per-area links (arguments → reference variables,
  components → api/components, terminal → operations/terminal, integration → guides/integration).
- Add an `expl/` pointer once examples exist (core README does not have one explicitly; optional —
  keep minimal, link `expl/README.md` from usage section if natural).

### 1.6 CONTRIBUTING.md / SECURITY.md / CODE_OF_CONDUCT.md / NOTICE / LICENSE

Research found these present and structurally aligned with core. This section's audit decision:
verify-only during implementation — diff each against core's counterpart for repo-name drift; fix only
obvious name/path mismatches. No structural rewrite planned. CHANGELOG gets its entries in the docs
polish step (§7 step `docs-root-polish`), not here.

### 1.7 RELEASING.md expansion

SDK `RELEASING.md` is 17 lines vs core's 162. Mirror core's section skeleton, adapted to SDK artifact
`io.github.dp-3510:infra-plane-integration-sdk`:

- Current status (keep existing SNAPSHOT wording).
- Maintainer prerequisites (keep, expand with core's signing/namespace checklist items that apply).
- Release-time version decision (SDK versions move in lockstep with core's `2.0.0-beta-01` line —
  document the coordinated-versioning expectation).
- Local validation before release: exact commands — core install prelude + SDK verify + docs check +
  `git diff --check`.
- Real future publication outline (manual, maintainer-only; no automation/secrets in repo).
- Artifact-content checklist (jar + sources + javadoc + GPG signature once release profile lands +
  CycloneDX SBOM attachment).
- Immutability and rollback note.
- Explicit "no automation or secrets in this repository" section (copy core's stance).

## 2. CI/CD parity — `.github/workflows/ci.yml`

Current SDK workflow: single `verify` job; push/PR to `main` only; no permissions block; no whitespace
gate; checks out `DP-3510/core` into `core-repo/` and installs it with
`mvn -B -ntp -f core-repo/core/pom.xml clean install -DskipTests` before SDK verify. Uploads JaCoCo
artifact from `infra-plane-integration-sdk/target/site/jacoco/`.

Target shape (mirroring `core/.github/workflows/ci.yml`, adapted):

- Triggers: `push`/`pull_request` branches `[main, dev]` (REQUIRED — repo rules are dev-first and CI
  currently never runs on `dev`); keep `workflow_dispatch`; ADD weekly `schedule` cron `'0 5 * * 1'`
  (exists only for the vulnerability-scan job).
- `permissions: contents: read` at top level.
- `verify` job (`if: github.event_name != 'schedule'`):
  - Add "Check patch whitespace" step copied from core: `git diff --check` plus base-SHA diff
    (`PR_BASE_SHA`/`PUSH_BEFORE_SHA` env, `git diff --check "$base_sha...HEAD"`), needs
    `fetch-depth: 0` on checkout.
  - KEEP the core checkout + `mvn -B -ntp -f core-repo/core/pom.xml clean install -DskipTests` prelude —
    SDK-specific and must not be dropped.
  - Build step unchanged: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify`.
  - Keep JaCoCo artifact upload.
- `docs` job (new, `if: github.event_name != 'schedule'`): checkout → `actions/setup-node@v4` with
  `node-version: '22'` → `npm ci --prefix tools/docs` → `bash tools/docs/check-docs.sh`. Blocking.
  Requires the `tools/docs` port (§4) to exist first — this is why the CI workflow step depends on it.
- `vulnerability-scan` job (new, no schedule skip): mirror core — Trivy fs scan
  (`aquasecurity/trivy-action@v0.36.0`, `scanners: vuln`, `severity: HIGH,CRITICAL`,
  `ignore-unfixed: true`, `exit-code` 1 except pull_request), NVD_API_KEY gate step, then OWASP
  `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml verify -Psecurity-scan -Dmaven.test.skip=true`
  only on schedule/dispatch when the secret exists. Trivy automatically covers `tools/docs` npm
  lockfile and the Maven pom and needs no Maven resolution, so it stays ungated.
  SDK-SPECIFIC DEVIATION from core (required): the OWASP lane MUST repeat the verify job's core
  prelude — checkout `DP-3510/core` into `core-repo/` and run
  `mvn -B -ntp -f core-repo/core/pom.xml clean install -DskipTests` — gated by the SAME condition as
  the OWASP steps (`steps.nvd-key.outputs.available == 'true' && (github.event_name == 'schedule' ||
  github.event_name == 'workflow_dispatch')`), alongside the existing `setup-java` step that carries
  that `if:`. Reason: `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` is unpublished (no
  `<repositories>`/`distributionManagement` in either pom), so `dependency-check-maven` cannot
  resolve the SDK's dependency tree without a locally installed core SNAPSHOT; without the prelude
  the weekly cron/dispatch run fails dependency resolution. The OWASP lane also requires the
  `-Psecurity-scan` profile (§6).
- Trailing comment block: adapt core's comment noting internal purpose branches (`impr`, `opt`, etc.)
  are not exposed in public CI, with SDK-local verify commands.

Dependabot/risk note: Trivy and npm tooling introduce Node 22 + Python 3 + Chrome (puppeteer via
mermaid-cli) requirements in CI only; local doc checks need the same toolchain.

## 3. Docs parity — evergreen tree design for an SDK

### 3.1 Frozen archive decision

`docs/2.0.0/` stays frozen exactly as core treats `docs/2.0.0/`: point-in-time archive, link fixes
only, exempt from freshness footers (the freshness lint exempts any `docs/<digit>*/` path). No content
edits, no footer backfill. Its `arguments/` per-env-var pages remain the frozen record; the evergreen
`reference/` tree supersedes them for current docs.

### 3.2 Evergreen tree (SDK-adapted, NOT a core copy)

Core's tree (`docs/{architecture,api,guides,operations,reference,testing,development,templates,core}/`)
is application-core-specific (`docs/core/` module deep-dives do not transfer). SDK evergreen layout:

```text
docs/
├── README.md                        # index (mirrors core docs/README.md role)
├── DOCUMENTATION_STANDARDS.md       # adapted from core (same rules: Last verified footer,
│                                    #   real defaults with source citations, Mermaid, relative links)
├── MIGRATION_MAP.md                 # SDK 1.x/2.0.0-beta migration pointers (SDK-scoped)
├── architecture/
│   └── README.md                    # L1 layered bootstrap: L1AppStarter -> CoreStarterModule ->
│                                    #   module builder -> command setter -> secret loaders; links to
│                                    #   core architecture docs for L0 contracts
├── guides/
│   ├── README.md
│   ├── getting-started.md           # consumer bootstraps L1AppStarter; links expl/consumer-maven
│   ├── configuration.md             # env-var overview + pointer to reference/variables
│   ├── integration/                 # remote-config, remote-report, infra-plane access policy,
│   │   └── README.md                #   secrets/vault — SDK domain, absent from core by design
│   └── examples/                    # optional per-guide snippets (create only if needed)
├── api/
│   ├── README.md
│   ├── components/                  # L1AppStarter, L1ModuleBuilderController, L1DataLoadController,
│   │   └── README.md                #   L1CommandSetter, InfrastructureModule(+Builder),
│   │                                #   EndPointModule, InfraPlaneAdapter, request builders,
│   │                                #   ResponseHandler, DocumentsRecover, HttpClientsFallbackHandler
│   └── interfaces.md                # consumed core Lx*Int contracts — POINTER page to core docs,
│                                    #   do not duplicate core interface reference
├── operations/
│   ├── README.md
│   ├── terminal.md                  # $ infra-stats, $ ld-infr-sec, $ help/$ all-stats replacement
│   │                                #   behavior, new core commands visible through core terminal
│   ├── known-issues.md              # evergreen known issues (2.0.0 frozen page stays frozen)
│   └── platform-support.md          # Java 21, Maven, vault/infra-plane connectivity notes
├── reference/
│   ├── README.md
│   ├── configuration/
│   │   ├── README.md
│   │   └── variables/
│   │       ├── README.md            # index of SDK-owned vars + core-var policy note
│   │       ├── infrastructure/      # 11 vars: INFRASTRUCTURE_SERVER_{HOST,PORT,PROTOCOL},
│   │       │   └── README.md        #   IS_SERVER, IS_SERVICE, IS_CONNECTED_TO_INFRASTRUCTURE,
│   │       │                        #   HAS_REMOTE_CONFIG, HAS_REMOTE_SERVICE_REPORT,
│   │       │                        #   REMOTE_CONFIG_{NAME,AUTO_LOAD},
│   │       │                        #   REMOTE_SERVICE_REPORT_NAME
│   │       ├── secrets/             # APP_ACCESS_TOKEN, APP_AUTH_CLEAR_KEY (+ VAULT_USE pointer)
│   │       │   └── README.md
│   │       └── core/                # NEW core vars the SDK surfaces/depends on:
│   │           └── README.md        #   *_HTTP_CLIENT_FALLBACK_ENABLED trio,
│   │                                #   HTTP_REQUESTS_RETRY_*, HTTP_RESPONSE_*_MAX_BODY_BYTES,
│   │                                #   EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS —
│   │                                #   documented as "owned by core, see core docs" with the
│   │                                #   SDK-relevant behavior noted (fallback handler, body caps)
│   └── conventions/                 # command-naming, result-statuses pointers adapted from core
├── testing/
│   ├── README.md                    # test layout, tag tiers, how to run profiles
│   └── guarantees-registry.md       # ADOPT core's guarantees-registry pattern (check-freshness.py
│                                    #   already has a scoped Status-enum check for this exact path)
└── templates/
    └── subsystem-page.md            # page template (exempt from freshness like core)
```

Per-env-var page format: copy core's `docs/reference/configuration/variables/<area>/<VAR>.md` page
shape (front-matter-free markdown: name, type, default, source citation `path:line`, effect, example).
Source of truth for SDK vars: `InfrastructureModuleBuilder` (11 vars) and the secrets loaders
(`APP_ACCESS_TOKEN`, `APP_AUTH_CLEAR_KEY`); frozen `docs/2.0.0/arguments/**` is the content seed but
pages must be re-verified against current code, not copied blindly.

`docs/core/` is intentionally absent — SDK has no core modules; `docs/api/interfaces.md` is a pointer
to core's `docs/api/interfaces/*` instead of duplicated content.

### 3.3 Documentation standards / templates / freshness

- Port `tools/docs/` (§4) first; it enforces: markdownlint, internal link check, mermaid syntax,
  freshness (`**Last verified:** <version> — <YYYY-MM-DD>` footer as last non-empty line on every
  `docs/**` page outside `docs/<digit>*/` and `docs/templates/`; warn 180d / fail 365d).
- `DOCUMENTATION_STANDARDS.md`: adapt core's — same footer rule, real-defaults-with-citations rule,
  Mermaid for diagrams, relative links, no deprecated stubs. Remove core-specific scope references.
- `templates/subsystem-page.md`: adapt core's template to SDK component vocabulary.
- `MIGRATION_MAP.md`: SDK-scoped — map frozen `docs/2.0.0/` areas to evergreen areas and note the
  core `interfaces.*` subpackage migration for consumers (pairs with the import-migration work in
  other sections).
- Freshness applies only to NEW evergreen pages; `docs/2.0.0/**` and `docs/templates/**` exempt —
  confirmed by `check-freshness.py` header (frozen = first path segment after `docs/` starts with a
  digit; SDK's frozen dir `2.0.0` matches).

## 4. `tools/docs/` port + `.markdownlint-cli2.jsonc`

Tracked files to port from `core/tools/docs/` (verified via `git ls-files`):

- `check-docs.sh` — 4-stage gate; change header comment repo name; `ROOT` resolution already
  repo-relative (`../..`), works unchanged in SDK.
- `list-md-files.sh` — emits tracked+untracked non-ignored `.md`, excludes `orch/`; works unchanged
  (SDK has no `orch/`; `plan/` excluded via `.gitignore` once §1.2 lands — ORDERING: `.gitignore`
  `plan/` entry must land before or with this step or plan markdown files get linted).
- `check-links.py`, `check-mermaid.mjs`, `check-freshness.py`, `puppeteer-config.json` — port
  verbatim except header comments naming `DP-3510/core` → SDK. `check-freshness.py`'s
  guarantees-registry check is scoped to `docs/testing/guarantees-registry.md` — it activates only
  when that file exists (§3.2 includes it).
- `package.json` — rename `name`/`description` to SDK; keep pinned devDeps `markdownlint-cli2@0.24.2`,
  `@mermaid-js/mermaid-cli@12.2.0`; keep `"check": "./check-docs.sh"` script.
- `package-lock.json` — MUST be regenerated for the SDK (`cd tools/docs && npm install` after
  adapting package.json), never copied from core (name field differs).
- `README.md` — adapt repo name.

`.markdownlint-cli2.jsonc` at repo root: port core's config; REQUIRED adaptations:

- Header comment repo name.
- `overrides`: keep the `docs/2.0.0/**` frozen-tree relaxations (same path in SDK) and
  `docs/templates/**`. DROP core-specific file overrides that have no SDK counterpart
  (`docs/core/http-clients.md`, `docs/api/components/ProcessingResult.md` — unless an SDK page with
  the same defect is created, in which case add an SDK-scoped override with justification).
- Global relaxations (MD013/MD014/MD024-siblings/MD033/MD038/MD041/MD060) copy verbatim — they encode
  house style.

Frozen-tree fallback (explicit, not assumed): SDK's `docs/2.0.0/**` content differs from core's, so
do NOT assume it passes with only the block relaxations. Procedure for `docs-tooling`: port the config,
run `npm ci --prefix tools/docs && bash tools/docs/check-docs.sh` once, and if frozen (or any
pre-existing) files fail markdownlint/link/mermaid checks, resolve by adding justified SDK-scoped
`overrides` entries in `.markdownlint-cli2.jsonc` — each override commented with the reason, matching
how core handled its own corpus — NEVER by editing frozen `docs/2.0.0/**` content. Recommend running
the one-shot check during planning/early implementation to size the override set before the step's
acceptance gate.

Lint blast radius — applies repo-wide, not just `docs/`: `list-md-files.sh` emits EVERY committable
`.md` (tracked + untracked non-ignored) and `check-docs.sh` lints all of them with markdownlint,
internal-link check, and mermaid. Freshness (`Last verified` footer) is scoped to `docs/**` only.
CONVENTION for every step in this section and the consolidated machine: any `.md` file a step adds
or edits — root files (`AGENTS.md`, `STYLE_GUIDE.md`, `README.md`, `RELEASING.md`,
`CONTRIBUTING.md`, `SECURITY.md`, `CHANGELOG.md`), `expl/**/*.md`, and all `docs/**` pages — must be
markdownlint-clean (house style: the global relaxations apply; per-area overrides only with recorded
justification) and have resolving relative links once the gate exists. Steps landing BEFORE
`docs-tooling` in wave order (`repo-root-parity`, `expl-*`) cannot run the gate locally; they must
write to the same standards proactively (4-space/markdown conventions, no trailing whitespace, valid
relative links, fenced mermaid blocks only where syntax is verifiable) and the `docs-tooling`
acceptance re-verifies the whole tree. `expl/**/*.md` files have no freshness-footer requirement
(outside `docs/`).

Node tooling requirement: Node 22 in CI; `npm ci --prefix tools/docs` needs `package-lock.json`
committed; mermaid-cli pulls puppeteer/Chrome — `puppeteer-config.json` `--no-sandbox` flags already
handle CI containers.

## 5. `expl/` parity

Core `expl/` = copy-and-adapt consumer examples + operator README. SDK `expl/` is currently a stub
README only. Target tree:

```text
expl/
├── README.md                        # rewrite: index of examples, .env.example policy
├── consumer-maven/                  # canonical compilable consumer
│   ├── pom.xml                      # depends on io.github.dp-3510:infra-plane-integration-sdk
│   │                                #   2.0.0-beta-01-SNAPSHOT + core SNAPSHOT
│   ├── src/main/java/consumer_example/
│   │   ├── Main.java                # boots L1AppStarter (or documents the L2 wiring contract)
│   │   └── SdkBootstrapExample.java # optional second example if Main stays minimal
│   └── src/test/java/consumer_example/
│       └── SdkBootstrapConsumerTest.java  # smoke test mirroring core's CoreBootstrapConsumerTest
├── environment/                     # .env.example templates (never real secrets)
│   ├── sdk-bootstrap.env.example         # 11 infrastructure vars + 2 secret placeholders
│   ├── infrastructure-http.env.example   # TRANSPORT VARIANT: INFRASTRUCTURE_SERVER_PROTOCOL=http,
│   │                                      #   TLS/mTLS vars unset — mirrors core's plain-http
│   │                                      #   scenario where SDK-relevant (protocol is an
│   │                                      #   InfrastructureModuleBuilder-parsed SDK var)
│   ├── vault-secrets.env.example         # vault-enabled variant (VAULT_USE + secret keys)
│   ├── vault-mtls.env.example            # VAULT + mTLS variant: NTW_VAULT_* keys + core
│   │                                      #   KEY_STORE/TRUST_STORE/mTLS_ENABLED vars —
│   │                                      #   mirrors core's vault-mtls scenario
│   ├── remote-config-report.env.example  # HAS_REMOTE_CONFIG/REPORT + names enabled
│   └── (file-logging.env.example — DEFERRED, see note below)
├── downstream/
│   ├── integration-expectations.md  # how an L2 service consumes the SDK (module keys
│   │                                #   "infrastructure-module", "infra-plane-adapter",
│   │                                #   "infra-plane-response-parser"; L1AppStarter contract)
│   ├── maven-dependency.example.xml # dependency fragment for consumers
│   └── l2-service-wiring.example.java # plain-Java wiring example (NO Spring — SDK has no
│                                    #   Spring integration; core's spring-import.example.java
│                                    #   does not transfer)
├── vault/
│   ├── vault-expectations.md        # vault KV shape the SDK's VaultSecretsEnvLoader expects
│   └── network-secret.example.json  # APP_ACCESS_TOKEN/APP_AUTH_CLEAR_KEY shape (placeholder values)
├── docker/
│   └── java-21-template-expectations.md  # pointer doc: consuming apps run inside the
│                                        #   docker-images java-21 template; SDK ships no image
├── remote-config/                   # SDK-domain examples core deliberately omits
│   └── README.md (+ env/snippet)    # REMOTE_CONFIG_NAME/AUTO_LOAD behavior
├── remote-report/                   # HAS_REMOTE_SERVICE_REPORT/REMOTE_SERVICE_REPORT_NAME
│   └── README.md (+ env/snippet)
└── access-policy/                   # infra-plane access-policy expectations
    └── README.md                    # what the SDK assumes about server-side permits
```

Rules carried over from core `expl/README.md`: examples are copy-and-adapt, `.example` files contain
placeholders only, never commit secrets/production data. Exact sub-file names inside
`remote-config/`, `remote-report/`, `access-policy/` are implementer-discretion within the listed
shape — keep them doc+env-snippet style, not new Maven modules, unless the consumer-maven example
already covers compilation.

Environment-template coverage rationale (core parity check): core ships `basic-bootstrap`,
`plain-http`, `file-logging`, `vault-mtls`. SDK mapping: `sdk-bootstrap` ≈ `basic-bootstrap`;
`infrastructure-http` ≈ `plain-http` (transport variant on the SDK-owned
`INFRASTRUCTURE_SERVER_PROTOCOL` var — SDK-relevant, included); `vault-secrets` + `vault-mtls` ≈
core's vault scenarios (vault gating is SDK-owned via `VaultSecretsEnvLoader`, included);
`file-logging` is DEFERRED — file logging is a core-runtime concern (`FILE_LOGGING_*` vars are
core-owned, not parsed by any SDK class), core already ships that template for its own consumers,
and the SDK's `sdk-bootstrap.env.example` comments can point consumers to core's file-logging
template. Recorded deferral, not an oversight.

## 6. Docker decision — KEEP THE STUB

Recommendation: **do not mirror core's `docker/java-21/` template.** Rationale:

- SDK is a library; it ships no container image. `docker/README.md` already states this correctly and
  points to the `docker-images` repository, which owns the real `java-21` template.
- Core's `docker/java-21/` is a *consuming-application* template for L0 core bootstraps; an SDK consumer
  is an L2 service whose image belongs to that service's repo or `docker-images`, not to the SDK.
- Duplicating the template would create a second ownership point that drifts from `docker-images`.
- Parity is preserved by adding `expl/docker/java-21-template-expectations.md` (pointer doc, mirroring
  core's `expl/docker/java-21-template-expectations.md` role) so consumers know where the runtime
  template lives.

`docker/README.md` stays as-is (verified accurate). No dockerfiles, no compose, no CI docker job.

## 7. Build/test engineering parity — `infra-plane-integration-sdk/pom.xml`

Current SDK pom already has: enforcer Java `[21,22)`/Maven `[3.8,)`, `-Xlint:all -Werror`,
`useModulePath=false` surefire, `Automatic-Module-Name`, JaCoCo 0.8.16 prepare-agent+report (default
formats only). Adopt from core `core/pom.xml`:

ADOPT:

- Property `<test.excluded.groups>slow,concurrency,integration</test.excluded.groups>` + surefire
  `<excludedGroups>${test.excluded.groups}</excludedGroups>` + four profiles `slow-tests`,
  `concurrency-tests`, `integration-tests`, `all-tests` that override the property (copy core's
  profile blocks verbatim — they are generic). Rationale: cheap scaffolding; SDK has no tagged tests
  today so default behavior is unchanged; documents the tier convention for `docs/testing/`.
- JaCoCo explicit `<formats>HTML, XML, CSV</configuration>` on the report execution (core lines
  ~260-268, "mat-05" comment — adapt comment, advisory only, no thresholds per core decision D21).
- `security-scan` profile: `org.owasp:dependency-check-maven` `check` goal, `failBuildOnCVSS=7`,
  skip tests note (copy core's profile block ~lines 668-700, adapt comments). Needed by CI OWASP lane.
- `release` profile: `maven-source-plugin` jar-no-fork + `maven-javadoc-plugin` jar +
  `maven-gpg-plugin` sign (copy core's ~lines 385-440). Publication stays manual per RELEASING.md —
  the profile only prepares artifacts when a maintainer runs it.
- `central-publishing-maven-plugin` (core ~line 356) — copy configuration block; it is Central-portal
  metadata/publishing config, inert until credentials exist.
- CycloneDX SBOM: `org.cyclonedx:cyclonedx-maven-plugin` makeAggregateBom at package phase (core
  ~lines 365-380) — copy version/config.

DEFER (documented decisions, not steps):

- **japicmp**: core's `japicmp-baseline.sh` + `japicmp-maven-plugin` compare against `HEAD~1` until
  release tags exist. For a pre-release SDK SNAPSHOT this yields intra-snapshot noise and the plugin
  block references `core-*.jar` names that need adapting anyway. DECISION: defer japicmp until the
  first published `2.0.0-beta-01` tag exists; record in RELEASING.md version-decision section and
  PLAN open questions for maintainer confirmation.
- **JMH** (`src/jmh`, `-Pbenchmarks`): no benchmark-worthy hot path identified in a 24-class SDK;
  `InfraPlaneAdapter`/`HttpClientsFallbackHandler` are I/O-bound request paths. DEFER — revisit if a
  concrete hot surface appears.
- **JCStress** (`-Pjcstress`): SDK's only shared state is core's `ModuleManager` (core's own jcstress
  suite covers it); SDK classes are stateless-ish adapters/builders. DEFER.
- **PIT mutation** (`-Pmutation`): premature pre-release; 14-test suite too small for meaningful
  mutation signal. DEFER.
- **Fault-injection harness**: core has `src/test/.../fault/`; SDK has no fault surface worth it.
  DEFER.
- Tag-tier TESTS themselves: profiles land now; actual `@Tag("slow"|"concurrency"|"integration")`
  usage deferred until such tests exist (none do).

Test organization: keep the 14 flat test classes as-is this wave (package mirroring is a core
convention "as the suite grows" — 14 files don't justify churn); document the mirror convention in
`docs/testing/README.md`. Adopt `ModuleManager.resetForTests()` in SDK tests — that belongs to the
test-parity step owned by the tests section, noted here as a dependency for `docs/testing` accuracy.

## 8. Minimal step candidates

Steps use the required schema. `stage` values: implementation | tests | docs | expl. Independent
steps have disjoint `touches`. NOTE: `sections/step-decomposition.md` is the canonical consolidated
machine — step ids and `depends_on` edges there win on any divergence; this section's blocks mirror
it (post-split docs ids: `docs-api-components`, `docs-operations`, `docs-reference-vars`,
`docs-testing-development`).

### Step repo-root-parity — Root files: AGENTS.md, .gitignore, dependabot, STYLE_GUIDE
- id: repo-root-parity
- stage: implementation
- title: Port core root governance files with SDK adaptation
- goal: SDK root matches core's governance surface (AGENTS.md, gitignore coverage, dependabot fix,
  SDK-adapted style guide)
- depends_on: []
- touches: [AGENTS.md, .gitignore, .github/dependabot.yml, STYLE_GUIDE.md]
- inputs: [research/core-repo-template.md §2.1/§2.7, research/sdk-current-state.md §2.5, core/AGENTS.md,
  core/.gitignore, SDK STYLE_GUIDE.md, SDK .github/dependabot.yml]
- outputs: [new AGENTS.md, updated .gitignore, fixed dependabot.yml, rewritten STYLE_GUIDE.md]
- acceptance:
  - `grep -n 'directory' .github/dependabot.yml` shows `/infra-plane-integration-sdk` for maven
  - `.gitignore` contains `**/target/`, `.env`, `*.env`, `plan/`, `node_modules/`, `__pycache__/`, `.m2/`
  - STYLE_GUIDE.md contains no `mvn -f core/pom.xml` and its import-section bullets describe SDK
    semantics (`// core` = core imports, `// own` = infra_plane_integration_sdk imports)
  - new/edited `.md` files (AGENTS.md, STYLE_GUIDE.md) are written markdownlint-clean per §4
    convention — the gate does not exist yet at this step, so house style is applied proactively
    and re-verified by docs-tooling
  - `git status --short` shows only intended files
- size: one concern (root governance files)

### Step ci-verify-parity — CI triggers, permissions, whitespace gate
- id: ci-verify-parity
- stage: implementation
- title: Bring ci.yml verify job to core trigger/gate parity (dev branch, whitespace check)
- goal: CI runs on dev pushes/PRs and enforces patch whitespace while keeping the core-install prelude
- depends_on: []
- touches: [.github/workflows/ci.yml]
- inputs: [core/.github/workflows/ci.yml, SDK .github/workflows/ci.yml]
- outputs: [updated ci.yml verify job + triggers + permissions; docs/vuln jobs added by later steps
  OR placeholders removed — see note]
- acceptance:
  - `grep -n 'branches' .github/workflows/ci.yml` shows `[main, dev]` for push and pull_request
  - file contains `permissions: contents: read`, the "Check patch whitespace" step with
    `git diff --check`, `fetch-depth: 0`, and the core checkout/install steps unchanged
  - NOTE for implementer: either land the full workflow here with docs/vuln jobs included (then
    depends_on docs-tooling + build-quality-profiles) or land triggers/gate now and add jobs in
    ci-docs-vuln-jobs. Preferred: this step lands ONLY verify-job parity; jobs come later.
- size: one file, one concern

### Step docs-tooling — Port tools/docs gate + markdownlint config
- id: docs-tooling
- stage: implementation
- title: Port core documentation-check tooling and markdownlint configuration
- goal: `bash tools/docs/check-docs.sh` runs the 4-stage gate in the SDK repo
- depends_on: [repo-root-parity]
- touches: [tools/docs/**, .markdownlint-cli2.jsonc, package-lock inputs]
- inputs: [core/tools/docs/* (9 tracked files incl. README.md), core/.markdownlint-cli2.jsonc,
  §4 of this section]
- outputs: [tools/docs/{check-docs.sh,list-md-files.sh,check-links.py,check-mermaid.mjs,
  check-freshness.py,puppeteer-config.json,package.json,package-lock.json,README.md},
  .markdownlint-cli2.jsonc]
- acceptance:
  - `npm ci --prefix tools/docs` succeeds (Node 22)
  - `bash tools/docs/check-docs.sh` exits 0 on the current tree. Frozen `docs/2.0.0/**` gets only the
    block relaxations first; if pre-existing files fail, add justified SDK-scoped `overrides` in
    `.markdownlint-cli2.jsonc` (commented per-override) — never edit frozen content (§4 fallback)
  - every `.md` file already in the tree (root files from repo-root-parity, expl docs if landed,
    docs/2.0.0/**) passes the gate — the check is repo-wide, not docs/-scoped
  - `git ls-files tools/docs` lists no node_modules
- size: one tooling directory + one config file

### Step ci-docs-vuln-jobs — Add docs and vulnerability-scan CI jobs
- id: ci-docs-vuln-jobs
- stage: implementation
- title: Add blocking docs job and Trivy/OWASP vulnerability-scan job to ci.yml
- goal: CI enforces docs checks and vulnerability scanning per core parity
- depends_on: [ci-verify-parity, docs-tooling, build-quality-profiles]
- touches: [.github/workflows/ci.yml]
- inputs: [core/.github/workflows/ci.yml jobs docs+vulnerability-scan, §2 of this section]
- outputs: [ci.yml with docs + vulnerability-scan jobs, weekly schedule, NVD_API_KEY gate,
  core-checkout/install prelude inside the OWASP lane]
- acceptance:
  - workflow YAML contains jobs `docs` (setup-node 22, `npm ci --prefix tools/docs`,
    `bash tools/docs/check-docs.sh`) and `vulnerability-scan` (trivy-action ungated, NVD gate,
    `-Psecurity-scan` OWASP lane on schedule/dispatch only)
  - the OWASP lane includes the SDK-specific core prelude: checkout `DP-3510/core` into
    `core-repo/` + `mvn -B -ntp -f core-repo/core/pom.xml clean install -DskipTests` + setup-java,
    all gated by `steps.nvd-key.outputs.available == 'true' && (github.event_name == 'schedule' ||
    github.event_name == 'workflow_dispatch')` — REQUIRED because core `2.0.0-beta-01-SNAPSHOT` is
    unpublished and dependency-check cannot resolve it otherwise
  - schedule cron `'0 5 * * 1'` present; verify/docs jobs carry `if: github.event_name != 'schedule'`
- size: one file, one concern

### Step build-quality-profiles — Test tiers, JaCoCo formats, security-scan profile
- id: build-quality-profiles
- stage: implementation
- title: Add test-tier properties/profiles, JaCoCo formats, OWASP security-scan profile to pom
- goal: SDK pom gains core's opt-in quality profiles without changing default build behavior
- depends_on: []
- touches: [infra-plane-integration-sdk/pom.xml]
- inputs: [core/core/pom.xml properties/surefire/jacoco/security-scan blocks, §7 of this section]
- outputs: [pom.xml with test.excluded.groups, 4 tier profiles, jacoco formats, security-scan profile]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` still passes unchanged
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml help:effective-pom | grep -c excludedGroups` > 0
    (or inspect pom directly for `<excludedGroups>${test.excluded.groups}</excludedGroups>`)
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml verify -Psecurity-scan
    -Dmaven.test.skip=true` resolves the dependency-check plugin (may be slow; NVD key not required
    for plugin resolution — if it requires NVD_API_KEY, acceptance is pom inspection + CI lane)
- size: one file, one concern

### Step build-release-engineering — Release profile, central publishing, CycloneDX
- id: build-release-engineering
- stage: implementation
- title: Add release profile, central-publishing plugin, CycloneDX SBOM to pom
- goal: SDK pom mirrors core's release-readiness engineering (inert until maintainer publishes)
- depends_on: [build-quality-profiles]
- touches: [infra-plane-integration-sdk/pom.xml]
- inputs: [core/core/pom.xml release/central-publishing/cyclonedx blocks, §7 of this section]
- outputs: [pom.xml with release profile, central-publishing-maven-plugin, cyclonedx-maven-plugin]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` passes; CycloneDX SBOM generated
    under `infra-plane-integration-sdk/target/` (check `bom.json`/`.cdx.json` artifact)
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify -Prelease -DskipTests` is NOT run
    (GPG would fail without keys) — acceptance is pom inspection + default verify green
  - no japicmp plugin/block added (deferred — see §7)
- size: one file, one concern

### Step expl-consumer-maven — Runnable consumer example
- id: expl-consumer-maven
- stage: expl
- title: Create expl/consumer-maven compilable consumer of the SDK
- goal: consumers have a copy-and-adapt Maven example that boots the SDK L1 layer
- depends_on: [ca-07, expl-environment-templates, expl-downstream-vault, expl-sdk-domain]
  (`ca-07` proves the migrated SDK builds before the example compiles against it; the expl deps
  ensure the README index covers every example directory)
- touches: [expl/consumer-maven/**, expl/README.md]
- inputs: [core/expl/consumer-maven/* shape, SDK L1AppStarter/L1ModuleBuilderController contracts,
  §5 of this section]
- outputs: [expl/consumer-maven/pom.xml, Main.java, consumer test, expl/README.md index update]
- acceptance:
  - install the migrated SDK first: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml install
    -DskipTests` (core SNAPSHOT already installed by ca-01), then
    `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify` compiles and tests pass
  - example uses only public SDK API + documented module keys; no secrets committed
  - `expl/README.md` and any `.md` under `expl/consumer-maven/` are markdownlint-clean per §4
    convention (gate lands later via docs-tooling; applied proactively)
  - note: no root aggregator pom exists, so CI never builds `expl/consumer-maven` — local
    `final-gate` is its only automated verification (same shape as core)
- size: one example module

### Step expl-environment-templates — Environment .example templates
- id: expl-environment-templates
- stage: expl
- title: Create expl/environment .env.example templates for SDK boot scenarios
- goal: operators have placeholder templates for bootstrap, vault, and remote-config/report modes
- depends_on: []
- touches: [expl/environment/**]
- inputs: [docs/2.0.0/arguments/** (seed content), InfrastructureModuleBuilder env parsing,
  core/expl/environment/*.env.example format]
- outputs: [expl/environment/sdk-bootstrap.env.example, infrastructure-http.env.example,
  vault-secrets.env.example, vault-mtls.env.example, remote-config-report.env.example]
  (file-logging.env.example explicitly deferred — §5 rationale: core-runtime concern)
- acceptance:
  - every SDK-owned env var (11 infrastructure + APP_ACCESS_TOKEN + APP_AUTH_CLEAR_KEY) appears in
    the appropriate template with placeholder values only
  - transport/vault variants mirror core's plain-http/vault-mtls scenario coverage where
    SDK-relevant: `infrastructure-http` sets `INFRASTRUCTURE_SERVER_PROTOCOL=http` with TLS vars
    unset; `vault-mtls` combines `VAULT_USE` + `NTW_VAULT_*` keys + core mTLS vars
    (`KEY_STORE_*`/`TRUST_STORE_*`/`mTLS_ENABLED`)
  - `grep -riE 'password|token|secret' expl/environment` shows only placeholder text
  - all `.md`/template-adjacent markdown stays lint-clean per §4 convention (no freshness footer —
    expl/ is outside docs/)
- size: one directory of templates

### Step expl-downstream-vault — Downstream integration + vault expectations + docker pointer
- id: expl-downstream-vault
- stage: expl
- title: Create expl/downstream and expl/vault expectation docs plus docker pointer
- goal: consumers understand L2 wiring, vault secret shape, and where container templates live
- depends_on: []
- touches: [expl/downstream/**, expl/vault/**, expl/docker/**]
- inputs: [core/expl/downstream/* + expl/vault/* + expl/docker/* shapes, SDK module keys and
  VaultSecretsEnvLoader contract, §5 of this section]
- outputs: [integration-expectations.md, maven-dependency.example.xml,
  l2-service-wiring.example.java, vault-expectations.md, network-secret.example.json,
  java-21-template-expectations.md]
- acceptance:
  - maven-dependency.example.xml artifactId/version match the pom (`infra-plane-integration-sdk`
    `2.0.0-beta-01-SNAPSHOT`)
  - l2-service-wiring example compiles conceptually against public API (review-verified; not part of
    consumer-maven build unless implementer chooses to include it there)
  - docker pointer doc references `docker-images` repo, does not duplicate a template
  - all `.md` outputs (integration-expectations.md, vault-expectations.md,
    java-21-template-expectations.md) are markdownlint-clean with resolving relative links per §4
    convention — gate lands later via docs-tooling; applied proactively
- size: one docs concern across three small directories

### Step expl-sdk-domain — SDK-specific remote-config/report/access-policy examples
- id: expl-sdk-domain
- stage: expl
- title: Document SDK-domain examples core deliberately omits
- goal: remote-config, remote-report, and infra-plane access-policy usage is exemplified
- depends_on: [expl-environment-templates]
- touches: [expl/remote-config/**, expl/remote-report/**, expl/access-policy/**]
- inputs: [docs/2.0.0/usage/* + arguments/infrastructure/* seed content, InfraPlaneAdapter remote
  methods, §5 of this section]
- outputs: [README/env-snippet docs in expl/remote-config, expl/remote-report, expl/access-policy]
- acceptance:
  - each directory explains the trigger env vars and links its expl/environment template
  - content verified against actual `InfraPlaneAdapter`/`InfrastructureModule` behavior — no
    invented endpoints
- size: one concern (three small doc dirs)

### Step docs-evergreen-skeleton — Evergreen docs tree skeleton + standards
- id: docs-evergreen-skeleton
- stage: docs
- title: Create evergreen docs/ skeleton, index, standards, templates, area READMEs
- goal: docs/ evergreen tree exists with standards enforced by the ported freshness lint
- depends_on: [docs-tooling]
- touches: [docs/README.md, docs/DOCUMENTATION_STANDARDS.md, docs/MIGRATION_MAP.md,
  docs/templates/subsystem-page.md, docs/{architecture,guides,api,operations,reference,testing,
  development}/README.md]
- inputs: [core/docs/README.md, DOCUMENTATION_STANDARDS.md, MIGRATION_MAP.md, templates/subsystem-page.md
  as format references, §3.2 tree of this section]
- outputs: [skeleton files listed in touches]
- acceptance:
  - `bash tools/docs/check-docs.sh` exits 0 (every new page carries a valid `**Last verified:**`
    footer; links resolve)
  - docs/2.0.0/** untouched (`git status` shows no modifications under it)
- size: one docs skeleton concern

### Step docs-guides — Guides area content
- id: docs-guides
- stage: docs
- title: Write guides: getting-started, configuration, integration (remote-config/report/access-policy)
- goal: consumers can go from zero to a booted SDK and understand remote features
- depends_on: [docs-evergreen-skeleton, expl-consumer-maven, expl-sdk-domain]
  (inputs consume expl/consumer-maven and expl-sdk-domain outputs — the example module and the
  remote-config/report/access-policy docs must exist before the guides link them)
- touches: [docs/guides/**]
- inputs: [docs/2.0.0/getting-started.md + usage/* as content seed, expl/consumer-maven outputs,
  expl-sdk-domain outputs]
- outputs: [getting-started.md, configuration.md, integration/README.md (+ subpages as needed)]
- acceptance:
  - `bash tools/docs/check-docs.sh` exits 0
  - integration guide documents remote-config, remote-report, access-policy with env vars matching
    reference/variables names
- size: one docs area

### Step docs-api-components — API components area
- id: docs-api-components
- stage: docs
- title: Write api/components pages and api/interfaces pointer page
- goal: SDK public surface is documented in evergreen docs, including the `ClientsModule`
  precondition for programmatic adapter use
- depends_on: [docs-evergreen-skeleton]
- touches: [docs/api/**]
- inputs: [docs/2.0.0/components/*.md as seed, SDK src/main classes,
  core-adoption §2.5 advisory (`InfraPlaneAdapter`/`InfrastructureSecretsLoader` HTTP path requires
  a registered `ClientsModule`; post-ca-05 it also honors the module's `*_FALLBACK_ENABLED` flags —
  document flag-honoring only if ca-05 was not descoped, check STATUS.md)]
- outputs: [api/README.md, api/components/*.md, api/interfaces.md pointer page to core's
  docs/api/interfaces/*]
- acceptance:
  - every public class in `infra-plane-integration-sdk/src/main/java` has a components page or is
    covered by a group page
  - the infra-plane-adapter components page records the `ClientsModule`-registered precondition and,
    conditionally, the flag-honoring behavior
  - `bash tools/docs/check-docs.sh` exits 0
- size: one docs area

### Step docs-operations — Operations area
- id: docs-operations
- stage: docs
- title: Write operations pages (terminal, known-issues, platform-support)
- goal: operator surface is documented in evergreen docs
- depends_on: [docs-evergreen-skeleton]
- touches: [docs/operations/**]
- inputs: [docs/2.0.0/terminal/README.md + known-issues.md as seed, SDK command classes,
  research/core-main-changes.md §2.5-2.6 (new core commands, OOM degraded mode, async file logging
  runtime caveat)]
- outputs: [operations/{README,terminal,known-issues,platform-support}.md]
- acceptance:
  - operations/terminal.md documents `$ infra-stats`, `$ ld-infr-sec`, `$ help`/`$ all-stats`
    replacement, and notes new core commands (`$ exe-stats`, `$ gc`, `$ env*`, etc.) come from core
  - known-issues.md covers OOM degraded-mode behavior and the async-file-logging hard-kill tail-loss
    caveat (core runtime note)
  - `bash tools/docs/check-docs.sh` exits 0
- size: one docs area

### Step docs-reference-vars — Reference variables area
- id: docs-reference-vars
- stage: docs
- title: Write reference/configuration/variables per-env-var pages and conventions
- goal: every SDK env var has an evergreen reference page; core-owned vars are pointer-documented
- depends_on: [docs-evergreen-skeleton]
- touches: [docs/reference/**]
- inputs: [docs/2.0.0/arguments/** seed, InfrastructureModuleBuilder + secrets loaders source,
  core/docs/reference/configuration/variables/* page format, core new env vars list from
  research/core-main-changes.md §2.6]
- outputs: [reference/README.md, reference/configuration/**,
  reference/configuration/variables/{infrastructure,secrets,core}/** pages + README indexes,
  reference/conventions/*]
- acceptance:
  - one page per SDK-owned var (13 total: 11 infrastructure + APP_ACCESS_TOKEN + APP_AUTH_CLEAR_KEY);
    each cites its parsing source (`InfrastructureModuleBuilder`/`VaultSecretsEnvLoader`/
    `InfrastructureSecretsEnvLoader`)
  - `reference/configuration/variables/core/` documents the new core vars SDK consumers will see
    (HTTP_*_FALLBACK_ENABLED trio, HTTP_REQUESTS_RETRY_*, HTTP_RESPONSE_*_MAX_BODY_BYTES,
    EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS) as core-owned pointers
  - `bash tools/docs/check-docs.sh` exits 0
- size: one docs area

### Step docs-testing-development — Testing and development areas
- id: docs-testing-development
- stage: docs
- title: Write testing and development areas (test layout/tiers, guarantees registry, onboarding/
  versioning/maintenance)
- goal: test conventions and maintainer workflows are documented; guarantees registry feeds the
  freshness lint's Status-enum check
- depends_on: [docs-evergreen-skeleton]
- touches: [docs/testing/**, docs/development/**]
- inputs: [core/docs/testing/* + core/docs/development/* formats, SDK pom.xml test-tier profiles
  (from build-quality-profiles), ca-04 resetForTests() adoption,
  docs/testing/guarantees-registry.md Status-enum contract in check-freshness.py]
- outputs: [testing/{README,guarantees-registry}.md,
  development/{README,onboarding,versioning,maintenance}.md]
- acceptance:
  - testing/README.md documents the flat-package convention, the four tier profiles, and the
    mirror-as-suite-grows rule
  - testing/guarantees-registry.md uses the covered/partial/documented-limitation Status enum
    (check-freshness.py validates it)
  - `bash tools/docs/check-docs.sh` exits 0
- size: one docs area

### Step docs-root-polish — README/RELEASING/CONTRIBUTING/CHANGELOG final alignment
- id: docs-root-polish
- stage: docs
- title: Align root README, RELEASING, CONTRIBUTING, SECURITY, CHANGELOG with new structure
- goal: root docs point at evergreen tree, expl/, and new build commands; changelog records parity wave
- depends_on: [docs-guides, docs-api-components, docs-operations, docs-reference-vars,
  docs-testing-development, expl-consumer-maven, build-release-engineering]
  (canonical ids per step-decomposition.md — the pre-split `docs-api-operations` /
  `docs-reference-testing-development` candidates were superseded by the four split steps)
- touches: [README.md, RELEASING.md, CONTRIBUTING.md, SECURITY.md, CHANGELOG.md, docs/README.md]
- inputs: [§1.5/§1.6/§1.7 of this section, core/README.md + RELEASING.md as format refs,
  completed docs/** area outputs]
- outputs: [updated root markdown files; reconciled docs/README.md evergreen index]
- acceptance:
  - README build command is `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` (or
    documents `cd infra-plane-integration-sdk` equivalently — pick ONE canonical form, prefer `-f`)
  - README docs index links docs/README.md evergreen index and keeps frozen docs/2.0.0 link
  - docs/README.md no longer lists completed areas as "planned"; it links the real evergreen pages
    produced by the docs content steps
  - RELEASING.md contains the §1.7 section skeleton incl. japicmp deferral note
  - CHANGELOG `[2.0.0-beta-01-SNAPSHOT] - Unreleased` gains parity-wave entries (docs tree, CI,
    tooling, expl) under Added/Changed
  - `bash tools/docs/check-docs.sh` exits 0 (root .md files are linted too)
- size: one docs-polish concern

## 9. Verification commands (exact, discovered)

Prerequisite once per machine: core SNAPSHOT installed —
`mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests`
(or in CI the workflow checks out `DP-3510/core` to `core-repo/` and runs
`mvn -B -ntp -f core-repo/core/pom.xml clean install -DskipTests`).

From SDK repo root (`/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk`):

- Default build+test: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify`
- Whitespace gate (CI parity): `git diff --check` and `git diff --check "$base...HEAD"`
- Docs toolchain install: `npm ci --prefix tools/docs` (Node 22; first-time local regen:
  `cd tools/docs && npm install` to produce package-lock.json)
- Docs gate: `bash tools/docs/check-docs.sh` (markdownlint → check-links.py → check-mermaid.mjs →
  check-freshness.py; requires python3)
- Consumer example: `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify`
- Security scan (opt-in): `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml verify -Psecurity-scan
  -Dmaven.test.skip=true` (needs `NVD_API_KEY` env for dependency-check-maven 13.x — CI gates on the
  secret; local run may fail without it, pom inspection is the fallback acceptance)
- Test tiers (once profiles land): `-Pslow-tests`, `-Pconcurrency-tests`, `-Pintegration-tests`,
  `-Pall-tests` appended to verify
- NOT run: `-Prelease` (GPG signing keys absent), japicmp (deferred), benchmarks/jcstress/mutation
  (deferred)

## 10. Risks and open questions

Risks:

- `plan/` gitignore decision: core ignores `plan/`; if the orchestrator wants plan artifacts visible
  in the repo/PR, `.gitignore` must NOT get the `plan/` entry and `list-md-files.sh` will lint
  plan/*.md — markdownlint must then pass on plan files or they need exemption. Default: follow core
  (gitignore plan/), flag for orchestrator.
- `tools/docs` freshness lint will FAIL on any new evergreen `docs/**` page missing the footer —
  every docs step must budget footer authoring. Frozen `docs/2.0.0/` is exempt from FOOTER rules
  only; markdownlint/link/mermaid still lint it — pre-existing violations there are resolved via
  justified `.markdownlint-cli2.jsonc` overrides per the §4 fallback, never by editing frozen content.
- Lint blast radius is repo-wide: once `docs-tooling` lands, `check-docs.sh` lints every committable
  `.md` including root files and `expl/**` written by earlier-wave steps. Those steps carry proactive
  lint-clean acceptance notes (§4 convention); `docs-tooling` acceptance re-verifies the whole tree.
- mermaid-cli/puppeteer needs Chrome download on first `npm ci` — CI handles it; local implementers
  need network + Node 22.
- OWASP `-Psecurity-scan` lane needs BOTH `NVD_API_KEY` and the core SNAPSHOT prelude (unpublished
  `2.0.0-beta-01-SNAPSHOT`); CI gates both per §2 — without the prelude the scheduled run fails
  dependency resolution. Local verify must skip the profile.
- RESOLVED (PLAN.md D3): no `ref:` pin needed on the core checkout. Publication is a single push to
  `origin/dev`, so intermediate commits never trigger CI individually; the final tree contains the
  `interfaces.*` import migration before CI first runs on `dev`. Keep the existing core checkout
  (default branch = `main` = `1121ceb`, the correct target). `ci-verify-parity` is therefore marked
  independent of the ca-chain; this section's CI steps need no ordering constraint vs. the
  compile-fix steps.
- `check-freshness.py` guarantees-registry check targets `docs/testing/guarantees-registry.md` —
  adopted in docs-reference step; if that file is dropped, the check is inert (safe either way).

Open questions:

- Should dependabot gain an `npm` ecosystem entry for `tools/docs`? Core does not have one — default
  NO (mirror core); maintainer may add later.
- japicmp adoption timing — deferred to first release tag; maintainer confirmation requested.
- JMH/jcstress/PIT — deferred with rationale; revisit only on concrete hot/race/mutation surface.
- Package-mirroring of the 14 flat test classes — deferred until suite grows; documented convention.
- Whether `expl/` sub-examples (remote-config etc.) warrant compilable code or stay doc+env snippets —
  default: doc+env unless trivially compilable inside consumer-maven.
- Version/changelog: parity wave entries go under existing `[2.0.0-beta-01-SNAPSHOT] - Unreleased`;
  no version bump this wave (matches PLAN open question — recommend no bump).

Explicit non-goals for this section:

- No production source changes (imports, API adoption) — other sections own those.
- No edits to `docs/2.0.0/**` content.
- No docker image/template duplication; `docker/` stays a pointer stub.
- No commits/pushes; publication stays on `dev` per PLAN.md.
- No adoption of core's `docs/core/` module pages, core's 114 env-var corpus, core's spring-import
  example, or core-specific test harnesses without the deferral rationale above.
