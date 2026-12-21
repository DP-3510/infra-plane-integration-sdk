# core-main-resync

- created: 2026-12-17
- last-updated: 2026-12-17 (critic round-1 revision — sections re-synced, plan-level findings applied)
- STATUS: IN_REVIEW
- work type: `impr`
- purpose branch: `dev` (repo rule: changes first on `dev`; never `main`)

## Goal and outcome

Resync `infra-plane-integration-sdk` to the latest core `main` (target SHA resolved at `ca-01`
execution time — `origin/main` drifted from `817ba0a` to `d868a9b` during planning; the delta
is docs-only and the dev tree ≡ `origin/main` tree throughout): adopt the behavioral deltas that
touch SDK
consumption surfaces, bring the SDK's own code/test organization to core taxonomy parity, and
close the remaining repository-level parity gaps (CI pinning, enforcer range, evergreen docs,
`expl/`). The one-sentence outcome is a verified SDK `dev` branch that builds and tests green
against the new core SNAPSHOT, mirrors core's package/test/docs conventions where SDK scope
allows, and documents every adopted and explicitly deferred core delta.

## Confirmed scope and explicit non-goals

### Confirmed scope (intake + carried-over decisions)

- Rebuild/install core `origin/main` SNAPSHOT locally (SHA resolved at execution time, recorded
  in `STATUS.md`) and prove the SDK compiles and tests green against it before any SDK edit
  (steps `ca-01`, `ca-02`).
- Adopt `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` handling in `HttpClientsFallbackHandler` as a
  use-site double opt-in (step `ca-05`); inherit core's retry/backoff/body-cap policy through the
  existing explicit-client `NetworkRequestSenderModule` ctor (audit `ca-06`).
- Code-organization parity: main-source package moves (`tools/infra_plane/*` →
  `tools/adapters/infra_plane/*`, `tools/clients/*` → `tools/network/*`) and package-mirrored
  test tree (steps `ca-03`, `ca-04`); coverage-parity audit (step `ca-08`).
- Repo parity: pin all 10 floating `uses:` in `.github/workflows/ci.yml` to core's commit SHAs
  (`rp-ci-sha-pin`); widen the Java enforcer range `[21,22)` → `[21,)` (`rp-pom-enforcer`);
  evergreen docs for the trust-all double opt-in, new core-vars pointer pages, and the
  `interfaces.security` pointer (`rp-docs-trust-all`, `rp-docs-core-vars`, `rp-docs-interfaces`);
  `expl/` trust-all wording + env template (`rp-expl-trust-all`); CHANGELOG entries
  (`rp-changelog`).
- Integration-added steps (see §11 note): `rp-docs-fqn` and `rp-expl-fqn` — the section
  documents handed off "docs/api/components FQN changes" and the package-move fallout in
  `expl/consumer-maven` without owning steps for them; the integration planner assigned them
  to the repo-parity track.
- Work on `dev`; split commits by concern; single push to `origin/dev` at the end; no `main`
  promotion, no PR without explicit request.

### Explicit non-goals

- No merge or promotion to `main`; no pull request unless explicitly requested later.
- No core **source/history** writes — core is a read-only evidence root. Sole exception
  (carried-over D8): step `ca-01` runs `mvn clean install` inside
  `/home/main/Projects/Repositories/own/sdks/core/core/`, writing `target/` artifacts only;
  gated by `git status --short` proving no tracked modifications.
- No removal or weakening of the trust-all HTTP client — it stays available via the three-flag
  opt-in (`BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` + `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` +
  `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED`); the OVERRIDE consult *adds* a required
  opt-in, matching core's SEC-001 posture.
- No `interfaces/`/`spi/` package skeleton, no `configs/` package, no `LxModuleSecInt` on SDK
  modules, no root-registry tokens, no `TokenManagerInt` adoption, no SDK retry-knob surface —
  all recorded non-adoptions in `sections/core-adoption.md` §2.4–§2.6, §3.
- No `spring-boot-starter-webmvc` dependency (zero `org.springframework` imports in SDK
  `src/main`; optional deps are non-transitive — dead weight).
- No JMH/jcstress/PIT/japicmp/fault-harness scaffolding — deferred matching prior parity;
  revisit triggers recorded in `sections/core-adoption.md` §3 and
  `sections/repo-parity.md` §1.2. japicmp specifically is open question OQ-rp-1 (default
  DEFER).
- No edits to frozen `docs/2.0.0/**`; no version bump (core and SDK both stay
  `2.0.0-beta-01-SNAPSHOT`; resync is SNAPSHOT replacement only).
- No commits or pushes during planning/implementation steps; publication is the approved final
  stage only.

## Current-state constraints (with evidence)

- SDK `dev` == `origin/dev` at `f66a1a4` ("Relicensed SDK to Apache License 2.0." — carried-over
  decision; LICENSE/NOTICE/pom/README/AGENTS/CHANGELOG already Apache-2.0). Working tree clean.
- SDK depends on `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT`
  (`infra-plane-integration-sdk/pom.xml:76-79`); core version is **unchanged**
  (`core/core/pom.xml:10`, `CoreVersion` reads `core-version.properties`) — resync = rebuild
  the SNAPSHOT, no pom version change (`research/sdk-impact-and-layout.md` §2.1).
- Core `origin/main` advanced during planning: `817ba0a` → `d868a9b` (merge + docs commit;
  `git diff --stat 817ba0a origin/main` = 2 docs files, zero code-surface change). Local core
  `dev` tree verified **identical** to `origin/main` (`git diff origin/main dev` empty —
  orchestrator-verified for `817ba0a`, re-confirm for the resolved SHA in `ca-01`). Evidence
  root: `/home/main/Projects/Repositories/own/sdks/core`. All core line references in the
  sections were verified against the `817ba0a`/`d868a9b` tree.
- **No compile-breaking core API changes** for any symbol the SDK references — all ctor
  changes are overload-preserving (`research/sdk-impact-and-layout.md` §2.2 conclusion;
  `research/core-delta.md` §2.5). The resync is behavioral + organizational, not API repair.
- **Substantive behavioral deltas** (`research/core-delta.md` §2.2–2.4): token infrastructure +
  `interfaces.security` contract, module security contract (`LxModuleSecInt`, root protection
  `STRICT_PROTECTION` default — defaults are open for L1 consumers), `LogStatus.CORE` +
  core-events channel, `NetworkRequestSenderModule` retry/backoff/idempotency-gate, trust-all
  double opt-in (`TrustEveryOneHttpClientBuilder` refuses build without both flags),
  secret-persistence hardening.
- **SDK trust-all gap**: `HttpClientsFallbackHandler` honors only `*_FALLBACK_ENABLED` flags
  and does not consult `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`
  (`tools/clients/HttpClientsFallbackHandler.java:55-89` today;
  `research/sdk-impact-and-layout.md` §2.2). SDK consumers can bypass the build-time gate via
  `ModuleManager.setTrustEveryOneHttpClient` — motivates the use-site OVERRIDE consult in
  `ca-05` (`sections/core-adoption.md` §2.1).
- **CI `uses:` count correction**: the SDK workflow has **10** floating `uses:` sites, not 9 —
  five `actions/checkout` incl. the two `DP-3510/core` checkouts at lines 49 and 163
  (`sections/repo-parity.md` §1.1, assumption A-rp-2).
- **Package-move compile fallout outside `src/`**: `expl/consumer-maven` imports
  `tools.infra_plane.main.InfraPlaneAdapter` in `Main.java:13` and
  `L1ConsumerBootstrapTest.java:17`; `expl/downstream/l2-service-wiring.example.java` and
  expl READMEs carry old FQNs. After `ca-03` the consumer example no longer compiles — owned
  by step `rp-expl-fqn` (its `.java` fixes ride the package-reorganization commit so no
  committed state references nonexistent packages).
- **Docs/root-doc FQN fallout**: live (non-frozen) references to `tools.clients.*` /
  `tools.infra_plane.*` include `docs/api/README.md`, `docs/api/components/{README,
  InfraPlaneAdapter,RequestBodyValidator,RequestBuilders,HttpClientsFallbackHandler,
  DocumentsRecover}.md`, `docs/DOCUMENTATION_STANDARDS.md`,
  `docs/testing/guarantees-registry.md`, `docs/reference/configuration/variables/
  {infrastructure/README.md, core/CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md}`,
  `docs/guides/integration/{README,remote-config,remote-report,access-policy}.md`,
  **`STYLE_GUIDE.md:237`** (live skeleton import — critic-caught, root-level markdown, no
  freshness footer but linted by `check-docs.sh`), and **`docs/MIGRATION_MAP.md`** (needs a
  package-rename migration note — consumer-visible breaking change). `RELEASING.md` and
  `docs/development/**` join `rp-docs-fqn` as verify-only (zero hits today). Exemptions:
  frozen `docs/2.0.0/**`, `CHANGELOG.md` historical entries, gitignored `plan/`, `target/` —
  owned by step `rp-docs-fqn`.
- Core `CHANGELOG.md:~205` contains a stale "re-licensed … to the MIT License" line contradicting
  Apache-2.0 LICENSE/NOTICE/pom — **core-side doc bug, report-only, no SDK action**
  (`sections/repo-parity.md` §1.7, §6).
- `.github/dependabot.yml`, CI triggers/jobs, docs gate (`tools/docs/check-docs.sh`), test-tier
  pom profiles, and expl structure already mirror core from the prior parity wave — verify-only
  items, not rework.

## Conventions that implementation must follow

- DP-3510 Java style and coding concepts skills are authoritative
  (`/home/main/.codex/skills/dp3510-java-style/SKILL.md`,
  `/home/main/.codex/skills/dp3510-coding-concepts/SKILL.md`).
- Almost every operational method returns `ProcessingResult<T>`; `LogStatus.EXCEPTION` for
  caught exceptions; no logger library; validators return `boolean` after logging their own
  `ProcessingResult.error`; preserve existing identifiers incl. misspellings
  (`AdditionlRequestsBuilder`, `OwnedEntitesRequestsBuilder`).
- Keep `LogStatus.MESSAGE` for L1 `<=== ... ===>` banners; `LogStatus.CORE` is core-reserved —
  no code change (`sections/core-adoption.md` §2.3).
- Maven Java 21; the Maven project is the nested `infra-plane-integration-sdk/pom.xml` — no
  root aggregator pom; always use the `-f` form from repo root. Do not run bare `mvn test`.
- New/edited evergreen docs pages must carry the `**Last verified:** <version> — <YYYY-MM-DD>`
  footer or the freshness lint fails; `bash tools/docs/check-docs.sh` lints **every** committable
  `.md` repo-wide (root, `expl/**`, `docs/**`). Frozen `docs/2.0.0/**` and `docs/templates/**`
  are never edited (justified `.markdownlint-cli2.jsonc` overrides only).
- **Wave-execution semantics (carried from prior plan)**: steps within a wave execute
  sequentially against the shared working tree — "same wave" denotes earliest-start ordering
  freedom only, never concurrent execution — because acceptances run repo-wide gates
  (`mvn clean verify`, `check-docs.sh`) whose inputs include sibling files.
- **Commit-boundary rule**: pure package moves (`ca-03`+`ca-04`) land as ONE commit before the
  behavior change (`ca-05`) and coverage additions (`ca-08`), so each commit touches final paths
  only (`sections/core-adoption.md` §6).
- `plan/` is gitignored (carried-over D2); plan artifacts stay local working files.
- Secrets stay `char[]`-only, wiped after use; the SDK's existing vault/secret flows already
  comply — do not regress them.

## Proposed structure

Master summary — details live in the section files; do not duplicate them here.

**Source/test changes** (`sections/core-adoption.md` §4):
- `src/main`: move `tools/infra_plane/main/InfraPlaneAdapter.java` →
  `tools/adapters/infra_plane/`; `tools/infra_plane/{request_builders,recovery}/` →
  `tools/adapters/infra_plane/{request_builders,recovery}/`; `tools/clients/
  HttpClientsFallbackHandler.java` → `tools/network/`. `tools/response_handlers/ResponseHandler`
  stays (recorded decision). Import/package-decl updates in `InfraPlaneAdapter.java`,
  `InfrastructureSecretsLoader.java:15`, `L1AppStarter.java:20`, and the moved files.
- `src/test`: move 13 `*Test` classes into package-mirrored dirs; `FailingPutSecretStore`
  stays at the test root package but its **class declaration and constructor are widened to
  `public`** (currently package-private — required once consumers move into subpackages;
  matches core's public `TestSupport` convention). 14 files total, count unchanged.
- `tools/network/HttpClientsFallbackHandler.java` + its test: OVERRIDE-gated trust-all
  candidate requiring `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE &&
  TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` inside the existing `ARE_SET` guard; new flag
  matrix tests; existing trust-all tests re-install an OVERRIDE=true `ClientsModule` via the
  retained overload at `ClientsModule.java:288-351` (21 args — the `installClientsModule`
  helper's 14 args + `0,0,0,0,null,DEFAULT_HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES,true`)
  or the full 23-arg ctor at `:353-385`, with original assertions preserved.
- Coverage bounded to the pre-enumerated `sections/core-adoption.md` §4.4 list: 13 already
  covered + ≤4 planned tests (`L1HelpCommandTest`, `EndPointModuleTest`,
  `InfrastructureModuleTest`, `LoadInfrastructureSecretsCommandTest`) + 4 recorded exemptions
  (`BaseSecretsEnvLoader`, `InfrastructureStatusCommand`, `L1AllCommandStatus`,
  `InfraPlaneAdapter`).

**Repository parity** (`sections/repo-parity.md` §1):
- `.github/workflows/ci.yml`: 10 `uses:` pins (checkout ×5 → `11d5960a…`, setup-java ×2 →
  `cf277c60…`, setup-node → `49933ea5…`, upload-artifact → `ea165f8d…`, trivy-action →
  `ed142fd0…`), `# vX` comments, no other workflow change.
- `infra-plane-integration-sdk/pom.xml`: `requireJavaVersion` `[21,22)` → `[21,)` only.
- Docs: `SECURITY.md`, `docs/operations/known-issues.md`,
  `docs/api/components/HttpClientsFallbackHandler.md`,
  `docs/reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md`
  gain the OVERRIDE chain; 3 new core-vars pointer pages
  (`TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`, `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`,
  `HTTP_BODY_READER_POOL_SIZE`) + index rows in both variables READMEs; `docs/api/interfaces.md`
  records `interfaces.security` in the unused-groups list.
- Integration-added: `rp-docs-fqn` sweeps old FQNs repo-wide across live `docs/**`,
  `STYLE_GUIDE.md`, and adds the `docs/MIGRATION_MAP.md` package-rename note
  (`RELEASING.md`/`docs/development/**` verify-only; frozen `docs/2.0.0/**`,
  `CHANGELOG.md` history, `plan/`, `target/` exempt); `rp-expl-fqn` updates
  `expl/consumer-maven` imports, `l2-service-wiring.example.java`, and expl README/example FQNs.
- `expl/environment/vault-mtls.env.example` gains `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=false`;
  `expl/vault/vault-expectations.md` + `expl/downstream/integration-expectations.md` name the
  double opt-in.
- `CHANGELOG.md` `[2.0.0-beta-01-SNAPSHOT] - Unreleased` entries, landed last.

## Ecosystem integration plan

- **core**: consumed as `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` built locally from
  `/home/main/Projects/Repositories/own/sdks/core/core/pom.xml` after tree-equality
  re-verification (`ca-01`). CI keeps the `DP-3510/core` checkout + `clean install -DskipTests`
  preludes — they build core `main` HEAD, which is the resync target. No core writes.
- **infra-plane**: not an authorized research root; coupling is via env vars, vault secrets, and
  `InfraPlaneAdapter` HTTP calls — documented in `expl/`/`docs/`, no code dependency changes.
- **Sibling services / L2 consumers**: `expl/downstream/` documents the L2 wiring contract
  (module keys `"infrastructure-module"`, `"infra-plane-adapter"`,
  `"infra-plane-response-parser"`); `expl/consumer-maven` is the compilable consumer example —
  its imports must track the package moves (`rp-expl-fqn`). No sibling-repo changes.
- **Cross-repository effects**: none beyond the local `~/.m2` core SNAPSHOT refresh and the SDK
  SNAPSHOT reinstall needed before `expl/consumer-maven` verification.
- **Consumer-visible behavior note**: only SDK **POST** writes (`place`/`placeMany`) get
  `maxAttempts=1` under core's new idempotency gate — core's `isIdempotentMethod`
  (`NetworkRequestSenderModule.java:319-331`) treats PUT as idempotent per RFC 9110, so
  `replace`/`replaceMany` (PUT) and all GETs keep full retry (critic-corrected: an earlier
  draft wrongly claimed POST/PUT). Consumers opt non-idempotent retries back in via
  `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS=true` (note: even opted-in, retries are
  restricted to provably pre-send stages per `isRetryPermittedForMethod`) — core-owned env
  var, documented via the new pointer page; the SDK deliberately exposes no retry knobs of
  its own (`sections/core-adoption.md` §2.2).

## Data contracts

Not relevant as an SDK-owned contract change: the SDK consumes core's contracts
(`LxSecretStoreInt`, `ProcessingResult`, `ModuleManager`, `NetworkRequestSenderModule`,
`ClientsModule` fields) and every referenced symbol exists on core `main` with
source/binary-compatible ctor overloads (`research/sdk-impact-and-layout.md` §2.2;
`research/core-delta.md` §2.5). The only contract-adjacent change is behavioral — the
trust-all double opt-in and non-idempotent retry gate — which is an env-var/operator contract,
documented under `docs/reference/configuration/variables/core/` as core-owned pointers, not a
new SDK data contract. No remote-config/remote-report contract changes.

## Deployment plan

Not relevant as an image/deployable concern: the SDK is a library and ships no container
(`docker/` stays a pointer stub to the `docker-images` repo, per prior parity). Release
engineering (release profile, SBOM, central-publishing) already landed in the prior parity wave;
this resync adds no deployment surface. `expl/consumer-maven` remains locally verified only —
no aggregator pom means CI never builds it (same shape as core).

## Control and operational surface

- Terminal commands unchanged: `$ help` → `L1HelpCommand`, `$ all-stats` → `L1AllCommandStatus`,
  `$ infra-stats`, `$ ld-infr-sec`; new core commands surface automatically through core's
  terminal. No SDK command-surface change this wave.
- Logs: L1 banners keep `LogStatus.MESSAGE`; trust-all fallback use emits `LogStatus.SECURITY`
  (now reachable only under the three-flag opt-in). Core's `CORE` category/core-events channel
  is inherited — consumers get `core-events.log` through `CoreStarterModule` automatically.
- Operator-facing env surface (all core-owned, documented as pointer pages): the trust-all
  triple (`BUILD_TRUST_EVERY_ONE_HTTP_CLIENT`, `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`,
  `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED`), `HTTP_REQUESTS_RETRY_*` incl.
  `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`, `HTTP_BODY_READER_POOL_SIZE`,
  `HTTP_RESPONSE_*_MAX_BODY_BYTES`, `ROOT_PROTECTION_*`, `*_CORE_EVENT_OUT_PUT`,
  `DEBUGGING_MODULE_CORE_*`, `FILE_LOGGING_CORE_*`.
- Stats/status output verified by `ca-07` audit; operator docs updated by `rp-docs-*` steps.

## Step decomposition

19 steps: 10 `ca-*` (core-adoption — `ca-10` added round-3 for the mid-flight core `origin/main` drift `d868a9b`→`e9de3c8`) + 7 `rp-*` (repo-parity) + **2 integration-added steps**
(`rp-docs-fqn`, `rp-expl-fqn`) for package-move fallout the sections handed off without owners.
Full step schemas for `ca-*` live in `sections/core-adoption.md` §7 and for `rp-*` in
`sections/repo-parity.md` §3; dependency/touches corrections from integration and critic round 1
are recorded inline below. **Wave-execution semantics**: same-wave steps run sequentially in the
shared working tree; intra-wave `depends_on` edges (e.g. `rp-docs-fqn` → `rp-docs-trust-all`
within W6) encode the required order.

**Wave map (merged, dependency-ordered):**

- **W0** — `ca-01`, `rp-ci-sha-pin`, `rp-pom-enforcer` (independent: env prep + two disjoint
  single-file edits)
- **W1** — `ca-02`
- **W2** — `ca-03`
- **W3** — `ca-04`
- **W4** — `ca-05`
- **W5** — `ca-06`, `ca-08`, `rp-docs-interfaces`, `rp-expl-trust-all`
- **W6** — `ca-07`, `rp-docs-core-vars`, then the FQN-gated docs steps in dependency order:
  `rp-docs-trust-all` → `rp-expl-fqn` → `rp-docs-fqn` (intra-wave `depends_on` edges; any
  order for `ca-07`/`rp-docs-core-vars` relative to them — disjoint touches)
- **W7** — `ca-10` (mid-flight core drift re-sync, added round-3), then `rp-changelog`
- **W8** — `ca-09` (initiative final gate)

### Step ca-01 — Rebuild and install core `origin/main` SNAPSHOT
- id: ca-01
- stage: expl
- title: Verify core tree == origin/main and `mvn install` the current `origin/main` SNAPSHOT
- goal: `~/.m2` holds the new core SNAPSHOT so SDK builds test the real target API.
- depends_on: []
- touches: [`~/.m2` artifact; `target/` output inside `/home/main/Projects/Repositories/own/sdks/core/core/` only — no source edits]
- inputs: [`research/core-delta.md` §2.1, carried-over decision D8, orchestrator tree-equality verification, `sections/core-adoption.md` §1.1/§2.7]
- outputs: [installed `core-2.0.0-beta-01-SNAPSHOT.jar` in `~/.m2`; resolved SHA recorded in `STATUS.md`]
- acceptance:
  - `git -C /home/main/Projects/Repositories/own/sdks/core rev-parse origin/main` is executed **at run time** (no hard-coded SHA — origin/main drifted `817ba0a`→`d868a9b` during planning) and its output recorded in `STATUS.md`.
  - `git -C /home/main/Projects/Repositories/own/sdks/core diff --stat origin/main dev` is empty (dev tree ≡ resolved origin/main).
  - `mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests` exits 0.
  - `git -C /home/main/Projects/Repositories/own/sdks/core status --short` shows no tracked modifications.
- size: one environment-preparation concern

### Step ca-02 — SDK baseline verify against new SNAPSHOT
- id: ca-02
- stage: tests
- title: Prove current SDK tree compiles and tests green on the resolved core SNAPSHOT
- goal: Establish the pre-change green baseline; any red here contradicts research and escalates.
- depends_on: [ca-01]
- touches: [none — read-only verification]
- inputs: [`research/sdk-impact-and-layout.md` §2.2, `infra-plane-integration-sdk/pom.xml`]
- outputs: [verification evidence logged in `STATUS.md`]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` exits 0 from repo root.
- size: one verification gate

### Step ca-03 — Reorganize main-source packages to core taxonomy
- id: ca-03
- stage: implementation
- title: Move `tools/infra_plane/*` → `tools/adapters/infra_plane/*` and `tools/clients/*` → `tools/network/*`
- goal: SDK `tools/` layout mirrors core role taxonomy (`sections/core-adoption.md` §4.1) with all imports/package decls updated.
- depends_on: [ca-02]
- touches: [`infra-plane-integration-sdk/src/main/java/**` — the 8 moved files + `InfraPlaneAdapter.java`, `InfrastructureSecretsLoader.java`, `L1AppStarter.java` import edits only]
- inputs: [`sections/core-adoption.md` §4.1, `research/sdk-impact-and-layout.md` §2.3, DP-3510 style skill]
- outputs: [moved files under `tools/adapters/infra_plane/{,request_builders,recovery}` and `tools/network/`; updated imports]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml compile` exits 0.
  - `grep -rn "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src/main` prints nothing (**scoped to `src/main`** — `src/test` legitimately still references old FQNs until `ca-04`).
  - `git status --short` shows only the expected moves/edits under `src/main`.
- size: one mechanical reorganization (single mapping table)

### Step ca-04 — Mirror test tree to package layout
- id: ca-04
- stage: tests
- title: Move 13 `*Test` classes into package-mirrored dirs; keep `FailingPutSecretStore` at test root
- goal: Test tree mirrors main packages per core convention (`sections/core-adoption.md` §4.2).
- depends_on: [ca-03]
- touches: [`infra-plane-integration-sdk/src/test/java/**` — all 14 files]
- inputs: [`sections/core-adoption.md` §4.2, core test-tree convention (`core/core/src/test/java/io/github/dp3510/core/`)]
- outputs: [13 relocated test classes with updated package decls/imports; `FailingPutSecretStore` unchanged at root except class+ctor widened to `public`]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` exits 0 — all tests green, none lost (13 `*Test` classes).
  - `FailingPutSecretStore.java` declares `public class FailingPutSecretStore` and a `public` constructor.
  - `find infra-plane-integration-sdk/src/test -name '*.java' | wc -l` still prints 14.
  - Repo-wide stale-FQN gate **scoped to `src`**: `grep -rn "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src` prints nothing (covers `src/main` + `src/test`). For `docs/` **and `expl/`**: **enumerate-and-handoff, not a hard gate** — record remaining hits in `STATUS.md` as repo-parity handoff items; docs/expl pages are owned by the sibling track (`sections/core-adoption.md` §5, `rp-docs-fqn`/`rp-expl-fqn`) and may legitimately still carry old FQNs until its steps land (expl hits are fixed by `rp-expl-fqn` at W6 — critic round-2 correction; this gate cannot require them at W3).
- size: one mechanical reorganization

### Step ca-05 — Trust-all fallback mirror audit (AMENDED at user gate)
- id: ca-05
- stage: implementation
- title: Audit `HttpClientsFallbackHandler` against core's fallback flag block; align tests to mirror-core semantics
- goal: SDK fallback mirrors core's `NetworkSecretsLoaderModule` use-site semantics exactly — `*_FALLBACK_ENABLED` flags under `ARE_SET` guard only; OVERRIDE remains a core build-time concern (**user gate OQ-2, 2026-12-17: MIRROR CORE EXACTLY — the original stricter use-site OVERRIDE consult is descoped**; see OQ resolutions + `sections/core-adoption.md` §2.1 AMENDMENT banner). Trust-all remains opt-in/configurable — nothing removed.
- depends_on: [ca-04] — serializes after the test move so `HttpClientsFallbackHandlerTest` is edited once in its final `tools/network/` location.
- touches: [`infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/tools/network/HttpClientsFallbackHandler.java` (audit-only unless divergence found), `infra-plane-integration-sdk/src/test/java/io/github/dp3510/infra_plane_integration_sdk/tools/network/HttpClientsFallbackHandlerTest.java`]
- inputs: [`sections/core-adoption.md` §2.1 (AMENDMENT banner authoritative)`, `core/.../loaders/remote/secrets/NetworkSecretsLoaderModule.java:26-60`, `core/.../builders/clients/TrustEveryOneHttpClientBuilder.java:29-35`]
- outputs: [audit conclusion in STATUS.md; flag-matrix test coverage; minimal or zero production diff]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` exits 0.
  - Handler consults only `*_FALLBACK_ENABLED` flags under the `ARE_SET` guard — identical to core's loader block.
  - Flag-matrix coverage includes per-client flag-off cells and secure defaults; no OVERRIDE assertions in SDK code.
- size: one class audit + its test

### Step ca-06 — Network sender adoption audit (retry/idempotency decision record)
- id: ca-06
- stage: tests
- title: Verify `NetworkRequestSenderModule(client)` inherits core retry policy; record non-idempotent decision
- goal: Confirm no SDK change is needed for retry/backoff/body-cap inheritance and record the **POST-only** single-attempt decision (`sections/core-adoption.md` §2.2` — PUT is idempotent per core `isIdempotentMethod`) in `STATUS.md`.
- depends_on: [ca-05]
- touches: [none expected — verification; `STATUS.md` notes only; optional small additions to `RequestsBuilderContractTest`]
- inputs: [`sections/core-adoption.md` §2.2, `core/.../tools/network/NetworkRequestSenderModule.java:169-245,319-331,349-388`, `InfraPlaneAdapter.java:137-142`, `InfrastructureSecretsLoader.java:99-110`, `BaseRequestsBuilder.java:85-95,132,147`]
- outputs: [audit note in `STATUS.md`; docs handoff confirmed for repo-parity track; optional `request.method()` assertions in `RequestsBuilderContractTest`]
- acceptance:
  - `grep -rn "new NetworkRequestSenderModule" infra-plane-integration-sdk/src/main` shows exactly ONE direct construction — `InfraPlaneAdapter.sendRequest` (`InfraPlaneAdapter.java:140`); `InfrastructureSecretsLoader`'s Vault fetch delegates to core's `VaultServerAdapterModule.fetchSecrets`, which constructs the sender internally with the same explicit-client ctor.
  - Behavioral assertion (small, feasible): extend `RequestsBuilderContractTest` (or cite existing assertions) to pin that `place`/`placeMany` build `POST` and `replace`/`replaceMany` build `PUT` via `request.method()` — this records which SDK calls are non-idempotent (POST → single attempt) vs idempotent (PUT → full retry).
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` exits 0.
  - `STATUS.md` records: explicit-client ctor retained (fallback chain requires it); only SDK **POST** calls (`place`/`placeMany`) get `maxAttempts=1` under core default — PUT/GET/DELETE keep full retry; consumers opt in via `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`.
- size: one audit concern

### Step ca-07 — Security/logging/token adoption audit
- id: ca-07
- stage: tests
- title: Verify non-adoption dispositions for `LogStatus.CORE`, `LxModuleSecInt`, `TokenManagerInt`, registry tokens
- goal: Confirm §2.3–§2.6 dispositions against real code and record them; catch any missed SDK surface.
- depends_on: [ca-06]
- touches: [none expected — verification; `STATUS.md` notes only]
- inputs: [`sections/core-adoption.md` §2.3–§2.6, `core/.../interfaces/security/`, `core/.../security/`, `core/.../tools/debugging/ProcessingResult.java`]
- outputs: [disposition record in `STATUS.md`]
- acceptance:
  - `grep -rn "LogStatus.CORE\|LxModuleSecInt\|LxTokenManagerInt\|RegistryUnlockToken\|issueRootUnlockToken" infra-plane-integration-sdk/src` prints nothing (or only comments documenting non-use).
  - `grep -rn "LogStatus.MESSAGE" infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/main/L1AppStarter.java` still shows the two L1 banner lines.
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` exits 0.
- size: one audit concern

### Step ca-08 — Test coverage parity audit
- id: ca-08
- stage: tests
- title: Colocated `*Test` coverage for public classes lacking tests
- goal: Every public top-level main class has a colocated package-mirrored `*Test` or a recorded exemption, **bounded to the pre-enumerated `sections/core-adoption.md` §4.4 list** (13 already covered + ≤4 new tests + 4 exemptions).
- depends_on: [ca-04, ca-05]
- touches: [`infra-plane-integration-sdk/src/test/java/**` — new test files only, in mirrored packages]
- inputs: [`sections/core-adoption.md` §4.4`, existing 13 test classes, core test conventions]
- outputs: [≤4 new colocated tests (`L1HelpCommandTest`, `EndPointModuleTest`, `InfrastructureModuleTest`, `LoadInfrastructureSecretsCommandTest`) and/or recorded exemptions in `STATUS.md`]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` exits 0.
  - New tests match the §4.4 table exactly (≤4 files); every §4.4 exemption is recorded with rationale in `STATUS.md`; no public class silently untested. If the audit finds the cap too small for a real contract, the remainder splits into a follow-up step rather than growing `ca-08` unboundedly.
- size: one bounded coverage concern

### Step ca-09 — Final verification gate (initiative-wide)
- id: ca-09
- stage: tests
- title: Full SDK verify + docs gate + expl consumer + whitespace gate
- goal: Prove the whole initiative green before publication — **promoted to the final gate**: `depends_on` extended to include `rp-changelog` so it verifies the landed docs/changelog state too.
- depends_on: [ca-07, ca-08, ca-10, rp-changelog] — `ca-10` added round-3 explicitly (not only transitively via `rp-changelog`) so the final gate provably runs after the SNAPSHOT rebuild.
- touches: [none — verification]
- inputs: [`PLAN.md` verification plan, `tools/docs/check-docs.sh`, `expl/consumer-maven/pom.xml`]
- outputs: [verification evidence in `STATUS.md`]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` exits 0 — run **twice consecutively** (bounded flake smoke for the `TokenManagerModule` TOKEN_STORE self-registration × `resetForTests()` ordering risk, `sections/core-adoption.md` §2.7). Preceded by `npm ci --prefix tools/docs` (node_modules is gitignored — the docs gate cannot run on a clean tree without it).
  - `bash tools/docs/check-docs.sh` exits 0.
  - SDK snapshot installed first (`mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean install -DskipTests`), then `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify` exits 0 — proves `rp-expl-fqn` fixed the consumer imports.
  - `git diff --check` clean.
- size: one gate

### Step rp-ci-sha-pin — Pin CI action SHAs
- id: rp-ci-sha-pin
- stage: implementation
- title: Pin all 10 `uses:` refs in ci.yml to core's commit SHAs
- goal: SDK CI uses the same immutable action pins as core (`sections/repo-parity.md` §1.1).
- depends_on: []
- touches: [.github/workflows/ci.yml]
- inputs: [`sections/repo-parity.md` §1.1 pin map, core/.github/workflows/ci.yml, SDK .github/workflows/ci.yml]
- outputs: [ci.yml with 10 SHA-pinned `uses:` lines carrying `# vX` comments]
- acceptance:
  - `grep -n "uses:" .github/workflows/ci.yml` shows zero floating tags; every line matches the §1.1 map.
  - YAML structure otherwise unchanged (jobs, `if:` gates, core-install preludes, comments).
  - `git diff --check` clean; workflow YAML parses.
- size: one file, one mechanical concern

### Step rp-pom-enforcer — Widen Java enforcer range
- id: rp-pom-enforcer
- stage: implementation
- title: Change requireJavaVersion `[21,22)` to `[21,)` in SDK pom
- goal: build requirement matches core `core/pom.xml:169` (`sections/repo-parity.md` §1.2).
- depends_on: []
- touches: [infra-plane-integration-sdk/pom.xml]
- inputs: [`sections/repo-parity.md` §1.2, core/core/pom.xml:169]
- outputs: [pom.xml enforcer rule `[21,)`]
- acceptance:
  - `grep -n -A1 "requireJavaVersion" infra-plane-integration-sdk/pom.xml` shows `[21,)`.
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` passes (core SNAPSHOT prelude first). **Note:** this verify is provisional — W0 intra-wave order is unspecified and it may run before `ca-01` installs the new SNAPSHOT; it proves the pom edit compiles, while `ca-09` is the authoritative gate (critic F4 — recorded, dep intentionally not added since the enforcer change is orthogonal to the SNAPSHOT content).
  - no other pom change lands in this step (webmvc/japicmp decisions recorded, not implemented).
- size: one-line change

### Step rp-docs-trust-all — Trust-all double opt-in documentation sweep
- id: rp-docs-trust-all
- stage: docs
- title: Document `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` across SECURITY.md and docs
- goal: every SDK doc describing trust-all flags states the full opt-in chain (`sections/repo-parity.md` §1.3).
- depends_on: [ca-05] — **integration change**: the handler page must describe the landed mirror-core fallback semantics and its FQN (`tools.network.HttpClientsFallbackHandler` post-`ca-03`); wording precision requires the audit step (OQ-2 amendment: OVERRIDE is documented as core's build-time gate, not an SDK use-site consult).
- touches: [SECURITY.md, docs/operations/known-issues.md, docs/api/components/HttpClientsFallbackHandler.md, docs/reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md]
- inputs: [`sections/repo-parity.md` §1.3 file table, core/SECURITY.md:51-56, core docs var page clients/TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md, `sections/core-adoption.md` §2.1]
- outputs: [updated SECURITY.md + 3 docs pages with OVERRIDE in the trust-all chain, new-package FQN, refreshed `**Last verified:**` footers]
- acceptance:
  - `grep -rn "TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE" SECURITY.md docs/operations/known-issues.md docs/api/components/HttpClientsFallbackHandler.md` returns hits in each file.
  - no remaining text claims trust-all requires only `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` + `*_FALLBACK_ENABLED` without mentioning OVERRIDE (frozen `docs/2.0.0/**` exempt).
  - `bash tools/docs/check-docs.sh` exits 0.
- size: one concern (trust-all wording)

### Step rp-docs-core-vars — Core-vars pointer pages for new clients vars
- id: rp-docs-core-vars
- stage: docs
- title: Add 3 pointer pages + index rows for new SDK-relevant core vars
- goal: `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`, `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`, `HTTP_BODY_READER_POOL_SIZE` documented as core-owned pointers; core-only groups named (`sections/repo-parity.md` §1.4).
- depends_on: [ca-05, ca-06] — **critic revision**: `ca-05` so the OVERRIDE page's "SDK relevance" describes the landed mirror-core semantics (OVERRIDE = core build-time gate; SDK selects via `*_FALLBACK_ENABLED` only); `ca-06` so the `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS` page cites the recorded **POST-only** retry decision (`sections/core-adoption.md` §2.2 — only POST collapses to `maxAttempts=1`; PUT/GET/DELETE keep full retry per core `isIdempotentMethod`, RFC 9110).
- touches: [docs/reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md, docs/reference/configuration/variables/core/HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS.md, docs/reference/configuration/variables/core/HTTP_BODY_READER_POOL_SIZE.md, docs/reference/configuration/variables/core/README.md, docs/reference/configuration/variables/README.md]
- inputs: [`sections/repo-parity.md` §1.4 triage, existing pointer-page template, core var pages for canonical links, `sections/core-adoption.md` §2.1–§2.2]
- outputs: [3 new pointer pages, 2 updated index READMEs with new table rows and explicit core-only note for ROOT_PROTECTION_*/DEBUGGING_MODULE_CORE_*/FILE_LOGGING_CORE_*]
- acceptance:
  - 3 new pages exist in pointer format with `**Last verified:**` footer as last non-empty line.
  - both index READMEs list the 3 new vars and name the core-only groups explicitly.
  - every new/edited `.md` passes `bash tools/docs/check-docs.sh`.
- size: one doc group (variables reference)

### Step rp-docs-interfaces — interfaces.security entry in api/interfaces.md
- id: rp-docs-interfaces
- stage: docs
- title: Record `interfaces.security` group status in the SDK interfaces pointer page
- goal: docs reflect that SDK does not (currently) consume `interfaces.security` (`sections/repo-parity.md` §1.5).
- depends_on: [] — non-adoption disposition is already decided (`sections/core-adoption.md` §2.4); `ca-07` audit re-verifies but cannot change the outcome short of escalation. If `ca-07` ever finds SDK `interfaces.security` usage, escalate — do not silently move the row.
- touches: [docs/api/interfaces.md]
- inputs: [`sections/repo-parity.md` §1.5, core/docs/api/interfaces/security.md, sdk-impact §2.3]
- outputs: [interfaces.md with `security` in the unused-groups list + explanatory note, footer bumped]
- acceptance:
  - page mentions `interfaces.security` / `security` group and states SDK non-usage with reason.
  - `bash tools/docs/check-docs.sh` exits 0.
- size: one page, one row

### Step rp-expl-trust-all — expl trust-all wording and env template
- id: rp-expl-trust-all
- stage: expl
- title: Update expl trust-all references for the double opt-in
- goal: `expl/**` files describe the OVERRIDE gate; vault-mtls template documents it (`sections/repo-parity.md` §1.6).
- depends_on: [] — env-var chain wording is accurate regardless of the handler-level consult; `expl/consumer-maven` is NOT touched here (owned by `rp-expl-fqn`).
- touches: [expl/environment/vault-mtls.env.example, expl/vault/vault-expectations.md, expl/downstream/integration-expectations.md, expl/README.md (verify-only)]
- inputs: [`sections/repo-parity.md` §1.3 expl rows, §1.6, core/expl/README.md:27 wording]
- outputs: [vault-mtls.env.example with `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=false` beside `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=false`; expectations docs naming the double opt-in; expl/README.md confirmed unchanged or minimally aligned]
- acceptance:
  - `grep -n "TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE" expl/environment/vault-mtls.env.example` hits; both expectations docs mention the double opt-in.
  - `expl/README.md` safety item 6 still reads "insecure and opt-in only" (parity with core).
  - `bash tools/docs/check-docs.sh` exits 0.
- size: one expl concern

### Step rp-docs-fqn — Docs/root-doc FQN sweep for moved packages (integration-added, critic-revised)
- id: rp-docs-fqn
- stage: docs
- title: Update `tools.clients.*`/`tools.infra_plane.*` FQNs to the new packages across live docs, `STYLE_GUIDE.md`, and `docs/MIGRATION_MAP.md`
- goal: every non-frozen doc reference matches the post-`ca-03`/`ca-04` package tree; the consumer-migration record names the SDK package renames (`sections/repo-parity.md` §1.8).
- depends_on: [ca-03, ca-04, ca-05, ca-08, rp-docs-trust-all, rp-expl-fqn] — **critic revisions**: `rp-docs-trust-all` added because `docs/api/components/HttpClientsFallbackHandler.md` (excluded from this step's touches, owned by `rp-docs-trust-all`) still carries the old FQN and same-wave unordered execution could fail this step's repo-wide gate; `rp-expl-fqn` added (round 2) because the repo-wide gate also covers live `expl/**` hits owned by that step — both sit in W6 and must be ordered; `ca-04` added because the gate covers `src/test` `.java` files; `ca-05`/`ca-08` added because `docs/testing/guarantees-registry.md` rows must sync with landed OVERRIDE behavior and coverage reality.
- touches: [docs/api/README.md, docs/api/components/{README,InfraPlaneAdapter,RequestBodyValidator,RequestBuilders,DocumentsRecover}.md, docs/DOCUMENTATION_STANDARDS.md, docs/testing/guarantees-registry.md, docs/reference/configuration/variables/infrastructure/README.md, docs/reference/configuration/variables/core/CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md, docs/guides/integration/{README,remote-config,remote-report,access-policy}.md, docs/guides/getting-started.md + docs/architecture/README.md (rp-expl-fqn rename fallout — orchestrator amendment round-3, reviewer O1), docs/MIGRATION_MAP.md, STYLE_GUIDE.md (root-level markdown — no freshness footer, but linted by check-docs.sh), RELEASING.md + docs/development/** (verify-only — expected zero hits)]
- inputs: [`sections/repo-parity.md` §1.8 FQN inventory + widened gate, `sections/core-adoption.md` §4.1–§4.2, §5 handoffs, §2.1–§2.2 for guarantees-registry wording]
- outputs: [all live-doc/root-doc FQNs updated to `tools.adapters.infra_plane.*`/`tools.network.*`; `STYLE_GUIDE.md:237` skeleton shows `tools.network.HttpClientsFallbackHandler`; `docs/MIGRATION_MAP.md` package-rename note naming `tools.clients`→`tools.network` and `tools.infra_plane`→`tools.adapters.infra_plane` as consumer-visible changes; guarantees-registry rows re-pointed to new packages and synced with ca-05/ca-08 test reality; `**Last verified:**` footers bumped on touched `docs/**` pages]
- acceptance:
  - repo-wide gate prints nothing outside intentional migration records: `grep -rn "tools\.clients\|tools\.infra_plane" . --include='*.md' --include='*.java' | grep -v -e "docs/2.0.0/" -e "plan/" -e "target/" -e "CHANGELOG.md" -e "docs/MIGRATION_MAP.md"` — **round-3 orchestrator ruling**: `docs/MIGRATION_MAP.md` is exempt because the migration note MUST name the old FQNs verbatim (same exemption class as CHANGELOG historical entries and frozen `docs/2.0.0/`); implementer's literal-gate deviation is ratified, no rewording needed.
  - `STYLE_GUIDE.md` skeleton shows `tools.network.HttpClientsFallbackHandler`.
  - `docs/MIGRATION_MAP.md` names both package renames as consumer-visible changes.
  - guarantees-registry FQN column matches actual packages; rows reflect ca-05's named OVERRIDE tests and ca-08's coverage additions/exemptions (see OQ-4).
  - `bash tools/docs/check-docs.sh` exits 0.
- size: one mechanical sweep + registry sync + one migration note

### Step rp-expl-fqn — expl FQN/compile fallout for moved packages (integration-added)
- id: rp-expl-fqn
- stage: expl
- title: Update `expl/consumer-maven` imports and expl example/README FQNs to the new packages
- goal: `expl/consumer-maven` compiles against the reorganized SDK and expl docs/examples reference real packages — closes the compile break `ca-03` introduces outside `src/`.
- depends_on: [ca-03, rp-expl-trust-all] — needs final main packages (ca-03) and serializes after `rp-expl-trust-all` because both touch `expl/downstream/integration-expectations.md` (trust-all wording vs FQN strings — same file, sequential edits).
- touches: [expl/consumer-maven/src/main/java/consumer_example/Main.java, expl/consumer-maven/src/test/java/consumer_example/L1ConsumerBootstrapTest.java, expl/downstream/l2-service-wiring.example.java, expl/downstream/integration-expectations.md (FQN strings only — trust-all wording already landed), expl/{remote-report,access-policy,remote-config}/README.md]
- inputs: [`sections/core-adoption.md` §4.1, §5 expl handoff, `sections/repo-parity.md` §1.6]
- outputs: [consumer-maven imports on `tools.adapters.infra_plane.InfraPlaneAdapter`; example + README FQNs updated]
- acceptance:
  - `grep -rn "tools\.clients\|tools\.infra_plane" expl/ --include='*.java' --include='*.md'` prints nothing.
  - `expl/consumer-maven` compile is proven by `ca-09`'s `mvn -f expl/consumer-maven/pom.xml clean verify` (requires SDK snapshot install — see verification plan); this step's own gate is the grep + `git diff --check`.
  - `bash tools/docs/check-docs.sh` exits 0 (expl `.md` files are linted repo-wide).
- size: one mechanical sweep (2 java files + doc strings)

### Step rp-changelog — CHANGELOG entries for the resync wave
- id: rp-changelog
- stage: docs
- title: Record resync parity + adoption changes in CHANGELOG.md
- goal: `CHANGELOG.md` `[2.0.0-beta-01-SNAPSHOT] - Unreleased` reflects the final combined state of BOTH tracks.
- depends_on: [rp-ci-sha-pin, rp-pom-enforcer, rp-docs-trust-all, rp-docs-core-vars, rp-docs-interfaces, rp-docs-fqn, rp-expl-trust-all, rp-expl-fqn, ca-05, ca-06, ca-08, ca-10] — **integration + critic revision**: extended from the section's rp-only deps to include the code track's user-facing steps (`ca-05` OVERRIDE behavior, `ca-06` POST-only retry decision recorded in STATUS, `ca-08` coverage) and the two FQN sweeps so entries describe landed reality; `ca-10` added round-3 so entries can name the final core `origin/main` SHA (`e9de3c8`-era). Entries must state the single-attempt collapse applies to **POST only** (PUT stays idempotent) — never "POST/PUT".
- touches: [CHANGELOG.md]
- inputs: [`sections/repo-parity.md` §1 + §4, `sections/core-adoption.md` §6 commit plan, landed diffs of all dependency steps]
- outputs: [CHANGELOG.md Added/Changed entries: SHA-pinned CI actions, enforcer range, package reorganization, trust-all double opt-in, new core-vars pointer pages, coverage additions]
- acceptance:
  - entries are short capitalized sentences ending with periods, matching existing style.
  - `bash tools/docs/check-docs.sh` exits 0.
- size: one file, one concern

### Step ca-10 — Core drift re-sync: audit `d868a9b..e9de3c8` delta + SNAPSHOT rebuild (round-3 addition)
- id: ca-10
- stage: implementation
- title: Audit the mid-flight core `origin/main` advance and reinstall the SNAPSHOT from the new tree
- goal: core `origin/main` advanced `d868a9b` → `e9de3c8` while W6 ran (commits `8f3a771` token TOCTOU/root-unlock hardening, `16c9e17`/`453df08`/`2c2323c`/`646502d` docs+changelog, merges `eb01664`/`e9de3c8`). The local core `dev` tree is already content-identical to `e9de3c8` (`git diff e9de3c8` empty), but the `~/.m2` SNAPSHOT predates it. Prove no SDK-facing impact, reinstall, and refresh any SDK doc facts the core docs delta invalidated.
- depends_on: [ca-07]
- touches: [`~/.m2` artifact; `target/` output inside `/home/main/Projects/Repositories/own/sdks/core/core/` only; `docs/**` ONLY IF the audit finds SDK doc claims invalidated by the core docs delta (e.g. `docs/api/interfaces/security.md`, `docs/core/module-security.md`, `docs/core/universal-registry.md`, `docs/operations/known-issues.md`, `docs/testing/guarantees-registry.md` rewrites); STATUS.md]
- inputs: [`research/core-delta.md`, core `git log d868a9b..e9de3c8`, `git diff d868a9b..e9de3c8 -- core/src`, core docs diff same range]
- outputs: [delta audit disposition record in `STATUS.md`; reinstalled `core-2.0.0-beta-01-SNAPSHOT.jar`; SDK `clean verify` evidence against the new SNAPSHOT; any required doc touch-ups]
- acceptance:
  - `git -C /home/main/Projects/Repositories/own/sdks/core rev-parse origin/main` and `git -C ... diff --stat origin/main dev` executed at run time; resolved SHA + empty-diff proof recorded in `STATUS.md`.
  - Delta audit covers every commit in `d868a9b..e9de3c8`: for each, record SDK impact (expected: none — changes are `TokenManagerModule`/`TokenModule`/`RegistryModule`/`LxTokenTypeInt`/`RegistryUnlockTokenTypeModule` internals + tests + docs; SDK has zero token/registry-store API usage per `ca-07`). Specifically verify the SDK-facing path `ModuleManager.addAdditionalModule` → `MODULE_STORE.register` is unaffected by the `RegistryModule` +76-line diff (read the changed hunks).
  - Core docs delta reviewed for facts SDK docs cite (module-security dispositions, trusted-JVM bounds, registry/security interface contracts, known-issues, guarantees-registry); every stale SDK claim fixed in `docs/**` with `**Last verified:**` footer refresh, or an explicit "no SDK impact" disposition recorded.
  - `mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests` exits 0 (rebuild from current tree ≡ `e9de3c8`).
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` exits 0 against the new SNAPSHOT.
  - `bash tools/docs/check-docs.sh` exits 0 if `docs/**` was touched.
- size: one bounded audit + environment refresh

**Cross-track conflict resolutions (integration + critic round-1 decisions):**

1. `ca-05` ↔ `rp-docs-trust-all`/`rp-docs-core-vars`: OVERRIDE-behavior docs depend on `ca-05`
   so wording matches landed code; `rp-docs-core-vars` additionally depends on `ca-06` for the
   recorded POST-only retry decision (critic F3 — `depends_on` is the complete ordering
   contract, not wave position).
2. `rp-docs-trust-all` vs `rp-docs-fqn` on `docs/api/components/HttpClientsFallbackHandler.md`,
   and `rp-expl-fqn` vs `rp-docs-fqn` on live `expl/**` FQNs: resolved by ownership +
   ordering — `rp-docs-trust-all` owns the handler page entirely (wording + FQN);
   `rp-docs-fqn`'s touches exclude it, AND `rp-docs-fqn depends_on [rp-docs-trust-all,
   rp-expl-fqn]` so its repo-wide gate cannot run before either sibling fix lands
   (critic F2 + round-2 F2).
3. `rp-expl-trust-all` vs `rp-expl-fqn` on `expl/downstream/integration-expectations.md`:
   same file, two concerns — serialized via `rp-expl-fqn depends_on rp-expl-trust-all`;
   touches split wording vs FQN strings explicitly.
4. `ca-09` promoted to initiative final gate (`depends_on` += `rp-changelog`) so the docs
   gate and consumer-maven verify cover the fully landed tree; acceptance now runs
   `clean verify` twice consecutively (TOKEN_STORE × `resetForTests` flake smoke) behind an
   `npm ci --prefix tools/docs` prelude.
5. Package-move compile fallout outside `src/` (`expl/consumer-maven`, expl/docs/root-doc
   FQNs) had no section owner — assigned to `rp-docs-fqn`/`rp-expl-fqn` rather than expanding
   `ca-*` touches beyond the agreed `src/**` boundary. Critic round 1 widened `rp-docs-fqn`
   to `STYLE_GUIDE.md`, `docs/MIGRATION_MAP.md` (rename note), `RELEASING.md` +
   `docs/development/**` (verify-only), with a repo-wide FQN gate exempting
   `docs/2.0.0/`, `plan/`, `target/`, `CHANGELOG.md`.
6. `rp-pom-enforcer`/`rp-ci-sha-pin` verified independent of the ca-chain for file touches;
   `rp-pom-enforcer`'s verify acceptance is annotated provisional (may precede `ca-01`'s
   SNAPSHOT install in W0; `ca-09` is authoritative — critic F4, dep intentionally omitted).

## Verification plan

Exact commands (discovered from `.github/workflows/ci.yml`, poms, `tools/docs`, and the prior
parity wave — see `sections/repo-parity.md` §5 and `sections/core-adoption.md` §1):

```bash
# Core SNAPSHOT prelude (REQUIRED first — resolve SHA at run time, tree-verify, then build;
# core is read-only source; record resolved SHA in STATUS.md — do NOT hard-pin 817ba0a)
git -C /home/main/Projects/Repositories/own/sdks/core rev-parse origin/main   # record output
git -C /home/main/Projects/Repositories/own/sdks/core diff --stat origin/main dev   # must be empty
mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests

# SDK gates (repo root = .../infra-plane-integration-sdk; nested pom, always -f)
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml compile
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test -Dtest=HttpClientsFallbackHandlerTest
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify   # ca-09 runs this TWICE consecutively (TOKEN_STORE×resetForTests flake smoke)

# SDK snapshot install — prerequisite for expl/consumer-maven verification
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean install -DskipTests
mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify

# Docs gate (after every .md-touching step; Node 22 + python3 required)
npm ci --prefix tools/docs
bash tools/docs/check-docs.sh

# Static gates
grep -rn "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src/main   # empty post ca-03 (src/main only — src/test until ca-04)
grep -rn "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src   # empty post ca-04 (src-scoped — expl/ hits are rp-expl-fqn handoffs until W6)
# Repo-wide FQN gate (post rp-docs-fqn/rp-expl-fqn; frozen/historical dirs exempt):
grep -rn "tools\.clients\|tools\.infra_plane" . --include='*.md' --include='*.java' | grep -v -e "docs/2.0.0/" -e "plan/" -e "target/" -e "CHANGELOG.md"   # empty
git diff --check
```

Not run: `-Prelease` (no GPG keys), `-Psecurity-scan` locally without `NVD_API_KEY`,
japicmp/JMH/jcstress/PIT/fault-harness (deferred — OQ-rp-1 covers japicmp). Do not run
`mvn test` without `-f` from repo root — no aggregator pom exists.

Additional verification notes:

- `expl/consumer-maven` resolves `infra-plane-integration-sdk:2.0.0-beta-01-SNAPSHOT` from
  `~/.m2` — the SDK `clean install` prelude is mandatory after the package moves or the example
  compiles against the stale pre-move jar.
- `git diff --check` does not cover untracked new files; whitespace in new files is enforced
  post-commit by CI's `git diff --check "$base_sha...HEAD"`.
- `bash tools/docs/check-docs.sh` lints every committable `.md` repo-wide (root files incl.
  `STYLE_GUIDE.md`, `expl/**`, `docs/**`); `node_modules/` is gitignored so
  `npm ci --prefix tools/docs` is a mandatory prelude on a clean tree; pre-existing
  `docs/2.0.0/**` violations stay resolved via justified `.markdownlint-cli2.jsonc` overrides.

## Publication plan

- Work branch: `dev` (repo rule + carried-over decision; work type `impr`, purpose branch `dev`).
- Commit split (logically separated, ordered so earlier commits provide what later ones use;
  each commit independently coherent — intermediate commits need not pass full CI since
  publication is a single push, but no commit may knowingly break compilation of the tree at
  that point):
  Commit messages follow repo convention — bare capitalized English sentences ending with a
  period, **no conventional-commit prefixes** (`git log` shows zero prefixed messages; critic
  round-1 correction):
  1. "Pinned GitHub Actions to commit SHAs." — `rp-ci-sha-pin` (`.github/workflows/ci.yml` only).
  2. "Widened the Java enforcer range to 21 and above." — `rp-pom-enforcer`
     (`infra-plane-integration-sdk/pom.xml` only; kept separate from any dependency changes).
  3. "Reorganized SDK tools packages to core taxonomy and mirrored the test tree." —
     `ca-03` + `ca-04` as ONE commit (mutually dependent: test paths mirror moved main
     packages) **plus the mechanical FQN fallout in `expl/consumer-maven` (`Main.java`,
     `L1ConsumerBootstrapTest.java`) and `expl/downstream/l2-service-wiring.example.java`** so
     the example never references nonexistent packages at any committed state.
  4. "Required the trust-all HTTP client override flag at the SDK fallback use site." —
     `ca-05` (`HttpClientsFallbackHandler` + its test, final `tools/network/` paths).
  5. "Added colocated tests for uncovered public classes." — `ca-08` new test files (fold
     into commit 4 if the implementer judges them part of the same concern; final split
     confirmed at publication).
  6. "Documented the trust-all double opt-in across security and docs." — `rp-docs-trust-all`
     + `rp-expl-trust-all` (SECURITY.md + docs + expl trust-all wording; one concern).
  7. "Added core-owned variable and interface pointer pages." — `rp-docs-core-vars` +
     `rp-docs-interfaces` (variables + interfaces pointer docs; both are "core contract
     pointers").
  8. "Updated package references across docs and examples." — `rp-docs-fqn` + remaining
     `rp-expl-fqn` doc strings (FQN updates across `docs/**`, `STYLE_GUIDE.md`,
     `docs/MIGRATION_MAP.md`, and `expl/**`; the java-file parts already rode commit 3).
  9. "Recorded the resync changes in the changelog." — `rp-changelog` LAST so entries describe
     the final combined state of both tracks (never write entries for unlanded behavior).
  - `ca-01`/`ca-02`/`ca-06`/`ca-07`/`ca-09` produce no commits (env prep, verification, audits).
- Push: once at the end to `origin/dev` after all steps APPROVED and `ca-09` green.
- No `main` promotion or PR without explicit user request; green `dev` CI is the precondition
  for any later promotion discussion.

## Open questions

**RESOLVED AT USER GATE (2026-12-17):**
- **OQ-1 → DEFER japicmp** (user confirmed; consistent with prior parity).
- **OQ-2 → MIRROR CORE EXACTLY** (user decision): `ca-05` descopes to core-mirror semantics —
  the fallback handler consults only `*_FALLBACK_ENABLED` flags exactly like core's
  `NetworkSecretsLoaderModule`; no SDK-side OVERRIDE use-site check. Trust-all remains
  configurable and opt-in (it simply cannot exist without core's build-time OVERRIDE+BUILD
  double opt-in). Execute the documented descope path; downstream docs steps describe
  core's actual semantics.
- **OQ-3 → FIX IN CORE** (user decision): orchestrator fixes the stale MIT-license line in
  `core/CHANGELOG.md` on core `dev` as a separate commit (outside this initiative's
  publication; not pushed without explicit request).
- **OQ-4 → YES**, guarantees-registry gains the OVERRIDE double-opt-in row (default
  accepted).
- **OQ-5 → CONFIRMED** one final `rp-changelog` commit.
- **OQ-6 → accepted** verified-by-double-run assumption.
- **OQ-7 → accepted** `tools/adapters/infra_plane/` domain subpackage retained.

Confirmed decisions (planner resolutions, flagged for review/user sign-off):

- **OQ-1 (user gate) — japicmp adopt/defer**: repo-parity recommends **DEFER** (consistent with
  prior parity; `japicmp-baseline.sh` compares `HEAD~1` which is noisy for multi-commit SNAPSHOT
  waves; script/plugin block hardcodes `core-*` names needing adaptation; SDK has no release
  tag yet). If the maintainer overrides: copy `core/japicmp-baseline.sh` adapted
  (`infra-plane-integration-sdk-baseline.jar`, module dir `infra-plane-integration-sdk`), plus
  the `exec-maven-plugin`+`japicmp-maven-plugin` pom blocks — adds step `rp-pom-japicmp`.
- **OQ-2 (reviewer confirmation) — `ca-05` stricter-than-core use-site OVERRIDE check**: the
  plan makes the fallback handler require `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE &&
  TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED`, stricter than core's build-time-only gate,
  because `ModuleManager.setTrustEveryOneHttpClient` bypasses `TrustEveryOneHttpClientBuilder`.
  This mirrors core's *semantics* (double opt-in) for a library whose consumers inject clients
  directly. Flagged for reviewer confirmation — alternative is documenting divergence and
  descoping `ca-05` (a recorded descope satisfies downstream deps trivially, but leaves a real
  security gap).
- **OQ-3 — core CHANGELOG MIT-line bug**: `core/CHANGELOG.md:~205` claims re-license "to the
  MIT License" while LICENSE/NOTICE/pom/AGENTS are Apache-2.0. Report-only; no SDK action —
  escalated to orchestrator for maintainer awareness.
- **OQ-4 — guarantees-registry OVERRIDE row (integration-added)**: `rp-docs-fqn` syncs
  `docs/testing/guarantees-registry.md` FQNs and test references; open whether it should also
  gain an explicit guarantee row for the OVERRIDE double opt-in (recommended: yes — it is a
  security invariant with dedicated tests). Default plan assumes yes, riding `rp-docs-fqn`.
- **OQ-5 — CHANGELOG commit granularity**: section proposed either per-concern entries folded
  into each commit or one final changelog commit; resolved here as **one final `rp-changelog`
  commit last** describing combined state. Confirm at user gate.
- **OQ-6 — `resetForTests()` × `TokenManagerModule` TOKEN_STORE race (carried, critic F2)**:
  `TokenManagerModule` lazily self-registers its token store via
  `registerConsumerRegistryStore`; unverified whether `ModuleManager.resetForTests()` (used in
  ≥5 SDK test classes) interacts badly — a race may pass once then flake in CI. Carried as a
  **verified-by-double-run assumption**: `ca-09` runs `clean verify` twice consecutively as a
  bounded flake smoke; `ca-06`/`ca-07` audits record the disposition in `STATUS.md`. If a flake
  appears, the fix is test-side (explicit re-seed in `@BeforeEach`) — escalate rather than
  patch core.
- **OQ-7 — `tools/adapters/infra_plane/` nesting (reviewer sign-off)**: core's
  `tools/adapters/` is flat; the plan keeps the SDK's `infra_plane/` domain subpackage
  deliberately (`sections/core-adoption.md` §4.1 reviewer note). Fallback if rejected:
  flatten to `tools/adapters/InfraPlaneAdapter` + sibling packages — recorded, not silent.
- **Note — `ca-04` docs grep is enumerate-and-handoff, not a hard gate**: the adoption track
  must not edit `docs/**` (sibling track owns them); remaining doc hits are enumerated into
  `STATUS.md` for `rp-docs-fqn`. The hard repo-wide FQN gate lives in `rp-docs-fqn` acceptance.

Assumptions recorded (non-blocking):

- A-int-1: the 10-`uses:` count (not 9) is correct — verified against `.github/workflows/ci.yml`
  (`sections/repo-parity.md` §6, A-rp-2).
- A-int-2: `expl/consumer-maven` needs the SDK `clean install` prelude before its `clean
  verify` — added to the verification plan explicitly.
- A-int-3: `docs/DOCUMENTATION_STANDARDS.md`'s `tools.infra_plane` mention is a package-example
  reference updated by `rp-docs-fqn`; if it is intentionally generic, the implementer records
  that in `STATUS.md` instead of editing.
- A-int-4: core `origin/main` SHA is resolved at `ca-01` execution time (drifted
  `817ba0a`→`d868a9b`, docs-only delta); all core line references remain valid unless a code
  commit lands mid-execution (`sections/core-adoption.md` §2.7).
