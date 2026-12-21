# Section: repository parity (CI, build config, docs, expl, root files)

Initiative: `core-main-resync` — scope owned by this section: repository-level parity of
`infra-plane-integration-sdk` (dev @ `f66a1a4`) with core `origin/main` (resolved at
execution time via `git -C /home/main/Projects/Repositories/own/sdks/core rev-parse
origin/main`, currently `d868a9b`; the `ca-01` step re-verifies `git diff origin/main dev`
is empty before building — mirror of `PLAN.md`/`ca-01` wording): CI workflow,
Maven build config, evergreen docs, `expl/` examples, and root files. Source-code adoption
(`HttpClientsFallbackHandler` OVERRIDE handling, preferred-client migration, test-file moves) is
owned by the core-adoption track; this section consumes its landed state where noted and records
only pom-profile/build-infra parity itself.

Evidence base: `research/core-repo-template-delta.md`, `research/sdk-impact-and-layout.md` §2.4-2.7,
`research/core-delta.md` §2.2/§2.4, prior parity record `plan/core-main-parity/PLAN.md` and
`plan/core-main-parity/sections/repo-parity.md` (§6 deferrals, §7 pom parity, §8 steps), plus
direct reads of SDK `.github/workflows/ci.yml`, `infra-plane-integration-sdk/pom.xml`,
`SECURITY.md`, `README.md`, `CHANGELOG.md`, `docs/**`, `expl/**`, `tools/docs/`, and core
`.github/workflows/ci.yml`, `core/pom.xml`, `core/japicmp-baseline.sh`, `SECURITY.md`,
`expl/README.md`, `expl/environment/*.env.example`,
`docs/reference/configuration/variables/{clients,root-protection,debugging,file-logging}/`,
`docs/api/interfaces/security.md`.

## 1. Confirmed delta and per-item decisions

### 1.1 CI — pin all floating `uses:` to core's commit SHAs

Core `.github/workflows/ci.yml` pins every action to a full commit SHA with a `# vX` comment
(commit `bda30ae`-era change). The SDK workflow is structurally identical but still uses floating
tags.

**Correction to the assignment count:** the SDK file has **10** `uses:` sites, not 9 — five
`actions/checkout` sites (SDK checkout in `verify`, docs-job checkout, vulnerability-scan checkout,
plus the two SDK-specific `DP-3510/core` checkouts at lines 49 and 163), two `setup-java`, one
`setup-node`, one `upload-artifact`, one `trivy-action`. Research §2.1 listed 10 line numbers.

Pin map (identical SHAs to core — same action versions, so zero behavior change):

| SDK `ci.yml` line(s) | Action | Pinned ref (from core `ci.yml`) |
|---|---|---|
| 26, 49, 82, 110, 163 | `actions/checkout` | `11d5960a326750d5838078e36cf38b85af677262 # v4` |
| 55, 151 | `actions/setup-java` | `cf277c60eb25467037889841efdb72551f06f6c3 # v4` |
| 85 | `actions/setup-node` | `49933ea5288caeca8642d1e84afbd3f7d6820020 # v4` |
| 68 | `actions/upload-artifact` | `ea165f8d65b6e75b540449e92b4886f43607fa02 # v4` |
| 118 | `aquasecurity/trivy-action` | `ed142fd0673e97e23eac54620cfb913e5ce36c25 # v0.36.0` |

The two core-repo checkouts (lines 49, 163) use the same `actions/checkout` SHA — only the
`repository:`/`path:` inputs differ, which stay untouched. No other CI delta exists (triggers,
permissions, jobs, cron, NVD gate, core-install preludes already mirror core).

### 1.2 Pom — enforcer range, optional dep, japicmp

- **Enforcer:** `infra-plane-integration-sdk/pom.xml:115` `requireJavaVersion` `[21,22)` →
  `[21,)` to match `core/core/pom.xml:169` (core relaxed the upper bound in commit `2342a64`).
  `requireMavenVersion [3.8,)` already matches.
- **`spring-boot-starter-webmvc` optional dep — DECISION: DO NOT ADD.** Core declares it
  `<optional>true</optional>` (`core/core/pom.xml:102-106`) for core's own HTTP/Spring surfaces.
  Verified: zero `org.springframework` imports under `infra-plane-integration-sdk/src/main`
  (SDK HTTP goes through `java.net.http.HttpClient` + core's `NetworkRequestSenderModule`; JSON
  through Jackson 3 `tools.jackson`). Optional deps are non-transitive, so consumers get nothing
  from it either. Adding it would be dead weight and a false dependency signal.
- **japicmp — DECISION: DEFER (recommendation), flagged as maintainer open question.**
  Reasoning:
  - Prior parity (`core-main-parity` §7) already deferred japicmp until the first published tag;
    the stated rationale still holds — `japicmp-baseline.sh` compares against `HEAD~1`, which for
    the SDK's small multi-commit resync waves produces intra-snapshot noise, and the script/plugin
    block hardcodes `core-*.jar`/`core-baseline.jar` names and the `core/` module dir that need
    adapting (`infra-plane-integration-sdk-baseline.jar`, module dir
    `infra-plane-integration-sdk`).
  - Core's new strict mode (`JAPICMP_BASELINE_REQUIRED=1`, `JAPICMP_BASELINE_REF` override,
    `core/japicmp-baseline.sh:13-18,38-50`) exists for release branches; the SDK has no release
    branch/tag yet (`2.0.0-beta-01-SNAPSHOT`, RELEASING.md is manual-only).
  - japicmp is advisory-only in core (`breakBuild*` all `false`, `core/pom.xml:313-319`) — its
    value is a report, and a SNAPSHOT-to-SNAPSHOT report has low signal for a 24-class internal
    SDK.
  - Counter-consideration (why this is a user gate, not a silent defer): the SDK is a PUBLIC
  library consumed via Maven by sibling services, so API-compat reporting has real value once
  tags exist; adoption cost is a pom block + adapted script (~60 lines). If the maintainer wants
  parity-now, the adaptation is mechanical. **Recorded as open question OQ-rp-1; default plan
  assumes DEFER consistent with prior parity.**
- **Test-tier profiles:** already mirrored — pom `:52` `test.excluded.groups`
  `slow,concurrency,integration` + surefire `excludedGroups` + profiles `slow-tests`,
  `concurrency-tests`, `integration-tests`, `all-tests` at pom `:297-321`, matching core's
  `core/pom.xml:444-470` semantics. No change needed; verify-only.
- **Deferred build scaffolding (unchanged from prior parity, re-confirmed):** JMH `benchmarks`
  profile + `src/jmh`, JCStress `jcstress` profile + suite, PIT `mutation` profile, `fault/`
  test harness, `build-helper` extra test sourceSet, `docs/testing/` additions beyond what the
  tests track lands. Rationale stands: SDK is I/O-bound adapter code, 14 flat test classes, no
  lock-heavy shared state of its own (shared state is core's `ModuleManager`, covered by core's
  own jcstress suite). The `.gitignore` `jcstress-results-*.bin.gz` line stays absent — only
  relevant if jcstress is adopted.
- **Test package mirroring:** SDK's 14 test classes are flat in
  `io.github.dp3510.infra_plane_integration_sdk` while `src/main` has 15 sub-packages; core
  mirrors its main tree. **Owned by the core-adoption planner** (test-file moves under
  `src/test`); this section records the parity expectation only: if/when tests move, they move
  to packages mirroring `src/main` (`tools.clients`, `tools.infra_plane.main`,
  `loaders.env.secrets`, etc.), not a flat tree. No `fault/` harness at SDK scale — deferred
  explicitly (minimal version would be `StubHttpClient`/`ScriptedHttpClient` fakes for
  `HttpClientsFallbackHandler` tests; only warranted if fallback tests need scripted multi-client
  failure sequences the current hand-rolled fakes can't express — revisit if the OVERRIDE-adoption
  step adds such tests).

### 1.3 Docs — trust-all double opt-in sweep

Core changed trust-all semantics (`core-delta.md` §2.4, `core-repo-template-delta.md` §2.5):
`TrustEveryOneHttpClientBuilder` now refuses the build unless **both**
`BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true` **and** `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true`
(`core/.../TrustEveryOneHttpClientBuilder.java:29-35`, SECURITY refusal; core
`SECURITY.md:51-56`). For the SDK path a third flag still applies:
`TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true` gates fallback-chain participation in
`HttpClientsFallbackHandler`. Effective SDK requirement chain: OVERRIDE + BUILD (client exists)
→ FALLBACK_ENABLED (handler may select it).

**Coordination note:** whether `HttpClientsFallbackHandler` itself should consult
`TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` is a code-adoption decision (sdk-impact §2.2 flags it).
Docs wording must match whatever lands: if the client is never built without OVERRIDE, the
fallback handler cannot select it regardless of FALLBACK_ENABLED — the docs describe the env-var
chain, which is correct either way. Docs steps `depends_on` the adoption decision only for
wording precision; they can land describing the core-owned chain independently.

Files needing the correction (verified by grep — every non-frozen mention of the trust-all flags):

| File | Current state | Required change |
|---|---|---|
| `SECURITY.md:24-29` | Documents `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` + `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` only | Add `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true` as the second build-time opt-in; state all required flags |
| `docs/operations/known-issues.md:86-95` | "requires both `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true` and the matching fallback flag" | Update to the full chain (build double opt-in + fallback flag) |
| `docs/api/components/HttpClientsFallbackHandler.md` | Flag table + "opt-in only" wording; no OVERRIDE mention | Add OVERRIDE to the trust-all explanation (build-time gate is core's; SDK consumes the built client) |
| `docs/reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md` | "SDK relevance" describes fallback selection only | Add note that the client itself requires the core double opt-in (`BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` + `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`) before it can exist |
| `expl/vault/vault-expectations.md:58-62` | "opt-in only (`BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true`)" | Name the double opt-in |
| `expl/downstream/integration-expectations.md:140-143` | Lists `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` as the build flag | Add `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` |
| `docs/guides/integration/README.md:28` | "trust-all client is insecure and opt-in only" | Still accurate; optionally tighten to "double opt-in" — implementer discretion, low priority |
| `docs/api/components/InfraPlaneAdapter.md:92-95`, `docs/api/components/SecretLoaders.md`, `docs/guides/integration/secrets-and-vault.md`, `README.md:41` | Describe fallback order / "opt-in only" generically | Verify-only: wording stays accurate under the new chain; touch only if a stale flag count appears |
| `docs/2.0.0/**` | Frozen archive | **Never edit** (frozen-tree rule) |

### 1.4 Docs — new core-vars pointer pages

SDK `docs/reference/configuration/variables/core/` already has 11 pointer pages (+ the group
README) covering the fallback trio, retry delay/backoff/jitter/stages, both response body caps,
and the execution abandon timeout. New core vars from this delta, triaged by "does the SDK surface/consume it":

**Get pointer pages (3)** — SDK HTTP path (`InfraPlaneAdapter`, `InfrastructureSecretsLoader`)
is directly affected:

- `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md` — gates whether the insecure client the fallback
  handler may select can exist at all. Highest priority.
- `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS.md` — core retries only non-idempotent methods
  when this flag is `true`; under the default `false`, **POST** collapses to `maxAttempts=1`
  while PUT/GET/DELETE keep full retry (`core/.../tools/network/NetworkRequestSenderModule.java:319-331`
  `isIdempotentMethod` treats PUT as idempotent per RFC 9110 — **POST-only correction**,
  critic round). The SDK sends POST/PUT infra-plane writes (e.g. `replaceManyById` PUT keeps
  retries); operators must know only POST writes lose them by default.
- `HTTP_BODY_READER_POOL_SIZE.md` — bounded body-reader pool on the send path; same category
  as the already-documented `HTTP_RESPONSE_*_MAX_BODY_BYTES` caps.

**Index note only, no pages** — not surfaced by any SDK code path (verified: no SDK reference
to registry/security modules, file logging, or the core-events channel — sdk-impact §2.3/§2.4):

- `ROOT_PROTECTION_MODE`, `ROOT_PROTECTION_MAX_ACTIVE_TOKENS` — protect core's root registry;
  SDK never mutates `core-root` and module registration stays token-free under defaults.
- `DEBUGGING_MODULE_CORE_OUT_PUT`, `DEBUGGING_MODULE_CORE_EVENT_OUT_PUT` — core console/core-
  event toggles; SDK ships no console-config surface.
- `FILE_LOGGING_CORE_OUT_PUT`, `FILE_LOGGING_CORE_EVENT_OUT_PUT`,
  `FILE_LOGGING_CORE_EVENT_FILE_NAME` — file logging is a core-runtime concern; the SDK
  deliberately deferred `file-logging.env.example` in prior parity (§5 rationale stands).

Mechanics: add the 3 pages in the established pointer format (see existing
`TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md` for the template: Name/Type/Category/Default/
Purpose/SDK relevance/Canonical documentation/Related variables + `**Last verified:**` footer),
add 3 rows to the "HTTP retry and body caps" (or a new "trust-all build opt-in" grouping) table
in `docs/reference/configuration/variables/core/README.md`, add 3 rows to the core-owned table
in `docs/reference/configuration/variables/README.md`, and extend the "All other core variables"
policy sentence in both READMEs to explicitly name `ROOT_PROTECTION_*`,
`DEBUGGING_MODULE_CORE_*`, and `FILE_LOGGING_CORE_*` as documented-in-core-only (the current
wording already covers them implicitly via `DEBUGGING_MODULE_*`/"file logging" — make it
explicit so the new groups are unambiguous). Bump `**Last verified:**` footers on every touched
page (same date convention: `2.0.0-beta-01-SNAPSHOT — <date>`). **Recorded exemption:** the
existing sibling pointer pages (`CUSTOM_`/`DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED.md`) do not
get "Related variables" links to the new OVERRIDE page — index-table rows are the only
cross-references (pointer-page minimalism; critic round-2).

### 1.5 Docs — interfaces pointer

`docs/api/interfaces.md` lists contract groups used by `src/main` (lifecycle, environment,
progress, commands, logging) and a prose list of unused groups. **Verified:** SDK `src/main`
imports zero `io.github.dp3510.core.interfaces.security.*` types (no `LxModuleSecInt`,
`LxTokenInt`, `LxSecurityPolicyInt` usage — sdk-impact §2.3). The new `interfaces.security`
group therefore belongs in the **"does not use"** section, not the used-table: add `security`
to the unused-groups enumeration with a one-line note that token infrastructure and root
protection are core-internal for SDK purposes (defaults are open; the SDK never mints or
validates tokens). This satisfies the "interfaces.security row" requirement with factual
accuracy — adding it to the used-table would be a doc defect. If the adoption track later
makes the SDK implement `LxModuleSecInt` on its own modules, the row moves to the used-table
in the same commit.

### 1.6 expl/ parity

- `expl/environment/vault-mtls.env.example:87` sets `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=false`
  (the only SDK env template with the trust-all block). Core's own `vault-mtls.env.example:86`
  likewise sets only the BUILD flag — core did **not** add OVERRIDE to its templates. Parity
  decision: add `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=false` as an explicit commented-or-set
  line anyway — the SDK template is the operator-facing doc for the insecure path, and an
  explicit `false` documents the second gate where operators will look for it. (Deviation from
  core's template minimalism is justified: SDK consumers enable Vault fallback more often.)
- `expl/README.md` safety item 6 already says "insecure and opt-in only" — **identical wording
  to core `expl/README.md:27`**. Verify-only, no change.
- `expl/vault/vault-expectations.md` and `expl/downstream/integration-expectations.md` — see
  §1.3 trust-all sweep (wording updates ride the docs step or the expl step; recommend the
  expl step owns `expl/**` files to keep `touches` disjoint).

### 1.7 Root files — verify-only

- `AGENTS.md`: already Apache-2.0 worded (landed at `f66a1a4`); matches core's "PUBLIC under
  the Apache License, Version 2.0" convention. Verify-only.
- `LICENSE`/`NOTICE`: Apache-2.0 done. Verify-only.
- `README.md`: feature list already describes fallback order correctly; no trust-flag count to
  fix. Verify-only (footer/`Last verified` n/a — README is not under `docs/`).
- `CHANGELOG.md`: needs entries for this wave — see §3 step `rp-changelog`.
- `.gitignore`: no change (jcstress deferred → no `jcstress-results-*.bin.gz` line).
- `.markdownlint-cli2.jsonc`: no rule changes needed; new pages must pass existing rules
  (MD013/MD014/MD024-siblings/MD033/MD038/MD041/MD060 relaxed globally per prior parity port;
  frozen `docs/2.0.0/**` and `docs/templates/**` overrides already in place).
- `RELEASING.md`, `docs/development/**` (`README.md`, `maintenance.md`, `onboarding.md`,
  `versioning.md`), `docs/MIGRATION_MAP.md`: **verify-only** — grep confirms zero
  `tools.clients`/`tools.infra_plane` FQN hits today; they join the `rp-docs-fqn` repo-wide
  sweep gate (§1.8) so any stale reference the package moves introduce is caught. If a hit
  appears at implementation time, fix in `rp-docs-fqn` (docs) — `RELEASING.md` is a root doc,
  not under `docs/`, so it carries no freshness footer.
- Core `CHANGELOG.md:~205` MIT-license contradiction is a **core-side doc bug** — flagged to
  orchestrator/user; no SDK action (SDK changelog correctly says Apache).

### 1.8 Docs/expl — package-move FQN fallout (integration-added steps)

The core-adoption track's package moves (`ca-03`: `tools/clients/*` → `tools/network/*`,
`tools/infra_plane/*` → `tools/adapters/infra_plane/*`; `ca-04`: test tree mirrors main
packages) change consumer-visible FQNs. Verified stale-FQN inventory (grep
`tools\.clients|tools\.infra_plane` over committable `.md`/`.java`, excluding frozen
`docs/2.0.0/**`, `plan/`, `target/`):

- **Live docs (~15 files):** `docs/api/README.md`, `docs/api/components/{README,
  InfraPlaneAdapter,RequestBodyValidator,RequestBuilders,DocumentsRecover,
  HttpClientsFallbackHandler}.md`, `docs/DOCUMENTATION_STANDARDS.md`,
  `docs/testing/guarantees-registry.md`, `docs/reference/configuration/variables/
  {infrastructure/README.md, core/CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md}`,
  `docs/guides/integration/{README,remote-config,remote-report,access-policy}.md`.
  `HttpClientsFallbackHandler.md` is **excluded** — owned entirely by `rp-docs-trust-all`
  (wording + FQN in one edit; cross-track resolution recorded in `PLAN.md`).
- **Root doc:** `STYLE_GUIDE.md:237` — skeleton import
  `io.github.dp3510.infra_plane_integration_sdk.tools.clients.HttpClientsFallbackHandler`
  must become `...tools.network.HttpClientsFallbackHandler`. It is a root-level markdown
  file (not under `docs/`): no freshness footer, but it IS linted by `check-docs.sh`.
- **Migration record:** `docs/MIGRATION_MAP.md` must gain a note that the SDK's own
  `tools.clients`/`tools.infra_plane` packages were renamed to `tools.network`/
  `tools.adapters.infra_plane` — consumer-visible breaking change for anyone importing SDK
  classes directly (paired with the existing core `interfaces.*` subpackage note).
- **expl:** `expl/consumer-maven` imports (`Main.java:13`,
  `L1ConsumerBootstrapTest.java:17`) and expl example/README FQNs
  (`l2-service-wiring.example.java`, `expl/{remote-config,remote-report,access-policy}/
  README.md`, `expl/downstream/integration-expectations.md`) — owned by `rp-expl-fqn`.
- **Exemptions:** frozen `docs/2.0.0/**` keeps old FQNs forever; `CHANGELOG.md` historical
  entries keep old FQNs (they describe past states — exempt from the sweep);
  `plan/**` is gitignored local artifact.

**Widened FQN gate (replaces the docs-only grep):** the acceptance grep runs repo-wide over
committable `.md` and `.java`, minus frozen/historical dirs:
`grep -rn "tools\.clients\|tools\.infra_plane" . --include='*.md' --include='*.java'`
filtered to exclude `docs/2.0.0/`, `plan/`, `target/`, `CHANGELOG.md` — must print nothing.
(`src/` hits are the adoption track's own gates in `ca-03`/`ca-04`; this gate covers
everything outside `src/`.)

## 2. Non-goals (explicit)

- No removal or weakening of the trust-all feature — docs describe the new gates; behavior
  adoption is the code track's decision.
- No core-root token usage: SDK never mints/validates `LxTokenInt`s; `interfaces.security`
  stays in the unused-groups list.
- No JMH/jcstress/PIT/fault-harness scaffolding — deferred decisions from prior parity stand
  (see §1.2); revisit triggers recorded there.
- No `spring-boot-starter-webmvc` dependency (§1.2 decision: NO).
- No edits to frozen `docs/2.0.0/**`.
- No core repo modifications (read-only root).
- No package-mirroring test moves here — owned by core-adoption planner (§1.2 note).
- No commits/pushes in planning; publication is the approved final stage only.

## 3. Step decomposition

Nine `rp-*` steps (seven authored here + two integration-added `rp-docs-fqn`/`rp-expl-fqn`
for package-move fallout outside `src/`, now fully specified in §3 below with critic-round
corrections applied). All steps target
`/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk` on
`dev`. Verification baseline for every step: `git diff --check` clean;
`npm ci --prefix tools/docs` then `bash tools/docs/check-docs.sh` must pass for any step
touching `.md` files (gate already exists — landed in prior parity). Maven verification:
`mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install
-DskipTests` once (core SNAPSHOT prelude), then
`mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify`.

### Step rp-ci-sha-pin — Pin CI action SHAs
- id: rp-ci-sha-pin
- stage: implementation
- title: Pin all 10 `uses:` refs in ci.yml to core's commit SHAs
- goal: SDK CI uses the same immutable action pins as core
- depends_on: []
- touches: [.github/workflows/ci.yml]
- inputs: [§1.1 pin map, core/.github/workflows/ci.yml, SDK .github/workflows/ci.yml]
- outputs: [ci.yml with 10 SHA-pinned `uses:` lines carrying `# vX` comments]
- acceptance:
  - `grep -n "uses:" .github/workflows/ci.yml` shows zero floating tags; every line matches the
    §1.1 map (checkout ×5 → `11d5960a…`, setup-java ×2 → `cf277c60…`, setup-node → `49933ea5…`,
    upload-artifact → `ea165f8d…`, trivy-action → `ed142fd0…`)
  - YAML structure otherwise unchanged (jobs, `if:` gates, core-install preludes, comments)
  - `git diff --check` clean; workflow YAML parses (`python3 -c "import yaml,sys;yaml.safe_load(open('.github/workflows/ci.yml'))"` or equivalent)
- size: one file, one mechanical concern

### Step rp-pom-enforcer — Widen Java enforcer range
- id: rp-pom-enforcer
- stage: implementation
- title: Change requireJavaVersion `[21,22)` to `[21,)` in SDK pom
- goal: build requirement matches core `core/pom.xml:169`
- depends_on: []
- touches: [infra-plane-integration-sdk/pom.xml]
- inputs: [§1.2, core/core/pom.xml:169]
- outputs: [pom.xml enforcer rule `[21,)`]
- acceptance:
  - `grep -n -A1 "requireJavaVersion" infra-plane-integration-sdk/pom.xml` shows `[21,)`
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` passes (core SNAPSHOT prelude first)
  - no other pom change lands in this step (webmvc/japicmp decisions recorded in §1.2, not implemented)
- size: one-line change

### Step rp-docs-trust-all — Trust-all double opt-in documentation sweep
- id: rp-docs-trust-all
- stage: docs
- title: Document `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` across SECURITY.md and docs
- goal: every SDK doc describing trust-all flags states the full opt-in chain
- depends_on: [ca-05] — **critic/integration revision**: the handler page must describe the
  landed use-site OVERRIDE consult (`sections/core-adoption.md` §2.1) and its post-`ca-03`
  FQN `tools.network.HttpClientsFallbackHandler`; wording precision requires the behavior step.
  (`ca-05` transitively orders after `ca-03`/`ca-04`.)
- touches: [SECURITY.md, docs/operations/known-issues.md, docs/api/components/HttpClientsFallbackHandler.md,
  docs/reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md]
- inputs: [§1.3 file table, core/SECURITY.md:51-56, core docs var page
  clients/TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md]
- outputs: [updated SECURITY.md + 3 docs pages with OVERRIDE in the trust-all chain and refreshed
  `**Last verified:**` footers]
- acceptance:
  - `grep -rn "TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE" SECURITY.md docs/operations/known-issues.md
    docs/api/components/HttpClientsFallbackHandler.md` returns hits in each file
  - no remaining text claims trust-all requires only `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` +
    `*_FALLBACK_ENABLED` without mentioning OVERRIDE (frozen `docs/2.0.0/**` exempt)
  - `bash tools/docs/check-docs.sh` exits 0
- size: one concern (trust-all wording)

### Step rp-docs-core-vars — Core-vars pointer pages for new clients vars
- id: rp-docs-core-vars
- stage: docs
- title: Add 3 pointer pages + index rows for new SDK-relevant core vars
- goal: `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`, `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`,
  `HTTP_BODY_READER_POOL_SIZE` documented as core-owned pointers; core-only groups named
- depends_on: [ca-05, ca-06] — **critic revision**: `ca-05` so the OVERRIDE page's "SDK
  relevance" describes the landed use-site consult; `ca-06` so the
  `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS` page cites the recorded POST-only retry
  decision (`sections/core-adoption.md` §2.2 — only POST collapses to `maxAttempts=1`;
  PUT/GET/DELETE keep full retry per core `isIdempotentMethod`).
- touches: [docs/reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md,
  docs/reference/configuration/variables/core/HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS.md,
  docs/reference/configuration/variables/core/HTTP_BODY_READER_POOL_SIZE.md,
  docs/reference/configuration/variables/core/README.md,
  docs/reference/configuration/variables/README.md]
- inputs: [§1.4 triage, existing pointer-page template
  docs/reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md,
  core var pages clients/{TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE,
  HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS,HTTP_BODY_READER_POOL_SIZE}.md for canonical links]
- outputs: [3 new pointer pages, 2 updated index READMEs with new table rows and explicit
  core-only note for ROOT_PROTECTION_*/DEBUGGING_MODULE_CORE_*/FILE_LOGGING_CORE_*]
- acceptance:
  - 3 new pages exist in pointer format with `**Last verified:**` footer as last non-empty line
  - both index READMEs list the 3 new vars and name the core-only groups explicitly
  - **recorded exemption (critic round-2 residual):** the sibling pointer pages
    `CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md` and `DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED.md`
    do NOT gain "Related variables" links to the new OVERRIDE page — index rows in the two
    READMEs are the only cross-references, per the pointer-page minimalism decision; this is
    intended, not a gap
  - every new/edited `.md` passes `bash tools/docs/check-docs.sh` (freshness + markdownlint + links)
- size: one doc group (variables reference)

### Step rp-docs-interfaces — interfaces.security entry in api/interfaces.md
- id: rp-docs-interfaces
- stage: docs
- title: Record `interfaces.security` group status in the SDK interfaces pointer page
- goal: docs reflect that SDK does not (currently) consume `interfaces.security`
- depends_on: [] (revisit only if adoption track adds `LxModuleSecInt` usage — then move the row
  to the used-table in that commit)
- touches: [docs/api/interfaces.md]
- inputs: [§1.5, core/docs/api/interfaces/security.md, sdk-impact §2.3]
- outputs: [interfaces.md with `security` in the unused-groups list + explanatory note, footer bumped]
- acceptance:
  - page mentions `interfaces.security` / `security` group and states SDK non-usage with reason
  - `bash tools/docs/check-docs.sh` exits 0
- size: one page, one row

### Step rp-expl-trust-all — expl trust-all wording and env template
- id: rp-expl-trust-all
- stage: expl
- title: Update expl trust-all references for the double opt-in
- goal: `expl/**` files describe the OVERRIDE gate; vault-mtls template documents it
- depends_on: []
- touches: [expl/environment/vault-mtls.env.example, expl/vault/vault-expectations.md,
  expl/downstream/integration-expectations.md, expl/README.md (verify-only)]
- inputs: [§1.3 expl rows, §1.6, core/expl/README.md:27 wording]
- outputs: [vault-mtls.env.example with `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=false` beside
  `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=false`; expectations docs naming the double opt-in;
  expl/README.md confirmed unchanged or minimally aligned]
- acceptance:
  - `grep -n "TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE" expl/environment/vault-mtls.env.example`
    hits; both expectations docs mention the double opt-in
  - `expl/README.md` safety item 6 still reads "insecure and opt-in only" (parity with core)
  - `bash tools/docs/check-docs.sh` exits 0 (expl `.md` files are linted repo-wide; no freshness
    footer needed outside `docs/`)
- size: one expl concern

### Step rp-docs-fqn — Docs/root-doc FQN sweep for moved packages (integration-added)
- id: rp-docs-fqn
- stage: docs
- title: Update `tools.clients.*`/`tools.infra_plane.*` FQNs to the new packages across live
  docs, `STYLE_GUIDE.md`, and `docs/MIGRATION_MAP.md`
- goal: every non-frozen doc reference matches the post-`ca-03`/`ca-04` package tree; the
  consumer-migration record names the SDK package renames
- depends_on: [ca-03, ca-04, ca-05, ca-08, rp-docs-trust-all, rp-expl-fqn] — **critic
  revision (round 2)**: `rp-expl-fqn` added because this step's repo-wide FQN gate covers
  `expl/**` `.md`/`.java` files, so the expl sweep must land first; intra-W6 order becomes
  `rp-docs-trust-all` → `rp-expl-trust-all` → `rp-expl-fqn` → `rp-docs-fqn`.
  `rp-docs-trust-all` is required because
  `docs/api/components/HttpClientsFallbackHandler.md`
  (excluded from this step's touches, owned by `rp-docs-trust-all`) still carries the old FQN
  and same-wave unordered execution could fail this step's repo-wide gate; `ca-04` added
  because the gate covers `src/test` `.java` files; `ca-08` added because
  `docs/testing/guarantees-registry.md` rows must sync with landed coverage reality.
- touches: [docs/api/README.md, docs/api/components/{README,InfraPlaneAdapter,
  RequestBodyValidator,RequestBuilders,DocumentsRecover}.md,
  docs/DOCUMENTATION_STANDARDS.md, docs/testing/guarantees-registry.md,
  docs/reference/configuration/variables/infrastructure/README.md,
  docs/reference/configuration/variables/core/CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md,
  docs/guides/integration/{README,remote-config,remote-report,access-policy}.md,
  docs/MIGRATION_MAP.md, STYLE_GUIDE.md (root-level markdown — no freshness footer),
  RELEASING.md + docs/development/** (verify-only — expected zero hits)]
- inputs: [§1.8 FQN inventory + widened gate, `sections/core-adoption.md` §4.1–§4.2, §5
  handoffs, `sections/core-adoption.md` §2.1–§2.2 for guarantees-registry wording]
- outputs: [all live-doc/root-doc FQNs updated to `tools.adapters.infra_plane.*`/
  `tools.network.*`; MIGRATION_MAP.md package-rename note; guarantees-registry rows
  re-pointed to new packages and synced with ca-05/ca-08 test reality; `**Last verified:**`
  footers bumped on touched `docs/**` pages]
- acceptance:
  - repo-wide gate prints nothing:
    `grep -rn "tools\.clients\|tools\.infra_plane" . --include='*.md' --include='*.java' | grep -v -e "docs/2.0.0/" -e "plan/" -e "target/" -e "CHANGELOG.md"`
    (CHANGELOG exemption is explicit: historical entries keep old FQNs; `docs/templates/**`
    has no hits today but is exempt-by-convention if added later)
  - `STYLE_GUIDE.md` skeleton shows `tools.network.HttpClientsFallbackHandler`
  - `docs/MIGRATION_MAP.md` names the `tools.clients`→`tools.network` and
    `tools.infra_plane`→`tools.adapters.infra_plane` renames as consumer-visible changes
  - guarantees-registry FQN column matches actual packages; rows reflect ca-05's named
    OVERRIDE tests and ca-08's coverage additions/exemptions
  - `bash tools/docs/check-docs.sh` exits 0
- size: one mechanical sweep + registry sync + one migration note

### Step rp-expl-fqn — expl FQN/compile fallout for moved packages (integration-added)
- id: rp-expl-fqn
- stage: expl
- title: Update `expl/consumer-maven` imports and expl example/README FQNs to the new packages
- goal: `expl/consumer-maven` compiles against the reorganized SDK and expl docs/examples
  reference real packages — closes the compile break `ca-03` introduces outside `src/`
- depends_on: [ca-03, rp-expl-trust-all] — needs final main packages (`ca-03`) and serializes
  after `rp-expl-trust-all` because both touch `expl/downstream/integration-expectations.md`
  (trust-all wording vs FQN strings — same file, sequential edits)
- touches: [expl/consumer-maven/src/main/java/consumer_example/Main.java,
  expl/consumer-maven/src/test/java/consumer_example/L1ConsumerBootstrapTest.java,
  expl/downstream/l2-service-wiring.example.java,
  expl/downstream/integration-expectations.md (FQN strings only — trust-all wording already
  landed), expl/{remote-config,remote-report,access-policy}/README.md]
- inputs: [`sections/core-adoption.md` §4.1, §5 expl handoff, `sections/repo-parity.md` §1.8]
- outputs: [consumer-maven imports on `tools.adapters.infra_plane.InfraPlaneAdapter`;
  example + README FQNs updated]
- acceptance:
  - `grep -rn "tools\.clients\|tools\.infra_plane" expl/ --include='*.java' --include='*.md'`
    prints nothing
  - `expl/consumer-maven` compile is proven by the initiative final gate's
    `mvn -f expl/consumer-maven/pom.xml clean verify` (requires SDK snapshot install); this
    step's own gate is the grep + `git diff --check`
  - `bash tools/docs/check-docs.sh` exits 0 (expl `.md` files are linted repo-wide)
- size: one mechanical sweep (2 java files + doc strings)

### Step rp-changelog — CHANGELOG entries for the resync wave
- id: rp-changelog
- stage: docs
- title: Record resync parity + adoption changes in CHANGELOG.md
- goal: `CHANGELOG.md` `[2.0.0-beta-01-SNAPSHOT] - Unreleased` reflects the final combined
  state of BOTH tracks
- depends_on: [rp-ci-sha-pin, rp-pom-enforcer, rp-docs-trust-all, rp-docs-core-vars,
  rp-docs-interfaces, rp-docs-fqn, rp-expl-trust-all, rp-expl-fqn, ca-05, ca-08] —
  **critic/integration revision**: extended from the section's rp-only deps to include the
  code track's user-facing steps (`ca-05` OVERRIDE behavior, `ca-08` coverage) and the two
  FQN sweeps so entries describe landed reality, per §4 note.
- touches: [CHANGELOG.md]
- inputs: [§1 all decisions, `sections/core-adoption.md` §6 commit plan, landed diffs of all
  dependency steps]
- outputs: [CHANGELOG.md Added/Changed entries: SHA-pinned CI actions, enforcer range,
  package reorganization, trust-all double opt-in, new core-vars pointer pages, coverage
  additions]
- acceptance:
  - entries are short capitalized sentences ending with periods, matching existing style
  - `bash tools/docs/check-docs.sh` exits 0
- size: one file, one concern

## 4. Publication plan (proposal — final split confirmed at integration)

Work on `dev`; split commits by concern; single push to `origin/dev` at the end (carried-over
decision). Suggested commit boundaries vs the code-adoption track — repo-parity commits group
independently of code commits:

1. `Pinned GitHub Actions to commit SHAs.` — rp-ci-sha-pin (`ci.yml` only)
2. `Widened the Java enforcer range to 21 and above.` — rp-pom-enforcer (`pom.xml` only;
   keep separate from any dependency changes the adoption track makes)
3. `Updated trust-all documentation for the double opt-in.` — rp-docs-trust-all +
   rp-expl-trust-all (SECURITY.md + docs + expl trust-all wording; one concern)
4. `Added core variable reference pages for the resync.` — rp-docs-core-vars +
   rp-docs-interfaces (variables + interfaces pointer docs; both are "core contract pointers")
5. `Updated package references in docs and examples.` — rp-docs-fqn + rp-expl-fqn (FQN sweep,
   MIGRATION_MAP note, consumer-maven imports — one mechanical concern)
6. `Recorded resync parity changes in the changelog.` — rp-changelog (last, after all tracks land)

If the adoption track's TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE handling changes fallback behavior,
its commit message and CHANGELOG entry belong to that track; rp-changelog must then describe the
final combined state (coordinate at integration — do not write changelog entries for unlanded
behavior).

## 5. Verification commands (exact)

- Docs gate (required after every `.md`-touching step):
  `npm ci --prefix tools/docs && bash tools/docs/check-docs.sh`
- Whitespace: `git diff --check`
- Maven (after core SNAPSHOT prelude):
  `mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests`
  then `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify`
- Enforcer-only sanity: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml help:effective-pom | grep -A3 requireJavaVersion` (optional)
- CI YAML sanity: parse `.github/workflows/ci.yml` (e.g.
  `python3 -c "import yaml; yaml.safe_load(open('.github/workflows/ci.yml'))"`)

## 6. Open questions / assumptions

- **Critic revision round (applied):** F2/F3 dependency edges added
  (`rp-docs-fqn` += `rp-docs-trust-all`, `rp-docs-core-vars` += `ca-06`,
  `rp-docs-trust-all` += `ca-05`, `rp-changelog` extended to both tracks);
  PUT→POST-only idempotency correction propagated (§1.4, step texts); pointer-page
  count corrected 12→11; `STYLE_GUIDE.md`/`MIGRATION_MAP.md`/`RELEASING.md`/
  `docs/development/**` folded into `rp-docs-fqn` with the repo-wide FQN gate;
  integration-added steps `rp-docs-fqn`/`rp-expl-fqn` now fully specified in §3.
  `SECURITY.md`/`expl` trust-all wording re-verified consistent with the three-flag
  chain (OVERRIDE + BUILD + FALLBACK_ENABLED) and POST-only retry — no further edits
  needed there.
- **OQ-rp-1 (user gate):** japicmp adoption — this section recommends DEFER (consistent with
  prior parity; revisit at first `2.0.0-beta-01` tag). If the maintainer overrides, the work is:
  copy `core/japicmp-baseline.sh` adapted (`core-baseline.jar` →
  `infra-plane-integration-sdk-baseline.jar`, module dir `core` → `infra-plane-integration-sdk`,
  worktree subdir `${WORKTREE}/infra-plane-integration-sdk`), plus the
  `exec-maven-plugin`+`japicmp-maven-plugin` pom blocks with `oldVersion` path updated. Adds one
  step `rp-pom-japicmp`.
- **OQ-rp-2:** exact CHANGELOG wording and whether entries land per-commit or in one final
  commit — resolved at integration with the adoption track.
- **Assumption A-rp-1:** `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` gates client *construction* in
  core, so SDK docs describing the env chain are correct regardless of whether the adoption
  track adds an OVERRIDE consult in `HttpClientsFallbackHandler`. If adoption instead surfaces
  the flag to the handler, rp-docs-trust-all wording may need one sentence adjusted — flagged
  for the reviewer.
- **Assumption A-rp-2:** "9 floating uses" in the assignment is a miscount; actual is 10
  (5 checkout sites incl. the two core-repo checkouts). Plan pins all 10.
- **Core-side bug (no SDK action):** `core/CHANGELOG.md:~205` claims re-license "to the MIT
  License" while LICENSE/NOTICE/pom/AGENTS are Apache-2.0 — reported to orchestrator for
  maintainer awareness.
