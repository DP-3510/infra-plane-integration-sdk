# Critic verdict — ecosystem correctness lens

- Lens: **Ecosystem correctness** (core↔SDK integration claims verified against real code).
- Reviewed: `plan/core-main-resync/PLAN.md` + `sections/core-adoption.md` + `sections/repo-parity.md`,
  informed by `research/*.md`. Plan STATUS: DRAFT, last-updated 2026-12-17.
- Evidence roots: SDK `dev` @ `f66a1a4` (working tree); core dev tree ≡ `origin/main` @ `817ba0a`.

## Verdict: CHANGES

The plan's core-integration claims are overwhelmingly accurate — the ca-05 OVERRIDE mechanism is
implementable exactly as described, the package taxonomy matches core's real layout, the
no-tokens/no-`LxModuleSecInt`/no-registry-changes dispositions are confirmed by core source, and
the CI/enforcer/docs/expl parity items all check out. However, two claims about core's retry
semantics and test-tree mechanics are factually wrong or incomplete and must be corrected before
approval, because they feed recorded decisions, acceptance criteria, and docs handoffs.

## Findings (by severity)

### F1 — HIGH: PUT is misclassified as collapsing to `maxAttempts=1`; only POST does

**Plan locations:**
- `sections/core-adoption.md` §2.2 (~line 87): "non-idempotent methods get `maxAttempts=1` … i.e.
  **SDK POST/PUT calls lose the historical 5-attempt retry by default**"
- `PLAN.md` "Consumer-visible behavior note" (lines ~202–206): "SDK POST/PUT writes get
  `maxAttempts=1` under core's new idempotency gate"
- `PLAN.md` step `ca-06` acceptance (line ~348) and `sections/core-adoption.md` ca-06 acceptance
  (~line 309): "SDK POST/PUT → `maxAttempts=1` under core default"
- `sections/repo-parity.md` §1.4 (lines ~142–144): pointer-page rationale "the SDK sends PUT/POST
  infra-plane writes … retries are off by default for those"

**Evidence:** Core's idempotency gate explicitly treats **PUT as idempotent**:
`core/core/src/main/java/io/github/dp3510/core/tools/network/NetworkRequestSenderModule.java:319-331`
(`isIdempotentMethod` returns true for GET, HEAD, OPTIONS, **PUT**, DELETE, TRACE) feeding
`resolveEffectiveMaxAttempts` at `:372-388`, which returns the full `maxAttempts` (default 5,
field init `:103`) for idempotent methods. Only genuinely non-idempotent methods (POST, PATCH)
collapse to 1 — and even then only when `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS` is unset.
The SDK emits exactly GET/POST/PUT (`BaseRequestsBuilder.java:90-97`: GET `:91`, POST `:93`,
PUT `:95`; POST via `buildJsonPostRequest` `:132`, PUT via `buildJsonPutRequest` `:147`).

**Consequence:** the plan's recorded decision, ca-06 acceptance text, the PLAN consumer note, and
the `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS` pointer-page rationale all misstate which SDK
operations lose retries. SDK `replace`/`replaceMany` (PUT) writes **keep** full retry under core
defaults; only `place`/`placeMany` (POST) collapse to `maxAttempts=1`.

**Required correction:** rewrite every "POST/PUT" claim to "POST" (or "POST writes; PUT remains
retryable because core classifies PUT as idempotent per RFC 9110"). In `ca-06` acceptance record
"SDK POST → `maxAttempts=1`; PUT/GET keep `maxAttempts=5`". In `rp-docs-core-vars` inputs/outputs,
scope the pointer page's SDK-relevance note to POST writes. Optionally add the precision that even
with the env opt-in, non-idempotent retries are restricted to provably pre-send stages
(`isRetryPermittedForMethod`, `NetworkRequestSenderModule.java:349-366`) — the plan currently
implies the opt-in restores full retry, which it does not for ambiguous stages.

### F2 — MEDIUM: `FailingPutSecretStore` is package-private; ca-04's stated edits cannot compile

**Plan locations:** `sections/core-adoption.md` §4.2 (lines ~163, 181) and step `ca-04`
(touches/outputs/acceptance); `PLAN.md` proposed-structure bullet "13 `*Test` classes into
package-mirrored dirs; `FailingPutSecretStore` stays at the test root package".

**Evidence:** `src/test/java/io/github/dp3510/infra_plane_integration_sdk/FailingPutSecretStore.java:12`
declares `class FailingPutSecretStore` (no `public`) and its ctor at `:16` is likewise
package-private. Java package-private access does not extend to subpackages: after `ca-04` moves
`InfrastructureSecretsEnvLoaderTest`, `InfrastructureSecretsLoaderTest`, and
`VaultSecretsEnvLoaderTest` into `loaders/env/secrets` and `loaders/remote/secrets`, their
`new FailingPutSecretStore(...)` calls (verified at `InfrastructureSecretsEnvLoaderTest.java:111`,
`InfrastructureSecretsLoaderTest.java:152`, `VaultSecretsEnvLoaderTest.java:174`) will not
compile. §4.2's stated per-file edits ("package declaration → mirrored package; add explicit
imports") are insufficient — an import cannot fix package-private access.

**Required correction:** amend §4.2 and the `ca-04` step to state explicitly that
`FailingPutSecretStore`'s class declaration **and constructor** are widened to `public` (matching
core's `public final class TestSupport` convention at
`core/core/src/test/java/io/github/dp3510/core/TestSupport.java:18`), in addition to the import
updates. `getDelegate()` (`:22`) is unused by the three tests — widening it is optional.

### F3 — LOW: `ca-06` acceptance overstates the SDK's direct sender call sites

**Plan locations:** `PLAN.md` ca-06 acceptance (~line 346) and `sections/core-adoption.md` ca-06
acceptance (~line 307): grep "shows only the explicit-client ctor at the two known call sites".

**Evidence:** `grep -rn "new NetworkRequestSenderModule" src/main` returns exactly **one** hit —
`tools/infra_plane/main/InfraPlaneAdapter.java:140` (`new NetworkRequestSenderModule(client)` inside
`executeWithFallback`). `InfrastructureSecretsLoader.java:106-110` does not construct a sender; it
calls `VaultServerAdapterModule.fetchSecrets(client, ...)`, and the sender is constructed inside
core at `core/.../tools/adapters/VaultServerAdapterModule.java:83` with the same explicit-client
ctor. The plan's §2.2 prose is accurate ("same pattern via `VaultServerAdapterModule`"), but the
acceptance wording implies two literal call sites.

**Required correction:** reword the acceptance to "one direct SDK call site
(`InfraPlaneAdapter.sendRequest`); the vault path delegates to core's
`VaultServerAdapterModule`, which uses the same explicit-client ctor" — or change the grep
expectation to exactly one hit plus a note. Trivial, but an implementer auditing against the
literal text could mis-record the result.

### F4 — TRIVIAL: ctor arity mislabeled "15-arg"

**Plan location:** `sections/core-adoption.md` §2.1 test-updates bullet (~line 73): "the 15-arg
ctor (`ClientsModule.java:176-224`)".

**Evidence:** The ctor at `ClientsModule.java:176-224` takes **14** parameters (9 client-triple
args + `HTTP_REQUESTS_TIME_OUT_MS` + `HTTP_RESPONSE_MAX_BODY_BYTES` + 3 fallback flags), matching
the SDK test's `installClientsModule` call (`HttpClientsFallbackHandlerTest.java:61-76`, 14 args).
The line range and the substantive claim (it delegates with `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=false`
via `:216-222` → `:280-285`) are correct; only the count is wrong.

**Required correction:** change "15-arg" to "14-arg" (or drop the count). No other impact.

## Verified-accurate claims (why the rest of the plan stands)

- **ca-05 mechanism is implementable as described.** `ClientsModule.TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`
  is a `public final boolean` (`core/.../modules/ClientsModule.java:45`); the `ARE_SET` guard and
  secure-default block exist verbatim in the SDK handler
  (`tools/clients/HttpClientsFallbackHandler.java:57-67`) mirroring core's
  `NetworkSecretsLoaderModule.java:26-38` (which itself does **not** re-check OVERRIDE at use
  site — plan's claim confirmed). `ModuleManager.setTrustEveryOneHttpClient`
  (`core/.../core/ModuleManager.java:567`) is a public setter that bypasses
  `TrustEveryOneHttpClientBuilder.build()`'s double opt-in (`builders/clients/
  TrustEveryOneHttpClientBuilder.java:25-35` — refuses unless BUILD **and** OVERRIDE are true).
  SDK tests do exercise that bypass (`HttpClientsFallbackHandlerTest.java:102,118,137,157,195,
  226,241,259,273,289`). The proposed `OVERRIDE && FALLBACK_ENABLED` consult inside the existing
  `ARE_SET` block compiles against real fields and does **not** break the keep-configurable rule:
  trust-all remains reachable via the three-flag chain (`ClientsModuleBuilder.java:147` parses
  OVERRIDE from env), and programmatic consumers can install an OVERRIDE=true `ClientsModule`
  via the `:288-351` or `:353-385` ctors — both verified to accept the parameter.
- **Sender ctor/retry claims otherwise accurate.** `new NetworkRequestSenderModule(client)`
  (`NetworkRequestSenderModule.java:130-134`) leaves retry fields at `-1` → `resolveRetryPolicy()`
  (`:229-245`) reads `ClientsModule.HTTP_REQUESTS_RETRY_*` per send; body caps resolve via
  `resolveMaxResponseBodyBytes`/`resolveAggregateMaxBodyBytes` (`:185-223`); the no-arg ctor's
  `resolveClient()` (`:169-180`) uses `ModuleManager.getPreferredHttpClient()` and would indeed
  collapse the SDK's per-client fallback chain — the keep-explicit-ctor decision is correct.
  `trySend` requires a non-null `ClientsModule` (`:459-461`), consistent with SDK runtime wiring.
  Vault fetches are GET (`VaultServerAdapterModule.java:143`) → idempotent → full retry, as claimed.
- **No tokens / no `LxModuleSecInt` / no registry changes — confirmed.** `ModuleManager.addAdditionalModule`
  → `ModuleManagerModule.addModule` (`ModuleManagerModule.java:410-439`) performs only a
  fixed-root-key guard and `MODULE_STORE.exists` check — no `checkPermission`; the store is a
  NON-ROOT registry "kept UNLOCKED for the process lifetime" (`ModuleManagerModule.java:36-44`),
  and `checkPermission` gates only LOCK/UNLOCK/PROTECT/UNPROTECT (`:50-60`). SDK keys
  (`"infrastructure-module"`, `"infra-plane-adapter"`, `"infra-plane-response-parser"` —
  `L1ModuleBuilderController.java:37,40`, `L1AppStarter.java:87`) are not fixed roots
  (`ModuleManagerModule.java:85-89`). SDK `src` has zero `interfaces.security` imports.
- **`LogStatus.CORE` semantics — confirmed.** Enum added in `ProcessingResult.java` (~`:62-75`,
  `BOLD_CYAN` at `:50`); core uses it for L0 lifecycle banners (`CoreStarterModule.java:146`
  `<=== L0 CORE STARTED ===>`, `:282-283`). SDK L1 banners correctly stay `LogStatus.MESSAGE`
  (`L1AppStarter.java:61,115`) — keeping MESSAGE matches core's layer-reserved usage.
- **Package-move taxonomy — confirmed.** Core has `tools/network/` (`NetworkRequestSenderModule`,
  `NetworkRequestStage`, body-budget/reader modules) and `tools/adapters/` (`VaultServerAdapterModule`);
  there is **no** `tools/clients/` — client *construction* lives in `builders/clients/`, which the
  SDK does not replicate. `tools/adapters/infra_plane/*` and `tools/network/` are faithful role
  mappings. All importers are covered: `src/main` hits are exactly the 3 files the plan names
  (`InfrastructureSecretsLoader.java:15`, `L1AppStarter.java:20`, plus moved files);
  `src/test` hits are the 4 test classes in the move list; `expl/` hits (`consumer-maven`
  `Main.java:13`, `L1ConsumerBootstrapTest.java:17`, `l2-service-wiring.example.java:12`,
  `integration-expectations.md:56`, 3 expl READMEs) are all inside `rp-expl-fqn` touches; live-doc
  FQN hits (15 files) match `rp-docs-fqn` touches plus `HttpClientsFallbackHandler.md` correctly
  reserved to `rp-docs-trust-all`. Frozen `docs/2.0.0/**` has 8 hits — correctly exempt.
- **Repo-parity spot checks — confirmed.** SDK `ci.yml` has exactly 10 `uses:` at the cited lines
  with SHAs matching core's pins; `requireJavaVersion` `[21,22)` at SDK `pom.xml:115` vs core
  `core/pom.xml:169` `[21,)`; `vault-mtls.env.example:87` carries only the BUILD flag; core var
  pages for all 3 new pointer targets exist under
  `core/docs/reference/configuration/variables/clients/`; `docs/api/interfaces.md`,
  `expl/consumer-maven/pom.xml` (depends on `infra-plane-integration-sdk:2.0.0-beta-01-SNAPSHOT`,
  so the SDK `clean install` prelude is genuinely required) all exist.

## Open questions / unverified assumptions

- None blocking. F1's correction slightly changes the *recorded* consumer-facing behavior note but
  requires no code or dependency change — `ca-06` remains an audit-only step.
- The `interfaces.security` non-usage and `LxTokenManagerInt` non-adoption dispositions were
  verified by grep/import inspection, not by exercising a full L1 bootstrap; `ca-07`'s audit gates
  remain the right safety net.
