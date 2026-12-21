# Section: core code adoption — core `main` (current `origin/main` HEAD) behavioral deltas and SDK code-organization parity

Initiative: `core-main-resync`
Scope owner: planner for **core code adoption + SDK code/test organization** only.
Sibling track: repo parity (CI pinning, pom profiles, docs tree, `expl/`, release engineering) is owned by another planner; this section records handoffs it depends on and never touches those files.

Evidence base: `research/core-delta.md`, `research/sdk-impact-and-layout.md`, `plan/core-main-parity/sections/core-adoption.md` (prior-wave conventions), plus direct verification against
`/home/main/Projects/Repositories/own/sdks/core/core/src/main/java/io/github/dp3510/core/**` and the SDK tree on `dev` @ `f66a1a4` (clean).

Core delta in one line: version is **unchanged** (`2.0.0-beta-01-SNAPSHOT`, `core/core/pom.xml:10`), so resync = rebuild/install the new SNAPSHOT and adopt behavioral deltas; no SDK pom change is needed.

---

## 1. Baseline: core SNAPSHOT rebuild + SDK verification

### 1.1 Core rebuild (step `ca-01`)

- Resolve core `origin/main` HEAD **at execution time** — do not hard-pin a SHA (origin/main drifted from `817ba0a` to `d868a9b` during planning; both are docs-only deltas with tree ≡ dev, but the pin must not go stale again). Record the resolved SHA in `STATUS.md`.
- Verify the read-only core tree equals `origin/main` before building: `git -C /home/main/Projects/Repositories/own/sdks/core rev-parse origin/main` → record as `<RESOLVED_SHA>`; `git -C /home/main/Projects/Repositories/own/sdks/core diff --stat origin/main dev` must be empty (dev tree ≡ origin/main; orchestrator-verified for `817ba0a`, re-confirm for the resolved SHA).
- Build in place (carried-over decision D8):
  `mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests`
  This writes `target/` artifacts inside the authorized core root — accepted per D8; `git status --short` afterwards must show no tracked modifications.
- Result: `~/.m2` holds the resolved-`origin/main` SNAPSHOT (token infra, module security contract, root protection, CORE log category, network retry/idempotency-gate, trust-all double opt-in, secret-persistence hardening).

### 1.2 SDK baseline verify (step `ca-02`)

Before any SDK edit, prove the current tree compiles and tests green against the new SNAPSHOT:

```bash
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify
```

Expected: green — research found **zero compile-breaking** core API changes for every symbol the SDK references (`research/sdk-impact-and-layout.md` §2.2 conclusion; all ctor changes are overload-preserving, `research/core-delta.md` §2.5). If red, stop and escalate — that would contradict research.

---

## 2. Behavioral adoption decisions

### 2.1 `HttpClientsFallbackHandler` — consult `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` at use time — ADOPT (double opt-in)

File (final location after ca-03): `infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/tools/network/HttpClientsFallbackHandler.java` (today `tools/clients/`).

Current state (verified `:55-89`): the handler already mirrors core's `NetworkSecretsLoaderModule` (`core/.../loaders/remote/secrets/NetworkSecretsLoaderModule.java:26-60`) **verbatim** — flags honored only when `clientsModule != null && clientsModule.ARE_SET`, else secure defaults `custom=true, default=true, trustEveryOne=false`; pinned-`workingClient` fast path retained (SDK improvement over core's per-call scan).

The remaining delta is `ClientsModule.TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` (`core/.../modules/ClientsModule.java:41-45`): core's `TrustEveryOneHttpClientBuilder.build()` refuses to build the trust-all client unless BOTH `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` and `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` are true (`core/.../builders/clients/TrustEveryOneHttpClientBuilder.java:29-35`, SECURITY refusal). Core's own fallback chain does **not** re-check OVERRIDE at use time — it relies on the build-time gate.

> **AMENDMENT (user gate 2026-12-17, OQ-2 → MIRROR CORE EXACTLY):** the stricter-than-core use-site OVERRIDE check originally drafted below is **descoped**. The SDK handler mirrors core's `NetworkSecretsLoaderModule` flag block verbatim — it consults only the three `*_FALLBACK_ENABLED` flags under the `ARE_SET` guard; OVERRIDE stays a core build-time concern. The text below is retained for provenance; the landed ca-05 outcome was "audit confirms existing mirror + one flag-matrix test". Downstream docs steps describe core's actual semantics (OVERRIDE+BUILD build-time double opt-in, then `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` use-site selection).

**Original draft (SUPERSEDED — do not implement):**
**Why the SDK must go one step further:** SDK tests and programmatic consumers can install a trust-all client object directly via `ModuleManager.setTrustEveryOneHttpClient(...)` (public setter; used throughout `HttpClientsFallbackHandlerTest.java:102-289`), bypassing `TrustEveryOneHttpClientBuilder` entirely. Under the current code, `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true` alone would then offer an insecure client that core's double opt-in was designed to prevent.

**Decision:** extend the existing `ARE_SET`-guarded block so the trust-all candidate requires **both** flags:

```java
boolean trustEveryOneFallbackEnabled = false;

if (clientsModule != null && clientsModule.ARE_SET) {
    customFallbackEnabled = clientsModule.CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED;
    defaultFallbackEnabled = clientsModule.DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED;
    // SEC-001 double opt-in at the use site: the build-time OVERRIDE guard in
    // TrustEveryOneHttpClientBuilder is bypassed by programmatic
    // ModuleManager.setTrustEveryOneHttpClient installs, so the fallback
    // candidate additionally requires the override flag itself
    trustEveryOneFallbackEnabled =
        clientsModule.TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE
        && clientsModule.TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED;
}
```

- Trust-all remains fully available as opt-in (user override rule satisfied — nothing is removed): env `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true` + `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true` + `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true`.
- `custom`/`default` flag handling, dedup checks, pinned-client logic, and the `LogStatus.SECURITY` notice on trust-all use (`:110-111`) are unchanged.
- Non-`ARE_SET`/null `ClientsModule` → secure defaults → trust-all still off. No new env vars; all three flags are core-owned `ClientsModule` fields the SDK already reads.
- This is a deliberate **stricter-than-core-at-use-site** choice, recorded here as the plan's resolution of the assignment's "consult override flag before offering trust-all fallback" directive; it mirrors core's *semantics* (double opt-in) rather than core's *mechanism* (build-time only), which is the faithful adoption for a library whose consumers can inject clients directly.

**Test updates** (`HttpClientsFallbackHandlerTest.java`, final location `tools/network/` after ca-04):

- Existing tests install `new ClientsModule(...)` via the **14-arg** ctor (`ClientsModule.java:176-224`; used by the `installClientsModule` helper at `HttpClientsFallbackHandlerTest.java:57-76`), which delegates with `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=false` — under the new gate every trust-all-dependent test would fail. Fix: install a `ClientsModule` with OVERRIDE=`true` via the retained overload at `ClientsModule.java:288-351` (21 args: the helper's 14 args + `HTTP_REQUESTS_RETRY_DELAY_MS`, `..._BACKOFF_BASE_MS`, `..._BACKOFF_MAX_MS`, `..._JITTER_MS`, `Set<String> HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES`, `HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES`, `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`) or the full 23-arg ctor at `:353-385`. Concretely: extend the existing `installClientsModule` helper's argument vector — keep its first 14 arguments unchanged, then append `0, 0, 0, 0, null, ClientsModule.DEFAULT_HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES, true` (the `null` stage set is normalized to `Collections.emptySet()` by the ctor at `:410-411`; all non-no-arg ctors set `ARE_SET=true`). Preserve all original assertions (prior-wave rule: no weakening).
- New cases: (a) `OVERRIDE=false` + `FALLBACK_ENABLED=true` → trust-all skipped; (b) `OVERRIDE=true` + `FALLBACK_ENABLED=false` → skipped; (c) both true → used + SECURITY notice; (d) null/non-`ARE_SET` module → secure defaults (partially covered already at `:286`).

### 2.2 `NetworkRequestSenderModule` usage — KEEP explicit-client ctor; inherit retry policy from `ClientsModule` env — NO new knobs

Verified call sites:

- `InfraPlaneAdapter.sendRequest` (`tools/adapters/infra_plane/InfraPlaneAdapter.java:137-142` post-move): `clientsFallbackHandler.executeWithFallback(client -> new NetworkRequestSenderModule(client).trySend(request, bodyHandler))`.
- `InfrastructureSecretsLoader` (`loaders/remote/secrets/InfrastructureSecretsLoader.java:99-110`): same pattern via `VaultServerAdapterModule.fetchSecrets` inside `executeWithFallback`.

**Decision — do NOT switch to the no-arg ctor / `getPreferredHttpClient()`:** the SDK's entire HTTP resilience model is *per-client fallback* — each candidate client gets its own send attempt. The no-arg ctor resolves ONE preferred client at send time (`NetworkRequestSenderModule.java:169-180`), which would collapse the fallback chain into a single-client send and silently disable `HttpClientsFallbackHandler`. The explicit-client ctor is the correct adoption shape.

**Retry policy inheritance:** the explicit ctor leaves all retry fields at `-1` → `resolveRetryPolicy()` (`NetworkRequestSenderModule.java:229-245`) reads `ClientsModule.HTTP_REQUESTS_RETRY_*` env values per send, and `resolveMaxResponseBodyBytes`/`resolveAggregateMaxBodyBytes` apply the body caps. The SDK therefore inherits exponential backoff, stage allowlist, jitter, and body caps **for free** — no SDK parsing of the new env vars (they are core-owned, parsed by `ClientsModuleBuilder`).

**Non-idempotent retry decision (recorded, docs handoff):** SDK request builders emit `POST` (`place`, `placeMany` → `BaseRequestsBuilder.java:93,132`), `PUT` (`replace`, `replaceMany` → `:95,147`), and `GET` reads. Core's `isIdempotentMethod` (`NetworkRequestSenderModule.java:319-331`) treats **PUT as idempotent** — only POST (and other non-listed methods) collapse to `maxAttempts=1` under the new gate (`:349-388`) unless `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS=true`. So the precise behavioral delta is: **SDK POST calls (`place`/`placeMany`) lose the historical 5-attempt retry by default**; PUT/GET/DELETE/HEAD keep full retry. This is core's intended safe default (a retried POST can duplicate a server-side effect); the SDK does **not** re-enable it and does **not** expose retry knobs of its own — consumers opt in via the core env var. Vault secret fetches go through `VaultServerAdapterModule` (GET semantics) and keep full retry. **Handoff to repo-parity/docs track:** `docs/reference/` and `SECURITY.md`/`docs/operations/known-issues.md` must document `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS` — and any pointer page/CHANGELOG entry must state the single-attempt collapse applies to **POST only** (PUT stays idempotent) — plus the trust-all double opt-in (existing docs are stale — `research/core-delta.md` §2.7).

### 2.3 `LogStatus.CORE` / core-events channel — KEEP `LogStatus.MESSAGE` for L1 banners — NO code change

Core added `LogStatus.CORE` (bold cyan `[CORE]`) for **core-layer** milestones and lifecycle boundaries (`ProcessingResult.java:50,61-75`; used by `ShutdownControllerModule`, `CoreStarterModule` `<=== L0 CORE STARTED ===>`), plus the `LogEventCategory.CORE` channel and `*_CORE_EVENT_OUT_PUT`/`core-events.log` toggles.

SDK evidence: L1 banners use `LogStatus.MESSAGE` (`main/L1AppStarter.java:61,115`) — these are **L1-layer** milestones, not core lifecycle events. Prior parity decision already resolved this: `CORE` is core-reserved; SDK keeps `MESSAGE`. The new `CORE` enum constant and category channel are purely additive — nothing the SDK emits is misclassified, and SDK never configures file sinks (consumers get `core-events.log` automatically through `CoreStarterModule`).

**Decision:** no code change. Verification-only (step `ca-07`): confirm no SDK code emits `LogStatus.CORE` and that `L1AppStarterTest` still asserts the MESSAGE banners.

### 2.4 Module security contract (`LxModuleSecInt`, token infra, root protection) — NON-ADOPTION, documented

Core's new contract: protected objects implement `LxModuleSecInt`; the root registry `core-root` is locked after bootstrap; only `RegistryBootstrapModule.issueRootUnlockToken()` mints UNLOCK/WRITE privilege, gated by `ROOT_PROTECTION_MODE` (`STRICT_PROTECTION` default).

SDK reality (verified): the SDK registers its objects via `ModuleManager.addAdditionalModule("infrastructure-module"|"infra-plane-adapter"|"infra-plane-response-parser", ...)` and `L1ModuleBuilderController` — **functional module registration never passes `checkPermission`** (`research/core-delta.md` §2.3). The SDK never mutates the core-root registry, never stores modules in `LxRegistryInt` stores, and its L1 registration lands after core bootstrap in non-root/open paths. Defaults are open (`OpenSecurityPolicyModule` = permit-all).

**Decision:** minimal faithful adoption = **document non-adoption**. No `LxModuleSecInt` implementation, no custom `LxTokenTypeInt`, no root tokens — there is no SDK object whose protection would be meaningful today, and inventing token requirements for SDK module registration is explicitly forbidden by the assignment ("core leaves it open"). Revisit only if a future SDK component becomes a registry-stored protected module.

### 2.5 `TokenManagerInt` vs `secretManager` — KEEP `LxSecretStoreInt`; token manager is NON-GOAL

SDK secret flow (verified): `ModuleManager.getSecretManager()` → `LxSecretStoreInt`; `put(name, char[])`/`exist`/`remove` in `InfrastructureSecretsLoader.java:56,61,66,91,96,128-129` and env loaders; `FailingPutSecretStore` test helper; vault coords removed post-load (matches core's hardened `NetworkSecretsLoaderModule` pattern). `ModuleManager.getTokenManager()` is a first-class seeded service, but the SDK **issues no tokens and authenticates nothing itself** — infra-plane auth uses `APP_AUTH_CLEAR_KEY`/`APP_ACCESS_TOKEN` secrets, not core tokens.

**Decision:** non-goal. `LxSecretStoreInt` is the correct core abstraction for what the SDK does; adopting `TokenManagerInt` would add surface without a consumer (same rationale as prior-wave §2.7 deferrals). Recorded so the disposition is explicit, not forgotten.

### 2.6 Other deltas — inherited, no SDK surface

| Core delta | Disposition |
|---|---|
| `RegistryUnlockToken` → `LxTokenInt`/`RegistryUnlockTokenTypeModule` | SDK has zero references (grep-verified) — nothing to do |
| `DebuggingModule`/`FileLoggingModule` new fields + compat ctors | SDK never constructs them — inherited |
| `ROOT_PROTECTION_MODE`/`ROOT_PROTECTION_MAX_ACTIVE_TOKENS` env vars | Core-owned, parsed by core builders — inherited; consumers get defaults |
| Execution partial-dispatch fix, async file sink, OOM shed guards, `ProcessingResult`→LogEvent rewiring | Core internals behind unchanged APIs — inherited |
| `ModuleManager.resetForTests()`, `getTokenManager()`, `registerConsumerRegistryStore` | resetForTests already adopted last wave; others unused — see §2.4/§2.5 |

### 2.7 Risks and open questions

- **`TokenManagerModule` TOKEN_STORE self-registration vs `resetForTests()` (carried from `research/core-delta.md` §4):** `TokenManagerModule` lazily self-registers its token store via `registerConsumerRegistryStore`; it is unverified whether `ModuleManager.resetForTests()` (adopted last wave, used across the SDK test suite) interacts badly with that lazy registration — e.g. a token store registered in one test leaking or being cleared inconsistently in the next. Bounded verification hook: ca-09 acceptance runs `clean verify` **twice consecutively** to smoke out ordering flakes. If a flake appears, the fix is test-side (explicit re-seed in `@BeforeEach`) — escalate rather than patch core.
- **Core `origin/main` drift:** the target SHA is resolved at ca-01 execution time (§1.1); all core line references in this section were verified against the `817ba0a`/`d868a9b` tree (docs-only delta between them), so they remain valid unless a future docs commit lands mid-execution.
- **`tools/adapters/infra_plane/` nesting** diverges from core's flat `tools/adapters/` — deliberate (domain grouping), flagged for reviewer sign-off in §4.1.

---

## 3. Explicit non-goals

- **No removal or weakening of trust-all HTTP client** — it stays available via the three-flag opt-in (§2.1); the OVERRIDE consult *adds* a required opt-in, matching core's SEC-001 posture, per the user override rule.
- **No `interfaces/`/`spi/` package skeleton** — SDK has exactly one SPI (`HttpClientsFallbackHandler.ClientOperationInt`, nested, single-purpose). Creating a package for one nested functional interface is skeleton-building; it stays nested (recorded decision).
- **No `configs/` package** — `InfrastructureModule`/`EndPointModule` already fill the config-module role; core's `modules/`+`builders/env/modules/` layout is already mirrored.
- **No core-root token usage, no `LxModuleSecInt` on SDK modules, no `TokenManagerInt` adoption** (§2.4/§2.5).
- **No SDK retry-knob surface** — retry/backoff/jitter/stage-allowlist/body-cap env vars remain core-owned `ClientsModule` fields; SDK inherits via `resolveRetryPolicy`.
- **No version bump** — core stays `2.0.0-beta-01-SNAPSHOT`; resync is SNAPSHOT replacement only.
- **No JMH/jcstress/PIT/japicmp/fault-harness scaffolding** — deferred matching prior parity decisions (§4.4); the SDK's unit suite has no concurrency/benchmark surface that would justify them today. Revisit when the suite grows slow/concurrency/integration tiers in practice.
- **No docs/pom/CI/expl edits in this track** — handoffs listed in §5.

---

## 4. Code-organization parity ("as repo and as code")

Core taxonomy applied to SDK (`research/sdk-impact-and-layout.md` §2.3): role-first `tools/` subpackages (`adapters`, `network`), package-mirrored test tree, root-level test helpers.

### 4.1 Main-source package moves (step `ca-03`)

| From | To | Rationale |
|---|---|---|
| `tools/infra_plane/main/InfraPlaneAdapter.java` | `tools/adapters/infra_plane/InfraPlaneAdapter.java` | External-service adapter → core `tools/adapters/` role; `infra_plane/` keeps the domain grouping, `main/` level dropped (it held exactly one class). **Reviewer note:** core's `tools/adapters/` is flat (`VaultServerAdapterModule` sits directly in it); the `infra_plane/` subpackage is kept deliberately — it mirrors the SDK's existing domain grouping and avoids colliding with future non-infra-plane adapters. Flagged for reviewer sign-off; flattening to `tools/adapters/InfraPlaneAdapter` + sibling packages is the fallback if rejected. |
| `tools/infra_plane/request_builders/` (5 files: `BaseRequestsBuilder`, `AnyDataRequestsBuilder`, `AdditionlRequestsBuilder`, `OwnedEntitesRequestsBuilder`, `RequestBodyValidator`) | `tools/adapters/infra_plane/request_builders/` | Same domain subtree, moved with the adapter |
| `tools/infra_plane/recovery/DocumentsRecover.java` | `tools/adapters/infra_plane/recovery/` | Same domain subtree |
| `tools/clients/HttpClientsFallbackHandler.java` | `tools/network/HttpClientsFallbackHandler.java` | Send-path resilience sibling of core's `tools/network/NetworkRequestSenderModule`; `tools/clients` has no core analog (core puts client *construction* in `builders/clients/`, which the SDK does not do) |
| `tools/response_handlers/ResponseHandler.java` | **stays** | SDK-domain response parsing with no core analog conflict; also registered as `"infra-plane-response-parser"` additional module — moving it adds churn without taxonomy gain. Recorded decision. |

**Import/package-decl updates required (verified by grep):**

- `InfraPlaneAdapter.java`: package decl; wildcard import `tools.infra_plane.request_builders.*` → `tools.adapters.infra_plane.request_builders.*`; `tools.infra_plane.recovery.DocumentsRecover` → `tools.adapters.infra_plane.recovery.DocumentsRecover`; `tools.clients.HttpClientsFallbackHandler` → `tools.network.HttpClientsFallbackHandler`.
- `InfrastructureSecretsLoader.java:15`: `tools.clients.HttpClientsFallbackHandler` → `tools.network.HttpClientsFallbackHandler`.
- `L1AppStarter.java:20`: `tools.infra_plane.main.InfraPlaneAdapter` → `tools.adapters.infra_plane.InfraPlaneAdapter`.
- The 5 `request_builders` files + `DocumentsRecover.java` + `HttpClientsFallbackHandler.java`: package decl only (their `modules.*`/`core.*` imports unchanged; verified no own-package cross-imports except via the adapter).
- `L1ModuleBuilderController.java` needs **no** change — it references `ResponseHandler` (unmoved) and the `"infra-plane-adapter"` key as a string.
- Post-move grep gate **scoped to `src/main`** (test sources legitimately still reference the old FQNs until ca-04): `grep -rn "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src/main` → empty; `grep -rn "infra_plane\.main" infra-plane-integration-sdk/src/main` → empty. The repo-wide gate (`src` hard-clean; `expl`/`docs` hits enumerated as `rp-expl-fqn`/docs handoffs) runs at ca-04.

### 4.2 Test tree mirroring (step `ca-04`)

Core mirrors the main package tree under `src/test` and keeps shared fakes/helpers at the **test root package** (`TestSupport.java`, `RecordingTerminalProgress*.java` — `core/core/src/test/java/io/github/dp3510/core/`).

Move all 13 `*Test` classes into package-mirrored directories; **`FailingPutSecretStore` stays at the test root package** `io.github.dp3510.infra_plane_integration_sdk` (it is the `TestSupport` analog, shared by three loader tests in two packages):

| Test file | New location |
|---|---|
| `L1AppStarterTest.java` | `main/` |
| `L1CommandSetterTest.java` | `setters/` |
| `L1ModuleBuilderControllerTest.java` | `builders/` |
| `InfrastructureModuleBuilderTest.java` | `builders/env/modules/` |
| `L1DataLoadControllerTest.java` | `loaders/` |
| `InfrastructureSecretsEnvLoaderTest.java` | `loaders/env/secrets/` |
| `VaultSecretsEnvLoaderTest.java` | `loaders/env/secrets/` |
| `InfrastructureSecretsLoaderTest.java` | `loaders/remote/secrets/` |
| `HttpClientsFallbackHandlerTest.java` | `tools/network/` |
| `RequestsBuilderContractTest.java` | `tools/adapters/infra_plane/request_builders/` |
| `RequestBodyValidatorTest.java` | `tools/adapters/infra_plane/request_builders/` |
| `DocumentsRecoverTest.java` | `tools/adapters/infra_plane/recovery/` |
| `ResponseHandlerTest.java` | `tools/response_handlers/` |

Per-file edits: package declaration → mirrored package; add explicit imports for any class previously resolved via the shared root package — concretely `FailingPutSecretStore` (used at `InfrastructureSecretsEnvLoaderTest.java:111`, `InfrastructureSecretsLoaderTest.java:152`, `VaultSecretsEnvLoaderTest.java:174`) and any same-package test helpers. Imports of main classes already exist and stay valid; same-package imports that become redundant may be dropped (implementer keeps `-Xlint:all -Werror` clean — no unused imports).

**`FailingPutSecretStore` visibility fix (required by the move):** the class and its constructor are currently package-private (`class FailingPutSecretStore`, `FailingPutSecretStore(...)` — verified `FailingPutSecretStore.java:12,16`), which worked only because all consumers shared the root test package. Once the three loader tests move into `loaders/env/secrets/` and `loaders/remote/secrets/` subpackages, the stub must be `public` — widen **both the class declaration and the constructor** to `public` (matching core's public `TestSupport`/`Recording*` helper convention). `getDelegate()` is unused by tests and may stay package-private; the `@Override` methods are already `public`.

**Ordering:** `ca-04` depends on `ca-03` — test paths mirror the *new* main packages, so the moves must land in that order. Main+test moves are mutually dependent for compilation (test sources reference moved main classes) → they are executed as two sequential steps but published as ONE commit (§6), same rule as the prior wave's import migration.

### 4.3 Test parity conventions adopted

- **Colocated `*Test` per class**: already the SDK convention; `ca-08` audits coverage (§4.4).
- **JUnit tag tiers**: pom already has `slow/concurrency/integration/all-tests` profiles (`pom.xml:295-323`, added in the parity wave). All current tests are fast unit tests — **no `@Tag` usage added**; tiers stay opt-in infrastructure, matching core where tags mark genuinely slow/concurrency/integration tests.
- **`fault/` harness, jcstress, JMH, PIT, japicmp**: deferred (§3) — no SDK concurrency/benchmark/mutation surface exists at this scale; recorded explicitly per assignment.

### 4.4 Coverage audit (step `ca-08`) — bounded candidate list

Pre-enumerated audit of all 24 main classes (post-move paths). **Already covered (13 tests exist):** `L1AppStarter`, `L1CommandSetter`, `L1ModuleBuilderController`, `InfrastructureModuleBuilder`, `L1DataLoadController`, `InfrastructureSecretsEnvLoader`, `VaultSecretsEnvLoader`, `InfrastructureSecretsLoader`, `HttpClientsFallbackHandler`, `BaseRequestsBuilder`+`AnyDataRequestsBuilder`+`AdditionlRequestsBuilder`+`OwnedEntitesRequestsBuilder`+`RequestBodyValidator` (via `RequestsBuilderContractTest`/`RequestBodyValidatorTest`), `DocumentsRecover`, `ResponseHandler`.

**Planned new tests (cap: 4 files):**

| Class | Test | Scope |
|---|---|---|
| `commands/main/L1HelpCommand` | `commands/main/L1HelpCommandTest` | `fetchCommandText()` contains `"INFRA-PLANE-INTEGRATION-SDK commands"`, `"[$ infra-stats]"`, `"[$ ld-infr-sec]"`, and not `"allsec-stats"` |
| `modules/EndPointModule` | `modules/EndPointModuleTest` | field defaults + getters/setters contract |
| `modules/InfrastructureModule` | `modules/InfrastructureModuleTest` | field defaults + getters/setters contract (env parsing already covered via `InfrastructureModuleBuilderTest` — do not duplicate) |
| `commands/modules_secrets_management/LoadInfrastructureSecretsCommand` | `commands/modules_secrets_management/LoadInfrastructureSecretsCommandTest` | `processing()` delegates to `L1DataLoadController` / null-guard path only — thin, keep minimal |

**Recorded exemptions (no test, rationale in `STATUS.md`):**

- `loaders/env/secrets/BaseSecretsEnvLoader` — abstract-ish base; behavior covered through `InfrastructureSecretsEnvLoaderTest`/`VaultSecretsEnvLoaderTest`.
- `commands/status/InfrastructureStatusCommand`, `commands/status/L1AllCommandStatus` — thin delegates to core status commands; covered indirectly by `L1CommandSetterTest` registration assertions.
- `tools/adapters/infra_plane/InfraPlaneAdapter` — requires full `ModuleManager` bootstrap (modules + secret store + `IS_CONNECTED_TO_INFRASTRUCTURE`); send path covered by `RequestsBuilderContractTest` + `InfrastructureSecretsLoaderTest` + `HttpClientsFallbackHandlerTest`. Exempt unless ca-06 surfaces a trivially testable seam.

If the audit finds the cap too small for a real contract, the implementer splits the remainder into a follow-up step rather than growing ca-08 unboundedly.

---

## 5. Handoffs to the repo-parity track (not owned here)

- `SECURITY.md:24-26`, `docs/operations/known-issues.md:90-93`, `docs/api/components/HttpClientsFallbackHandler.md`: stale re `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` — must document the `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` double opt-in + `*_FALLBACK_ENABLED` flags (the handler's package changes to `tools/network/` — doc page path/name should follow).
- `docs/reference/configuration/variables/`: new core vars `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`, `HTTP_REQUESTS_RETRY_*`, `HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES`, `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`, `HTTP_BODY_READER_POOL_SIZE`, `HTTP_RESPONSE_*_MAX_BODY_BYTES`, `ROOT_PROTECTION_*`, `*_CORE_EVENT_OUT_PUT`, `DEBUGGING_MODULE_CORE_*` — core-owned, document as pointers per prior parity convention.
- `docs/api/components/`: package moves change FQNs (`tools.adapters.infra_plane.*`, `tools.network.HttpClientsFallbackHandler`).
- `expl/` env templates: trust-all/vault-mtls examples may reference the override flag. Any `expl/` files containing old `tools.clients`/`tools.infra_plane` FQNs are the `rp-expl-fqn` handoff (owned by repo-parity; ca-04 only enumerates them into `STATUS.md`).
- Non-idempotent retry behavior note for consumers (§2.2) belongs in `docs/guides/` or operations docs.

---

## 6. Publication plan (this track's commits on `dev`)

Single push to `origin/dev` at end; no `main`. Commit split coordinated with repo-parity so `src/**` commits never interleave pom/CI/docs files.

**Execution order is load-bearing for clean commits:** pure package moves (ca-03, ca-04) run BEFORE the behavior change (ca-05) and coverage additions (ca-08), so each commit touches final paths only:

1. Commit A — package reorganization = ca-03 + ca-04 as ONE commit (mutually dependent: test paths mirror moved main packages; same rule as the prior wave's import migration). Message style: bare capitalized sentence ending with a period, e.g. `Moved infra-plane tools into core-aligned packages.` (repo convention — no `refactor:`/`feat:`/`test:` prefixes).
2. Commit B — `HttpClientsFallbackHandlerTest` flag-matrix addition only (ca-05, amended: no production change — handler already mirrors core). E.g. `Completed trust-all fallback flag-matrix coverage.` If ca-05 had produced a production change it would ride here in final `tools/network/` location.
3. Commit C — coverage-parity additions if any (ca-08); the exemptions record is STATUS-only (not committed). E.g. `Added colocated tests for uncovered SDK classes.`
4. ca-01/ca-02/ca-06/ca-07/ca-09 produce no commits (env prep, verification, audits).

Boundary: this track touches **only** `infra-plane-integration-sdk/src/**` (+ `STATUS.md`/plan artifacts under `plan/`, which are gitignored per carried-over D2). Repo-parity commits own pom/CI/docs/expl/root files on their own schedule; the docs handoffs in §5 must land before or with the final push so no commit references stale paths.

---

## 7. Step decomposition (this track)

Step ids follow execution order. Same-wave steps run sequentially in the shared working tree.

### Step ca-01 — Rebuild and install core `origin/main` SNAPSHOT
- id: ca-01
- stage: expl
- title: Verify core tree == origin/main and `mvn install` the current `origin/main` SNAPSHOT
- goal: `~/.m2` holds the new core SNAPSHOT so SDK builds test the real target API.
- depends_on: []
- touches: [`~/.m2` artifact; `target/` output inside `/home/main/Projects/Repositories/own/sdks/core/core/` only — no source edits]
- inputs: [`research/core-delta.md` §2.1`, carried-over decision D8, orchestrator tree-equality verification]
- outputs: [installed `core-2.0.0-beta-01-SNAPSHOT.jar` in `~/.m2`; resolved SHA recorded in `STATUS.md`]
- acceptance:
  - `git -C /home/main/Projects/Repositories/own/sdks/core rev-parse origin/main` is executed at run time and its output recorded in `STATUS.md` (no hard-coded SHA — origin/main drifted `817ba0a`→`d868a9b` during planning).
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
- inputs: [`research/sdk-impact-and-layout.md` §2.2`, `infra-plane-integration-sdk/pom.xml`]
- outputs: [verification evidence logged in `STATUS.md`]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` exits 0 from repo root `/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk`.
- size: one verification gate

### Step ca-03 — Reorganize main-source packages to core taxonomy
- id: ca-03
- stage: implementation
- title: Move `tools/infra_plane/*` → `tools/adapters/infra_plane/*` and `tools/clients/*` → `tools/network/*`
- goal: SDK `tools/` layout mirrors core role taxonomy (§4.1) with all imports/package decls updated.
- depends_on: [ca-02]
- touches: [`infra-plane-integration-sdk/src/main/java/**` — the 8 moved files + `InfraPlaneAdapter.java`, `InfrastructureSecretsLoader.java`, `L1AppStarter.java` import edits only]
- inputs: [`sections/core-adoption.md` §4.1`, `research/sdk-impact-and-layout.md` §2.3`, DP-3510 style skill]
- outputs: [moved files under `tools/adapters/infra_plane/{,request_builders,recovery}` and `tools/network/`; updated imports]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml compile` exits 0.
  - `grep -rn "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src/main` prints nothing (scoped to `src/main` — `src/test` legitimately still references old FQNs until ca-04).
  - `git status --short` shows only the expected moves/edits under `src/main`.
- size: one mechanical reorganization (single mapping table)

### Step ca-04 — Mirror test tree to package layout
- id: ca-04
- stage: tests
- title: Move 13 `*Test` classes into package-mirrored dirs; keep `FailingPutSecretStore` at test root
- goal: Test tree mirrors main packages per core convention (§4.2).
- depends_on: [ca-03]
- touches: [`infra-plane-integration-sdk/src/test/java/**` — all 14 files]
- inputs: [`sections/core-adoption.md` §4.2`, core test-tree convention (`core/core/src/test/java/io/github/dp3510/core/`)]
- outputs: [13 relocated test classes with updated package decls/imports; `FailingPutSecretStore` unchanged at root except class+ctor widened to `public`]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` exits 0 — all tests green, none lost (test count unchanged: 13 `*Test` classes).
  - `FailingPutSecretStore.java` declares `public class FailingPutSecretStore` and a `public` constructor.
  - `find infra-plane-integration-sdk/src/test -name '*.java' | wc -l` still prints 14.
  - Repo-wide stale-FQN gate scoped to `src` only: `grep -rn "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src` prints nothing (covers `src/main` + `src/test`). `expl/` and `docs/` hits are NOT this step's gate — enumerate any found and record them in `STATUS.md` as `rp-expl-fqn`/docs handoff items for the repo-parity track, which owns those files and may legitimately still carry old FQNs until its steps land; this track must not edit them.
- size: one mechanical reorganization

### Step ca-05 — Trust-all fallback mirror audit (AMENDED: mirror core exactly)
- id: ca-05
- stage: implementation
- title: Audit `HttpClientsFallbackHandler` against core's fallback flag block; align tests to mirror-core semantics
- goal: SDK fallback mirrors core's `NetworkSecretsLoaderModule` use-site semantics exactly — `*_FALLBACK_ENABLED` flags under `ARE_SET` guard only; OVERRIDE remains a core build-time concern (user gate OQ-2, 2026-12-17). Trust-all remains opt-in/configurable — nothing removed.
- depends_on: [ca-04] — serializes after the test move so `HttpClientsFallbackHandlerTest` is edited once in its final `tools/network/` location (avoids a touches conflict).
- touches: [`infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/tools/network/HttpClientsFallbackHandler.java` (audit-only unless divergence found), `infra-plane-integration-sdk/src/test/java/io/github/dp3510/infra_plane_integration_sdk/tools/network/HttpClientsFallbackHandlerTest.java`]
- inputs: [`sections/core-adoption.md` §2.1 (AMENDMENT banner is authoritative)`, `core/.../loaders/remote/secrets/NetworkSecretsLoaderModule.java:26-60`, `core/.../builders/clients/TrustEveryOneHttpClientBuilder.java:29-35`]
- outputs: [audit conclusion in STATUS.md; flag-matrix test coverage; minimal or zero production diff]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` exits 0.
  - Handler consults only `*_FALLBACK_ENABLED` flags under the `ARE_SET` guard — identical to core's loader block (verified by reviewer diff).
  - Flag-matrix coverage includes per-client flag-off cells and secure defaults; no OVERRIDE assertions in SDK code.
- size: one class audit + its test

### Step ca-06 — Network sender adoption audit (retry/idempotency decision record)
- id: ca-06
- stage: tests
- title: Verify `NetworkRequestSenderModule(client)` inherits core retry policy; record non-idempotent decision
- goal: Confirm no SDK change is needed for retry/backoff/body-cap inheritance and record the POST-only single-attempt decision (§2.2 — PUT is idempotent per `isIdempotentMethod`) in `STATUS.md`.
- depends_on: [ca-05]
- touches: [none expected — verification; `STATUS.md` notes only]
- inputs: [`sections/core-adoption.md` §2.2`, `core/.../tools/network/NetworkRequestSenderModule.java:169-245,319-331,349-388`, `InfraPlaneAdapter.java:137-142`, `InfrastructureSecretsLoader.java:99-110`, `BaseRequestsBuilder.java:85-95,132,147`]
- outputs: [audit note in `STATUS.md`; docs handoff confirmed for repo-parity track; optional method-assertion test additions to `RequestsBuilderContractTest`]
- acceptance:
  - `grep -rn "new NetworkRequestSenderModule" infra-plane-integration-sdk/src/main` shows exactly ONE direct construction — `InfraPlaneAdapter.sendRequest` (`InfraPlaneAdapter.java:140`); `InfrastructureSecretsLoader`'s Vault fetch constructs the sender **inside** `VaultServerAdapterModule.fetchSecrets` (core-owned, unchanged).
  - Behavioral assertion (small, feasible): extend `RequestsBuilderContractTest` (or the builder tests) to assert `place`/`placeMany` build `POST` requests and `replace`/`replaceMany` build `PUT` requests via `request.method()` — this pins which SDK calls are non-idempotent (POST → single attempt) vs idempotent (PUT → full retry). If the existing contract test already asserts methods, cite it instead of duplicating.
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` exits 0.
  - `STATUS.md` records: explicit-client ctor retained (fallback chain requires it); only SDK **POST** calls (`place`/`placeMany`) get `maxAttempts=1` under core default — PUT is idempotent and keeps full retry; consumers opt in via `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`.
- size: one audit concern

### Step ca-07 — Security/logging/token adoption audit
- id: ca-07
- stage: tests
- title: Verify non-adoption dispositions for `LogStatus.CORE`, `LxModuleSecInt`, `TokenManagerInt`, registry tokens
- goal: Confirm §2.3-§2.5 dispositions against real code and record them; catch any missed SDK surface.
- depends_on: [ca-06]
- touches: [none expected — verification; `STATUS.md` notes only]
- inputs: [`sections/core-adoption.md` §2.3-§2.6`, `core/.../interfaces/security/`, `core/.../security/`, `core/.../tools/debugging/ProcessingResult.java`]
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
- goal: Every public top-level main class has a colocated package-mirrored `*Test` or a recorded exemption, bounded to the pre-enumerated §4.4 candidate list (≤4 new test files).
- depends_on: [ca-04, ca-05]
- touches: [`infra-plane-integration-sdk/src/test/java/**` — new test files only, in mirrored packages]
- inputs: [`sections/core-adoption.md` §4.4`, existing 13 test classes, core test conventions]
- outputs: [new colocated tests and/or recorded exemptions in `STATUS.md`]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` exits 0.
  - New tests match the §4.4 table exactly (≤4 files: `L1HelpCommandTest`, `EndPointModuleTest`, `InfrastructureModuleTest`, `LoadInfrastructureSecretsCommandTest`); every §4.4 exemption is recorded with rationale in `STATUS.md`; no public class silently untested.
- size: one bounded coverage concern

### Step ca-09 — Final verification gate
- id: ca-09
- stage: tests
- title: Full SDK verify + docs gate + expl consumer + whitespace gate
- goal: Prove the whole track green before publication.
- depends_on: [ca-07, ca-08]
- touches: [none — verification]
- inputs: [`PLAN.md` verification plan (sibling), `tools/docs/check-docs.sh`, `expl/consumer-maven/pom.xml`]
- outputs: [verification evidence in `STATUS.md`]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` exits 0 — run **twice consecutively** (bounded flake smoke for the `TokenManagerModule` TOKEN_STORE self-registration × `resetForTests()` ordering risk, §2.7).
  - `npm ci --prefix tools/docs` exits 0 (prelude — installs the docs toolchain before the gate).
  - `bash tools/docs/check-docs.sh` exits 0.
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean install -DskipTests` exits 0 (prelude — publishes the SDK SNAPSHOT locally so the consumer example resolves it; `expl/consumer-maven` has no aggregator-pom build otherwise).
  - `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify` exits 0.
  - `git diff --check` clean.
- size: one gate

**Wave map:** W0: ca-01 → W1: ca-02 → W2: ca-03 → W3: ca-04 → W4: ca-05 → W5: ca-06 → W6: ca-07, ca-08 (sequential, disjoint touches) → W7: ca-09. Same-wave steps run sequentially in the shared tree.
