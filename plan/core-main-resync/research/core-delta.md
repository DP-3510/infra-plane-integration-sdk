# Research — core delta 8aced6a → origin/main (817ba0a)

## 1. Mandate and scope

Delta analysis of DP-3510 `core` between the previous SDK-sync baseline
(`8aced6a`, tree-equivalent to `1121ceb`) and `origin/main` HEAD
(`817ba0a`, dev→main promotion), to plan an SDK resync of
`infra-plane-integration-sdk`.

**Evidence caveat (resolved):** researcher had no shell access and read the
core `dev` working tree. Orchestrator verified `git diff origin/main dev` is
empty — dev tree ≡ origin/main tree @ `817ba0a`, so all evidence below is
valid for `origin/main`. Paths are relative to
`/home/main/Projects/Repositories/own/sdks/core/`.

## 2. Confirmed facts

### 2.1 Build / release facts

- Core version is still `2.0.0-beta-01-SNAPSHOT`; Java 21
  (`core/pom.xml:10`, `core/pom.xml:46`). `CoreVersion` reads
  `core-version.properties` from filtered resources
  (`core/src/main/java/io/github/dp3510/core/core/CoreVersion.java:21-38`)
  — no `MainConfigurations.CORE_VERSION` constant exists anymore; version
  lives only in pom + filtered resource.
- License is Apache License 2.0: `LICENSE:2`, `core/pom.xml:17-23`.
  CHANGELOG line 196 says "Relicensed from GPLv2 to the Apache License,
  Version 2.0" — but CHANGELOG line 205 also says "Repository re-licensed
  from Apache License 2.0 to the MIT License" — a contradictory stale
  line; pom+LICENSE confirm Apache 2.0 (see §4).
- Build plugins: `maven-enforcer-plugin` requiring Java `[21,)` and Maven
  `[3.8,)` (`core/pom.xml:157-178`; commit 2342a64 relaxed the Java range),
  `japicmp-maven-plugin` 0.28.0 wired at `verify` phase as **advisory**
  (`breakBuild*=false`, `core/pom.xml:296-330`), driven by
  `core/japicmp-baseline.sh` (baseline = previous commit `HEAD~1` built in
  a detached worktree; strict mode opt-in via `JAPICMP_BASELINE_REQUIRED=1`,
  `core/japicmp-baseline.sh:16-18,38-50`).
- Surefire excludes JUnit tags `slow,concurrency,integration` by default
  (`core/pom.xml:53,222-229`); opt-in profiles `slow-tests`,
  `concurrency-tests`, `integration-tests`, `all-tests`
  (`core/pom.xml:444-470`). JaCoCo 0.8.16 generates reports but has **no
  coverage thresholds** (advisory, `core/pom.xml:244-272`). JMH
  (src/jmh) and jcstress 0.16 are test-scoped opt-in profiles.
- GH Actions are pinned by SHA (commit bda30ae):
  `actions/checkout@11d5960a...`, `actions/setup-java@cf277c60...`,
  `actions/upload-artifact@ea165f8d...`, `aquasecurity/trivy-action@ed142fd...`
  (`.github/workflows/ci.yml:26,49,59,73,76,101,109,142`). CI jobs:
  `verify` (mvn clean verify on `core/pom.xml`), `docs`
  (`bash tools/docs/check-docs.sh`), `vulnerability-scan` (Trivy fs +
  optional OWASP dep-check lane). Weekly schedule runs only the
  vulnerability-scan job.
- "katex override" (869198f): `tools/docs/package.json:14` pins
  `katex: ^0.18.10` as an npm `overrides` entry (transitive dep of the
  docs toolchain, pulled by mermaid-cli/markdownlint ecosystem).

### 2.2 New public API surface

**`io.github.dp3510.core.interfaces.security` (all `@since 2.0.0-beta`):**
- `LxModuleSecInt` — the universal security contract implemented BY the
  protected object: `getSecurityId()`, `getProtectionState()`,
  `getSecurityPolicy()`, `requestLock()`, `requestUnlock(Object)`,
  `requestProtect(Object)`, `requestUnprotect(Object)`, and the single
  pre-execution gate `checkPermission(SecurityOperationKind, Object)`
  (`interfaces/security/LxModuleSecInt.java:44-132`).
- `LxSecurityPolicyInt` — pluggable decision SPI:
  `getPolicyId()`, `authorize(operation, LxModuleSecInt target, Object authorization)`
  (`interfaces/security/LxSecurityPolicyInt.java:26-50`). A `null` policy
  on a target implies `UNPROTECTED` semantics.
- `LxTokenInt` — issued token handle: `getTokenId()` (public, non-secret),
  `getTokenTypeId()`, `getOwner()`, `getState()`, `getIssuedAtMicros()`,
  `getExpiresAtMicros()`, `getScope()`, `getSecret()` — secret exposed
  only as `char[]` copies (`interfaces/security/LxTokenInt.java:19-71`).
- `LxTokenManagerInt` — issuance/validation/revocation:
  `registerTokenType`, `requireTokenType`, `issueToken(typeId, owner, scope)`,
  `revokeToken`, `revokeTokensForTarget`, `validateToken`, `getTokenState`,
  `getActiveTokenCount`, `getTokenIds`, `sweepExpiredTokens`
  (`interfaces/security/LxTokenManagerInt.java:31-183`). Lazy expiry;
  single-use consume = REVOKED; active-token limit check + insert is
  atomic under one token lock; user SPI runs outside the lock.
- `LxTokenScopeInt` — binds one `targetSecurityId` + set of
  `SecurityOperationKind`; `permits(operation, targetSecurityId)`;
  immutable snapshot at issuance (`interfaces/security/LxTokenScopeInt.java:21-45`).
- `LxTokenSecretInt` — `useSecret(TokenSecretAction)` hands out a private
  `char[]` copy zeroed in `finally` (action must not retain); `clear()`
  wipes + latches; `isCleared()` (`interfaces/security/LxTokenSecretInt.java:25-79`).
- `LxTokenTypeInt` — user-defined token types are first-class:
  `getTypeId`, `getMaxActiveTokens` (<=0 unlimited), `getSecretLengthChars`
  (<=0 → 32), `getDefaultTtlMicros` (null → no expiry), `isSingleUse`,
  `validateScope`, `authorizeUse` (runs outside the token lock, verdict
  re-verified at commit) (`interfaces/security/LxTokenTypeInt.java:23-94`).
- Enums: `ModuleProtectionState{UNPROTECTED,LOCKED,UNLOCKED}`
  (UNPROTECTED is the default — protection is strictly opt-in),
  `SecurityOperationKind{READ,WRITE,LOCK,UNLOCK,PROTECT,UNPROTECT}`,
  `SecurityTokenState{ACTIVE,REVOKED,EXPIRED}`.

**`io.github.dp3510.core.security` (implementations):**
`TokenManagerModule`, `TokenModule`, `TokenRecordModule`,
`TokenScopeModule`, `TokenSecretModule`, `OpenSecurityPolicyModule`
(default permit-all), `TokenAuthorizationPolicyModule` (validates via
`LxTokenManagerInt.validateToken`), `RootRegistrySecurityPolicyModule`,
`RegistryUnlockTokenTypeModule` (type id `"registry-unlock"`), and the
audit triple `TokenOperationEvent`/`TokenOperationKind`/
`TokenOperationEventEmitter`. Also `tools/security/Sensitive.java`
annotation.

**`tools.debugging` additions:** `LogEventCategory{ROUTINE,CORE}`
(`tools/debugging/LogEventCategory.java:28-35`), `LogEvent.getCategory()`
(`LogEvent.java:165`), `CoreOperationEvent` (structured payload: kind,
subject, detail, success, logStatus — `CoreOperationEvent.java:46-87`),
`CoreOperationEventEmitter`, `CoreOperationKind{MODULE_REGISTERED,
MODULE_REPLACED, MODULE_REMOVED, FIXED_ROOT_STORED,
LIFECYCLE_STATE_CHANGED, SHUTDOWN_STEP, ROOT_PROTECTION_DENIED}`
(`CoreOperationKind.java:24-49`). `LxLogSinkInt` gained a 4-arg `print`
overload carrying the category (CHANGELOG:168-169; default delegation
keeps old sinks compiling). `FileLogSinkModule` gained
`writeCoreEvent(...)` — dedicated channel, gated only by
`FILE_LOGGING_CORE_EVENT_OUT_PUT`, written to
`FILE_LOGGING_CORE_EVENT_FILE_NAME`, immediate flush
(`FileLogSinkModule.java:85-99,135-159`). `AsyncFileLogSinkModule`
passes category through (`AsyncFileLogSinkModule.java:164,291`).
`LogEventProcessorModule` exempts CORE events from all-channels-off
suppression (`LogEventProcessorModule.java:38`). `LogEventRouterModule`
gates CORE console output only on `DEBUGGING_MODULE_CORE_EVENT_OUT_PUT`
(`LogEventRouterModule.java:120-124,215-218`).
`ProcessingResult.LogStatus` gained a `CORE` value (bold cyan `[CORE]`
prefix) (`ProcessingResult.java:50,61-75,276`) — used for milestones
(`<=== L0 CORE STARTED ===>`) and lifecycle/shutdown boundaries, NOT as
the category (severity vs category are orthogonal).

**`modules.RootProtectionModule`** — new config module, module key
`root-protection-module`, built among BASIC modules:
`ROOT_PROTECTION_MODE` (String, `STRICT_PROTECTION` default) +
`ROOT_PROTECTION_MAX_ACTIVE_TOKENS` (int, default 8, `>=1`)
(`modules/RootProtectionModule.java:14-37`;
builder `builders/env/modules/RootProtectionModuleBuilder.java:59-79`).
`RootProtectionMode{STRICT_PROTECTION,DYNAMIC_ACCESS}` lives in
`interfaces/registry/RootProtectionMode.java:15-29`.

**`modules.ClientsModule`** — gained fields:
`TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` (SEC-001 second opt-in, default
false), `HTTP_REQUESTS_RETRY_DELAY_MS`, `..._BACKOFF_BASE_MS`,
`..._BACKOFF_MAX_MS`, `..._JITTER_MS`, `HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES`
(`Set<String>` of `NetworkRequestStage` tags),
`HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS` (default false),
`HTTP_BODY_READER_POOL_SIZE` (default 4, hard ceiling 64),
`HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES` (default 1 GiB), and statics
`DEFAULT_HTTP_RESPONSE_MAX_BODY_BYTES`,
`DEFAULT_HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES`,
`DEFAULT_HTTP_BODY_READER_POOL_SIZE`
(`modules/ClientsModule.java:9-418`). All pre-existing positional
constructors retained as overloads → source compatible.

**`modules.DebuggingModule`** — gained `CORE_OUT_PUT` and
`CORE_EVENT_OUT_PUT` (both default true); two compatibility ctor
overloads preserve old signatures (`modules/DebuggingModule.java:11-97`).

**`modules.FileLoggingModule`** — gained `FILE_LOGGING_CORE_OUT_PUT`,
`FILE_LOGGING_CORE_EVENT_OUT_PUT`, `FILE_LOGGING_CORE_EVENT_FILE_NAME`
(default `core-events.log`); compatibility ctors preserved;
`hasSameLifecycleSettings`/`hasSameSettings` now compare the new fields
(`modules/FileLoggingModule.java:13-208`).

**`RegistryModule`** — now implements `LxRegistryInt` plus a security
surface: new ctor overload `RegistryModule(id, root, LxSecurityPolicyInt)`
and 4-arg overload; `getSecurityContract()` returns an `LxModuleSecInt`
view; `checkPermission(operation, authorization)` public gate; new
`requestUnlock(LxTokenInt)` impl-only overload (no-arg `requestUnlock()`
on a ROOT registry is ALWAYS rejected); `mutateUnlocked(LxTokenInt,
RegistryMutationBatch)` — atomic unlock→batch→relock, all-or-nothing via
snapshots; `lockIfUnlocked()` atomic UNLOCKED-consume for the
manager's root-unregister TOCTOU fix (`registry/RegistryModule.java:79-385`).

**`RegistryManagerModule`** — `selectProtectionMode(RootProtectionMode)`
(impl-only, latch-once, same-mode idempotent, different-mode WARNING,
post-COMPLETED rejected), `getProtectionMode()` (on
`LxRegistryManagerInt`), `isRootTokenIssuancePermitted()` (impl-only;
IN_PROGRESS → true in both modes; COMPLETED → only DYNAMIC_ACCESS),
`createWithRootRegistry(rootRegistryId)` factory now wires the root with
`RootRegistrySecurityPolicyModule` (`registry/RegistryManagerModule.java:225-318`).
The specialized `RegistryUnlockToken` mint is REMOVED — replaced by
`ModuleManager.getTokenManager().issueToken("registry-unlock", ...)`
(`RegistryManagerModule.java:279-286` comment).

**`RegistryBootstrapModule`** (composition root,
`core/RegistryBootstrapModule.java`): `processing()` opens the bootstrap
window (creates manager + root registry `core-root`, stores under
fixed-root key `registry-manager`); `completeBootstrap()` resolves
protection mode → latches it → `requestLock()`s the root → flips phase;
`issueRootUnlockToken()` is THE only supported mint for root UNLOCK/WRITE
privilege (gated by `isRootTokenIssuancePermitted`, returns
`LogStatus.SECURITY` denial otherwise) (`:70-409`).

**`ModuleManager` (facade)** — new statics: `getRegistryManager()`,
`getModuleRegistrySecurity()` (`LxModuleSecInt` of the module-registry
store), `registerConsumerRegistryStore(LxRegistryInt)` (lazy
self-registration for consumer-owned non-root stores),
`getTokenManager()` (seeded `LxTokenManagerInt`), `resetForTests()`
(`core/ModuleManager.java:100-158,451-453`). `ModuleManagerModule`:
fixed-root keys now include `REGISTRY_MANAGER_KEY="registry-manager"`;
`FIXED_ROOT_PAIRS` table; module store is a NON-ROOT `RegistryModule`
(`MODULE_STORE_ID="core-module-registry"`); `getSecurityContract()`;
`checkPermission` gate on protection transitions only — module
add/replace/remove stay token-free; seeds `TokenManagerModule` as a
regular typed module (replaceable via `replaceModule`)
(`core/ModuleManagerModule.java:70-149,250-265,737-762`).

**`NetworkRequestSenderModule`** — now resolves preferred HttpClient per
send when constructed with no-arg ctor (tracks rebuilt clients);
retry policy: ctor fields `retryDelayMs/backoffBaseMs/backoffMaxMs/
jitterMs` (-1 = use `ClientsModule` env → 0 defaults preserving old
fixed-delay behavior), `retryableFailureStages` set; exponential backoff
`base*2^(attempt-1)` capped by max + jitter; per-send method gate —
non-idempotent methods get effective `maxAttempts=1` unless env opt-in
AND stage is provably pre-send (DNS_RESOLVE/CONNECT/TLS_HANDSHAKE);
`NetworkRequestStage` vocabulary: VALIDATION, DNS_RESOLVE, CONNECT,
TLS_HANDSHAKE, REQUEST_WRITE, RESPONSE_HEADERS, BODY_READ, TIMEOUT,
INTERRUPTED, UNKNOWN; exception echo sanitization
(`sanitizeExceptionMessage`/`sanitizeThrowableForEcho`, sensitive-header
redaction, 500-char cap); shared bounded body-reader pool
(`tools/network/NetworkRequestSenderModule.java:74-466`). Retry notices
now log at WARNING not MESSAGE (CHANGELOG:200).

**`NetworkSecretsLoaderModule`** — client fallback chain now gated by
`*_FALLBACK_ENABLED` flags from `ClientsModule` (secure defaults:
custom+default true, trust-every-one false); trust-all use emits a
SECURITY line; secrets stored via `secretManager.put(key, char[])` with
rollback on partial failure; Vault coords removed after success;
response `[/data/data]` kept method-local
(`loaders/remote/secrets/NetworkSecretsLoaderModule.java:19-199`).

**`VaultServerAdapterModule`** — `fetchSecrets` pulls Vault path/token
via `secretManager.get(key)` as `char[]`, wipes both in `finally`
(`Arrays.fill`); `buildVaultRequest` converts to String inside the
narrowest scope, never propagates throwables (secret-bearing exception
messages suppressed), `X-Vault-Token` header triggers `/***` URI-path
redaction downstream
(`tools/adapters/VaultServerAdapterModule.java:55-163`).

**`ShutdownControllerModule`** — re-entry guard (SHUTDOWN_LOCK claim +
stored result; concurrent callers get in-progress/stored result);
ordered steps: execution drain FIRST
(`EXECUTION_MODULE_SHUTDOWN_DRAIN_MS` budget via
`executionManager.requestGlobalShutdown`), then performanceMonitor.stop,
perfModule.stop, fileLoggingController.stop, then handler
(`System.exit` default, injectable via `setShutdownHandler`); WARNING
step results non-fatal; step failures emit CORE-category
`CoreOperationEvent(SHUTDOWN_STEP)`; SHUTTING_DOWN/TERMINATED marked via
`LogStatus.CORE` milestones (`lifecycle/ShutdownControllerModule.java:18-288`).

### 2.3 Module security contract mechanics

- A protected object implements `LxModuleSecInt`; its
  `checkPermission(kind, credential)` delegates to its
  `LxSecurityPolicyInt`. `OpenSecurityPolicyModule` permits everything —
  the default, so behavior is open unless a stricter policy is injected
  (ctor injection points: `RegistryModule(id, root, policy)`,
  `ModuleManagerModule(policy)`).
- "Token-gated root protection": the root registry `core-root` is created
  with `RootRegistrySecurityPolicyModule`, locked when core bootstrap
  completes, and every subsequent root mutation requires an `LxTokenInt`
  scoped to `core-root` permitting UNLOCK/WRITE — obtainable ONLY via
  `new RegistryBootstrapModule().issueRootUnlockToken()`, itself gated by
  `isRootTokenIssuancePermitted()` (post-bootstrap issuance allowed only
  under `ROOT_PROTECTION_MODE=DYNAMIC_ACCESS`).
- For an L1 consumer like the SDK: **defaults are open**. Functional
  module registration (`addModule`/`replaceModule`/`getModule`,
  `addAdditionalModule` etc.) never passes `checkPermission` — no tokens
  needed. Non-root registries keep unprivileged LOCK/UNLOCK. The SDK
  only needs tokens if it mutates the core-root registry itself (it
  doesn't — only the composition root should) or opts into protecting
  its own modules by implementing `LxModuleSecInt` and/or registering
  custom `LxTokenTypeInt`s.
- Bootstrap ordering: `RegistryBootstrapModule.processing()` runs before
  `buildBasicModules`; `completeBootstrap()` runs after all core
  registrations, before upper-layer starters register
  (`CoreStarterModule.java:95-99,160-167,269-278`). L1/L2 module
  registration after core bootstrap lands in NON-ROOT stores —
  unaffected.

### 2.4 New configuration surface (env vars)

Root protection: `ROOT_PROTECTION_MODE` (default `STRICT_PROTECTION`;
validated enum name), `ROOT_PROTECTION_MAX_ACTIVE_TOKENS` (default 8,
`>=1`) — `RootProtectionModuleBuilder.java:60-61`.

Log categories / core-events channel: `DEBUGGING_MODULE_CORE_OUT_PUT`
(true), `DEBUGGING_MODULE_CORE_EVENT_OUT_PUT` (true)
(`DebuggingModuleBuilder.java:29-30`); `FILE_LOGGING_CORE_EVENT_FILE_NAME`
(`core-events.log`; must differ from all-in-one and session file names),
`FILE_LOGGING_CORE_OUT_PUT` (true), `FILE_LOGGING_CORE_EVENT_OUT_PUT`
(true) (`FileLoggingModuleBuilder.java:107,113-114`).

Clients (all in `ClientsModuleBuilder.java:135-173`):
`TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` (false) — **yes,
`BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` semantics changed**: it now requires
BOTH flags true, enforced in `TrustEveryOneHttpClientBuilder.build()`
with a SECURITY refusal (`TrustEveryOneHttpClientBuilder.java:29-35`);
`HTTP_REQUESTS_RETRY_DELAY_MS`, `HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS`,
`HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS`, `HTTP_REQUESTS_RETRY_JITTER_MS`
(all `>=0`, default 0), `HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES`
(comma-separated stage tags, empty = all retryable),
`HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS` (false),
`HTTP_BODY_READER_POOL_SIZE` (>0, default 4, clamped to 64),
`HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES` (>0, default 1 GiB),
`*_FALLBACK_ENABLED` per-client flags (custom/default true,
trust-every-one false — behavioral change: trust-all is no longer an
implicit Vault fallback).

### 2.5 Removed/renamed/binary-incompatible APIs (this delta)

- `RegistryUnlockToken` class DELETED — replaced by the universal token
  infrastructure (`LxTokenManagerInt.issueToken` under
  `RegistryUnlockTokenTypeModule` type id `"registry-unlock"`);
  `RegistryModule.requestUnlock(token)`/`mutateUnlocked(token, batch)`
  now take `LxTokenInt` (CHANGELOG:153-156,186-192;
  `RegistryModule.java:37-43,285-307`). Confirmed absent from the tree.
- `WorkloadRun.setState` / `TaskRun.setState` removed (state derives
  from bound `LifecycleControllerInt`); `TaskRun.trySetTerminalOutcome`
  signature changed — engine-internal models (CHANGELOG:233-240).
- All config classes (`ClientsModule`, `DebuggingModule`,
  `FileLoggingModule`) kept binary/source-compatible ctor overloads —
  the SDK's existing `new ClientsModule(14-arg)` call still compiles
  (verified: SDK `HttpClientsFallbackHandlerTest.java:61-76` matches
  `ClientsModule.java:176-224` overload).
- No other removals detected within this delta; most of the CHANGELOG
  "Breaking" entries predate 8aced6a (the 2.0 rename was already in the
  baseline).

### 2.6 Other deltas

- Execution partial-dispatch fix (36e9046): `ExecutionManagerModule`
  now does mark-based dispatch reconciliation — synthesizes FAILED only
  for REJECTED-marked/null slots, distinguishes proven-accepted vs
  ambiguous slots; ambiguous acceptance keeps the run tracked instead of
  falsifying tasks (`execution/ExecutionManagerModule.java:615-654`).
- File logging writes are asynchronous via `AsyncFileLogSinkModule`
  (bounded 8192 queue, daemon writer, blocking-put backpressure)
  (CHANGELOG:241-246) — if this postdates 8aced6a it matters for
  shutdown ordering (drain before run-dir rename).
- `ProcessingResult` emission rewired through the LogEvent pipeline
  (ur-11) — console/file output byte-identical; `*WithoutOutput`
  factories emit nothing (CHANGELOG:247-254).
- Docs added: `docs/core/module-security.md`,
  `docs/core/universal-registry.md`, `docs/api/interfaces/security.md`,
  `docs/reference/configuration/variables/{root-protection,clients,
  debugging,file-logging}/*` pages for every new env var, plus
  `docs/testing/guarantees-registry.md` rows.

### 2.7 SDK touchpoints observed (evidence for impact analysis)

- `tools/clients/HttpClientsFallbackHandler.java:66,87,110-111` mirrors
  core's client fallback chain — reads
  `clientsModule.TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` (field
  unchanged) but does NOT know about `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`
  — the trust-all client is now never built without the override, so the
  handler's fallback entry can silently never exist (still safe).
- SDK test `new ClientsModule(15 positional args)` still resolves to a
  retained overload (`HttpClientsFallbackHandlerTest.java:61`).
- SDK uses `ModuleManager.getSecretManager()` / `SecretManagerModule` /
  `new NetworkRequestSenderModule(client)` — all still present.
- SDK docs mention `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` without the new
  override flag (`SECURITY.md:24-26`, `docs/operations/known-issues.md:90-93`,
  `docs/api/components/HttpClientsFallbackHandler.md`) — stale after
  this core change.

## 3. Implementation implications for planners

1. Rebuild is mandatory: version unchanged (`2.0.0-beta-01-SNAPSHOT`),
   so `mvn install` of core from the origin/main tree replaces the
   artifact in `~/.m2` — no SDK pom change needed.
2. Compile risk is LOW: all public-signature changes are additive or
   overload-preserving; only `RegistryUnlockToken` consumers break, and
   the SDK does not reference it (grep confirms zero hits).
3. Behavioral deltas the SDK should absorb, not just compile against:
   - trust-all Vault fallback semantics (new `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`
     + fallback flags) — SDK's `HttpClientsFallbackHandler` and docs must
     describe the double opt-in;
   - retry policy + non-idempotent single-attempt default — any SDK
     `trySend` of POST-like requests silently lost retries (was 5
     attempts on everything); if the SDK retries POSTs it must set
     `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS=true` or use idempotent
     semantics;
   - CORE log category / core-events file channel — SDK docs/tests that
     assert log-routing counts or audit files should account for
     `core-events.log` and `*_CORE_EVENT_OUT_PUT` toggles;
   - root protection is closed after core bootstrap — the SDK's L1
     starter must register its modules into consumer NON-ROOT stores
     (or ModuleManager typed/keyed registry, which stays open); it does
     NOT need tokens unless it opts into module protection;
   - `ModuleManager.getTokenManager()` is now a first-class seeded
     service the SDK can use for its own token types
     (`registerTokenType`/`issueToken`) — preferred over any hand-rolled
     secret passing.
4. Build/CI parity: SDK resync likely wants mirrored enforcer rule,
   pinned actions, japicmp advisory block, `all-tests` profile, and
   check-docs.sh gate — matching "docs, tests coverages the same" scope.
5. Docs sync: SDK docs referencing `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT`,
   fallback flags, `RegistryUnlockToken`, or DebuggingModule/FileLoggingModule
   ctor lists are stale.

## 4. Contradictions, risks, open questions

- **CHANGELOG contradiction**: line 196 ("Relicensed from GPLv2 to
  Apache 2.0") vs line 205 ("Repository re-licensed from Apache 2.0 to
  MIT"). LICENSE + pom confirm Apache 2.0 — line 205 looks like a stale
  entry from a reverted MIT migration; flag to maintainers, do not treat
  as current license.
- Whether the async file sink (`AsyncFileLogSinkModule`), log-event
  pipeline (ur-11), execution engine and registry framework (ur-*) are
  INSIDE this 15-commit delta or already in the baseline could not be
  confirmed without git — they were listed as context; the mandate's
  named new items are all confirmed present regardless.
- `CoreStarterModule` calls `registryBootstrap.completeBootstrap()` even
  on the `CORE_AUTO_START=false` path (`:163`) — after that, root
  mutations and `issueRootUnlockToken` (under STRICT_PROTECTION) are
  closed; if the SDK ever needed root access at L1 time it must use
  `DYNAMIC_ACCESS` or mint during L0 bootstrap (it does not today).
- Open question: does `TokenManagerModule`'s TOKEN_STORE
  self-registration race with SDK `resetForTests`-style test setups?
  (Lazy via `registerConsumerRegistryStore`; needs a test pass to verify.)

## 5. Sources inspected

`core/core/pom.xml`, `core/japicmp-baseline.sh`, `.github/workflows/ci.yml`,
`tools/docs/package.json`, `CHANGELOG.md`, `LICENSE`,
`docs/operations/known-issues.md`, `docs/core/{module-security,universal-registry}.md`,
`docs/reference/configuration/**`, and source files under
`core/src/main/java/io/github/dp3510/core/`: `interfaces/security/*` (10
files), `interfaces/registry/RootProtectionMode.java`, `security/` (12
files), `modules/{RootProtectionModule,ClientsModule,DebuggingModule,FileLoggingModule,NetworkModule}.java`,
`registry/{RegistryModule,RegistryManagerModule}.java`,
`core/{ModuleManager,ModuleManagerModule,RegistryBootstrapModule,CoreStarterModule,CoreVersion}.java`,
`builders/env/modules/{RootProtectionModuleBuilder,ClientsModuleBuilder,DebuggingModuleBuilder,FileLoggingModuleBuilder}.java`,
`builders/clients/TrustEveryOneHttpClientBuilder.java`,
`tools/network/NetworkRequestSenderModule.java`,
`loaders/remote/secrets/NetworkSecretsLoaderModule.java`,
`tools/adapters/VaultServerAdapterModule.java`,
`lifecycle/ShutdownControllerModule.java`,
`tools/debugging/{LogEventCategory,CoreOperationEvent,CoreOperationKind,FileLogSinkModule,LogEventRouterModule,LogEventProcessorModule,AsyncFileLogSinkModule,ProcessingResult}.java`,
`execution/ExecutionManagerModule.java`, plus targeted greps of the SDK
repo for core-API touchpoints.
