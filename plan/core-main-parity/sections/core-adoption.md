# Section: core adoption — core `main` API migration and SDK implementation/test changes

Initiative: `core-main-parity`
Scope owner: planner for **core adoption and SDK implementation/test changes only**.
Sibling sections (repo parity: docs tree, CI, `expl/`, dependabot, build profiles, release engineering) are owned by other planners; this section only records the handoffs it depends on.

Evidence base: `research/core-main-changes.md`, `research/sdk-current-state.md`, `research/core-repo-template.md`, plus direct verification against `core/core/src/main/java/io/github/dp3510/core/**` and the SDK tree on 2026-12-16.

---

## 1. Compile-breaking change: flat `interfaces.*` → role subpackages

### 1.1 What broke

Core commit `384e1b9` ("Split interfaces package into role-based subpackages") removed the flat package `io.github.dp3510.core.interfaces`. Every `Lx*Int` contract now lives in a role subpackage; there are **no forwarding stubs** (`research/core-main-changes.md` §2.3; verified on disk: `core/core/src/main/java/io/github/dp3510/core/interfaces/` contains only subpackage directories).

The SDK has **37 flat imports across 27 files** (23 in `src/main`, 14 in `src/test`). Against a core snapshot built from `origin/main` (`1121ceb`) every one of these is a compile error. All other core imports the SDK uses resolve unchanged (verified list in `research/core-main-changes.md` §2.3).

### 1.2 Exact import mapping (verified against core `interfaces/` tree)

| Flat import (today) | New import | New file location (verified) |
|---|---|---|
| `io.github.dp3510.core.interfaces.LxAppStarterInt` | `io.github.dp3510.core.interfaces.lifecycle.LxAppStarterInt` | `interfaces/lifecycle/LxAppStarterInt.java` |
| `io.github.dp3510.core.interfaces.LxAppActivityInt` | `io.github.dp3510.core.interfaces.lifecycle.LxAppActivityInt` | `interfaces/lifecycle/LxAppActivityInt.java` |
| `io.github.dp3510.core.interfaces.LxStoppableInt` | `io.github.dp3510.core.interfaces.lifecycle.LxStoppableInt` | `interfaces/lifecycle/LxStoppableInt.java` |
| `io.github.dp3510.core.interfaces.LxEnvironmentInt` | `io.github.dp3510.core.interfaces.environment.LxEnvironmentInt` | `interfaces/environment/LxEnvironmentInt.java` |
| `io.github.dp3510.core.interfaces.LxSecretStoreInt` | `io.github.dp3510.core.interfaces.environment.LxSecretStoreInt` | `interfaces/environment/LxSecretStoreInt.java` |
| `io.github.dp3510.core.interfaces.LxProgressControllerInt` | `io.github.dp3510.core.interfaces.progress.LxProgressControllerInt` | `interfaces/progress/LxProgressControllerInt.java` |
| `io.github.dp3510.core.interfaces.LxProgressSessionInt` | `io.github.dp3510.core.interfaces.progress.LxProgressSessionInt` | `interfaces/progress/LxProgressSessionInt.java` |
| `io.github.dp3510.core.interfaces.LxProgressTaskInt` | `io.github.dp3510.core.interfaces.progress.LxProgressTaskInt` | `interfaces/progress/LxProgressTaskInt.java` |
| `io.github.dp3510.core.interfaces.LxCommandInt` | `io.github.dp3510.core.interfaces.commands.LxCommandInt` | `interfaces/commands/LxCommandInt.java` |
| `io.github.dp3510.core.interfaces.LxNonInteractiveCommandInt` | `io.github.dp3510.core.interfaces.commands.LxNonInteractiveCommandInt` | `interfaces/commands/LxNonInteractiveCommandInt.java` |
| `io.github.dp3510.core.interfaces.LxLogSinkInt` | `io.github.dp3510.core.interfaces.logging.LxLogSinkInt` | `interfaces/logging/LxLogSinkInt.java` |

Rules for the migration edit:

- Rewrite the `import` lines only. Do **not** reorder or regroup the existing `// java` / `// mvn` / `// core` / `// sdk` / `// own` import-header sections; keep each import inside the `// core` block, sorted as the file already is (the new FQN still sorts under `io.github.dp3510.core.interfaces.*`, which sits before `io.github.dp3510.core.core`/`modules`/`terminal`/`tools` alphabetically — verify placement per file and keep `-Xlint:all -Werror` clean; unused-import warnings are errors).
- No other code changes are needed for this step: every method signature the SDK calls is retained (`research/core-main-changes.md` §2.4, re-verified: `ModuleManager` facade getters/setters, `TerminalModule.placeCommand/replaceCommand`, `TerminalProgressRunnerModule.processing`, `NetworkRequestSenderModule.trySend`, `VaultServerAdapterModule.fetchSecrets`, `LxEnvironmentInt.parse*`, `LxProgressSessionInt.advanceStep`).

### 1.3 Exact file inventory (verified by grep on 2026-12-16)

Main sources — 17 files, 23 imports:

| File (under `infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/`) | Flat interfaces imported |
|---|---|
| `main/L1AppStarter.java` | `LxAppStarterInt`, `LxEnvironmentInt`, `LxProgressControllerInt`, `LxProgressSessionInt`, `LxProgressTaskInt` |
| `builders/L1ModuleBuilderController.java` | `LxEnvironmentInt` |
| `builders/env/modules/InfrastructureModuleBuilder.java` | `LxEnvironmentInt` |
| `loaders/L1DataLoadController.java` | `LxEnvironmentInt` |
| `loaders/env/secrets/BaseSecretsEnvLoader.java` | `LxEnvironmentInt` |
| `loaders/env/secrets/InfrastructureSecretsEnvLoader.java` | `LxEnvironmentInt`, `LxSecretStoreInt` |
| `loaders/env/secrets/VaultSecretsEnvLoader.java` | `LxEnvironmentInt`, `LxSecretStoreInt` |
| `loaders/remote/secrets/InfrastructureSecretsLoader.java` | `LxSecretStoreInt` |
| `commands/main/L1HelpCommand.java` | `LxNonInteractiveCommandInt` |
| `commands/status/InfrastructureStatusCommand.java` | `LxNonInteractiveCommandInt` |
| `commands/status/L1AllCommandStatus.java` | `LxNonInteractiveCommandInt` |
| `commands/modules_secrets_management/LoadInfrastructureSecretsCommand.java` | `LxCommandInt` |
| `tools/infra_plane/main/InfraPlaneAdapter.java` | `LxSecretStoreInt` |
| `tools/infra_plane/request_builders/BaseRequestsBuilder.java` | `LxSecretStoreInt` |
| `tools/infra_plane/request_builders/AnyDataRequestsBuilder.java` | `LxSecretStoreInt` |
| `tools/infra_plane/request_builders/OwnedEntitesRequestsBuilder.java` | `LxSecretStoreInt` |
| `tools/infra_plane/request_builders/AdditionlRequestsBuilder.java` | `LxSecretStoreInt` |

Test sources — 10 files, 14 imports (all under `infra-plane-integration-sdk/src/test/java/io/github/dp3510/infra_plane_integration_sdk/`):

| File | Flat interfaces imported |
|---|---|
| `L1AppStarterTest.java` | `LxAppActivityInt`, `LxEnvironmentInt`, `LxLogSinkInt`, `LxProgressControllerInt`, `LxProgressSessionInt`, `LxSecretStoreInt`, `LxStoppableInt` |
| `InfrastructureModuleBuilderTest.java` | `LxEnvironmentInt` |
| `L1DataLoadControllerTest.java` | `LxSecretStoreInt` |
| `RequestsBuilderContractTest.java` | `LxSecretStoreInt` |
| `InfrastructureSecretsEnvLoaderTest.java` | `LxSecretStoreInt` |
| `VaultSecretsEnvLoaderTest.java` | `LxSecretStoreInt` |
| `InfrastructureSecretsLoaderTest.java` | `LxSecretStoreInt` |
| `FailingPutSecretStore.java` (test helper, not a `*Test`) | `LxSecretStoreInt` |

Post-migration grep gate: `grep -rn "io.github.dp3510.core.interfaces\." --include="*.java" infra-plane-integration-sdk/src` must return **only** matches that already contain a role subpackage (`interfaces.<role>.`). Simplest check: `grep -rn "core.interfaces\.[A-Z]" --include="*.java" infra-plane-integration-sdk/src` must print nothing (every remaining `interfaces.` import has a lowercase subpackage segment before the class name).

---

## 2. Behavior-adoption decisions

Each decision below is the plan's proposed resolution. Items marked **[NEEDS-APPROVAL]** change observable SDK behavior and must be confirmed at plan review before implementation.

### 2.1 `ModuleManager.resetForTests()` — ADOPT

Core added `ModuleManager.resetForTests()` (`core/core/src/main/java/io/github/dp3510/core/core/ModuleManager.java:139-144`): it restores the shared registry to its post-seed state and resets the facade statics `APP_VERSION` and `OUT_OF_MEMORY_DETECTED`. It is documented in-code as test-scoped, not a production API — which is exactly the SDK's use case.

SDK evidence: `L1AppStarterTest` currently hand-rolls a full shared-state snapshot/restore machine — `snapshotSharedState`, `snapshotTypedModules`, `snapshotAdditionalModules`, `snapshotSecrets`, `restoreSharedState`, `restoreTypedModules`, `restoreAdditionalModules`, `restoreSecrets`, `cleanupSharedState`, `stopAppActivityWatchdog` (`src/test/.../L1AppStarterTest.java:297-409+`), plus per-field `previous*` fields. Ten test files touch `ModuleManager` state.

Decision:

- Replace the snapshot/restore machinery in `L1AppStarterTest` with `ModuleManager.resetForTests()` in `@BeforeEach` (before installing recording fakes) and `@AfterEach` (after `LogOutputModule.getInstance().resetSink()`).
- Adopt the same pattern in every other test class that mutates `ModuleManager` shared state (`L1CommandSetterTest`, `L1DataLoadControllerTest`, `L1ModuleBuilderControllerTest`, `HttpClientsFallbackHandlerTest`, `InfrastructureSecretsLoaderTest`, `VaultSecretsEnvLoaderTest`, `InfrastructureSecretsEnvLoaderTest`, `InfrastructureModuleBuilderTest`, `ResponseHandlerTest`, `RequestsBuilderContractTest` — implementer confirms per class which actually mutate state; classes that only read need nothing).
- Keep `LogOutputModule.getInstance().setSink/resetSink` handling as-is (it is sink-scoped, not registry-scoped).
- **Fixed-root caveat (verified, ordering is load-bearing):** `ModuleManager.resetForTests()` delegates to `ModuleManagerModule.resetForTests()`, which clears `MODULE_STORE` — typed AND keyed entries **including fixed-root entries** such as the `LxProgressControllerInt` installed via `setTerminalProgressController` — plus the builder and module-factory registries, then re-seeds post-construction defaults (`core/.../core/ModuleManagerModule.java:~547-570`; `ModuleManager.java:139-144`). Consequence: EVERY `ModuleManager`-installed fake/stub (progress controller, environment, secret manager, HTTP clients, `ClientsModule`, additional modules) must be (re)installed **after** each `resetForTests()` call, per test class, inside `@BeforeEach` — never in `@BeforeAll` or field initializers. The prescribed order stands: `resetForTests()` → null HTTP clients → install `RecordingProgressController` → install log sink.
- Also note `seedDefaults()` does not re-seed `ClientsModule`: after reset, `getClientsModule()` is `null` → secure defaults apply per §2.2 — flag-dependent tests must install their own module (see §2.2 test seam).
- Caveat for the implementer: verify `resetForTests()` actually clears additional-module registrations and typed modules the way the old snapshot code assumed; if a specific test depends on state seeded by an earlier test class, keep a narrow manual restore for that case and record the deviation in `STATUS.md`.

### 2.2 `HttpClientsFallbackHandler` vs core flag-gated trust-all policy — ADOPT CORE POLICY **[NEEDS-APPROVAL]**

Core hardened its own HTTP fallback policy (`research/core-main-changes.md` §2.5, commits `adbb204`, `d0e8d1e`): `ClientsModule` now carries three env-driven flags — `CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED` (default `true`), `DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED` (default `true`), `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` (default **`false`**) — parsed in `ClientsModuleBuilder` (`core/.../builders/env/modules/ClientsModuleBuilder.java:124-142`) and consumed by `NetworkSecretsLoaderModule` (`core/.../loaders/remote/secrets/NetworkSecretsLoaderModule.java:35-37`). Core's own secret fetch no longer falls back to the trust-all client unless explicitly enabled.

SDK divergence: `tools/clients/HttpClientsFallbackHandler.executeWithFallback` (`src/main/.../tools/clients/HttpClientsFallbackHandler.java:50-100`) unconditionally appends `TRUST_EVERY_ONE_HTTP_CLIENT` as the third fallback candidate and emits a `LogStatus.SECURITY` notice when it is used. `InfraPlaneAdapter` routes **all** infra-plane API calls and `InfrastructureSecretsLoader` routes Vault secret fetches through this handler, so the divergence affects the whole SDK HTTP surface, not just secrets.

Decision (proposed): align the handler with core semantics while keeping the SDK's pinned-`workingClient` fast path (a genuine SDK improvement over core's per-call scan — retain it):

- Mirror core's flag resolution **verbatim**, including the `ARE_SET` guard. Core's `NetworkSecretsLoaderModule` (`core/.../loaders/remote/secrets/NetworkSecretsLoaderModule.java:~28-37`) resolves flags only when `clientsModule != null && clientsModule.ARE_SET`; otherwise it applies the secure defaults `custom=true, default=true, trustEveryOne=false`. `ClientsModule.ARE_SET` is `false` only for the no-arg constructor (`ClientsModule.java:75`), which itself sets exactly those secure defaults (`:53-63`), so honoring flags on a non-`ARE_SET` module would be behavior-equivalent today — but mirroring the guard costs one boolean check and gives literal parity if core ever lets a non-`ARE_SET` module carry non-default flags. Adopt: `ClientsModule clientsModule = ModuleManager.getClientsModule();` then honor the three flags only inside `if (clientsModule != null && clientsModule.ARE_SET)`, else keep the secure defaults.
- Skip disabled candidates when building the `clients[]`/`clientNames[]` arrays; keep the existing dedup (`!= customHttpClient`, `!= defaultHttpClient`) and pinned-client logic unchanged.
- Keep the `LogStatus.SECURITY` notice when the trust-all client is actually used — now reachable only when the operator opted in.
- `existClients()` keeps its current meaning ("any client object exists"); if all existing clients are flag-disabled, `executeWithFallback` naturally ends at `"Request failed through every available HTTP client."` / the `clientCount == 0` error. Implementer may add a more precise WARNING naming the disabled-by-flag case if trivial; do not over-engineer.
- **Test seam (verified, no escalation needed):** `ModuleManager.setClientsModule(...)`/`getClientsModule()` are public (`core/.../core/ModuleManager.java:241-244, 284-285`), and `ClientsModule` has a public constructor accepting the three `*_FALLBACK_ENABLED` booleans (`ClientsModule.java:151-199, 217-219`). The SDK already uses this exact seam: `InfrastructureSecretsLoaderTest.java:60-75` saves `previousClientsModule`, installs `new ClientsModule(...)`, and restores it. ca-05 tests reuse that pattern; with `resetForTests()` (ca-04) the restore half is handled by the reset itself. Note: `seedDefaults()` does NOT re-seed `ClientsModule`, so after `resetForTests()` `getClientsModule()` returns `null` → secure defaults apply; flag-enabled tests must explicitly install a module.
- Behavior change to document: previously trust-all was always tried last; now it requires `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true`. This matches core's posture and is the reason this item is flagged **[NEEDS-APPROVAL]** — if the reviewer prefers zero behavior change, the fallback step records "keep unconditional trust-all, document divergence" instead, and the new flag tests are dropped.

### 2.3 Command surface / help / status refresh — VERIFY, likely NO production change

Verified against the new core tree:

- `L1HelpCommand` (`commands/main/L1HelpCommand.java:20-33`) builds its text as `new HelpCommand().fetchCommandText() + Output.formatSection("INFRA-PLANE-INTEGRATION-SDK commands", ...)`. Core's `HelpCommand` (`core/.../terminal/available_commands/main/HelpCommand.java:22-63`) now lists all new commands (`$ gc`, `$ prf-stats`, `$ exe-stats`, `$ exe-status`, `$ log-sessions`, `$ log-audit`, `$ env`, `$ env-var`, `$ env-edit`, `$ rtm-stats`, etc.) — they appear in L1 help automatically. The SDK-appended section lists only SDK-owned commands (`$ all-stats`, `$ infra-stats`, `$ ld-infr-sec`) and remains accurate; no edit needed unless verification finds stale text.
- `L1AllCommandStatus` delegates to core `AllStatusCommand`, which already aggregates the new `PerfStatsCommand`, `ExecutionStatsCommand`, `ExecutionStatusCommand` sections (`core/.../status/AllStatusCommand.java:12-24`). New core stats surface through `$ all-stats` for free.
- Removed alias `$ allsec-stats`: SDK never referenced it (`L1CommandSetter` registers only `$ help` replace, `$ all-stats` replace, `$ infra-stats`, `$ ld-infr-sec`). No action.
- `LogStatus.CORE` is new and reserved for core milestones; SDK keeps `LogStatus.MESSAGE` for its `<=== L1 ... ===>` banner lines (`L1AppStarter.java:61,115`) — already correct, no change.

Decision: verification-only step — run the command-surface tests and add one assertion-level test only if a gap appears (e.g., assert `L1HelpCommand.fetchCommandText()` contains the SDK section header and the three SDK commands, and does not contain `allsec-stats`). No speculative production edits.

### 2.4 Secret-store semantics — NO production change expected

Core hardened `SecretManagerModule` (`research/core-main-changes.md` §2.5): `put("", …)` rejected, vault secret paths redacted from logs, vault JSON not retained, rotation zeroes old arrays. The `LxSecretStoreInt` contract the SDK uses (`put`, `get`, `exist`, `remove`, `keySet`) is unchanged apart from the package move.

SDK already follows the hardened hygiene: `InfrastructureSecretsLoader.processing` removes `INFR_VAULT_SECRET_PATH`/`INFR_VAULT_SECRET_TOKEN` after a successful load (`loaders/remote/secrets/InfrastructureSecretsLoader.java:128-133`) and never puts empty keys. `FailingPutSecretStore` test helper remains valid.

Decision: no production change. The test step includes a regression check that existing secret tests still pass unchanged after the import migration; add a test only if a real gap is found (none identified in research).

### 2.5 HTTP retry / body-cap — INHERITED FROM CORE, no SDK code change; docs handoff

`NetworkRequestSenderModule` (which `InfraPlaneAdapter` and `InfrastructureSecretsLoader` already use via `trySend`) now applies core's retry knobs (`HTTP_REQUESTS_RETRY_DELAY_MS`, `_BACKOFF_BASE_MS`, `_BACKOFF_MAX_MS`, `_JITTER_MS`, `_RETRYABLE_FAILURE_STAGES` on `ClientsModule`) and body caps (`HTTP_RESPONSE_MAX_BODY_BYTES`, `HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES`, enforced in `HttpResponseBodyReaderModule`). SDK requests get this for free; oversized infra-plane responses now fail at `[body-read]`.

Decision: no SDK handling code. The seven new env vars are parsed by core's `ClientsModuleBuilder`, not by SDK builders — SDK does not re-parse them. **Handoff:** per-argument documentation of these vars belongs to the docs-parity section (evergreen `docs/reference/` per core template); this section only guarantees the behavior is inherited and covered by existing adapter/loader tests. If the docs section is not planned, record the gap as an open question for the orchestrator.

**Advisory contract note (verified):** since core `adbb204`, the 2-arg `NetworkRequestSenderModule.trySend(request, bodyHandler)` — the overload `InfraPlaneAdapter.sendRequest` uses (`tools/infra_plane/main/InfraPlaneAdapter.java:~140`) — hard-requires a registered `ClientsModule` and returns an error when `ModuleManager.getClientsModule()` is null (`core/.../tools/network/NetworkRequestSenderModule.java:297-299`). In the normal L1 bootstrap path this is satisfied because `CoreStarterModule.processing` registers `CLIENTS_MODULE` before `L1AppStarter` runs its steps. Consequence: **programmatic use of `InfraPlaneAdapter`/`InfrastructureSecretsLoader` outside a full core bootstrap now fails every request** — a new precondition consumers must know. No code change; record it as an API-contract note for the docs-parity section (`docs/api/components/` infra-plane-adapter page and/or `docs/guides/integration/`): "the adapter/secrets-loader HTTP path requires the core bootstrap to have registered `CLIENTS_MODULE`; post-ca-05 it also honors that module's `*_FALLBACK_ENABLED` flags."

### 2.6 OOM / progress degraded behavior — INHERITED, no SDK code change

Core added `ModuleManager.isOutOfMemoryDetected()` / `setOutOfMemoryDetected` (`ModuleManager.java:151-163`) and shed guards that skip progress-session creation while degraded (`research/core-main-changes.md` §2.5). `L1AppStarter` already degrades safely: it errors cleanly when `getTerminalProgressController()` is null (`main/L1AppStarter.java:48-51`) and propagates task `ProcessingResult` failures — an OOM-degraded JVM yields error results, not crashes.

Decision: no SDK code change. Optional nicety (log a `WARNING` when `isOutOfMemoryDetected()` at L1 bootstrap start) is explicitly **not** planned — keep the diff minimal; revisit only if degraded-mode UX proves confusing. Docs note belongs to the docs-parity section (`docs/operations/known-issues` equivalent).

### 2.7 Optional adoptions — ALL DEFERRED (non-goals for this wave)

- **Log interceptors / event pipeline** (`LogOutputModule.emitEvent`, `registerLogInterceptor`, `LxLogInterceptorInt` in `interfaces.logging`): deferred — SDK has no audit/log-routing requirement today; adopting would add surface without a consumer.
- **Registry stores for SDK-owned collections** (`LxRegistryInt`/`LxRegistryStore` accessors, `interfaces.registry`): deferred — SDK's only shared state is the `additionalModules` map, which already rides core's registry; concrete `getRegistryStore()` accessors are documented in core as not for production use.
- **Execution framework + perf module surface** (`interfaces.execution`, `$ exe-stats`, `$ exe-status`, `$ prf-stats`, `$ gc`): deferred — these are L2 batch-workload primitives; the SDK's L1 bootstrap does not schedule executions. They surface through core's `$ all-stats`/`$ help` automatically (see §2.3).
- **JUnit tag tiers / fault-injection / jcstress / JMH / PIT / security-scan profiles**: deferred to the build-parity section; this section's new tests run under the existing default surefire config (no `@Tag`, no pom profile changes — see §3.4).

### 2.8 Remaining core dev-wave changes — explicit dispositions (no SDK surface)

Every commit in `research/core-main-changes.md` §2.2 now has a disposition. The items below are **inherited**: they change core internals the SDK consumes through unchanged APIs, require no SDK code, and are covered by core's own test suite. No SDK action beyond the import migration and the steps above.

| Core change (commit) | Disposition | Rationale |
|---|---|---|
| Async file logging, bounded queue — `AsyncFileLogSinkModule` (`28e5b42`); perf typed modules restored after file-logging rebuild tests (`5617723`) | **INHERIT** | Core-internal logging pipeline; the SDK never configures file sinks — consumers get async file logging automatically through `CoreStarterModule`. Hard-kill tail loss is a core runtime caveat documented in core docs (docs-parity may mirror a pointer). |
| Execution admission atomicity / run-slot rollback (`12ef508`); cancellation checkpoint versioning (`1de1c8c`); execution lifecycle/cancellation/state tracking (`5cfce1b`) | **INHERIT** | Execution-framework internals; SDK does not schedule executions (§2.7 deferral). |
| Secret store rotation/clear races (`366973c`), GC rate-limit atomicity (`3378d64`), metric series eviction on scope close (`bce099b`), terminal command dispatch hardening (`4f6d387`), shutdown step isolation (`29024b0`), fixed-root registry integrity (`0f5e592`), universal registry backing rebuild (`d079cc7`), concurrency/lifecycle/secret hygiene (`dfb5b79`), bounded HTTP body buffering (`d0e8d1e`) | **INHERIT** | Core-internal reliability hardening behind unchanged public contracts; SDK benefits transitively (e.g. `placeCommand` INFO volume, registry-backed `additionalModules`). Verified compatible via §1.4 signature check. |
| HTTP retry knobs + configurable fallbacks (`adbb204`) | **ADOPT (flag-gated, §2.2) / INHERIT (retry knobs, §2.5)** | Retry knobs and body caps are env-driven inside `ClientsModule`/`NetworkRequestSenderModule` — inherited; the trust-all fallback *policy* divergence is the only SDK decision, resolved in §2.2. |
| `LogStatus.CORE` severity (`65bd3e5`, `1474e97`) | **INHERIT** | New enum constant; SDK keeps `MESSAGE` for L1 banners (§2.3). No code change. |
| OOM detection/reporting/shed guards (`f8504a6`) | **INHERIT (§2.6)** | `L1AppStarter` already degrades safely; no SDK code change. |
| Secret path redaction / vault JSON not retained (`fcaa62b`) | **INHERIT (§2.4)** | SDK already removes vault path/token secrets post-load; benefits automatically. |
| `ModuleManager.resetForTests()` + test-isolation hardening (`2d9b175`, `035aeac`, `2e37adc`, `8aced6a`) | **ADOPT (§2.1, ca-04)** | The only core test-support API the SDK consumes. |
| interfaces split (`384e1b9`) | **ADOPT (§1, ca-02/ca-03)** | The compile-breaking change this section exists for. |
| japicmp baseline (`74f0152`), CI dev triggers (`84e9dd0`), evergreen docs + doc-quality gates (`adfb558`), coverage/mutation/benchmark/security-scan profiles + env templates (`738df34`), repo docs (`b11a66b`), usage examples + CORE log docs (`2702744`), changelog/doc commits (`c15fb6a`, `04d288c`, `4645419`, `f57c94c`, `db112b9`), reliability/fault-injection/concurrency tests (`4ce5240`), JCStress suite (`adb591c`), docs/tests/example commits (`443a53d`, `c17028e`, `3936539`) | **DEFERRED to repo-parity section / core-only** | Build/CI/docs/test-infrastructure parity is owned by `sections/repo-parity.md` (japicmp deferred per PLAN.md D4; JMH/jcstress/PIT/fault-injection deferred per §2.7). Doc-name corrections and the `$ allsec-stats` removal need no SDK action (§2.3). |
| Whitespace-only fixes (`343ea97` DebuggingModule, `f442752` SslSetterModule — verified via `git show --stat`: formatting-only diffs in core internals) | **INHERIT — no SDK surface** | Pure whitespace in core modules the SDK does not touch; inherited transitively with zero action. Listed explicitly so the "every commit dispositioned" claim is literally true. |

---

## 3. Test changes

### 3.1 Import migration in tests

Apply the §1.2 mapping to the 10 test files listed in §1.3. `FailingPutSecretStore.java` is a helper, not a `*Test` — still update its import.

### 3.2 State-reset strategy

Per §2.1: `ModuleManager.resetForTests()` replaces hand-rolled snapshot/restore. Concretely for `L1AppStarterTest`:

- Delete `snapshotSharedState`, `snapshotTypedModules`, `snapshotAdditionalModules`, `snapshotAdditionalModule`, `snapshotSecrets`, `restoreSharedState`, `restoreTypedModules`, `restoreAdditionalModules`, `restoreSecrets`, `cleanupSharedState` (and the `previous*` fields they feed) **only after** confirming each is fully covered by `resetForTests()` semantics; keep `stopAppActivityWatchdog()` if it stops a thread the test itself started (threads are not registry state).
- `@BeforeEach`: `ModuleManager.resetForTests()` → null the three HTTP clients → install `RecordingProgressController` → install log sink. `@AfterEach`: `resetSink()` → `ModuleManager.resetForTests()`.
- Other test classes: add `resetForTests()` to `@BeforeEach`/`@AfterEach` only where they currently mutate `ModuleManager` (implementer audits each of the 10 files; read-only users unchanged).
- Ordering is load-bearing (§2.1 fixed-root caveat): all `ModuleManager` fakes — including the terminal progress controller fixed root — must be installed **after** every `resetForTests()` call, inside `@BeforeEach`; nothing `ModuleManager`-installed may live in `@BeforeAll` or field initializers.

### 3.3 New/changed tests for adopted behavior

- `HttpClientsFallbackHandlerTest`: two groups of work.
  - **Update existing trust-all-dependent tests — do NOT weaken assertions.** Three tests rely on trust-every-one being tried unconditionally and will fail under flag-gating: `fallsBackThroughClientsUntilOneSucceeds` (`:57-73`, expects 3 invocations ending in trust-all success), `reusesEstablishedClientWithoutReprobing` (`:76-92`), and `pinnedClientFailureClearsPinAndFallsBack` (`:152-178`) — the last two are explicit regressions for sdk 1.4.5 pinned-client behavior and must keep their original assertions. Fix: install an enabled `ClientsModule` via the verified seam — `ModuleManager.setClientsModule(new ClientsModule(..., /*CUSTOM*/true, /*DEFAULT*/true, /*TRUST_EVERY_ONE*/true))` — per-test or in `setUp` (save/restore precedent: `InfrastructureSecretsLoaderTest.java:60-75`; with ca-04's `resetForTests()` the restore is handled by the reset, since `seedDefaults()` does not re-seed `ClientsModule`).
  - **Add new flag cases** — (a) trust-all client present but `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=false` → trust-all skipped even when custom/default fail; (b) flag enabled → trust-all used and SECURITY notice emitted; (c) `CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED=false` skips custom candidate; (d) `ClientsModule == null` (post-reset state) → core secure defaults apply. The seam is verified (`ModuleManager.setClientsModule` is public, `ModuleManager.java:284-285`; `ClientsModule` constructors accept the three booleans, `ClientsModule.java:151-199,217-219`) — no `ModuleManager` internals hacking; escalate only if the 14-arg constructor proves unwieldy for a needed flag combination.
  - **Cleanup advisory:** the installed `ClientsModule` must not leak across test classes in the same surefire fork. Preferred path: ca-04's `resetForTests()` adoption covers this class (it already mutates `ModuleManager` via the three HTTP-client setters, so it is in ca-04's audit scope). Fallback if ca-04 excludes it: explicit save/restore or `ModuleManager.setClientsModule(null)` in `tearDown` — verified safe (`storeModule` treats null as remove, `ModuleManagerModule.java:506-512`; current `tearDown` at `HttpClientsFallbackHandlerTest.java:34-39` only nulls the HTTP clients and must be extended if needed).
- Command surface (§2.3): optional single test asserting `new L1HelpCommand().fetchCommandText()` contains `"INFRA-PLANE-INTEGRATION-SDK commands"`, `"[$ infra-stats]"`, `"[$ ld-infr-sec]"`, and not `"allsec-stats"`; add only if no existing test covers it.
- Secret-store, retry/body-cap, OOM: no new tests required (§2.4–2.6 are inherited core behavior already covered by core's own suite); existing SDK tests are the regression net.

### 3.4 Package layout decision

**Keep the flat test package** `io.github.dp3510.infra_plane_integration_sdk` for all 14 test files this wave. Rationale: core mirrors packages, but the SDK suite is small and flat; moving packages now would inflate the compile-fix diff and collide with the test-parity work owned by the repo-parity section. Recorded as a deferred item (§6 open questions) — if the parity section decides to mirror packages, it should do so as its own commit after this wave lands.

### 3.5 JUnit tags / profiles

No `@Tag` annotations and no surefire/profile changes in this section. The SDK pom (`infra-plane-integration-sdk/pom.xml:144-151`) runs plain surefire with `useModulePath=false`; all new tests are default-tier. Tag tiers, `-Pslow-tests`-style profiles, jacoco report formats are build-parity scope.

---

## 4. Step decomposition

Steps are scoped to this section only (core adoption + SDK implementation/tests). IDs are stable; the orchestrator merges them into the master `PLAN.md` step table.

### Step ca-01 — Install core `origin/main` SNAPSHOT for SDK builds
- id: ca-01
- stage: expl
- title: Build and install `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` from the local core checkout
- goal: A core SNAPSHOT containing the role-subpackage `interfaces.*` layout and all dev-wave behavior is present in `~/.m2` so SDK compilation tests the real target API.
- depends_on: []
- touches: [`~/.m2` snapshot artifact; `target/` build output inside `/home/main/Projects/Repositories/own/sdks/core/core/` only — build artifacts, not source edits]
- inputs: [`research/core-main-changes.md` §2.1-2.2`, authorized read-only root `/home/main/Projects/Repositories/own/sdks/core`, PLAN.md decision D8, consolidated `sections/step-decomposition.md` ca-01]
- outputs: [installed `core-2.0.0-beta-01-SNAPSHOT.jar` in `~/.m2`]
- acceptance:
  - `git -C /home/main/Projects/Repositories/own/sdks/core rev-parse HEAD` resolves to the local `dev` commit (`8aced6a`), which the orchestrator tree-verified equal to `origin/main` `1121ceb` — re-confirm before building.
  - `mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests` exits 0.
  - `git -C /home/main/Projects/Repositories/own/sdks/core status --short` shows no tracked modifications (only untracked `target/` and the pre-existing untracked `orch/`).
- size: one environment-preparation concern

Rationale (PLAN.md D8, supersedes this section's earlier temp-clone default): the orchestrator verified the local core `dev` tree is identical to `origin/main` `1121ceb`, so the in-place build produces the correct artifact without a clone. **This writes Maven `target/` build artifacts inside the authorized read-only research root** — that is accepted per D8: build output only, no source edits, and the post-build `git status` gate proves the tree stayed clean. A temp clone remains the fallback only if a step explicitly requires a clean tree.

### Step ca-02 — Migrate flat `interfaces.*` imports in SDK main sources
- id: ca-02
- stage: implementation
- title: Rewrite 23 flat core-interface imports to role subpackages in 17 main files
- goal: `src/main` compiles against the new core snapshot with zero flat `interfaces.*` imports remaining.
- depends_on: [ca-01]
- touches: [`infra-plane-integration-sdk/src/main/java/**` — the 17 files listed in §1.3 main table only; no other production edits]
- inputs: [`sections/core-adoption.md` §1.2-1.3`, `research/core-main-changes.md` §2.3`, DP-3510 style skill]
- outputs: [17 edited main files with `interfaces.lifecycle|environment|progress|commands` imports]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml compile` exits 0 (main only; tests may still fail — that is ca-03).
  - `grep -rn "core.interfaces\.[A-Z]" --include="*.java" infra-plane-integration-sdk/src/main` prints nothing.
  - Import-header comment sections (`// java`, `// mvn`, `// core`, `// sdk`, `// own`) preserved in order.
- size: one mechanical migration concern (single mapping table)

### Step ca-03 — Migrate flat `interfaces.*` imports in SDK test sources
- id: ca-03
- stage: tests
- title: Rewrite 14 flat core-interface imports to role subpackages in 10 test files
- goal: Test sources compile against the new core snapshot.
- depends_on: [ca-02]
- touches: [`infra-plane-integration-sdk/src/test/java/**` — the 10 files listed in §1.3 test table only]
- inputs: [`sections/core-adoption.md` §1.2-1.3`]
- outputs: [10 edited test files]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test-compile` exits 0.
  - `grep -rn "core.interfaces\.[A-Z]" --include="*.java" infra-plane-integration-sdk/src/test` prints nothing.
- size: one mechanical migration concern

### Step ca-04 — Adopt `ModuleManager.resetForTests()` in SDK tests
- id: ca-04
- stage: tests
- title: Replace hand-rolled `ModuleManager` snapshot/restore with `resetForTests()`
- goal: Test isolation uses core's supported reset API; `L1AppStarterTest` snapshot machinery is removed or reduced to what `resetForTests()` does not cover.
- depends_on: [ca-03]
- touches: [`infra-plane-integration-sdk/src/test/java/**` — `L1AppStarterTest.java` plus any other test class that mutates `ModuleManager` shared state]
- inputs: [`sections/core-adoption.md` §2.1, §3.2`, `core/core/src/main/java/io/github/dp3510/core/core/ModuleManager.java:134-144`, `core/.../core/ModuleManagerModule.java:~547-570` (fixed-root clearing semantics)]
- outputs: [simplified test lifecycle methods; per-class `@BeforeEach`/`@AfterEach` using `ModuleManager.resetForTests()` with all `ModuleManager` fakes installed post-reset]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` exits 0 with all pre-existing tests green.
  - `L1AppStarterTest` no longer contains `snapshotSharedState`/`restoreSharedState`-style manual registry copying unless a documented gap required keeping it (deviation logged in `STATUS.md`).
  - No test installs a `ModuleManager` fake in `@BeforeAll` or a field initializer — every fake (progress controller fixed root included) is (re)installed after each `resetForTests()` call inside `@BeforeEach` (§2.1 fixed-root caveat).
- size: one test-isolation concern

### Step ca-05 — Align `HttpClientsFallbackHandler` with core fallback flags
- id: ca-05
- stage: implementation
- title: Gate HTTP client fallback candidates on `ClientsModule` `*_FALLBACK_ENABLED` flags
- goal: SDK HTTP fallback honors core's flag-gated policy (trust-all opt-in only, `ARE_SET`-guarded per §2.2) while keeping the pinned-`workingClient` fast path. **Approval-gated on PLAN.md decision D1** — if rejected, descope to "no production change; drop new flag tests" and record in `STATUS.md`.
- depends_on: [ca-04] — ca-04 transitively covers ca-02/ca-03; ordering after ca-04 also avoids a `touches` conflict on `HttpClientsFallbackHandlerTest` (ca-04 may touch it for reset adoption). Matches consolidated `sections/step-decomposition.md` ca-05.
- touches: [`infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/tools/clients/HttpClientsFallbackHandler.java`, `infra-plane-integration-sdk/src/test/java/io/github/dp3510/infra_plane_integration_sdk/HttpClientsFallbackHandlerTest.java`]
- inputs: [`sections/core-adoption.md` §2.2, §3.3`, `core/.../modules/ClientsModule.java:24-63,151-199,217-219`, `core/.../builders/env/modules/ClientsModuleBuilder.java:124-142`, `core/.../loaders/remote/secrets/NetworkSecretsLoaderModule.java:~28-55` (ARE_SET-guarded flag resolution), `core/.../core/ModuleManager.java:241-244,284-285` (`get/setClientsModule`), `infra-plane-integration-sdk/src/test/.../InfrastructureSecretsLoaderTest.java:60-75` (save/install/restore precedent)]
- outputs: [flag-gated (`ARE_SET`-guarded) candidate selection in `executeWithFallback`; updated trust-all-dependent tests installing an enabled `ClientsModule` with assertions preserved; new flag on/off test cases]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test -Dtest=HttpClientsFallbackHandlerTest` exits 0 covering: trust-all skipped by default (null `ClientsModule` → secure defaults), trust-all used when enabled via installed `ClientsModule` (SECURITY notice), custom/default flags respected, non-`ARE_SET` `ClientsModule` → secure defaults.
  - The three previously trust-all-dependent tests (`fallsBackThroughClientsUntilOneSucceeds`, `reusesEstablishedClientWithoutReprobing`, `pinnedClientFailureClearsPinAndFallsBack`) still pass **with their original assertions** after installing an enabled `ClientsModule` — assertion weakening is a review failure.
  - If the §2.2 **[NEEDS-APPROVAL]** decision is rejected at review, this step is descoped to "no production change; drop new flag tests" and the outcome is recorded in `STATUS.md`.
- size: one class + its test

### Step ca-06 — Verify command surface against new core command set
- id: ca-06
- stage: tests
- title: Verify L1 help/all-stats delegation covers new core commands; add coverage test if absent
- goal: Confirm `$ help` (via `L1HelpCommand`), `$ all-stats` (via `L1AllCommandStatus`→`AllStatusCommand`), and command registration still work against core `1121ceb`, including new commands and the removed `$ allsec-stats` alias.
- depends_on: [ca-04] — ca-06 touches `L1AppStarterTest.java`, which ca-04 owns for reset adoption; serializing after ca-04 avoids a `touches` conflict (matches consolidated `sections/step-decomposition.md` ca-06 and PLAN.md ordering invariant `{ca-05, ca-06}` after `ca-04`).
- touches: [`infra-plane-integration-sdk/src/test/java/io/github/dp3510/infra_plane_integration_sdk/` — `L1CommandSetterTest.java`, `L1AppStarterTest.java` (assertion additions only); production files only if verification exposes a real defect (then escalate, do not patch silently)]
- inputs: [`sections/core-adoption.md` §2.3`, `core/.../terminal/available_commands/main/HelpCommand.java`, `core/.../terminal/available_commands/status/AllStatusCommand.java`]
- outputs: [test assertions or a verified no-change record]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test -Dtest='L1CommandSetterTest,L1AppStarterTest'` exits 0.
  - Inspection confirms no SDK reference to `allsec-stats` (`grep -rn "allsec" infra-plane-integration-sdk/src` empty) and `L1HelpCommand` still appends the SDK section.
- size: one verification concern

### Step ca-07 — Full SDK verification gate
- id: ca-07
- stage: tests
- title: Run the complete SDK Maven verify against the new core snapshot
- goal: Prove the whole module — compile, all tests, jar, jacoco — is green on the migrated codebase.
- depends_on: [ca-04, ca-05, ca-06]
- touches: [] (verification only; `target/` artifacts)
- inputs: [all prior step outputs, `infra-plane-integration-sdk/pom.xml`]
- outputs: [green `mvn verify` run recorded in `STATUS.md` verification log]
- acceptance:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` exits 0.
  - JaCoCo report generated under `infra-plane-integration-sdk/target/site/jacoco/` (matches CI artifact path).
- size: one verification gate

Step wave map: `ca-01` alone → `ca-02` → `ca-03` → {`ca-04`, `ca-06`} may overlap only if `touches` stay disjoint (ca-04 owns test lifecycle edits; ca-06 owns command-surface assertions — both may touch `L1AppStarterTest.java`, so serialize: ca-04 then ca-06) → `ca-05` after ca-04 → `ca-07` last.

---

## 5. Verification commands (discovered, not assumed)

From `.github/workflows/ci.yml:32-36` (the authoritative SDK pipeline) and `infra-plane-integration-sdk/pom.xml`:

```bash
# 1. Core snapshot — in-place build of the authorized core checkout (PLAN.md D8;
#    local dev tree is orchestrator-verified equal to origin/main 1121ceb).
#    Writes target/ artifacts inside the research root; source stays untouched —
#    the git status gate in ca-01 proves it.
git -C /home/main/Projects/Repositories/own/sdks/core rev-parse HEAD          # expect 8aced6a (dev)
mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests
git -C /home/main/Projects/Repositories/own/sdks/core status --short          # no tracked modifications

# 2. SDK build + tests (repo root = /home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk)
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify
```

Focused gates used by the steps above (same pom, `-f` form per repo convention):

```bash
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml compile          # main only (ca-02)
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test-compile    # tests compile (ca-03)
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test           # full test phase (ca-04, ca-06)
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test -Dtest=HttpClientsFallbackHandlerTest   # ca-05
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test -Dtest='L1CommandSetterTest,L1AppStarterTest'  # ca-06
```

Static gates:

```bash
grep -rn "core.interfaces\.[A-Z]" --include="*.java" infra-plane-integration-sdk/src   # must be empty post ca-03
grep -rn "allsec" infra-plane-integration-sdk/src                                     # must be empty (ca-06)
git -C /home/main/Projects/Repositories/own/sdks/core status --short                  # research root must stay clean
```

Notes:

- Java 21 required (enforcer `[21,22)`), Maven ≥ 3.8 — same toolchain CI uses (`temurin` 21).
- `-DskipTests` on the core install matches CI exactly; core tests are not this initiative's gate.
- Do **not** run `mvn test` without `-f` from the repo root — there is no aggregator pom at root; the Maven project is `infra-plane-integration-sdk/pom.xml` (same convention as core's `core/pom.xml`).

---

## 6. Risks, open questions, non-goals

### Risks

- **Stale local snapshot masking the breakage**: `~/.m2` may still hold a pre-split core snapshot, so SDK may appear to compile before ca-01. ca-01's in-place install of the tree-verified core checkout removes this ambiguity; until it runs, compile results are meaningless.
- **In-place core build writes into the read-only research root**: per PLAN.md D8 this is accepted — `target/` artifacts only, no source edits; ca-01's `git status --short` acceptance proves no tracked modifications. If the orchestrator later forbids even artifact writes there, the fallback is a temp clone at `1121ceb` (previously this section's default).
- **`resetForTests()` coverage gap**: it resets registry (typed + keyed + fixed-root entries) + `APP_VERSION` + `OUT_OF_MEMORY_DETECTED`; if it does not clear additional-module keys or typed modules exactly as the old snapshot code assumed, ca-04 will surface it — escalation path is keeping narrow manual restore for the specific gap, logged in `STATUS.md`.
- **Flag-gating is a real behavior change** (§2.2): deployments relying on implicit trust-all fallback will see `SECURITY`-class failures after upgrade unless they set `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true`. This is intentional core-parity hardening but must be called out in release notes (docs section) and is the reason for the **[NEEDS-APPROVAL]** flag.
- **`ClientsModule` test seam — RESOLVED**: `ModuleManager.setClientsModule` is public and `InfrastructureSecretsLoaderTest.java:60-75` already demonstrates the save/install/restore pattern; ca-05 uses it. Residual risk is only that `new ClientsModule(...)`'s 14-arg constructor is unwieldy for some flag combination — escalate then, not before (§2.2, §3.3).
- **New `ClientsModule` precondition for programmatic adapter use** (§2.5 advisory): consumers calling `InfraPlaneAdapter`/`InfrastructureSecretsLoader` without a full core bootstrap now get request errors — must be documented in `docs/api`/`docs/guides` (docs-parity handoff recorded).
- **Behavior drift not covered by tests**: SDK's 14 test files are good but thin; inherited core behaviors (retry, body caps, OOM shedding, async file logging) are covered by core's own suite, not re-tested here — accepted risk, documented.

### Open questions (for orchestrator/user, not blocking ca-01..ca-04)

1. **§2.2 approval**: adopt flag-gated trust-all fallback (proposed) vs. keep unconditional trust-all and document divergence?
2. **Test package mirroring**: deferred to repo-parity section — confirm it is owned there, not here (PLAN.md D9 assumes yes).
3. ~~Core snapshot source~~ — **RESOLVED by PLAN.md D8**: in-place build of `/home/main/Projects/Repositories/own/sdks/core/core/pom.xml` on the tree-verified `dev` checkout; temp clone only as fallback if a clean tree is explicitly required.
4. **Env-var documentation ownership**: §2.5's seven new HTTP env vars need evergreen `docs/reference/` pages — confirm the docs-parity section owns this; if not, it becomes an orphaned gap. Same for the §2.5 `ClientsModule` precondition note (API-contract documentation).
5. **SDK version/changelog**: whether this parity wave warrants a version bump or stays under `[2.0.0-beta-01-SNAPSHOT] - Unreleased` — remains a master-plan open question (PLAN.md D7 assumes no bump); this section assumes no bump.

### Explicit non-goals (this section)

- No adoption of log interceptors, registry stores, or the execution/perf framework (§2.7) — deferred with recorded rationale.
- No JUnit tag tiers, fault-injection, jcstress, JMH, PIT, security-scan, japicmp, SBOM, or release-profile work — build-parity section.
- No CI changes (`dev` triggers), dependabot fix, `.gitignore`/`AGENTS.md`, docs tree, `expl/`, STYLE_GUIDE — repo-parity section.
- No writes to core **source** — the only permitted core-tree writes are ca-01's `target/` build artifacts per PLAN.md D8 (gated by `git status --short`); no commits or pushes anywhere (publication is a later pipeline stage on `dev`).
- No renaming of existing SDK identifiers, including known misspellings (`AdditionlRequestsBuilder`, `OwnedEntitesRequestsBuilder`) — preserved per style rule.
- No `main`-branch work; all changes land on `dev`.
