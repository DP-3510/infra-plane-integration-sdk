# STATUS — core-main-resync

## Initiative state

- Slug: `core-main-resync`
- STATUS: PUBLISHED — Stage 4 complete 2026-12-18
- Current stage: COMPLETE — all 19 steps APPROVED; ca-09 final gate green; 10 split commits pushed `f66a1a4..6ca4734` to `origin/dev` (CI green); dev→main merged as `b46986e` "Merged core main resync." after green dev CI per user instruction (main CI green).
- Gate resolutions: OQ-1 japicmp DEFER; OQ-2 ca-05 MIRROR-CORE-EXACTLY (descope stricter use-site OVERRIDE check); OQ-3 core CHANGELOG MIT-line fix assigned to orchestrator on core dev; OQ-4 OVERRIDE guarantees row YES; OQ-5 single changelog commit; OQ-6 double-run assumption accepted; OQ-7 infra_plane subpackage retained.
- Last updated: 2026-12-18

## Carried-over decisions (from core-main-parity, confirmed by user)

- Work happens on `dev`; split commits; single push to `origin/dev` at the end; no `main` promotion, no PR.
- Core is built in place from `/home/main/Projects/Repositories/own/sdks/core/core/pom.xml` (tree verified equal to `origin/main` before build) and installed as SNAPSHOT to `~/.m2`.
- Docs and test coverage parity with core is in scope ("docs, tests coverages the same").
- SDK relicensing to Apache License 2.0 is ALREADY DONE — commit `f66a1a4` on `origin/dev` (LICENSE, NOTICE, pom license block, README/AGENTS/CHANGELOG/onboarding references).

## Current stage summary

- Intake complete. Core `origin/main` is 15 commits ahead of the previous parity baseline (`8aced6a` ≡ `1121ceb` tree): token infrastructure, module security contract, token-gated root protection, CORE log categories/core-events channel, network retry + secret persistence + trust-all TLS opt-in hardening, execution-engine fix, Apache license migration, CI/build changes.
- SDK still depends on `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` (core version unchanged — bump = rebuild/install new SNAPSHOT).
- Next: research stage — core delta analysis, SDK impact analysis, repo-template delta.

## Step table

| id | stage | state | assigned agent | review state | notes |
| --- | --- | --- | --- | --- | --- |
| ca-01 | expl | IMPLEMENTED | implementer subagent | APPROVED (r1) | core SNAPSHOT built+installed from dev tree (orchestrator-approved ruling: sole origin/main↔dev delta = OQ-3 CHANGELOG line, non-build-input); ready for review → `reviews/step-ca-01-r1.md` |
| rp-ci-sha-pin | implementation | IMPLEMENTED | implementer subagent | APPROVED (r1) | 10 `uses:` refs pinned to core SHAs in `.github/workflows/ci.yml`; reviewer verifying |
| rp-pom-enforcer | implementation | IMPLEMENTED | implementer subagent | APPROVED (r1) | `[21,22)` → `[21,)`; `mvn clean verify` green (78 tests); verdict `reviews/step-rp-pom-enforcer-r1.md` |
| ca-02 | tests | IMPLEMENTED | implementer subagent | APPROVED (r1) | baseline `clean verify` green: 78 tests, 0 failures vs fresh core SNAPSHOT (ca-01); reviewer independently re-ran verify → BUILD SUCCESS → `reviews/step-ca-02-r1.md` |
| ca-03 | implementation | IMPLEMENTED | implementer subagent | APPROVED (r1) | main-source package reorg per §4.1 — 8 files moved, compile green, old-FQN grep empty on src/main → `reviews/step-ca-03-r1.md` |
| ca-04 | tests | IMPLEMENTED | implementer subagent | APPROVED (r1) | test tree mirrored per §4.2 — 13 tests moved, 78 tests green, src-wide FQN grep empty; docs/expl hits recorded as rp-* handoffs; verdict `reviews/step-ca-04-r1.md` |
| ca-05 | implementation | IMPLEMENTED | implementer subagent | APPROVED (r1) | AMENDED per user gate OQ-2: mirror core exactly — handler already verbatim mirror, no prod change; +1 flag-matrix test (79 green); audit in verification log; verdict `reviews/step-ca-05-r1.md` |
| ca-06 | tests | IMPLEMENTED | implementer subagent | APPROVED (r1) | network sender adoption audit (retry/idempotency decision record); +2 POST method-pin tests; decision recorded in verification log; verdict `reviews/step-ca-06-r1.md` |
| rp-docs-interfaces | docs | IMPLEMENTED | implementer subagent | APPROVED (r2) | `interfaces.security` in unused-groups list; accurate opt-in/policy-less wording, `security` in package-move note, gate green → `reviews/step-rp-docs-interfaces-r2.md` |
| ca-08 | tests | IMPLEMENTED | implementer subagent | APPROVED (r1) | 4 new tests per §4.4 cap + 4 exemptions recorded; 93 tests green; reviewer independently re-ran test → 93/93 green; verdict `reviews/step-ca-08-r1.md` |
| rp-expl-trust-all | expl | IMPLEMENTED | implementer subagent | APPROVED (r1) | expl trust-all env template + expectations docs → three-flag chain wording (OQ-2 mirror-core semantics); check-docs.sh green; verdict `reviews/step-rp-expl-trust-all-r1.md` |
| ca-07 | tests | IMPLEMENTED | implementer subagent | APPROVED (r1) | security/logging/token adoption audit — all §2.3–2.5 non-adoption dispositions verified against real code; full disposition record in verification log; verdict `reviews/step-ca-07-r1.md` |
| rp-docs-trust-all | docs | IMPLEMENTED | implementer subagent | APPROVED (r1) | trust-all double opt-in docs sweep (SECURITY.md + 3 pages); OQ-2 mirror-core semantics; repo-wide check-docs.sh red ONLY on sibling-step `l2-service-wiring.example.java` rename links (outside touches) — verdict `reviews/step-rp-docs-trust-all-r1.md` |
| rp-expl-fqn | expl | IMPLEMENTED | implementer subagent | APPROVED (r1) | FQN sweep done: 7 expl files `tools.infra_plane.main.InfraPlaneAdapter` → `tools.adapters.infra_plane.InfraPlaneAdapter`; consumer-maven verify green (reviewer re-ran: 2 tests); expl grep empty; check-docs.sh exits 1 ONLY on external-rename fallout `docs/guides/getting-started.md:144` (docs/ outside touches — tracked for rp-docs-fqn, whose touches need amendment); verdict `reviews/step-rp-expl-fqn-r1.md` |
| rp-docs-core-vars | docs | IMPLEMENTED | implementer subagent | APPROVED (r1) | 3 pointer pages + both index READMEs updated per §1.4; reviewer independently verified all facts vs core builders + SDK request builders; per-file gate stages green; verdict `reviews/step-rp-docs-core-vars-r1.md` |
| rp-docs-fqn | docs | IMPLEMENTED | implementer subagent | APPROVED (r2) | r1 findings fixed (slash-form paths in secrets pages, `.main` segment in 2 READMEs, test count 17+1=18); reviewer re-verified all 3 grep forms empty, check-docs.sh exit 0, line refs accurate — verdict `reviews/step-rp-docs-fqn-r2.md` |
| ca-10 | tests | IMPLEMENTED | implementer subagent | APPROVED (r1) | core drift re-sync `d868a9b..e9de3c8`: delta audit clean (zero SDK impact), SNAPSHOT rebuilt+installed, SDK `clean verify` 93/93 green vs new SNAPSHOT; docs/** untouched (no stale claims) — verdict `reviews/step-ca-10-r1.md` |
| rp-changelog | docs | IMPLEMENTED | implementer subagent | APPROVED (r2) | r1 finding fixed — bullet now covers all 8 non-replace POST-built `AnyDataRequestsBuilder` methods incl. fetch/checkExistance/remove per ca-06 handoff; reviewer re-verified wording + check-docs.sh exit 0; verdict `reviews/step-rp-changelog-r2.md` |
| ca-09 | tests | IMPLEMENTED | implementer subagent | APPROVED (r1) | initiative final gate all green — reviewer independently re-ran `clean verify` (93/93), check-docs.sh (exit 0), consumer-maven verify (2/2), `git diff --check` (clean); 71-entry inventory all mapped to approved steps → `reviews/step-ca-09-r1.md` |

## Research log

- Research complete: sdk-impact-and-layout.md — no compile-breaking core API use found; core dev tree verified identical to origin/main; gaps: TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE handling, preferred-client/retry path, pinned CI SHAs, japicmp/jcstress/JMH parity, mirrored test layout, docs/core+testing areas.
- Research complete: core-delta.md — full API/config delta: interfaces.security contract, token infra, root protection, CORE log category + core-events channel, retry/backoff/idempotency-gated network sender, trust-all double opt-in, secret-persistence hardening. Compile risk low; behavioral deltas enumerated.
- Research complete: core-repo-template-delta.md — CI SHA pinning, enforcer [21,), new core-vars doc areas, SECURITY.md trust-all staleness, japicmp strict mode, core CHANGELOG MIT-line contradiction flagged.

## Planning log

- 2026-12-17 — repo-parity planner applied critic ROUND-2 residuals to
  `sections/repo-parity.md`: `rp-docs-fqn` `depends_on` += `rp-expl-fqn` (repo-wide
  gate covers `expl/**`; intra-W6 order trust-all → expl-trust-all → expl-fqn →
  docs-fqn); header core ref changed from stale `817ba0a` to execution-time
  `git rev-parse origin/main` + `ca-01` tree-equality wording (core main now
  `d868a9b`); recorded explicit exemption that sibling fallback pointer pages get
  no OVERRIDE "Related variables" links (index rows only). No code implemented.
- 2026-12-17 — repo-parity planner applied critic CHANGES round to
  `sections/repo-parity.md`: added `rp-docs-fqn`/`rp-expl-fqn` step schemas (were
  PLAN-only) with corrected `depends_on` (`rp-docs-fqn` += `rp-docs-trust-all`,
  `ca-04`, `ca-08`; `rp-docs-core-vars` += `ca-05`,`ca-06`; `rp-docs-trust-all` += `ca-05`;
  `rp-changelog` extended to both tracks); propagated the POST-only idempotency
  correction (PUT keeps retries per core `isIdempotentMethod`); fixed pointer-page
  count 12→11; added `STYLE_GUIDE.md:237` stale FQN + `docs/MIGRATION_MAP.md`
  package-rename note + repo-wide FQN gate (exempt: `docs/2.0.0/`, `plan/`,
  `target/`, `CHANGELOG.md` historical) + verify-only `RELEASING.md`/
  `docs/development/**` to `rp-docs-fqn`; added §1.8 FQN inventory; added
  `Updated package references in docs and examples.` commit proposal. No code
  implemented.
- 2026-12-17 — repo-parity planner wrote `sections/repo-parity.md`: 7 steps (`rp-ci-sha-pin`,
  `rp-pom-enforcer`, `rp-docs-trust-all`, `rp-docs-core-vars`, `rp-docs-interfaces`,
  `rp-expl-trust-all`, `rp-changelog`). Key decisions: pin all 10 `uses:` (assignment said 9 —
  actual count is 10 incl. two core-repo checkouts); enforcer `[21,22)`→`[21,)`; NO
  `spring-boot-starter-webmvc` (zero `org.springframework` imports in SDK src/main); japicmp
  DEFER recommended (open question OQ-rp-1 for user gate); 3 new core-vars pointer pages
  (TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE, HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS,
  HTTP_BODY_READER_POOL_SIZE), ROOT_PROTECTION_*/DEBUGGING_MODULE_CORE_*/FILE_LOGGING_CORE_*
  get index-note only; `interfaces.security` goes in the unused-groups list (SDK imports none
  of it); test package-mirroring/fault-harness deferred to core-adoption track / explicit defer.

## Review log

- 2026-12-18 — ca-10 review r1 verdict **APPROVED**:
  `reviews/step-ca-10-r1.md`. Reviewer independently verified (evidence produced
  by reviewer, not reused): core `rev-parse origin/main` = `e9de3c8…`,
  `git diff --stat origin/main dev` empty, `git log d868a9b..e9de3c8` = exactly
  the 8 enumerated commits; `git diff --stat d868a9b..e9de3c8 -- core/src` confined
  to the claimed token/registry files (`ModuleManager.java` absent from diff);
  `ModuleManagerModule` +26 read in full = comment-only; `RegistryModule` diff
  hunks read — `register` typed (:401)/keyed (:550) carry no token gate,
  `MODULE_STORE` is non-root (`new RegistryModule(MODULE_STORE_ID, false)` :152),
  privileged-type requirement is ROOT-branch-only and fail-closed;
  `LxTokenTypeInt.isPubliclyIssuable()` is an additive default method.
  SDK-wide grep for token/registry symbols over `src` + `expl` → zero hits;
  `addAdditionalModule` call sites unchanged (3). Fresh SNAPSHOT jar confirmed
  in `~/.m2` (975,022 B @ 2026-12-18 00:46). Reviewer re-ran
  `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` →
  **BUILD SUCCESS**, **Tests run: 93, Failures: 0, Errors: 0, Skipped: 0**
  against the new SNAPSHOT. Docs-impact dispositions spot-checked
  (`docs/api/interfaces.md` security paragraph, `known-issues.md`,
  `guarantees-registry.md`, core `module-security.md`) — all claims still
  accurate. No findings; no second pass.
- 2026-12-17 — ca-07 review r1 verdict **APPROVED**:
  `reviews/step-ca-07-r1.md`. Reviewer independently verified (evidence produced by
  reviewer, not reused): SDK-wide grep over `infra-plane-integration-sdk/src` + `expl/`
  for `checkPermission|LxModuleSecInt|LxTokenManagerInt|LxTokenInt|RegistryUnlockToken|
  issueRootUnlockToken|LxRegistryInt|registerConsumerRegistryStore|RegistryManager|
  TokenManager|LogStatus.CORE` → **zero hits** (exit 1); SDK registration = exactly 3
  `addAdditionalModule` open-path calls (`L1ModuleBuilderController.java:37,40`,
  `L1AppStarter.java:87`); core `ModuleManagerModule.checkPermission` (`:276-291`) is
  invoked only by the SECURITY_CONTRACT view ops (`:821-902`) — keyed/typed
  `addModule` paths (`:294-307`, `:444-459`) do `isFixedRootKey` guard +
  `MODULE_STORE.register` only, with core's own comment "module add/replace/remove
  never call this gate — functional-module registration stays token-free by design"
  (`:268-275`); `LogStatus.MESSAGE` banners intact at `L1AppStarter.java:61,70,115,117`,
  zero `LogStatus.CORE`; `LxSecretStoreInt`/`getSecretManager` flow confirmed
  (17+ hits), zero `TokenManager`/`getTokenManager`; reviewer ran `mvn -B -ntp -f
  infra-plane-integration-sdk/pom.xml test` → **BUILD SUCCESS** (5.559 s, finished
  22:20:00), **Tests run: 93, Failures: 0, Errors: 0, Skipped: 0**. Non-blocking nits:
  implementer's core line cites approximate (substance correct); §2.3's "test asserts
  MESSAGE banners" phrasing imprecise (test asserts bootstrap outcomes). No second pass.

- 2026-12-17 — rp-expl-fqn review r1 verdict **APPROVED** (external-fallout caveat on
  check-docs acceptance): `reviews/step-rp-expl-fqn-r1.md`. Reviewer independently
  verified: `git diff expl/` → all FQNs correctly `tools.infra_plane.main.` →
  `tools.adapters.infra_plane.` (matches ca-03 package tree); expl-wide
  `tools\.clients|tools\.infra_plane|infra_plane\.main` greps → empty; reviewer ran
  `mvn -f expl/consumer-maven/pom.xml clean verify` → BUILD SUCCESS, 2 tests green;
  `git diff --check` clean; `check-docs.sh` → exit 1 solely on
  `docs/guides/getting-started.md:144` stale link (external rename fallout, outside
  touches — markdownlint 133 files 0 issues). Rename anomaly dispositioned KEEP:
  `L2ServiceWiringExample.java` is byte-identical to HEAD except the corrected FQN
  line, class name matches filename, file is non-compiled docs. Non-blocking O1:
  `rp-docs-fqn` touches (PLAN.md:523) do NOT list `docs/guides/getting-started.md` or
  `docs/architecture/README.md` — orchestrator must amend touches or assign a fix
  before rp-docs-fqn's check-docs acceptance can pass. No second pass.
- 2026-12-17 — rp-docs-core-vars review r1 verdict **APPROVED**:
  `reviews/step-rp-docs-core-vars-r1.md`. Reviewer independently verified: all 3 new
  pointer pages in established format with `**Last verified:**` footer as last
  non-empty line; `git diff` of both index READMEs shows the 3 new rows + new
  "Trust-all build opt-in" group + explicit `ROOT_PROTECTION_*`/
  `DEBUGGING_MODULE_CORE_*`/`FILE_LOGGING_CORE_*` core-only naming; sibling
  CUSTOM_/DEFAULT_ pages unchanged and FALLBACK_ENABLED "Related variables"
  carries no OVERRIDE link (exemption honored — its diff is the approved
  rp-docs-trust-all change only). Facts cross-checked against core source:
  `ClientsModuleBuilder.java:140-173` (all 3 flag defaults), `ClientsModule.java:21-24`
  (`DEFAULT_HTTP_BODY_READER_POOL_SIZE=4`), `NetworkRequestSenderModule.java:100,1286-1291`
  (clamp 64), `:302-331` (`isIdempotentMethod`/`isDefinitelyPreSendStage`),
  `:349-388` (non-idempotent → maxAttempts=1); SDK POST/PUT/GET claims verified per-method
  in `AnyDataRequestsBuilder` (8 POST incl. remove×2, 2 PUT replace-only),
  `OwnedEntitesRequestsBuilder` (GET×4/PUT×2), `AdditionlRequestsBuilder` (GET only).
  Reviewer ran all 4 per-file gate stages on the 5 touched files → all exit 0;
  repo-wide `check-links.py` → exactly 1 broken link, the known sibling-caused
  `docs/guides/getting-started.md:144` → renamed `l2-service-wiring.example.java`
  (rp-expl-fqn fallout, outside touches — orchestrator disposition still needed;
  count dropped from 3 to 1 as rp-expl-fqn landed its expl-side link fixes).
  No findings; no second pass.
- 2026-12-17 — ca-08 review r1 verdict **APPROVED**:
  `reviews/step-ca-08-r1.md`. Reviewer independently verified: `git status --short`
  → only new untracked dirs `commands/` + `modules/` under `src/test` holding
  exactly the 4 §4.4 files; all other `M`/`RM` entries are prior reviewed steps
  (ca-03/ca-04 moves, `rp-*` files). Read all 4 new tests + the 4 classes under
  test + `L1DataLoadController`: assertions match real public contracts
  (`fetchCommandText()` strings verbatim per §4.4; `EndPointModule` constants;
  `InfrastructureModule` 11-arg ctor field/ADDR composition; thin command
  no-throw per "keep minimal" scope). Conventions match existing tests (JUnit5,
  import sections, `resetForTests()`). Coverage accounting recomputed:
  24 main classes = 16 covered by 13 prior test files + 4 new + 4 exemptions;
  no silent gaps, cap respected. Exemptions spot-checked against code:
  `BaseSecretsEnvLoader` abstract (4 abstract methods), status commands are
  thin delegates, `InfraPlaneAdapter` (604 lines) requires full ModuleManager
  bootstrap (`:54-57`, `:98`). Reviewer ran `mvn -B -ntp -f
  infra-plane-integration-sdk/pom.xml test` → **BUILD SUCCESS** (3.808 s,
  finished 22:10:01), **Tests run: 93, Failures: 0, Errors: 0, Skipped: 0**
  across 17 surefire reports. Non-blocking: `LoadInfrastructureSecretsCommandTest`
  is near-tautological (command swallows all results — inherent to §4.4 thin
  scope); `EndPointModule`/`InfrastructureModule` expose `public final` fields
  not accessors, so field assertions stand in for the "getters/setters" scope.
  No second pass.
- 2026-12-17 — rp-docs-interfaces review r1 verdict **CHANGES_REQUESTED**:
  `reviews/step-rp-docs-interfaces-r1.md`. Reviewer independently verified:
  all 10 listed contract names exact vs core `interfaces/security/` (7
  interfaces + 3 enums); non-usage grep over SDK `src/main` empty; reviewer
  re-ran `check-docs.sh` → exit 0; footer + touches scope clean. Blocking
  finding: `docs/api/interfaces.md:34-36` claims "core's root registry
  defaults are open for L1 consumers" — inaccurate: `core-root` defaults to
  `ROOT_PROTECTION_MODE=STRICT_PROTECTION` with fail-closed
  `RootRegistrySecurityPolicyModule`; the permit-all `OpenSecurityPolicyModule`
  default applies only to policy-less consumer registries. One-sentence
  reword required; second pass needed.
- 2026-12-17 — rp-expl-trust-all review r1 verdict **APPROVED**:
  `reviews/step-rp-expl-trust-all-r1.md`. Reviewer independently verified: `git diff expl/` =
  exactly the 3 expected files (`expl/README.md` unchanged, item 6 "insecure and opt-in only"
  at line 25); three-flag chain wording correct per OQ-2 amendment — BUILD+OVERRIDE build-time
  gate matches core `TrustEveryOneHttpClientBuilder.java:25-35` SECURITY refusal, SDK
  `HttpClientsFallbackHandler.java:55-89` consults only `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED`
  under the ARE_SET guard (zero OVERRIDE refs in SDK src/main); flag names verbatim vs core
  `ClientsModuleBuilder.java:140-147`/`ClientsModule.java:38-45`; "do not use in production"
  warnings preserved in all touched files; reviewer ran `git diff --check` (clean) and
  `bash tools/docs/check-docs.sh` → exit 0 (130 files, 0 issues). Non-blocking nits recorded in
  the verdict file (comment line-wrap splitting a flag name; "double" wording absent from
  integration-expectations.md but substance complete). No second pass.
- 2026-12-17 — ca-05 review r1 verdict **APPROVED**:
  `reviews/step-ca-05-r1.md`. Reviewer independently verified the amended
  (OQ-2 mirror-core-exactly) goal: SDK `HttpClientsFallbackHandler.java:51-67` is
  verbatim-identical to core `NetworkSecretsLoaderModule.java:22-38` (ARE_SET guard,
  secure defaults, only `*_FALLBACK_ENABLED` reads); zero
  `TRUST_EVERYONE_HTTP_CLIENT_OVERRIDE` use-site consults in SDK `src/main` and in
  core `src/main` outside `TrustEveryOneHttpClientBuilder.build():33-35`
  (build-time gate confirmed); `git diff -M` on the test file shows only ca-04's
  package move + ONE added test `skipsDisabledTrustEveryOneClient` (no weakened
  assertions); handler file diff = package rename only (unchanged by ca-05);
  reviewer re-ran `mvn test -Dtest=HttpClientsFallbackHandlerTest` → 13/13 green and
  full `mvn test` → **79 tests, 0 failures**; deviation-log amendment entry present.
  Non-blocking nit: `sections/core-adoption.md` §2.1/§7 still carry the descoped
  stricter schema text — STATUS deviation log is authoritative; orchestrator may
  annotate the section to prevent later steps re-adding the OVERRIDE consult. No
  second pass.
- 2026-12-17 — ca-04 review r1 verdict **APPROVED**:
  `reviews/step-ca-04-r1.md`. Reviewer independently verified: `git status --short` → exactly
  13 `RM` test renames + `M FailingPutSecretStore.java` under `src/test` (sibling `ci.yml`/`pom.xml`
  + ca-03 `src/main` files untouched by this step; `docs`/`expl` clean); `git diff -M` full read →
  package-decl + import-line changes only, zero logic edits (spot-checked `DocumentsRecoverTest`,
  `RequestsBuilderContractTest`, `HttpClientsFallbackHandlerTest`, loader/main/setter tests);
  `FailingPutSecretStore.java:12,16` → `public class` + `public` ctor, `getDelegate()`
  package-private; reviewer ran `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` →
  **BUILD SUCCESS** (4.438 s, finished 22:05:04), surefire **Tests run: 78, Failures: 0,
  Errors: 0, Skipped: 0**; `find src/test -name '*.java' | wc -l` → **14**; src-wide
  `tools\.clients|tools\.infra_plane` grep → empty; §4.2 mapping exact (13 destinations match
  actual main packages); handoff spot-checks confirmed old FQNs in `docs/api/README.md`,
  `docs/testing/guarantees-registry.md`, `expl/consumer-maven/.../Main.java:13`, `STYLE_GUIDE.md`;
  verify-only files (`MIGRATION_MAP.md`, `RELEASING.md`, `docs/development/**`) confirmed zero-hit.
  Non-blocking nit: STATUS handoff label says "6 files / 6 hits" for `rp-expl-fqn` — actual is
  7/7 (enumerated file list is complete and correct; count typo only). No second pass.
- 2026-12-17 — ca-03 review r1 verdict **APPROVED**:
  `reviews/step-ca-03-r1.md`. Reviewer independently verified: `git status --short` → only the
  8 `RM` renames + 2 `M` import-edit files under `src/main` (sibling `ci.yml`/`pom.xml`
  untouched by this step); `git diff -M` full read → package/import lines only, zero logic
  edits; §4.1 mapping exact (1 adapter + 5 request_builders + 1 recovery →
  `tools/adapters/infra_plane/`, `HttpClientsFallbackHandler` → `tools/network/`,
  `ResponseHandler` correctly unmoved, empty old dirs removed); reviewer ran
  `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean compile` → **BUILD SUCCESS**,
  24 sources recompiled (javac release 21); both grep gates (`tools\.clients|tools\.infra_plane`
  and `infra_plane\.main` on `src/main`) → empty. Reviewer signed off on the deliberate
  `tools/adapters/infra_plane/` nesting. No findings; no second pass.
- 2026-12-17 — ca-02 review r1 verdict **APPROVED**:
  `reviews/step-ca-02-r1.md`. Reviewer independently re-ran
  `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` →
  **BUILD SUCCESS** (6.663 s, finished 22:01:33), surefire **Tests run: 78,
  Failures: 0, Errors: 0, Skipped: 0** against the ca-01 core SNAPSHOT
  (jar 973,923 B @21:59 in `~/.m2`). `git status --porcelain` shows only the
  sibling-step files (`ci.yml`, `pom.xml`) — ca-02's `touches: [none]` read-only
  constraint satisfied. Acceptance met; no findings; no second pass.
- 2026-12-17 — rp-pom-enforcer review r1 verdict **APPROVED**:
  `reviews/step-rp-pom-enforcer-r1.md`. Independent evidence: pom diff is exactly
  `[21,22)` → `[21,)` at `infra-plane-integration-sdk/pom.xml:115` (1+/1-, no other pom
  change); rule structure matches core `core/core/pom.xml` enforcer block (`[21,)` at
  ~line 169); zero `spring-boot-starter-webmvc` occurrences in the pom; reviewer ran
  `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml validate` → BUILD SUCCESS
  (RequireJavaVersion/RequireMavenVersion passed). Implementer's `clean verify`
  (78 tests green) accepted as provisional per PLAN.md acceptance annotation;
  `ca-09` remains the authoritative gate. No findings; no second pass required.
- 2026-12-17 — step reviewer r1 for `ca-01`: verdict **APPROVED** — `reviews/step-ca-01-r1.md`. Independently re-verified: `origin/main=d868a9b`, `dev=68a588d`, `diff --stat` = sole `CHANGELOG.md` 1-line deletion (OQ-3 fix, non-build-input per `core/core/pom.xml:148-153`); fresh jar in `~/.m2` (973,923 B @21:59, 477 classes, `core-version.properties=2.0.0-beta-01-SNAPSHOT`, installed pom identical to source); zero tracked modifications in core and SDK repos (SDK dirty files belong to sibling `rp-*` steps; `plan/` gitignored per D2). Deviation properly logged + orchestrator-approved.
- 2026-12-17 — critic (completeness lens) verdict **CHANGES**: `reviews/critic-completeness.md`. Findings: F1 `docs/MIGRATION_MAP.md` uncovered for consumer-visible package renames; F2 research-flagged `resetForTests`×token-store race dropped from open questions/steps; F3 retry-inheritance verification is structural-only; F4 `RELEASING.md`/`docs/development` + sibling pointer-page links unrecorded.
- 2026-12-17 — critic (step sizing & dependency lens) verdict **CHANGES**: `reviews/critic-sizing.md`. Findings: F1 `ca-03` acceptance grep over `src` includes `src/test` which retains old FQNs until `ca-04` — scope to `src/main` and add repo-wide grep to `ca-04`; F2 `rp-docs-fqn` missing `depends_on: rp-docs-trust-all` (its docs-wide FQN grep covers `HttpClientsFallbackHandler.md`, owned by the same-wave sibling); F3 `rp-docs-fqn` should depend on `ca-08`, `rp-docs-core-vars` on `ca-06` (wave order currently saves both); F4 `rp-pom-enforcer` soft-depends on `ca-01` SNAPSHOT output; F5 `ca-08` sizing risk — unbounded new-test authoring, planner to bound or split.

## Deviation log

(append-only)

- 2026-12-17 — ca-05 AMENDMENT (orchestrator-approved via user gate OQ-2 = "MIRROR CORE
  EXACTLY"): the PLAN.md ca-05 schema's stricter-than-core use-site
  `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` consult is DESCOPED. The SDK fallback handler must
  mirror core's use-site semantics exactly — consult only the `*_FALLBACK_ENABLED` flags
  under the `clientsModule != null && ARE_SET` guard with secure defaults. Core enforces
  OVERRIDE at BUILD time in `TrustEveryOneHttpClientBuilder`, so a trust-all client cannot
  exist without it; the handler's trust-all candidate is inert unless core built the client.
  Step re-scoped to mirror-audit + test alignment; downstream docs steps (`rp-docs-trust-all`,
  `rp-docs-core-vars`) must describe core's actual semantics, not the descoped use-site check.
- 2026-12-17 — ca-01 implementer: tree-equality gate `git diff --stat origin/main dev` on core repo returned NON-EMPTY (1 file, `CHANGELOG.md`, 1 deletion). Root cause identified: core `dev` carries commit `68a588d` "Removed stale MIT relicensing changelog entry." — the OQ-3 fix the orchestrator was assigned to land on core dev. `dev` = `origin/main` (`d868a9b`) minus exactly that one stale CHANGELOG line; all code/build inputs identical. Step halted per assignment contract ("if non-empty, STOP and report BLOCKED") — orchestrator decision required: either approve building `dev` as-is (delta is docs-only, CHANGELOG.md is not a build input for the jar — verify packaging), or reset core tree to `origin/main` before build.
- 2026-12-17 — ca-01 RESUMED, **orchestrator ruling: PROCEED building the `dev` tree as-is** (approved deviation from the literal tree-equality acceptance). Rationale: the sole `origin/main`↔`dev` delta is the root `CHANGELOG.md` stale-MIT-line removal (`68a588d`, the OQ-3 fix intentionally committed to core dev). `CHANGELOG.md` is not a Maven build input — resources come only from `src/main/resources` (`core/core/pom.xml:148-153`) — so the built SNAPSHOT is content-equivalent to an `origin/main` build. Tree-equality intent (no unexpected code drift) is satisfied: the diff is exactly the known docs-only line. Build ran green; step marked IMPLEMENTED.
- 2026-12-17 — **core `origin/main` drifted mid-flight** (`d868a9b` → `e9de3c8`, user-reported):
  7 new commits — `8f3a771` token TOCTOU/root-unlock capability hardening
  (`TokenManagerModule` +217, `RegistryModule` +76, `TokenModule`, new
  `LxTokenTypeInt`/`RegistryUnlockTokenTypeModule`, ~1.4k lines of new core tests) plus
  docs/changelog commits `16c9e17`, `453df08`, `2c2323c`, `646502d`, merges `eb01664`,
  `e9de3c8`. Local core `dev` HEAD `646502d` is content-identical to `e9de3c8`
  (`git diff e9de3c8` empty — verified by orchestrator), but the `~/.m2` SNAPSHOT installed
  by `ca-01` predates the delta. **Orchestrator amendment (round-3)**: added step `ca-10`
  (W7, before `rp-changelog`) — delta audit + SNAPSHOT rebuild + SDK `clean verify` +
  doc-fact refresh if the core docs delta invalidated SDK doc claims; `rp-changelog`
  and `ca-09` `depends_on` extended with `ca-10`; step count 18→19. Also amended
  `rp-docs-fqn` touches to include `docs/guides/getting-started.md` +
  `docs/architecture/README.md` (rp-expl-fqn reviewer O1 — rename fallout links; the
  in-flight implementer was already briefed on both files).
- 2026-12-17 — rp-expl-fqn implementer: **external working-tree rename detected mid-run** — `expl/downstream/l2-service-wiring.example.java` was renamed to `expl/downstream/L2ServiceWiringExample.java` (untracked new file + deleted old path in `git status`) by an actor outside this step between my FQN edit (~22:11) and verification; the rename carried my FQN fix into the new file (verified: new file line 12 has the new FQN, otherwise identical to HEAD except that line). I did NOT perform the rename and did not revert it. Fallout handled within my `expl/**` touches: updated filename references in `expl/README.md` (tree listing :49 + link :126) and `expl/downstream/integration-expectations.md` (:91 link) — these are link/filename consistency fixes necessitated by the rename, not FQN changes; logged here since plan touches scoped that file to "FQN strings only". **Remaining out-of-touches fallout for orchestrator**: `docs/guides/getting-started.md:144` still links `../../expl/downstream/l2-service-wiring.example.java` → `check-docs.sh` exits 1 (1 broken link); `docs/architecture/README.md:25` has a stale code-span mention (does not break the gate). Both are `docs/` — outside my touches; needs orchestrator assignment (likely `rp-docs-fqn` or a sanctioned fix) or revert of the rename.
- 2026-12-17 — rp-docs-fqn implementer notes (two judgment calls, both inside `docs/**`):
  (1) `docs/MIGRATION_MAP.md` intentionally retains the literal old package names
  (`tools.clients`, `tools.infra_plane.*`) — naming the renames is the note's required
  content, so it is recorded as an additional gate exemption of the same class as
  `CHANGELOG.md`/`docs/2.0.0/` (a migration record, not a stale reference); the repo-wide
  FQN gate therefore prints only the 6 MIGRATION_MAP.md lines. If the orchestrator
  prefers a literally-empty gate, the note can be reworded to segment-level names —
  flagged for reviewer/orchestrator disposition.
  (2) `docs/testing/README.md` "Suite layout" was stale after ca-04 (claimed a single
  flat package, 13 test classes/14 files) — updated to the package-mirrored reality
  (16 `*Test` + `FailingPutSecretStore` = 17 files) since the guarantees-registry text
  references it; inside the step's `docs/**` touch domain though not named in the
  schema's `touches` list.

## Verification evidence log

- 2026-12-18 — rp-changelog FIX CYCLE r1 (verdict
  `reviews/step-rp-changelog-r1.md`, CHANGES_REQUESTED — 1 blocking finding,
  applied):
  - F1 retry-collapse scope: the Changed bullet now reads "every request the
    builders emit as POST (all `AnyDataRequestsBuilder` methods except the
    PUT-built `replace*` pair, including `place`/`placeMany` and the
    POST-shaped fetch/checkExistance/remove calls)" — verified against
    `AnyDataRequestsBuilder.java` (`buildJsonPostRequest` at :46,69,92,115,138,
    161,230,253 = 8 methods; `buildJsonPutRequest` only at :184,207 =
    `replaceById`/`replaceManyById`). PUT/GET/DELETE keep full retry and the
    `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS` opt-in note retained;
    POST-only constraint still honored.
  - Re-verification: `git diff --check` → clean; `bash
    tools/docs/check-docs.sh` → **exit 0** ("docs checks: OK", markdownlint
    0 issues/133 files). Step remains IMPLEMENTED pending r2 review.
- 2026-12-18 — rp-changelog implementer verification:
  - Files changed: `CHANGELOG.md` only (plus this STATUS bookkeeping). Added 2
    bullets under `[2.0.0-beta-01-SNAPSHOT] - Unreleased` → Added (core-vars
    pointer pages + `interfaces.security` record; package-mirrored test tree +
    new coverage, 93 tests) and 7 bullets under Changed (core SNAPSHOT resync to
    `origin/main` `e9de3c8` — verified via `git rev-parse origin/main` in the
    core repo; `tools.clients`→`tools.network` + `tools.infra_plane.*`→
    `tools.adapters.infra_plane.*` package reorg per `git status` RM entries;
    three-flag trust-all opt-in with use-site FALLBACK_ENABLED-only consult per
    ca-05 OQ-2 amendment and handler diff = package line only;
    POST-only single-attempt collapse + PUT/GET/DELETE keep retry per
    `RequestsBuilderContractTest` pins; 10 CI `uses:` SHA pins verified in
    `git diff .github/workflows/ci.yml`; enforcer `[21,22)`→`[21,)` verified in
    `git diff infra-plane-integration-sdk/pom.xml`; docs/expl FQN sweep +
    `l2-service-wiring.example.java`→`L2ServiceWiringExample.java` rename).
  - Wording constraint honored: collapse stated as POST-built
    `place`/`placeMany` only; PUT explicitly keeps full retry; no "POST/PUT"
    claim anywhere.
  - Gates: `git diff --check` → clean; `bash tools/docs/check-docs.sh` →
    **exit 0** ("docs checks: OK", markdownlint 0 issues/133 files, links OK,
    mermaid OK, freshness OK).
- 2026-12-18 — rp-changelog REVIEW r1 (verdict `reviews/step-rp-changelog-r1.md`,
  CHANGES_REQUESTED — 1 blocking finding): reviewer independently verified
  package names, flag names, core SHA `e9de3c8` (`git rev-parse origin/main`),
  93 tests (`@Test` count), 10 pinned CI `uses:`, enforcer `[21,)`, gates
  (check-docs.sh exit 0, `git diff --check` clean) — all accurate. Blocking
  finding: retry-collapse bullet says "the POST-built `place`/`placeMany`
  writes" but landed reality is all 8 non-`replace*`
  `AnyDataRequestsBuilder` methods build POST (checkExistance*/fetch*/place*/
  remove* — incl. read-shaped POST queries), per ca-06's recorded audit
  refinement and explicit docs handoff ("not 'POST writes' only").
  Non-blocking: PUT/GET/DELETE-keep-retry wording fine. Fix = one bullet
  reword; focused r2 re-review of that bullet only.
- 2026-12-18 — rp-changelog REVIEW r2 (verdict `reviews/step-rp-changelog-r2.md`,
  **APPROVED**): focused re-review of the r1 finding only. New bullet wording
  verified against r1 code facts — "all `AnyDataRequestsBuilder` methods except
  the PUT-built `replace*` pair" = exactly the 8 POST-built methods
  (checkExistance*/fetch*/place*/remove*); read calls no longer mislabeled
  "writes"; POST-only constraint retained ("PUT, GET and DELETE keep full
  retry", no "POST/PUT"); only that bullet changed this cycle. Reviewer-run
  gates: `check-docs.sh` exit 0, `git diff --check` clean. Step approved —
  ready for the `ca-09` final gate.
- 2026-12-17 — rp-docs-fqn FIX CYCLE r1 (verdict `reviews/step-rp-docs-fqn-r1.md`,
  CHANGES_REQUESTED — 3 blocking findings, all applied):
  - F1 slash-form stale paths: `docs/reference/configuration/variables/secrets/
    APP_AUTH_CLEAR_KEY.md:55-56` and `APP_ACCESS_TOKEN.md:56` rewritten to
    `tools/adapters/infra_plane/request_builders/BaseRequestsBuilder.java:51-59` and
    `tools/adapters/infra_plane/InfraPlaneAdapter.java:108-109`/`:113-114` — line
    numbers re-verified against the moved files (content unchanged by ca-03).
    Repo-wide slash-form sweep (`tools/infra_plane|tools/clients` over docs/, expl/,
    src/, root .md files) → zero remaining hits outside exemptions.
  - F2 dropped `.main` segment: `docs/api/README.md:30` and
    `docs/api/components/README.md:37` corrected to
    `tools.adapters.infra_plane.InfraPlaneAdapter`; repo-wide
    `infra_plane\.main\.|infra_plane/main/|adapters\.infra_plane\.main|adapters/infra_plane/main`
    sweep → zero hits outside exemptions.
  - F3 test-count off-by-one: `docs/testing/README.md` now states "seventeen `*Test`
    classes plus one shared helper … eighteen files total" — verified:
    `find src/test -name '*Test.java'` = 17, `-name '*.java'` = 18.
  - Secrets pages already carry `**Last verified:** 2.0.0-beta-01-SNAPSHOT —
    2026-12-17` (line 72 each) — no footer change needed.
  - Re-verification: dotted-FQN gate → zero hits outside exemptions;
    slash-form gate → zero hits; `.main`-segment gate → zero hits;
    `bash tools/docs/check-docs.sh` → **exit 0** ("docs checks: OK", markdownlint
    0 issues/133 files, links OK); `git diff --check` → clean. Files changed this
    cycle: the 2 secrets pages + `docs/api/README.md` +
    `docs/api/components/README.md` + `docs/testing/README.md`. Step remains
    IMPLEMENTED pending r2 review.
- 2026-12-17 — rp-docs-fqn implementer verification:
  - FQN sweep: all live-doc/root-doc hits rewritten — `tools.clients.*` →
    `tools.network.*` (5 files) and `tools.infra_plane.{main,request_builders,recovery}.*`
    → `tools.adapters.infra_plane.{,request_builders.,recovery.}*` (10 files incl.
    full-FQN `**Source:**` lines and import snippets). `docs/api/components/
    HttpClientsFallbackHandler.md` NOT touched (rp-docs-trust-all-owned; already carries
    `tools.network` — verified by gate).
  - Expl rename fallout: `docs/guides/getting-started.md:144` link and
    `docs/architecture/README.md:25` code-span updated to `L2ServiceWiringExample.java`;
    repo-wide `l2-service-wiring` grep → zero hits outside exemptions.
  - `docs/MIGRATION_MAP.md`: new "SDK package renames (core-main-resync wave)" section —
    old→new package table + affected-class list + consumer-impact note (paired with the
    existing core `interfaces.*` note).
  - `docs/testing/guarantees-registry.md`: all 9 FQN-column hits re-pointed; suite-layout
    paragraph synced (package-mirrored, 12 mutating classes, 93 tests); row 50 gained
    `skipsDisabledTrustEveryOneClient`; NEW OVERRIDE double-opt-in row added per OQ-4
    (status `documented-limitation` — build-time gate proven in core's suite, SDK-side
    flag matrix proven locally); help-command row now cites `L1HelpCommandTest`; new rows
    for `EndPointModule`/`InfrastructureModule` (covered) and
    `LoadInfrastructureSecretsCommand` (partial — thin no-throw test, per ca-08 reality).
  - `docs/testing/README.md`: suite-layout section synced to mirrored tree (see deviation
    log note 2).
  - Verify-only confirmed zero-hit: `RELEASING.md`, `docs/development/**` (covered by the
    repo-wide gate — no hits).
  - Gate: `grep -rn "tools\.clients\|tools\.infra_plane" . --include='*.md'
    --include='*.java' | grep -v -e "docs/2.0.0/" -e "plan/" -e "target/" -e
    "CHANGELOG.md"` → prints ONLY the 6 intentional `docs/MIGRATION_MAP.md` migration-record
    lines (recorded exemption — see deviation log); zero stale references elsewhere.
    `l2-service-wiring` grep → empty.
  - `bash tools/docs/check-docs.sh` → **exit 0** ("docs checks: OK"; markdownlint 0 issues
    in 133 files; link check OK — the previously broken `getting-started.md:144` link now
    resolves; 1 pre-existing KNOWN-VIOLATION in frozen `docs/2.0.0/` excluded by config).
  - `git diff --check` → clean (exit 0). All touched `docs/**` pages already carry
    `**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17` (today) — no footer edits
    needed. `STYLE_GUIDE.md` is root-level (no footer, linted — passes).
  - `git status` touches limited to `docs/**` + `STYLE_GUIDE.md` + this STATUS.md; no
    commits. `docs/api/components/HttpClientsFallbackHandler.md` diff belongs to
    rp-docs-trust-all, untouched by this step.

- 2026-12-17 — rp-docs-core-vars reviewer (r1) independent verification (evidence
  produced by reviewer, not reused): read all 3 new pointer pages + both index
  README diffs + sibling FALLBACK_ENABLED/CUSTOM_/DEFAULT_ diffs; cross-checked
  var facts against core `ClientsModuleBuilder.java:140-173`, `ClientsModule.java:21-24`,
  `NetworkRequestSenderModule.java:100,302-331,349-388,1286-1291` and per-method
  HTTP verbs in SDK `AnyDataRequestsBuilder`/`OwnedEntitesRequestsBuilder`/
  `AdditionlRequestsBuilder`; ran markdownlint-cli2/check-links.py/
  check-mermaid.mjs/check-freshness.py on the 5 touched files → all exit 0;
  repo-wide `check-links.py` → 1 broken link only (`docs/guides/getting-started.md:144`,
  sibling rp-expl-fqn rename fallout, outside touches). Verdict **APPROVED** —
  `reviews/step-rp-docs-core-vars-r1.md`.
- 2026-12-17 — ca-07 RETRY re-verification (transient-failure retry; implementer
  independently re-ran every audit check — dispositions CONFIRM the earlier ca-07
  record, no changes needed): `ModuleManager.addAdditionalModule`
  (`core/.../core/ModuleManager.java:415-422`) delegates to keyed `addModule(String,Object)`
  (`core/.../core/ModuleManagerModule.java:439-468`) which performs only the
  `isFixedRootKey` guard + `MODULE_STORE.register` — no `checkPermission` call;
  `checkPermission` (`:276-291`) is invoked solely by the `SECURITY_CONTRACT` view's
  LOCK/UNLOCK/PROTECT/UNPROTECT ops (`:821-902`) — grep of the file confirms all
  `checkPermission` hits are those. SDK registration calls:
  `builders/L1ModuleBuilderController.java:37,40` + `main/L1AppStarter.java:87` — three
  `addAdditionalModule` calls only, token-free by core design. SDK-wide grep
  `checkPermission|LxModuleSecInt|LxTokenManagerInt|LxTokenInt|RegistryUnlockToken|
  issueRootUnlockToken|LxRegistryInt|registerConsumerRegistryStore|RegistryManager|
  TokenManager|getTokenManager|LogStatus.CORE` over `infra-plane-integration-sdk/src`
  **and** `expl/` → **zero hits**. Banner check: `grep -n LogStatus
  src/main/.../main/L1AppStarter.java` → `LogStatus.MESSAGE` at `:61,70,115,117`
  (banners + completions), no `LogStatus.CORE` anywhere in SDK. Secret flow: 19
  `getSecretManager`/`LxSecretStoreInt` hits across `src/main`
  (`InfraPlaneAdapter.java:57`, `BaseRequestsBuilder.java:51`, request builders);
  `TokenManager` grep over `src` + `expl` → 0 hits. `mvn -B -ntp -f
  infra-plane-integration-sdk/pom.xml clean test` → **BUILD SUCCESS** (5.852 s,
  finished 2026-12-17T22:18:19+01:00), **Tests run: 93, Failures: 0, Errors: 0,
  Skipped: 0**. `git status` touches limited to this STATUS.md; no source/test files
  changed. Step remains IMPLEMENTED pending review.
- 2026-12-17 — rp-docs-trust-all IMPLEMENTED (W6 docs sweep, OQ-2 mirror-core
  semantics: OVERRIDE is core's BUILD-TIME gate via `TrustEveryOneHttpClientBuilder`;
  the SDK handler consults only `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` at
  use site — verified against `tools/network/HttpClientsFallbackHandler.java:55-89`,
  core `SECURITY.md:51-56`, and core var page
  `docs/reference/configuration/variables/clients/TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md`).
  **Files changed (exactly the 4 touches, no others):**
  - `SECURITY.md:24-32` — trust-all bullet now states the build-time double opt-in
    (`BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true` + `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true`,
    refused by `TrustEveryOneHttpClientBuilder` in every environment) plus the
    `*_FALLBACK_ENABLED` use-site selection flag; "both default to false" corrected
    to "all flags default to false".
  - `docs/operations/known-issues.md:92-99` — "HTTP fallback policy" entry now spells
    out the full chain (build-time double opt-in → matching fallback flag) instead of
    the stale two-flag claim.
  - `docs/api/components/HttpClientsFallbackHandler.md` — Source FQN corrected
    `tools.clients` → `tools.network` (post-ca-03 package); new paragraph after the
    flag-resolution text states the trust-all candidate exists only when core's
    build-time double opt-in is satisfied, that the handler does NOT consult
    OVERRIDE at the use site, and gives the effective chain "OVERRIDE + BUILD
    (client exists) → FALLBACK_ENABLED (handler may select it)"; Related bullet now
    links the real `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md` pointer page
    (was "planned pages") and names the BUILD+OVERRIDE build-time gate.
  - `docs/reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md`
    — "SDK relevance" gained a paragraph: the client is gated upstream by core's
    build-time double opt-in; without it `getTrustEveryOneHttpClient()` returns
    null so this flag alone cannot make the client reachable; handler does not
    consult OVERRIDE at use site.
  **Footers:** all touched `.md` pages already carry `**Last verified:**
  2.0.0-beta-01-SNAPSHOT — 2026-12-17` (today) — no footer change required.
  **Acceptance evidence:**
  - `grep -rn "TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE" SECURITY.md
    docs/operations/known-issues.md docs/api/components/HttpClientsFallbackHandler.md`
    → hits in each file (6 hits total across the 4 touched files).
  - Every remaining `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` mention in the touched
    files co-occurs with OVERRIDE in the same sentence/chain — no stale
    two-flag-only claims. Repo-wide sweep of non-frozen `.md` trust-all mentions:
    `expl/**` already carries the three-flag chain (rp-expl-trust-all, APPROVED);
    `docs/reference/configuration/variables/core/{README,TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE}.md`
    and `variables/README.md` already document the double opt-in (sibling
    rp-docs-core-vars output present in tree); remaining hits (`README.md:41`,
    `platform-support.md:79`, `guarantees-registry.md:51`, `components/README.md:36`,
    `InfraPlaneAdapter.md:92`, CUSTOM_/DEFAULT_ pointer pages, `expl/README.md:25`,
    `docs/guides/integration/*`) are generic "opt-in only" / flag-role wording
    verified accurate under the new chain per §1.3 verify-only disposition — none
    claims trust-all requires only BUILD+FALLBACK_ENABLED.
  - `git diff --check` → clean.
  - Per-file gate stages on the 4 touched files: `check-freshness.py` → OK
    (3 files scanned, 0 issues; SECURITY.md is not an evergreen docs/ page),
    `check-mermaid.mjs` → OK, `check-links.py` → OK (incl. the new relative link
    `../../reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md`).
    markdownlint stage of `check-docs.sh` passed repo-wide: **0 issues in 133 files**.
  **KNOWN GATE CAVEAT (outside this step's touches — same as rp-docs-core-vars
  recorded):** full `bash tools/docs/check-docs.sh` currently exits 1 at the
  internal-link stage — 3 broken links to `expl/downstream/l2-service-wiring.example.java`,
  renamed to `L2ServiceWiringExample.java` by the in-flight `rp-expl-fqn` sibling
  in the shared working tree (`docs/guides/getting-started.md:144`,
  `expl/downstream/integration-expectations.md:91`, `expl/README.md:126`). None of
  those files are in this step's touches; this step introduces zero
  link/lint/freshness defects. Orchestrator should re-run the gate after
  `rp-expl-fqn` lands.
  `git status --short` for this step's scope: `M SECURITY.md`,
  `M docs/operations/known-issues.md`,
  `M docs/api/components/HttpClientsFallbackHandler.md`,
  `M docs/reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md`,
  `M plan/core-main-resync/STATUS.md` (plan/ is gitignored per D2). No commits.

- 2026-12-17 — rp-docs-core-vars IMPLEMENTED (W6 docs step per §1.4 + PLAN.md
  acceptance). **Files created (3 pointer pages, established format —
  Name/Type/Category/Default/Purpose/SDK relevance/Canonical documentation/
  Related variables + `**Last verified:**` footer as last non-empty line):**
  - `docs/reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md`
    — build-time half of the trust-all double opt-in (with
    `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT`); states SDK handler selects via
    `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` only and never consults
    OVERRIDE at use time (OQ-2 mirror-core semantics per ca-05).
  - `docs/reference/configuration/variables/core/HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS.md`
    — cites ca-06's recorded decision: default `false` collapses retry to
    `maxAttempts=1` for ALL SDK calls built as POST (the whole
    `AnyDataRequestsBuilder` non-replace surface incl. read-shaped
    fetch/checkExistance/remove); `replace*` builds PUT and
    OwnedEntites/Additionl builders send GET/PUT only, so PUT/GET/DELETE
    keep full retry (PUT idempotent per RFC 9110).
  - `docs/reference/configuration/variables/core/HTTP_BODY_READER_POOL_SIZE.md`
    — core-owned pointer (default `4`, clamped `1`–`64`).
  **Files edited (2 index READMEs):**
  - `docs/reference/configuration/variables/core/README.md` — new "Trust-all
    build opt-in (clients)" group with the OVERRIDE row; added
    `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS` + `HTTP_BODY_READER_POOL_SIZE`
    rows to "HTTP retry and body caps"; intro bullets extended; "All other
    core variables" policy now explicitly names `ROOT_PROTECTION_*`,
    `DEBUGGING_MODULE_CORE_*`, `FILE_LOGGING_CORE_*` as documented-in-core-only.
  - `docs/reference/configuration/variables/README.md` — 3 new rows in the
    core-owned pointer table; "All other core variables" sentence extended
    with the same explicit core-only group names.
  **Recorded exemption honored:** sibling `CUSTOM_`/`DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED.md`
  pages were NOT given "Related variables" links to the new OVERRIDE page
  (index-table rows are the only cross-references; §1.4 critic round-2).
  Evidence: `bash tools/docs/check-docs.sh` → markdownlint **0 issues in 0
  files** across 133 files (incl. all 3 new pages); internal link check
  reported 3 broken links, ALL sibling-owned and caused by the in-flight
  `rp-expl-fqn` rename `expl/downstream/l2-service-wiring.example.java` →
  `L2ServiceWiringExample.java` (`docs/guides/getting-started.md:144`,
  `expl/downstream/integration-expectations.md:91`, `expl/README.md:126`) —
  zero broken links in this step's 5 touched files; repo-wide exit was 1 at
  check time purely due to that concurrent sibling state (orchestrator should
  re-run the gate after `rp-expl-fqn` lands). `git diff --check` → clean
  (exit 0). `git status` touches limited to the 5 schema files + this
  STATUS.md. No commits made.
- 2026-12-17 — ca-07 IMPLEMENTED (security/logging/token adoption audit per
  `sections/core-adoption.md` §2.3–2.6). **All recorded non-adoption
  dispositions CONFIRMED against actual code; no production change needed; no
  new findings.** Per-item conclusions:
  - **§2.4 module security contract (NON-ADOPTION — confirmed):** SDK's only
    registry writes are `ModuleManager.addAdditionalModule("infrastructure-module"
    |"infra-plane-response-parser"|"infra-plane-adapter", …)` at
    `builders/L1ModuleBuilderController.java:37,40` and
    `main/L1AppStarter.java:87`. Core `ModuleManagerModule.addModule(Class,…)`/
    `addModule(String,…)` (`core/core/src/main/java/io/github/dp3510/core/core/
    ModuleManagerModule.java:268,410`) write to the consumer-owned
    `MODULE_STORE` (`"core-module-registry"`) and **never call
    `checkPermission`** — core's own comment at `:246-249` states "module
    add/replace/remove never call this gate — functional-module registration
    stays token-free by design"; `checkPermission` (`:250-265`) only gates the
    registry's `LxModuleSecInt` SECURITY_CONTRACT view operations
    (LOCK/UNLOCK/PROTECT/UNPROTECT). SDK src-wide grep for
    `checkPermission|LxModuleSecInt|LxTokenManagerInt|LxTokenInt|
    RegistryUnlockToken|issueRootUnlockToken|LxRegistryInt|
    registerConsumerRegistryStore|RegistryManager` → **zero hits** — SDK never
    touches the core-root registry or its mutation APIs, so no
    `RegistryUnlockToken`/root-unlock surface exists to adopt.
  - **§2.3 `LogStatus.CORE` (NON-ADOPTION — confirmed):** SDK banner lines
    `main/L1AppStarter.java:61,115` (`<=== L1 INFRA-PLANE-INTEGRATION-SDK
    STARTED ===>` / `… LAYER LOGS ENDS HERE ===>`) plus completion messages
    `:70,117` all use `LogStatus.MESSAGE` — correct, they are L1-layer
    milestones. Core's `LogStatus.CORE` is used exclusively for core-layer
    lifecycle events (`core/.../CoreStarterModule.java:146,282-283`,
    `CoreBootstrapModule.java:43`, `ShutdownControllerModule.java:212`,
    `RegistryManagerModule.java:202`, `RuntimeDegradedModeModule.java:74`,
    `ModuleManager.java:341`) — SDK emitting CORE would be misclassification.
    Acceptance grep `LogStatus.CORE|LxModuleSecInt|LxTokenManagerInt|
    RegistryUnlockToken|issueRootUnlockToken` over `src` → **empty**.
    Observation (non-blocking): `L1AppStarterTest` asserts bootstrap outcomes,
    not banner text — §2.3's "test asserts MESSAGE banners" phrasing is
    approximate; the disposition itself is unaffected.
  - **§2.5 `TokenManagerInt` vs `LxSecretStoreInt` (NON-GOAL — confirmed):**
    SDK secret flow is entirely `ModuleManager.getSecretManager()` →
    `LxSecretStoreInt`: `loaders/remote/secrets/InfrastructureSecretsLoader.java:56,91`
    (`put("APP_AUTH_CLEAR_KEY"|"APP_ACCESS_TOKEN", char[])`, `exist`,
    `remove("INFR_VAULT_SECRET_PATH"|"INFR_VAULT_SECRET_TOKEN")` post-load
    cleanup at `:125-131`) and env loaders
    (`VaultSecretsEnvLoader.java:48`, `InfrastructureSecretsEnvLoader.java:48`).
    Infra-plane auth uses `APP_AUTH_CLEAR_KEY`/`APP_ACCESS_TOKEN` secrets, not
    core tokens. `getTokenManager`/`TokenManager`/`LxToken` grep over `src`
    **and** `expl/` → **zero hits**. `TokenManagerInt` adoption would add
    surface with no consumer — disposition stands.
  - **§2.6 registry tokens (NON-ADOPTION — confirmed):** covered by the
    src-wide grep above; `RegistryUnlockToken`/`issueRootUnlockToken` absent.
    `ModuleManager.resetForTests()` already adopted last wave (§2.7 risk note
    stands for ca-09 double-run).
  Evidence: acceptance greps as above → empty; `grep -n "LogStatus.MESSAGE"
  .../main/L1AppStarter.java` → lines 61,70,115,117 (banner + completion
  lines intact). `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test`
  initially failed with `NoClassDefFound` on moved-package test classes —
  stale `target/` from ca-03/ca-04 package moves; `mvn -B -ntp -f
  infra-plane-integration-sdk/pom.xml clean test` → **BUILD SUCCESS** (6.390 s,
  finished 2026-12-17T22:11:43+01:00), **Tests run: 93, Failures: 0, Errors:
  0, Skipped: 0**. `git status` touches limited to this STATUS.md; no source
  or test files changed.

- 2026-12-17 — ca-08 reviewer (r1) independent verification (evidence produced by
  reviewer, not reused): `git status --short` → only new `?? commands/` and
  `?? modules/` test dirs (4 files) under `src/test`; `find src/test -name
  '*Test.java' | wc -l` → **17**; `find src/main -name '*.java' | wc -l` → **24**;
  reviewer ran `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` →
  **BUILD SUCCESS** (3.808 s, finished 2026-12-17T22:10:01+01:00), surefire
  **Tests run: 93, Failures: 0, Errors: 0, Skipped: 0**, 17 report files.
  Verdict **APPROVED** — `reviews/step-ca-08-r1.md`.
- 2026-12-17 — rp-expl-trust-all reviewer (r1) independent verification (evidence produced by
  reviewer, not reused): `git diff expl/` full read → exactly 3 modified files
  (`vault-mtls.env.example`, `vault/vault-expectations.md`,
  `downstream/integration-expectations.md`), `expl/README.md` untouched; flag-name cross-check
  vs core `TrustEveryOneHttpClientBuilder.java:25-35`, `ClientsModuleBuilder.java:140-147`,
  `ClientsModule.java:38-45` (all three names verbatim); SDK
  `tools/network/HttpClientsFallbackHandler.java:55-89` confirmed to consult only
  `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` (secure default false, ARE_SET guard) —
  `grep -rn "OVERRIDE" src/main` → empty; `git diff --check` → clean;
  `bash tools/docs/check-docs.sh` → **exit 0** (markdownlint 130 files 0 issues, links OK,
  mermaid OK, freshness OK); expl-wide trust-all grep → hits only in the 3 touched files,
  `expl/README.md:25`, and gitignored `expl/consumer-maven/target/` surefire output.
  Verdict **APPROVED** — `reviews/step-rp-expl-trust-all-r1.md`.
- 2026-12-17 — ca-08 IMPLEMENTED (bounded coverage-parity audit per
  `sections/core-adoption.md` §4.4). **4 new test files** (cap respected, exactly the
  enumerated list), all under
  `infra-plane-integration-sdk/src/test/java/io/github/dp3510/infra_plane_integration_sdk/`:
  - `commands/main/L1HelpCommandTest.java` (3 tests): `fetchCommandText()` contains
    `"INFRA-PLANE-INTEGRATION-SDK commands"`, `"[$ infra-stats]"`, `"[$ ld-infr-sec]"`;
    does not contain `"allsec-stats"`; `processing()` does not throw.
  - `modules/EndPointModuleTest.java` (5 tests): endpoint constant contract —
    `ROOT_END_POINT="/infra-plane"` plus stable values for configs/tokens/service-reports/
    universal endpoint groups (constants-only class; no instance contract exists).
  - `modules/InfrastructureModuleTest.java` (3 tests): no-arg secure defaults
    (`ARE_SET=false`, `"not-set"` fields, `INFRASTRUCTURE_SERVER_ADDR="not-set://not-set:0"`),
    full-ctor field assignment + `ARE_SET=true` + `ADDR` composition
    (`"https://infra.example.com:8443"`, `"http://localhost:8080"`). Env parsing NOT
    duplicated — covered by `InfrastructureModuleBuilderTest` per §4.4.
  - `commands/modules_secrets_management/LoadInfrastructureSecretsCommandTest.java`
    (1 test): `processing()` delegates to `L1DataLoadController` and completes without
    throwing under a bare `ModuleManager.resetForTests()` state (thin delegate per §4.4;
    the command returns `void` and swallows `ProcessingResult`s, so no deeper assertion
    seam exists without production changes — none made).
  **Recorded exemptions (all 4 §4.4 exemptions, rationale confirmed against actual code):**
  - `loaders/env/secrets/BaseSecretsEnvLoader` — abstract base (`abstract` class, 4 abstract
    methods); its `processing()` vault-skip/tryToLoad dispatch is exercised through the
    concrete `InfrastructureSecretsEnvLoaderTest` and `VaultSecretsEnvLoaderTest`.
  - `commands/status/InfrastructureStatusCommand` — thin `Output.printSection` delegate over
    `ModuleManager.getAdditionalModules("infrastructure-module")`; registration covered by
    `L1CommandSetterTest`; output formatting is core `Output` behavior, not SDK logic.
  - `commands/status/L1AllCommandStatus` — two-line delegate to core `AllStatusCommand` +
    `InfrastructureStatusCommand`; same rationale.
  - `tools/adapters/infra_plane/InfraPlaneAdapter` — requires full `ModuleManager` bootstrap
    (modules + secret store + `IS_CONNECTED_TO_INFRASTRUCTURE`); send path covered by
    `RequestsBuilderContractTest`, `InfrastructureSecretsLoaderTest`, and
    `HttpClientsFallbackHandlerTest`; ca-06 surfaced no trivially testable seam.
  **Coverage completeness check:** all 24 public top-level main classes now have a colocated
  package-mirrored `*Test` or a recorded exemption — no class silently untested; no
  follow-up overflow needed (cap was sufficient).
  Evidence: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` → **BUILD SUCCESS**,
  exit 0, total 4.370 s (finished 2026-12-17T22:09:00+01:00); surefire **Tests run: 93,
  Failures: 0, Errors: 0, Skipped: 0** across 17 report files (13 prior + 4 new:
  L1HelpCommandTest 3, EndPointModuleTest 5, InfrastructureModuleTest 3,
  LoadInfrastructureSecretsCommandTest 1). `git status` touches limited to the 4 new
  test files + this STATUS.md; no existing test or main source modified.

- 2026-12-17 — ca-06 IMPLEMENTED (network sender adoption audit — retry/idempotency
  decision record). **No production-code change needed; decision recorded.**
  **Construction audit:** `grep -rn "new NetworkRequestSenderModule"
  infra-plane-integration-sdk/src/main` → exactly ONE hit,
  `tools/adapters/infra_plane/InfraPlaneAdapter.java:140`
  (`new NetworkRequestSenderModule(client).trySend(...)` inside
  `clientsFallbackHandler.executeWithFallback`). `InfrastructureSecretsLoader.java:104-109`
  delegates to core `VaultServerAdapterModule.fetchSecrets(client, ...)`, which
  constructs the sender internally at core
  `tools/adapters/VaultServerAdapterModule.java:83` with the same explicit-client
  ctor and sends a `.GET()` request (`:143`) — idempotent, full retry preserved.
  **Retry inheritance confirmed:** the 1-arg explicit ctor
  (`core/.../NetworkRequestSenderModule.java:130-134`) leaves `maxAttempts=5`
  (`:103`) and all retry fields at `-1` (`:115-119`), so `resolveRetryPolicy()`
  (`:229-245`) reads `ClientsModule.HTTP_REQUESTS_RETRY_*` env per send and
  `resolveMaxResponseBodyBytes`/`resolveAggregateMaxBodyBytes` (`:185-223`) apply
  the body caps — SDK inherits backoff/stage-allowlist/jitter/caps for free.
  **Idempotency gate (POST-only collapse):** `isIdempotentMethod` (`:319-331`)
  treats GET/HEAD/OPTIONS/**PUT**/DELETE/TRACE as idempotent;
  `resolveEffectiveMaxAttempts` (`:372-388`) collapses non-idempotent methods to
  `maxAttempts=1` unless `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS=true`;
  `isRetryPermittedForMethod` (`:349-366`) further restricts opted-in
  non-idempotent retries to provably pre-send stages (DNS_RESOLVE/CONNECT/
  TLS_HANDSHAKE). **Audit refinement vs plan shorthand:** the POST surface is
  wider than "place/placeMany" — ALL `AnyDataRequestsBuilder` methods except
  `replaceById`/`replaceManyById` build POST (`checkExistance*`, `fetch*`,
  `place*`, `remove*` → `buildJsonPostRequest`, `AnyDataRequestsBuilder.java:46,69,92,115,138,161,230,253`);
  PUT only for `replace*` (`:184,207`); `OwnedEntitesRequestsBuilder` fetches
  are GET (`:44,67,88,111`) and its replaces PUT (`:134,158`);
  `AdditionlRequestsBuilder.approveAccessToEndPoint` is GET (`:56`). So every
  POST-built SDK call — including read-shaped POST queries — gets
  `maxAttempts=1` under the core default; PUT/GET keep full retry. Consumers
  opt in via core-owned `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`.
  **Decision:** explicit-client ctor RETAINED — the fallback chain requires it
  (per-client send attempts; the no-arg ctor would collapse to one preferred
  client). SDK exposes no retry knobs of its own.
  **Test change:** added `placeUsesPostAsServerExpects` and
  `placeManyUsesPostAsServerExpects` to `RequestsBuilderContractTest.java`
  asserting `request.method()` == "POST" — PUT was already pinned by
  `replaceByIdUsesPutAsServerExpects`/`replaceManyByIdUsesPutAsServerExpects`.
  These pin the non-idempotent surface the ca-06 decision record depends on.
  **Docs handoff (for `rp-docs-core-vars`/`rp-changelog`):** describe the
  single-attempt collapse as applying to SDK calls built as **POST** (the
  `AnyDataRequestsBuilder` surface incl. `place`/`placeMany` and the POST
  read/remove calls), not "POST writes" only — PUT/GET keep full retry.
  Evidence: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` →
  **BUILD SUCCESS** (4.005 s, finished 2026-12-17T22:08:54+01:00),
  **Tests run: 81, Failures: 0, Errors: 0, Skipped: 0** (79 + 2 new).
  `git status` touches limited to `RequestsBuilderContractTest.java` + this
  STATUS.md.
- 2026-12-17 — rp-expl-trust-all IMPLEMENTED (W5). Edits per `sections/repo-parity.md` §1.3/§1.6
  and the OQ-2 mirror-core amendment (three-flag chain: `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` +
  `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` build-time, enforced by core's
  `TrustEveryOneHttpClientBuilder`; SDK handler selects via
  `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` only):
  - `expl/environment/vault-mtls.env.example` — added comment block + `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=false`
    directly after `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=false` (now lines ~88-94); comment names all
    three flags and the builder refusal + production warning.
  - `expl/vault/vault-expectations.md:60-65` — trust-all fallback sentence now names the double
    build-time opt-in plus the `*_FALLBACK_ENABLED` selection flag (mirror-core semantics, no
    use-site OVERRIDE consult).
  - `expl/downstream/integration-expectations.md:141-146` — precondition 1 now states the
    `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true` build-time opt-in and the
    `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true` selection flag.
  - `expl/README.md` — verify-only, unchanged: safety item 6 still reads "insecure and opt-in only"
    (identical to core `expl/README.md:27`).
  Evidence: `grep -n "TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE" expl/environment/vault-mtls.env.example
  expl/vault/vault-expectations.md expl/downstream/integration-expectations.md` → hits in all three;
  `grep -n "insecure and opt-in only" expl/README.md` → line 25 intact; `git diff --check` → clean;
  `bash tools/docs/check-docs.sh` → **docs checks: OK** (exit 0; markdownlint 130 files 0 issues,
  links OK, mermaid OK, freshness OK). `git status --short -- expl/` → only the 3 expected modified
  files. No commits made.
- 2026-12-17 — ca-05 IMPLEMENTED (mirror-core-exactly amendment, OQ-2 user gate).
  **Audit conclusion — NO production-code change needed.** Line-by-line comparison of
  `tools/network/HttpClientsFallbackHandler.java:55-67` against core
  `core/.../loaders/remote/secrets/NetworkSecretsLoaderModule.java:26-38`: the
  `clientsModule != null && clientsModule.ARE_SET` guard, the three secure defaults
  (`custom=true, default=true, trustEveryOne=false`), and all three
  `*_FALLBACK_ENABLED` reads are verbatim identical; neither consults
  `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` at use time (core enforces it only in
  `TrustEveryOneHttpClientBuilder.build()`, `:29-35`). Candidate ordering
  custom→default→trust-every-one and dedup semantics match (SDK inline `!=` checks ≡
  core's `isClientQueued`; pinned-`workingClient` fast path is a documented SDK
  improvement). File untouched.
  **Test change:** added `skipsDisabledTrustEveryOneClient` to
  `HttpClientsFallbackHandlerTest.java` — the missing flag-matrix cell (ARE_SET module
  with `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=false` → trust-all skipped, symmetric
  with `skipsDisabledCustomClient`/`skipsDisabledDefaultClient`). All pre-existing
  trust-all tests already pin mirror semantics implicitly: `installClientsModule` uses
  the 14-arg `ClientsModule` ctor (`ClientsModule.java:176-224`) which delegates with
  `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=false`, yet trust-all fallback is used — proving
  OVERRIDE is irrelevant at the use site. No OVERRIDE assertions added.
  Evidence: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test
  -Dtest=HttpClientsFallbackHandlerTest` → **BUILD SUCCESS**, Tests run: 13, Failures: 0;
  `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` → **BUILD SUCCESS** (4.164 s,
  finished 2026-12-17T22:06:24+01:00), **Tests run: 79, Failures: 0, Errors: 0, Skipped: 0**
  (78 + 1 new). `git status` touches limited to the test file + this STATUS.md;
  handler file unmodified.
- 2026-12-17 — reviewer r1 independent checks for ca-01 (evidence produced by reviewer, not reused):
  `git fetch origin main` + `rev-parse` → `origin/main=d868a9b…`, `dev=68a588d…`;
  `diff --stat origin/main dev` → `CHANGELOG.md | 1 -` only;
  `diff origin/main dev -- CHANGELOG.md` → single deletion of stale MIT-relicensing line;
  core `status --short` → `?? orch/` only; SDK `status --porcelain` → only sibling-step
  `M ci.yml` + `M pom.xml` (`plan/` confirmed gitignored via `git check-ignore`);
  `ls -la ~/.m2/.../2.0.0-beta-01-SNAPSHOT/` → jar 973,923 B @21:59 + fresh metadata;
  `unzip -p` jar `core-version.properties` → `2.0.0-beta-01-SNAPSHOT`; `unzip -l` → 477 `.class`;
  `diff -q` installed `.pom` vs `core/core/pom.xml` → identical;
  `core/core/pom.xml:148-153` → resources = `src/main/resources` only (CHANGELOG.md not a build input).
- 2026-12-17 — rp-pom-enforcer IMPLEMENTED. Changed `infra-plane-integration-sdk/pom.xml:115`
  `<version>[21,22)</version>` → `<version>[21,)</version>` (matches core `core/core/pom.xml:169`).
  Evidence: `grep -n "requireJavaVersion" -A3` shows `[21,)`; `python3 xml.dom.minidom.parse` OK;
  `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` → BUILD SUCCESS, 78 tests,
  0 failures (against existing core `2.0.0-beta-01-SNAPSHOT` in `~/.m2` — provisional per plan,
  authoritative gate remains `ca-09`); `git diff` on pom shows only the one-line enforcer change.
  No spring-boot-starter-webmvc or other dependency added (recorded decision, §1.2).
  Note: concurrent `.github/workflows/ci.yml` modification in working tree belongs to
  `rp-ci-sha-pin`, not this step.
- 2026-12-17 — rp-ci-sha-pin reviewer (r1) independent verification: `git status --short` →
  only `ci.yml` + `pom.xml` modified (pom = `rp-pom-enforcer`, disjoint); `git diff ci.yml` →
  exactly 10+/10−, all `uses:` lines only; SDK `grep -n "uses:"` → 10 sites matching §1.1 map
  (checkout ×5 @ `11d5960a… # v4`, setup-java ×2 @ `cf277c60… # v4`, setup-node @ `49933ea5… # v4`,
  upload-artifact @ `ea165f8d… # v4`, trivy-action @ `ed142fd0… # v0.36.0`); each SHA+comment
  verified verbatim against `core/.github/workflows/ci.yml` lines 26/49/59/73/76/101/109/142
  (read-only); `git diff --check` clean; `yaml.safe_load` OK. Verdict **APPROVED** —
  `reviews/step-rp-ci-sha-pin-r1.md`.
- 2026-12-17 — rp-ci-sha-pin: `grep -n "uses:" .github/workflows/ci.yml` → 10 lines, all SHA-pinned with `# vX` comments (checkout ×5 `11d5960a…`, setup-java ×2 `cf277c60…`, setup-node `49933ea5…`, upload-artifact `ea165f8d…`, trivy-action `ed142fd0… # v0.36.0`); pins verified identical to `core/.github/workflows/ci.yml` lines 26/49/59/76/101/109/142. `git diff --check` clean; `git diff` shows only the 10 `uses:` lines changed (10+/10-); `python3 -c "import yaml; yaml.safe_load(...)"` → YAML OK.
- 2026-12-17 — ca-02 IMPLEMENTED. Command: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` from repo root `/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk` → **BUILD SUCCESS**, exit 0, total 7.270 s (finished 2026-12-17T22:01:09+01:00). Surefire: **Tests run: 78, Failures: 0, Errors: 0, Skipped: 0** against freshly installed core `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` (ca-01, jar 973,923 B @21:59). jacoco report analyzed (27 classes); jar + CycloneDX BOM artifacts built normally. Pre-change green baseline established — no SDK source/build edits made (read-only verification; sibling W0 uncommitted changes to `ci.yml`/pom enforcer in tree as expected).

(append-only)

- 2026-12-17 — ca-01 (BLOCKED, pre-build):
  - `git -C /home/main/Projects/Repositories/own/sdks/core fetch origin main` → ok (FETCH_HEAD updated).
  - `git -C /home/main/Projects/Repositories/own/sdks/core rev-parse origin/main` → `d868a9b3dd7790f9b660d104f52b9abe995a1563` (resolved SHA; matches planning-time expectation).
  - `git -C /home/main/Projects/Repositories/own/sdks/core rev-parse dev` → `68a588d0544d6c79ea39b5dc430d09890abb09a6`.
  - `git -C /home/main/Projects/Repositories/own/sdks/core diff --stat origin/main dev` → `CHANGELOG.md | 1 -` (NON-EMPTY → gate failed).
  - `git -C /home/main/Projects/Repositories/own/sdks/core diff origin/main dev -- CHANGELOG.md` → single deletion of stale line `- Repository re-licensed from Apache License 2.0 to the MIT License.` at ~line 205; introduced by dev commit `68a588d` (OQ-3 fix).
  - `git -C /home/main/Projects/Repositories/own/sdks/core status --short` → `?? orch/` only (untracked dir; no tracked modifications; not read per constraints).
  - `mvn ... clean install` NOT run at that time (gate failed before build). `~/.m2` core SNAPSHOT unchanged.
- 2026-12-17 — ca-01 build + install evidence (core `dev` tree `68a588d`; `origin/main` `d868a9b`; dev-build approved per deviation log):
  - `mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests` → **BUILD SUCCESS**, exit 0, total 24.362 s (finished 2026-12-17T21:59:45+01:00). 367 main + 231 test sources compiled; enforcer Java/Maven rules passed; japicmp baseline (HEAD~1 detached worktree) ran advisory and wrote `target/japicmp/japicmp-compat-report.*`; surefire reported "Tests are skipped." (per `-DskipTests` — core test suite NOT executed this step; SDK-side `clean verify` in `ca-02`/`ca-09` is the behavioral gate).
  - `~/.m2/repository/io/github/dp-3510/core/2.0.0-beta-01-SNAPSHOT/` freshness: `core-2.0.0-beta-01-SNAPSHOT.jar` 973,923 B @ 21:59:34; `-cyclonedx.xml/.json` @ 21:59:35; `maven-metadata-local.xml` + `_remote.repositories` @ 21:59:45 — all fresh from this build. `.pom` mtime 21:45:00 but content verified identical to source `core/pom.xml` (`diff -q` → POM_IDENTICAL; install log confirms pom installed this run).
  - Jar sanity: 477 `.class` entries; `core-version.properties` inside jar → `core.version=2.0.0-beta-01-SNAPSHOT`.
  - `git -C /home/main/Projects/Repositories/own/sdks/core status --short` post-build → `?? orch/` only (untracked; `target/` gitignored); zero tracked modifications — D8 write-scope respected (only `core/core/target/` + `~/.m2` written).
- 2026-12-17 — ca-03 IMPLEMENTED. Package moves per `sections/core-adoption.md` §4.1
  (all under `infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/`):
  - `tools/infra_plane/main/InfraPlaneAdapter.java` → `tools/adapters/infra_plane/InfraPlaneAdapter.java`
  - `tools/infra_plane/request_builders/{AdditionlRequestsBuilder,AnyDataRequestsBuilder,BaseRequestsBuilder,OwnedEntitesRequestsBuilder,RequestBodyValidator}.java` → `tools/adapters/infra_plane/request_builders/` (5 files)
  - `tools/infra_plane/recovery/DocumentsRecover.java` → `tools/adapters/infra_plane/recovery/DocumentsRecover.java`
  - `tools/clients/HttpClientsFallbackHandler.java` → `tools/network/HttpClientsFallbackHandler.java`
  - `tools/response_handlers/ResponseHandler.java` stays (recorded §4.1 decision).
  Package-decl updates in all 8 moved files; import updates in `InfraPlaneAdapter.java`
  (request_builders wildcard, recovery.DocumentsRecover, network.HttpClientsFallbackHandler),
  `loaders/remote/secrets/InfrastructureSecretsLoader.java:15` (→ `tools.network`),
  `main/L1AppStarter.java:20` (→ `tools.adapters.infra_plane.InfraPlaneAdapter`).
  `L1ModuleBuilderController.java` untouched (references unmoved `ResponseHandler` only).
  Empty `tools/infra_plane/{main}/` and `tools/clients/` dirs removed.
  Evidence: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml compile` → **BUILD SUCCESS**,
  exit 0, 24 sources compiled (finished 2026-12-17T22:02:33+01:00);
  `grep -rn "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src/main` → no matches
  (exit 1); `git diff -M --stat` → 10 files, 13+/13-, package/import lines only;
  `git status --short` → only the 8 renames + 2 import edits under `src/main`
  (sibling `ci.yml`/`pom.xml` modifications untouched). No deviation from §4.1 mapping —
  actual files matched the table exactly (8 moved files + 3 import-edit files).
- 2026-12-17 — ca-04 IMPLEMENTED. `git mv` of all 13 `*Test` classes into
  package-mirrored dirs per `sections/core-adoption.md` §4.2 (under
  `infra-plane-integration-sdk/src/test/java/io/github/dp3510/infra_plane_integration_sdk/`):
  `main/L1AppStarterTest`, `setters/L1CommandSetterTest`, `builders/L1ModuleBuilderControllerTest`,
  `builders/env/modules/InfrastructureModuleBuilderTest`, `loaders/L1DataLoadControllerTest`,
  `loaders/env/secrets/{InfrastructureSecretsEnvLoaderTest,VaultSecretsEnvLoaderTest}`,
  `loaders/remote/secrets/InfrastructureSecretsLoaderTest`, `tools/network/HttpClientsFallbackHandlerTest`,
  `tools/adapters/infra_plane/request_builders/{RequestsBuilderContractTest,RequestBodyValidatorTest}`,
  `tools/adapters/infra_plane/recovery/DocumentsRecoverTest`,
  `tools/response_handlers/ResponseHandlerTest`. `FailingPutSecretStore.java` stayed at the test
  root; class decl + ctor widened to `public` (lines 12,16). Per-file edits: package decls updated;
  old-FQN imports rewritten (`tools.infra_plane.*` → `tools.adapters.infra_plane.*`,
  `tools.clients.*` → `tools.network.*`); imports that became same-package redundant were dropped;
  `import ...FailingPutSecretStore;` added to the three loader tests. No logic edits.
  Evidence: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` → **BUILD SUCCESS**, exit 0,
  "Tests run: 78, Failures: 0, Errors: 0, Skipped: 0" (finished 2026-12-17T22:04:23+01:00);
  13 surefire report files, all 13 `*Test` classes present under new package names, none lost;
  `find infra-plane-integration-sdk/src/test -name '*.java' | wc -l` → **14**;
  `grep -rn "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src` → no matches
  (exit 1); `git status --short` → only the 13 test renames + `M FailingPutSecretStore.java`
  under `src/test` (sibling `ci.yml`/`pom.xml` + ca-03 `src/main` changes untouched).
  **Handoff — remaining old-FQN hits (enumerate-and-handoff per PLAN.md ca-04 acceptance;
  owned by `rp-docs-fqn`/`rp-expl-fqn`, NOT edited by this step):**
  - `rp-docs-fqn` (live docs + STYLE_GUIDE, 16 files / 32 hits): `docs/api/README.md` (4),
    `docs/api/components/{README(5),InfraPlaneAdapter,RequestBodyValidator,RequestBuilders,
    DocumentsRecover,HttpClientsFallbackHandler}.md` (1 each — note `HttpClientsFallbackHandler.md`
    is owned by `rp-docs-trust-all` per repo-parity §3), `docs/DOCUMENTATION_STANDARDS.md` (1),
    `docs/guides/integration/{README,remote-config,remote-report,access-policy}.md` (1 each),
    `docs/reference/configuration/variables/core/CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md` (1),
    `docs/reference/configuration/variables/infrastructure/README.md` (2),
    `docs/testing/guarantees-registry.md` (9), `STYLE_GUIDE.md` (1).
    Verify-only zero-hit confirmed: `docs/MIGRATION_MAP.md`, `RELEASING.md`, `docs/development/**`.
  - `rp-expl-fqn` (expl, 6 files / 6 hits): `expl/consumer-maven/src/main/java/consumer_example/Main.java` (1),
    `expl/consumer-maven/src/test/java/consumer_example/L1ConsumerBootstrapTest.java` (1),
    `expl/downstream/{integration-expectations.md,l2-service-wiring.example.java}` (1 each),
    `expl/{access-policy,remote-config,remote-report}/README.md` (1 each).
  - EXEMPT (frozen `docs/2.0.0/**`, no action): `docs/2.0.0/components/{README(4),DocumentsRecover,
    InfraPlaneAdapter,RequestBodyValidator,RequestBuilders}.md` (8 hits total).
- 2026-12-17 — ca-04 reviewer (r1) independent verification (evidence produced by reviewer, not reused):
  `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` → **BUILD SUCCESS**, exit 0, total
  4.438 s (finished 2026-12-17T22:05:04+01:00), "Tests run: 78, Failures: 0, Errors: 0,
  Skipped: 0", jacoco 27 classes; `find infra-plane-integration-sdk/src/test -name '*.java' |
  wc -l` → **14** (13 `*Test` + `FailingPutSecretStore`); `grep -rn
  "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src` → no matches (exit 1);
  `git status --short -- docs expl` → empty (docs/expl untouched); handoff grep spot-checks:
  `docs/api/README.md` 4 hits, `docs/testing/guarantees-registry.md` 9 hits,
  `expl/consumer-maven/src/main/java/consumer_example/Main.java:13` 1 hit, `STYLE_GUIDE.md` 1 hit;
  `docs/MIGRATION_MAP.md`/`RELEASING.md`/`docs/development/**` → zero hits; repo-wide
  non-frozen old-FQN files = 16 docs-side + 7 expl (STATUS enumeration matches).
- 2026-12-17 — ca-02 reviewer (r1) independent verification (evidence produced by reviewer, not reused):
  `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` → **BUILD SUCCESS**, exit 0,
  total 6.663 s (finished 2026-12-17T22:01:33+01:00), "Tests run: 78, Failures: 0, Errors: 0,
  Skipped: 0", jacoco 27 classes, jar + CycloneDX BOM built; `ls -la ~/.m2/.../core-2.0.0-beta-01-SNAPSHOT.jar`
  → 973,923 B @21:59 (the ca-01 build); `grep -h "Tests run:" target/surefire-reports/*.txt`
  aggregated → total=78 failures=0 errors=0 skipped=0, 13 report files @22:01;
  `git status --porcelain` → only `M .github/workflows/ci.yml` + `M infra-plane-integration-sdk/pom.xml`
  (sibling steps `rp-ci-sha-pin`/`rp-pom-enforcer`; ca-02 read-only).
- 2026-12-17 — rp-expl-fqn implementer verification:
  - `grep -rn "tools\.clients\|tools\.infra_plane" expl/` → **empty** (exit 1, zero hits; covers
    `.java` + `.md` + all expl files).
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean install -DskipTests` → **BUILD SUCCESS**
    (4.598 s, finished 22:11:36) — SNAPSHOT `2.0.0-beta-01-SNAPSHOT` installed to `~/.m2`.
  - `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify` → **BUILD SUCCESS** (4.002 s, finished
    22:11:43), **Tests run: 2, Failures: 0, Errors: 0, Skipped: 0**
    (`consumer_example.L1ConsumerBootstrapTest`) — proves the moved
    `tools.adapters.infra_plane.InfraPlaneAdapter` import resolves against the reorganized SDK.
  - `git diff --check` → clean (exit 0).
  - `bash tools/docs/check-docs.sh` → markdownlint **0 issues in 133 files**; internal link check
    reports **1 broken link**: `docs/guides/getting-started.md:144` →
    `../../expl/downstream/l2-service-wiring.example.java` (target not found) → script exits 1.
    Cause: external mid-run rename of that expl file to `L2ServiceWiringExample.java` (see deviation
    log); the two expl/-side references were updated by this step, the docs/ reference is outside
    touches. Before the rename the gate was green (rp-expl-trust-all recorded check-docs green).
  - Files changed by this step: `expl/consumer-maven/src/main/java/consumer_example/Main.java`,
    `expl/consumer-maven/src/test/java/consumer_example/L1ConsumerBootstrapTest.java`,
    `expl/downstream/L2ServiceWiringExample.java` (FQN line carried over by external rename of
    `l2-service-wiring.example.java`), `expl/downstream/integration-expectations.md` (FQN import
    string + link filename), `expl/access-policy/README.md`, `expl/remote-config/README.md`,
    `expl/remote-report/README.md`, `expl/README.md` (link/filename fallout only), `STATUS.md`.
- 2026-12-17 — rp-expl-fqn reviewer (r1) independent verification (evidence produced by
  reviewer, not reused): `git status --short -- expl/` → expected M/D/?? set incl. the
  external rename pair; `git diff expl/` full read → all FQN edits
  `tools.infra_plane.main.InfraPlaneAdapter` → `tools.adapters.infra_plane.InfraPlaneAdapter`,
  filename links consistent; `grep -rn "tools\.clients\|tools\.infra_plane" expl/` → empty
  (exit 1), `infra_plane\.main` → empty; `git show HEAD:.../l2-service-wiring.example.java |
  diff - expl/downstream/L2ServiceWiringExample.java` → only line 12 differs (the FQN);
  class decl `public class L2ServiceWiringExample` (:24) matches filename; reviewer ran
  `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify` → **BUILD SUCCESS** (5.517 s,
  finished 2026-12-17T22:19:58+01:00), **Tests run: 2, Failures: 0**; `git diff --check --
  expl/` → clean; `bash tools/docs/check-docs.sh` → **exit 1**, sole failure
  `docs/guides/getting-started.md:144` broken link (external rename fallout, docs/ outside
  touches); markdownlint 0 issues in 133 files; repo-wide `l2-service-wiring` grep → only
  `docs/guides/getting-started.md:144` + `docs/architecture/README.md:25` remain (both
  rp-docs-fqn fallout). Verdict **APPROVED** — `reviews/step-rp-expl-fqn-r1.md`.

## Publication record

(pending)

## Planning log

- 2026-12-17 — core-adoption section written: `sections/core-adoption.md`. Track steps `ca-01`…`ca-09` (core SNAPSHOT rebuild → baseline verify → package reorg main+test → trust-all OVERRIDE double opt-in → sender/security adoption audits → coverage parity → final gate). Key decisions: keep explicit-client `NetworkRequestSenderModule` (fallback chain requires it; POST calls get `maxAttempts=1` under core default — PUT is idempotent per `isIdempotentMethod` and keeps full retry — consumers opt in via `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`); SDK consults `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` at use site (stricter than core's build-time-only gate because `ModuleManager.setTrustEveryOneHttpClient` bypasses the builder); `LogStatus.MESSAGE` kept for L1 banners; `LxModuleSecInt`/`TokenManagerInt`/root tokens = documented non-adoption; package moves `tools/infra_plane/*`→`tools/adapters/infra_plane/*`, `tools/clients/*`→`tools/network/*`, 13 tests mirrored, `FailingPutSecretStore` stays at test root; JMH/jcstress/PIT/japicmp/fault harness deferred. Handoffs to repo-parity: stale trust-all/retry docs (POST-only collapse wording), new core env-var reference pages, FQN changes in `docs/api/components/`.
- 2026-12-17 — critic revision round applied to `sections/core-adoption.md` (all 10 assigned findings): ca-01 SHA pin replaced with execution-time `rev-parse origin/main` + tree-equality check (drift `817ba0a`→`d868a9b` noted); PUT corrected to idempotent everywhere (only POST → `maxAttempts=1`), docs handoff now says POST-only; ca-05 ctor corrected to 14-arg with exact 21-arg OVERRIDE vector (`0,0,0,0,null,DEFAULT_HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES,true`); `FailingPutSecretStore` class+ctor widened to `public` in ca-04 spec; ca-03 grep gate scoped to `src/main`, repo-wide gate moved to ca-04 (docs hits = handoffs, not hard gate); TOKEN_STORE×resetForTests risk added as §2.7 + ca-09 double `clean verify`; ca-06 gained POST/PUT method-assertion via `RequestsBuilderContractTest` and corrected to ONE direct sender construction; `tools/adapters/infra_plane/` nesting rationale flagged for sign-off; ca-08 bounded to ≤4 enumerated tests + recorded exemptions.
- 2026-12-17 — round-2 residual fixes applied to `sections/core-adoption.md` (PLAN.md re-sync): ca-09 acceptance now carries the full prelude chain — `clean verify` twice consecutively, `npm ci --prefix tools/docs` before `check-docs.sh`, SDK `clean install` before `expl/consumer-maven` verify; §6 commit labels rewritten to bare capitalized sentences (repo convention, no `refactor:`/`feat:`/`test:` prefixes); ca-04 stale-FQN gate rescoped to `src` only with `expl`/`docs` hits recorded as `rp-expl-fqn`/docs handoffs (§4.1 note and §5 expl bullet aligned); residue check clean — remaining `817ba0a` mentions are non-load-bearing drift notes only.
- 2026-12-17 — integration planner assembled master `PLAN.md` (STATUS: DRAFT): 18 steps
  (9 `ca-*` + 7 `rp-*` + 2 integration-added `rp-docs-fqn`/`rp-expl-fqn` for package-move
  fallout the sections handed off without owners — live-docs FQN sweep and `expl/consumer-maven`
  compile fix), 9 waves W0–W8. Cross-track resolutions: `rp-docs-trust-all`/`rp-docs-core-vars`
  now `depends_on ca-05` (OVERRIDE wording must match landed behavior); `rp-docs-fqn` owns all
  live-doc FQNs except `HttpClientsFallbackHandler.md` (owned by `rp-docs-trust-all`);
  `rp-expl-fqn depends_on rp-expl-trust-all` (shared file
  `expl/downstream/integration-expectations.md`); `rp-changelog` deps extended to `ca-05`+`ca-08`;
  `ca-09` promoted to initiative final gate (`depends_on` += `rp-changelog`). Open questions for
  user gate: OQ-1 japicmp adopt/defer (default DEFER), OQ-2 ca-05 stricter-than-core use-site
  OVERRIDE check (reviewer confirmation), OQ-3 core CHANGELOG MIT-line bug (report-only),
  OQ-4 guarantees-registry OVERRIDE row, OQ-5 single final changelog commit.
- 2026-12-17 — critic round-1 revision applied to `PLAN.md` (STATUS → IN_REVIEW): both section
  files re-synced. Plan-level fixes: PUT→POST-only idempotency correction everywhere
  (consumer note, ca-06, rp-docs-core-vars, rp-changelog wording); commit messages rewritten
  as bare capitalized sentences (no conventional prefixes); `ca-09` gained `npm ci --prefix
  tools/docs` prelude + double `clean verify`; repo-wide FQN gate now excludes
  `docs/2.0.0/`, `plan/`, `target/`, `CHANGELOG.md` and includes `STYLE_GUIDE.md` +
  `MIGRATION_MAP.md` note; step schemas synced (ca-01 SHA resolved at execution — drift
  `817ba0a`→`d868a9b` docs-only; ca-03 grep scoped to `src/main`; ca-04 public
  `FailingPutSecretStore` + enumerate-and-handoff docs gate; ca-05 14-arg ctor + explicit
  arg vector; ca-06 single call site + `request.method()` assertion; ca-08 bounded to §4.4
  list; rp-docs-fqn deps `[ca-03,ca-04,ca-05,ca-08,rp-docs-trust-all]` + widened touches;
  rp-docs-core-vars deps `[ca-05,ca-06]` + POST-only; rp-changelog deps += `ca-06`). New open
  questions: OQ-6 resetForTests×TokenManager TOKEN_STORE race (verified-by-double-run),
  OQ-7 `tools/adapters/infra_plane/` nesting sign-off; ca-04 docs-grep noted as
  enumerate-and-handoff. Wave map unchanged (W0–W8) — all new deps satisfied within existing
  waves; `rp-docs-fqn`→`rp-docs-trust-all` is an intra-W6 sequential edge.

- 2026-12-17 — critic (round-2 technical verification): CHANGES — `reviews/critic-r2-technical.md`. All 8 mandated re-checks pass in PLAN.md (POST-only idempotency, execution-time SHA, 14-arg ctor + OVERRIDE vector, scoped greps, public FailingPutSecretStore, bounded ca-08, dependency edges/FQN gate, bare commit messages). Residuals: F1 section-level ca-09 schema missing npm-ci + SDK-install preludes; F2 core-adoption §6 still labels commits `refactor:`/`feat:`/`test:`; F3 repo-parity header stale `817ba0a` pin; F4 sibling pointer-page "Related variables" links unowned.
- 2026-12-17 — planner round-2 revision applied to `PLAN.md` (three small fixes per
  critic-r2-verification + critic-r2-sizing): (1) `ca-04` stale-FQN gate rescoped to
  `infra-plane-integration-sdk/src` only in BOTH the step schema and the Verification plan —
  `expl/` old-FQN hits are `rp-expl-fqn` handoffs recorded as enumerate-and-handoff (the
  previous `src expl` gate was unachievable at W3 since expl fixes land at W6); (2)
  `rp-docs-fqn depends_on` extended with `rp-expl-fqn` so its repo-wide `.md`/`.java` gate
  cannot run before the expl fixes land — W6 documented order: `ca-07`/`rp-docs-core-vars`
  (unordered, disjoint touches) → `rp-docs-trust-all` → `rp-expl-fqn` → `rp-docs-fqn`;
  `rp-expl-fqn` deps `[ca-03, rp-expl-trust-all]` re-verified still correct (rp-expl-trust-all
  is W5); (3) confirmed no other `ca-*` acceptance gate has src+expl overreach (ca-06/ca-07
  greps are `src`-scoped). Graph re-verified: acyclic; `ca-09` still transitively covers all
  18 steps via `rp-changelog`.

## Review log

- 2026-12-17 — critic (verification & publication realism, round 2): CHANGES — `reviews/critic-r2-verification.md`. Round-1 findings resolved (npm-ci prelude + double verify in ca-09, bare-sentence commits, widened FQN gate verified complete against live repo). New blocking findings: ca-04 acceptance gate still requires clean `expl/` at W3 though all expl FQN fixes are owned by rp-expl-fqn at W6 (unfiltered grep also catches expl .md); rp-docs-fqn repo-wide gate lacks `depends_on: rp-expl-fqn` — intra-W6 ordering can fail it (same class as round-1 sizing F2).
- 2026-12-17 — critic (verification & publication realism): CHANGES — `reviews/critic-verification.md`. Findings: STYLE_GUIDE.md stale FQN unowned + grep gate scope; commit-message prefixes vs repo convention; ca-09 missing npm-ci prelude; two non-blocking observations.
- 2026-12-17 — critic (contract implementability): CHANGES — `reviews/critic-contracts.md`. Blocking: ca-01 `817ba0a` pin stale (origin/main now `d868a9b`, docs-only delta; acceptance check fails literally). High: PUT-is-idempotent factual error propagated to ca-06/docs/changelog. Medium: ca-05 test-ctor arg values unspecified + "15-arg" miscount (actual 14). Low: 12→11 pointer pages. All other spot-checked claims verified accurate.
- 2026-12-17 — critic (ecosystem correctness lens) verdict **CHANGES**: `reviews/critic-ecosystem.md`. Findings: F1 PUT misclassified as non-idempotent (core `isIdempotentMethod` treats PUT idempotent — only POST collapses to `maxAttempts=1`; affects core-adoption §2.2, PLAN consumer note, ca-06 acceptance, rp-docs-core-vars rationale); F2 `FailingPutSecretStore` is package-private — ca-04 must widen class+ctor to `public` for subpackage tests to compile; F3 ca-06 "two call sites" wording (only one direct `new NetworkRequestSenderModule` in SDK; vault path goes through core `VaultServerAdapterModule:83`); F4 "15-arg ctor" is actually 14-arg. Verified accurate: ca-05 OVERRIDE mechanism, sender ctor/retry inheritance, no-token/no-LxModuleSecInt dispositions, LogStatus.CORE vs MESSAGE banners, package taxonomy vs core `tools/network`+`tools/adapters`, CI pins/enforcer/docs/expl FQN coverage.
- 2026-12-17 — critic r2 (step sizing + dependency/wave lens, post-revision) verdict **CHANGES**: `reviews/critic-r2-sizing.md`. Round-1 graph fixes verified correct (acyclic, ca-09 covers all 18, W0–W8 file-disjoint, intra-W6 sequential convention stated). New blocking findings, both `expl/`-ordering defects introduced by widened FQN gates: F1 `ca-04` acceptance greps `src expl` but expl keeps old FQNs until `rp-expl-fqn` (W6) — scope gate to `src` in PLAN.md + verification plan; F2 `rp-docs-fqn` repo-wide `.md`/`.java` gate lacks `expl/` exemption and `depends_on` lacks `rp-expl-fqn` — add intra-W6 edge in PLAN.md + `repo-parity.md` §3. `ca-08` bounding (§4.4: ≤4 enumerated tests + 4 exemptions) and `ca-01` run-time-SHA approach confirmed one-session sized.
- 2026-12-17 — rp-docs-interfaces IMPLEMENTED. Claim verification BEFORE edit:
  `grep -rn "interfaces\.security\|LxModuleSecInt\|LxTokenInt\|LxSecurityPolicyInt"
  infra-plane-integration-sdk/src/main` → no matches (zero hits) — SDK consumes none
  of the group, so per repo-parity §1.5 the group goes in the unused-groups list, not
  the used-table. Edit: `docs/api/interfaces.md` — `security` added to the unused-groups
  enumeration and a new paragraph records the `interfaces.security` group
  (`LxModuleSecInt`/`LxSecurityPolicyInt`/`LxTokenManagerInt`/`LxTokenInt`/
  `LxTokenScopeInt`/`LxTokenSecretInt`/`LxTokenTypeInt` + the three enums) with the
  reason for non-usage (protection strictly opt-in; core root-registry defaults open
  for L1 consumers; SDK modules ship unprotected; SDK never mints/validates tokens)
  and a pointer to core's `docs/api/interfaces/security.md` +
  `docs/core/module-security.md`. Footer `**Last verified:** 2.0.0-beta-01-SNAPSHOT —
  2026-12-17` already carries today's date — unchanged. Acceptance met:
  page mentions `interfaces.security`/`security` group and states SDK non-usage with
  reason; `bash tools/docs/check-docs.sh` exits 0 (run after confirming
  `tools/docs/node_modules` already present — no `npm ci` needed). `git diff --check`
  clean. `touches: [docs/api/interfaces.md]` respected — only that file + this STATUS.md
  changed. Ready for review.
- 2026-12-17 — rp-docs-interfaces review r1 verdict **CHANGES_REQUESTED**:
  `reviews/step-rp-docs-interfaces-r1.md`. One blocking finding (inaccurate
  "root registry defaults are open" claim — core `core-root` defaults to
  `ROOT_PROTECTION_MODE=STRICT_PROTECTION` fail-closed) + one non-blocking nit
  (package-move note omitted `security`).
- 2026-12-17 — rp-docs-interfaces FIX CYCLE (r1 findings applied, only
  `docs/api/interfaces.md` touched): (1) rationale reworded — "Protection is
  opt-in — policy-less objects default to `UNPROTECTED` and permit-all
  `OpenSecurityPolicyModule` semantics — and SDK functional registration
  never enters the protected `core-root` path, so SDK modules ship unprotected
  and the SDK never mints or validates tokens." (no claim that the root
  registry defaults are open); (2) `security` added to the package-move note's
  subpackage enumeration. Re-verified: `bash tools/docs/check-docs.sh` → exit
  0 ("docs checks: OK"); `git diff --check` clean. Ready for second-pass review.
- 2026-12-17 — critic (round-2.5 delta re-check): CHANGES — `reviews/critic-r2-delta.md`. Checks 1–4 pass (ca-04 src-scoped gate + expl/docs handoffs in both places; `rp-docs-fqn depends_on` += `rp-expl-fqn`, acyclic graph, ca-09 covers all 18; ca-09 section schema has npm-ci + SDK-install preludes + double verify; §6 bare-sentence commit labels; repo-parity header no `817ba0a` pin; "Related variables" exemption recorded). One residual: `research/core-delta.md:322` still says "15-arg" (actual 14-arg ctor, verified `ClientsModule.java:176-224`) — one-word fix.
- 2026-12-17 — ca-06 reviewer (r1) independent verification (evidence produced by reviewer, not reused):
  `git diff` on `RequestsBuilderContractTest.java` = only +2 `method()=="POST"` assertions
  (`placeUsesPostAsServerExpects`, `placeManyUsesPostAsServerExpects`); PUT pins retained, no weakening.
  Own grep: `new NetworkRequestSenderModule` in `src/main` → exactly 1 hit (`InfraPlaneAdapter.java:140`).
  Own read of `AnyDataRequestsBuilder.java`: POST at :46,69,92,115,138,161,230,253; PUT only :184,207 —
  wider-surface refinement confirmed accurate. Core `NetworkRequestSenderModule.java:319-331` PUT idempotent,
  `:372-388` non-idempotent → `maxAttempts=1`. Reviewer ran `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test`
  → BUILD SUCCESS, Tests run: 93, Failures: 0, Errors: 0 (2026-12-17T22:09:56+01:00).
  Verdict **APPROVED** — `reviews/step-ca-06-r1.md`.
- 2026-12-17 — rp-docs-interfaces review r2 verdict **APPROVED** (delta re-check):
  `reviews/step-rp-docs-interfaces-r2.md`. Reviewer independently verified: new
  rationale wording at `docs/api/interfaces.md:34-38` now states permit-all
  `OpenSecurityPolicyModule` semantics apply to policy-less/`UNPROTECTED` objects
  and that SDK registration never enters the protected `core-root` path —
  cross-checked accurate vs core `docs/core/module-security.md:19-23,286-289`
  and `docs/core/universal-registry.md` (root stays `STRICT_PROTECTION`
  fail-closed). Package-move note now includes `security` (:46). Reviewer re-ran
  `bash tools/docs/check-docs.sh` → exit 0; `git diff --check` clean; no other
  files touched by this step.
- 2026-12-17 — rp-docs-trust-all review r1 verdict **APPROVED**:
  `reviews/step-rp-docs-trust-all-r1.md`. Reviewer independently verified:
  `git diff` on the 4 declared touches only (SECURITY.md, known-issues.md,
  HttpClientsFallbackHandler.md, FALLBACK_ENABLED.md pointer page); three-flag
  chain wording accurate per OQ-2 amendment — OVERRIDE documented as core's
  BUILD-TIME gate matching `TrustEveryOneHttpClientBuilder.java:25-35`
  (SECURITY refusal, "in every environment" per core's own SEC-001 comment),
  SDK `tools/network/HttpClientsFallbackHandler.java:53-66,85` confirmed to
  consult only `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` under the ARE_SET
  guard with zero OVERRIDE refs in `src/main`; flag names verbatim vs core
  `ClientsModuleBuilder.java:140-147`; FQN `tools.network.*` correct post-ca-03;
  `**Last verified:**` footers intact on all 3 docs pages (SECURITY.md correctly
  has none — freshness scope is evergreen `docs/` only). Acceptance greps pass;
  no stale two-flag claims in touched files or anywhere non-frozen outside
  sibling-owned files. Reviewer ran `bash tools/docs/check-docs.sh` → exit 1,
  sole failure `docs/guides/getting-started.md:144` → renamed
  `l2-service-wiring.example.java` (sibling `rp-expl-fqn` rename; linking page
  owned by not-yet-run `rp-docs-fqn`) — confirmed external; per-file staged
  checks (markdownlint/check-links/check-freshness) on the 4 touched files all
  pass. Non-blocking: `guarantees-registry.md:51` still has old `tools.clients`
  FQN (rp-docs-fqn domain); implementer's "3 broken links" note now shows only
  1 (siblings fixed 2 since). No second pass.
- 2026-12-17 — rp-docs-fqn review r1 verdict **CHANGES_REQUESTED**:
  `reviews/step-rp-docs-fqn-r1.md`. Reviewer independently verified (evidence
  produced by reviewer): repo-wide dotted-FQN gate prints nothing; extended
  slash-form grep `tools/clients|tools/infra_plane` → **5 stale hits** in
  `docs/reference/configuration/variables/secrets/APP_AUTH_CLEAR_KEY.md:55-56`
  and `APP_ACCESS_TOKEN.md:56` (old `tools/infra_plane/...` paths — the literal
  gate misses slash form); `infra_plane\.main` grep → wrong NEW FQN
  `tools.adapters.infra_plane.main.InfraPlaneAdapter` introduced at
  `docs/api/README.md:30` + `docs/api/components/README.md:37` (`.main` level
  was dropped — real package is `tools.adapters.infra_plane`); reviewer counted
  test tree = 17 `*Test` classes + `FailingPutSecretStore` = 18 files vs
  `docs/testing/README.md` claim of 16+1=17 (off by one); `check-docs.sh`
  re-run → exit 0; `git diff --check` clean; MIGRATION_MAP rename table verified
  accurate vs real package tree; guarantees-registry OVERRIDE row verified
  against core `TrustEveryOneHttpClientBuilder.java` (double opt-in, build-time)
  + SDK handler consults only `*_FALLBACK_ENABLED`; 93 `@Test` count and 12
  `resetForTests` classes confirmed; `Last verified` footers present on all 22
  touched docs pages; rename-fallout links (`L2ServiceWiringExample.java`)
  fixed; `l2-service-wiring` grep empty. Second pass required after fixes.
- 2026-12-17 — rp-docs-fqn review r2 verdict **APPROVED**:
  `reviews/step-rp-docs-fqn-r2.md`. Reviewer independently re-verified (evidence
  produced by reviewer): all three grep forms empty outside exemptions —
  dotted `tools\.clients|tools\.infra_plane`, slash `tools/clients|tools/infra_plane`,
  `.main`-segment `infra_plane\.main\.|infra_plane/main/`; `check-docs.sh` re-run
  → exit 0; `git diff --check` clean; corrected FQNs spot-verified against real
  files (`tools/adapters/infra_plane/InfraPlaneAdapter.java` exists directly in
  that package; cited line ranges `:51-59`, `:108-109`, `:113-114` confirmed
  accurate); secrets-page diffs are exactly the path corrections (no scope
  creep); test-tree recount = 18 files / 17 `*Test` classes matching the
  corrected `docs/testing/README.md`; `Last verified` footers present on all
  newly touched pages. All PLAN.md `rp-docs-fqn` acceptance criteria satisfied.
- 2026-12-18 — ca-10 IMPLEMENTED (core drift re-sync `d868a9b..e9de3c8`).
  Runtime facts: `git -C core rev-parse origin/main` →
  `e9de3c89032ea2e286821b2334ebcae4a8d8d978`; `git -C core diff --stat
  origin/main dev` → **empty** (exit 0); local `dev` HEAD `646502d` —
  content-identical to `origin/main` as expected.
  Delta audit, `git log --oneline d868a9b..e9de3c8` (8 commits, per-commit
  SDK impact):
  - `68a588d` "Removed stale MIT relicensing changelog entry." — CHANGELOG.md
    only (−1 line). No SDK impact.
  - `eb01664` merge branch 'dev' — no direct diff. No SDK impact.
  - `8f3a771` "Closed token issuance TOCTOU and privileged root-unlock
    capability gaps." — the ONLY code commit. `core/src` delta confined to
    token/registry internals + tests: `TokenManagerModule` +217 (two-phase
    issuance reorder: scope-snapshot getters → `validateScope` on snapshot →
    `getMaxActiveTokens`; `isPubliclyIssuable` gate → `"type-not-issuable"`;
    reserved type ids → `"reserved-type-id"`; `registerPrivilegedTokenType`/
    `issuePrivilegedToken`/`registerPrivilegedRevoker` impl-only channel;
    `RegisteredTokenType` PUBLICLY_ISSUABLE/PRIVILEGED stamps),
    `RegistryModule` +76 (see below), `TokenModule` +17
    (`isPrivilegedTypeToken` stamp, package-private ctor), `TokenModule`-side
    `LxTokenTypeInt.isPubliclyIssuable()` default-`true` SPI addition,
    `LxTokenManagerInt` doc/contract notes, `RegistryUnlockTokenTypeModule`
    +10 (`isPubliclyIssuable()==false`), `ModuleManagerModule` +26
    (documentation-only comment block on replaceable security modules —
    semantics explicitly unchanged), `RegistryBootstrapModule` +42
    (`issueRootUnlockToken` rerouted through the privileged channel;
    cast-gate on concrete `TokenManagerModule`), plus ~1.4k lines of new
    tests (`RegistryConcurrencyTest`, `RegistryMutateUnlockedTokenApplicabilityTest`,
    `RegistryTokenAuthorizationTest` +350, `TokenScopeSnapshotTest`,
    `SecurityContractsTest`, jcstress additions). SDK impact: **NONE** —
    ca-07 already proved the SDK has zero token/registry-store API usage;
    `interfaces.security` remains in the unused-groups list.
  - `16c9e17`, `453df08`, `2c2323c`, `646502d` — docs-only commits
    (`docs/api/interfaces/{security,registry}.md`, `docs/core/
    {module-security,universal-registry,output-and-progress-conventions}.md`,
    `docs/operations/known-issues.md`, `docs/testing/guarantees-registry.md`,
    `docs/2.0.0/**` arg/component pages, `docs/DOCUMENTATION_STANDARDS.md`,
    `docs/guides/**`, `docs/api/spi/execution-spi.md`, CHANGELOG) recording
    the FSR-03/SEC-004/FINAL-SEC-002/003 dispositions, trusted-JVM bounds,
    CORE log-status/core-event toggles, registry-lock doc corrections. See
    docs-impact disposition below.
  - `e9de3c8` merge branch 'dev' — no direct diff. No SDK impact.
  SDK-facing path verification (`ModuleManager.addAdditionalModule` →
  `MODULE_STORE.register`, SDK call sites `builders/L1ModuleBuilderController.java:37,40`,
  `main/L1AppStarter.java:87`): `RegistryModule.register` (typed :401 and
  keyed :550) performs NO `checkPermission`/token call — it goes straight to
  `applyTypedRegister`/`applyKeyedRegister` under `MUTATION_LOCK`; the
  `d868a9b..e9de3c8` hunks touch ONLY `mutateUnlocked`→`applyUnlockedBatch`
  (token applicability precomputed BEFORE the monitor — final-sec-002) and
  `isUnlockTokenApplicable`/`isPrivilegedTypeTokenAuthorized` (ROOT-only
  privileged-type stamp requirement). `MODULE_STORE` is the NON-ROOT
  `core-module-registry`; `ModuleManagerModule.addAdditionalModule`/`addModule`
  bodies unchanged (the +26 is a comment block). Semantics unaffected —
  CONFIRMED.
  Core docs delta vs SDK doc claims — disposition **NO SDK IMPACT** for all
  candidates; `docs/**` untouched:
  - `docs/api/interfaces.md` security paragraph (SDK page): claims "SDK
    neither implements nor consumes these contracts … never mints or
    validates tokens … functional registration never enters the protected
    `core-root` path" — all still true post-delta (SDK does not touch the new
    privileged channel; `LxTokenTypeInt` gained only a default method on a
    contract the SDK does not use).
  - `docs/operations/known-issues.md`: no root-protection/token-mechanics
    claims; inherited-caveat sections (OOM, async file logging, trust-all
    fallback chain, cooperative interrupt) unaffected by this delta.
  - `docs/testing/guarantees-registry.md`: no rows cite core token/registry
    internals; `ModuleManager.resetForTests()` row still valid.
  - `docs/2.0.0/**` frozen historical records: core-side corrections do not
    invalidate SDK frozen pages.
  Rebuild + verify:
  - `mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml
    clean install -DskipTests` → **BUILD SUCCESS**, exit 0 (~18.9 s);
    367 main + 232 test sources compiled; `core-2.0.0-beta-01-SNAPSHOT.jar`
    reinstalled to `~/.m2`; japicmp advisory report written
    (`target/japicmp/japicmp-compat-report.*`); surefire skipped per flag.
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` →
    **BUILD SUCCESS**, exit 0; **Tests run: 93, Failures: 0, Errors: 0,
    Skipped: 0** against the new SNAPSHOT.
  - `docs/**` NOT touched → `check-docs.sh` gate not required this step;
    `git diff --check` → clean (exit 0). Files changed: STATUS.md only.
  No further pass required.

- 2026-12-18 — ca-09 implementer verification (initiative final gate; verification only,
  no source/doc edits):
  - `npm ci --prefix tools/docs` → exit 0 (276 packages; node_modules is gitignored,
    mandatory prelude for the docs gate).
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` run #1 →
    **BUILD SUCCESS**, exit 0; **Tests run: 93, Failures: 0, Errors: 0, Skipped: 0**
    (finished 2026-12-18T00:51:38+01:00).
  - Same command run #2 consecutively → **BUILD SUCCESS**, exit 0
    (finished 2026-12-18T00:51:46+01:00). No TOKEN_STORE × resetForTests flake observed.
  - `bash tools/docs/check-docs.sh` → exit 0 (`docs checks: OK`; markdownlint 133
    files / 0 issues, link check OK with 1 known frozen-docs violation,
    mermaid OK, freshness OK — 0 warnings).
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean install -DskipTests` →
    **BUILD SUCCESS**, exit 0; SNAPSHOT installed to `~/.m2` (finished 00:51:53).
  - `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify` → **BUILD SUCCESS**,
    exit 0; **Tests run: 2, Failures: 0, Errors: 0, Skipped: 0** (proves
    `rp-expl-fqn` fixed consumer imports against the post-move SNAPSHOT).
  - `git diff --check` → clean (exit 0).
  - `git status --short` inventory (71 entries): all changes belong to approved
    steps — rp-ci-sha-pin (ci.yml), rp-pom-enforcer (pom), ca-03/ca-04 package moves
    (8 main + 13 test `RM` renames), ca-05 mirror test addition, ca-06 POST-pin
    tests, ca-08 4 new tests (untracked `commands/` + `modules/` test dirs, 4 files),
    rp-docs-trust-all/rp-docs-core-vars/rp-docs-fqn/rp-changelog docs edits + 3 new
    core-vars pointer pages, rp-expl-fqn/rp-expl-trust-all expl edits, changelog
    `D`/`??` rename pair `l2-service-wiring.example.java` → `L2ServiceWiringExample.java`
    (external rename recorded in rp-expl-fqn review). `plan/` gitignored, `target/`
    ignored — no unexpected files.
  Files changed by this step: STATUS.md only. Ready for review.

- 2026-12-18 — ca-09 review r1 verdict **APPROVED**:
  `reviews/step-ca-09-r1.md`. Reviewer independently re-ran every load-bearing
  gate: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` →
  BUILD SUCCESS, 93/93 tests; `bash tools/docs/check-docs.sh` → exit 0
  (`docs checks: OK`); `mvn -B -ntp -f expl/consumer-maven/pom.xml clean
  verify` → BUILD SUCCESS, 2/2 tests; `git diff --check` → clean. Spot-checked
  the 4 ca-08 test files (package-mirrored `commands/` + `modules/` dirs), the
  3 new core-vars pointer pages, and CHANGELOG resync entries — all present.
  71-entry `git status` inventory fully mapped to approved steps; the
  `l2-service-wiring.example.java` → `L2ServiceWiringExample.java` `D`/`??`
  pair is the sanctioned rename; `plan/` gitignored; no unexpected files.
  All 19 steps now APPROVED — initiative ready for Stage 4 publication.
