# Critic verdict — contract implementability

- Lens: **Contract implementability** — can a fresh-context implementer execute each step from the plan alone (exact paths, class names, signatures, env vars, commands) without inventing design?
- Reviewed: `plan/core-main-resync/PLAN.md` + `sections/core-adoption.md` + `sections/repo-parity.md` (DRAFT, last-updated 2026-12-17).
- Evidence roots verified: SDK `dev` @ clean tree; core `dev` tree ≡ `origin/main` content (diff empty).

## Verdict: CHANGES

The plan is unusually well-specified — nearly every file path, FQN, line reference, env var, and
command was spot-verified against the real trees and is accurate. However, one acceptance check
is already mechanically failing, and one repeated factual claim about retry semantics is wrong
and would propagate into docs/changelog wording.

## Findings (severity-ordered)

### 1. BLOCKING — `ca-01` SHA pin is stale; its acceptance check fails today

- **Location:** `PLAN.md:11` ("core `main` @ `817ba0a`"), `:77-79`, `:275` (ca-01 acceptance),
  `:554` (verification plan); `sections/core-adoption.md:18-21,236-237`.
- **Evidence:** `git -C /home/main/Projects/Repositories/own/sdks/core rev-parse origin/main` →
  `d868a9b3dd77…` ("Merge remote-tracking branch 'origin/main'"), not `817ba0a`. `817ba0a`
  ("Promote dev to main") is now an ancestor; `origin/main` advanced by merge `d868a9b` +
  `c37835b` ("Documented revoked example tokens…"). `git diff --stat 817ba0a origin/main` =
  docs-only, 2 files / +8 lines (`docs/core/secrets-management.example.md`,
  `docs/operations/known-issues.md`) — **zero code-surface change**, and `dev` tree ≡
  `origin/main` tree (diff empty), so the build target content is unaffected.
- **Why it blocks:** ca-01 acceptance literally requires `rev-parse origin/main` to start with
  `817ba0a`. A correct execution fails this check → false escalation, or the implementer
  silently "fixes" the pin.
- **Required correction:** re-resolve the pin at plan revision (current `origin/main` =
  `d868a9b`, or whatever it is at execution) and either (a) update all `817ba0a` references and
  record that the delta over the old pin is docs-only, or (b) relax acceptance to "dev tree diff
  vs `origin/main` empty + build succeeds + actual SHA recorded in STATUS.md". The plan's
  `git diff --stat origin/main dev` empty check remains valid and is the load-bearing one.

### 2. HIGH — Factual error: PUT is idempotent in core; only POST loses retry

- **Location:** `PLAN.md:203-205` ("SDK POST/PUT writes get `maxAttempts=1`"),
  `sections/core-adoption.md:87` ("SDK POST/PUT calls lose the historical 5-attempt retry"),
  ca-06 acceptance (`PLAN.md:348`, `core-adoption.md:309`), and the STATUS planning log.
- **Evidence:** core `NetworkRequestSenderModule.isIdempotentMethod`
  (`core/.../tools/network/NetworkRequestSenderModule.java:319-331`) explicitly lists **PUT**
  as idempotent per RFC 9110, alongside GET/HEAD/OPTIONS/DELETE/TRACE. `resolveEffectiveMaxAttempts`
  (`:372-388`) collapses only non-idempotent methods to `maxAttempts=1`. SDK `BaseRequestsBuilder`
  emits GET/POST/PUT (`BaseRequestsBuilder.java:91-95,132,147`) — so `place`/`placeMany` (POST)
  lose retry by default, but `replace`/`replaceMany` (**PUT keep the full retry budget**).
- **Why it matters:** the wrong claim is scheduled to be recorded in `STATUS.md` (ca-06),
  written into the new `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS` pointer page
  (`rp-docs-core-vars`), and land in `CHANGELOG.md` (`rp-changelog`). Docs would state a false
  operational fact.
- **Required correction:** replace "POST/PUT" with "POST" (or "non-idempotent writes — POST;
  PUT is idempotent per RFC 9110 and keeps retry") in `core-adoption.md` §2.2, ca-06 acceptance,
  `PLAN.md` ecosystem note, and anywhere downstream wording derives from it.

### 3. MEDIUM — `ca-05` leaves test-ctor argument values to invention; "15-arg" miscount

- **Location:** `core-adoption.md:73-74`, `PLAN.md:164,329,333`.
- **Evidence:** the ctor the SDK test uses today is `ClientsModule.java:176-224` with **14**
  parameters (verified by reading the signature), not "15-arg". The OVERRIDE-exposing overloads
  exist as claimed (`:288-351` = 20 params ending in `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`;
  `:353-385` = full ctor), but the plan never says what values the test should pass for the
  retry knobs / aggregate / pool args.
- **Why it matters:** a fresh implementer must invent ~6 constructor arguments (e.g. `0,0,0,0,
  null, DEFAULT_HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES, true`). Small but real design
  invention inside an otherwise mechanical step.
- **Required correction:** state the intended argument vector explicitly, e.g. "extend
  `installClientsModule` to call the `:288-351` ctor with the existing helper's values plus
  `0,0,0,0,null,ClientsModule.DEFAULT_HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES,true`" — or
  instruct "mirror the existing helper's `0`/`"not-set"`/`false` defaults and pass
  `DEFAULT_HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES` for the aggregate". Fix "15-arg" → "14-arg".

### 4. LOW — pointer-page count off by one

- `repo-parity.md:133` says `variables/core/` "already has 12 pointer pages". Actual: **11**
  `.md` var pages + `README.md` (verified by `ls`). Cosmetic; fix for accuracy.

### 5. OBSERVATION (no correction required, reviewer sign-off) — `tools/adapters/infra_plane/` nesting

Core's `tools/adapters/` is flat (`VaultServerAdapterModule.java` sits directly in it); the plan
creates a domain subpackage `tools/adapters/infra_plane/{,request_builders,recovery}` that has no
core analog. This is a recorded decision (`core-adoption.md` §4.1) and defensible, but it is the
one place the SDK layout will *diverge* from core's flat `tools/adapters/` — confirm the
"domain grouping" rationale is intended rather than mirroring core flatness.

## Verified-correct claims (spot-check evidence)

- **`ClientsModule` fields/`ARE_SET`:** `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` at
  `modules/ClientsModule.java:45`, `ARE_SET` set only in the full ctor `:416`; no-arg ctor
  defaults all flags false + `ARE_SET=false` (`:70-100`). Fallback flags at `:29,34,39`.
- **`NetworkRequestSenderModule` ctors:** `core/.../tools/network/NetworkRequestSenderModule.java`
  `:124`(no-arg), `:130`(client-only — leaves retry fields at `-1`, `maxAttempts=5` default at
  `:103`), `:136-167` overloads; `resolveRetryPolicy` `:229-245`, idempotency gate `:349-388` —
  all line refs in the plan are accurate.
- **`TrustEveryOneHttpClientBuilder` double opt-in:** refusal at
  `builders/clients/TrustEveryOneHttpClientBuilder.java:29-35` verified verbatim (SECURITY
  refusal requiring both BUILD + OVERRIDE).
- **`NetworkSecretsLoaderModule` mirror claim:** `loaders/remote/secrets/NetworkSecretsLoaderModule.java:26-60`
  confirmed — same `ARE_SET`-guarded flag block the SDK handler mirrors.
- **SDK handler structure:** `tools/clients/HttpClientsFallbackHandler.java:55-89` matches the
  plan's description exactly (secure defaults, `ARE_SET` guard, dedup, SECURITY notice `:110-111`).
- **Package destinations:** core does have `tools/network/` and `tools/adapters/` packages.
- **Test tree:** exactly 14 `.java` files under `src/test` — 13 `*Test` + `FailingPutSecretStore`
  at root package; the §4.2 move table's target packages all correspond to real main packages.
- **CI `uses:`:** 10 sites at lines 26,49,55,68,82,85,110,118,151,163 — matches §1.1 pin map
  exactly; SHAs identical to core's `ci.yml` (checkout `11d5960a…`, setup-java `cf277c60…`,
  setup-node `49933ea5…`, upload-artifact `ea165f8d…`, trivy `ed142fd0…`).
- **Enforcer:** `infra-plane-integration-sdk/pom.xml:115` `[21,22)`; core `core/pom.xml:169`
  `[21,)` — verified.
- **Main-source FQN fallout:** `InfrastructureSecretsLoader.java:15`, `L1AppStarter.java:20`
  imports verified; only the 8 moved files + these 2 files reference old packages in `src/main`.
- **expl/docs FQN lists:** `rp-docs-fqn`'s 14-file touches list matches `grep` output exactly
  (15 hits minus `HttpClientsFallbackHandler.md`, correctly owned by `rp-docs-trust-all`);
  `rp-expl-fqn`'s java/doc hits all verified (`Main.java:13`, `L1ConsumerBootstrapTest.java:17`,
  `l2-service-wiring.example.java:12`, 3 expl READMEs, `integration-expectations.md:56`).
- **Docs infrastructure:** `tools/docs/check-docs.sh` exists; pointer-page template
  (`variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md`) and all 3 core canonical
  pages (`variables/clients/{TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE,
  HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS,HTTP_BODY_READER_POOL_SIZE}.md`) exist;
  `docs/api/interfaces.md:19` has the "does not use" section; `variables/README.md:72` and
  `variables/core/README.md:23` contain the "All other core variables" policy sentence the step
  extends; `docs/testing/guarantees-registry.md` exists.
- **24 main classes** count verified (24 `.java` files under `src/main`).
- **`L1AppStarter` MESSAGE banners** at `:61,115` verified.
- **Style compliance:** planned code snippet follows `ProcessingResult`/`LogStatus` conventions,
  no Javadoc/lombok/streams introduced; package names snake_case-consistent.

## Acceptance-criteria audit

All `mvn`/`grep`/`git`/`bash tools/docs/check-docs.sh` commands are real and repo-appropriate
(nested `-f` pom form correctly mandated; no bare `mvn test`). The two judgment-based criteria
(ca-08 "no public class silently untested", rp-changelog "matching existing style") are bounded
by recorded exemption/style rules — acceptable. `git diff --check` untracked-file caveat is
already documented in the verification plan.

## Open questions / unverified assumptions

- Whether `origin/main` will move again before `ca-01` executes — the pin must be re-resolved
  at revision time regardless (finding 1).
- `ca-08` scope risk: if the implementer chooses tests over exemptions for `InfraPlaneAdapter`
  (large class) or the 4 command shells, the step may exceed one focused session. The exemption
  rule bounds this, but the reviewer should watch the coverage list for scope creep.
