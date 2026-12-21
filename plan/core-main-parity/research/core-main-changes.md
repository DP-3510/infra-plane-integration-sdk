# Research: core-main-changes

## 1. Mandate and scope

Determine which core `main` (`origin/main` = `1121ceb`, containing the dev wave through `8aced6a`) changes since the SDK's core-2.0.0 migration baseline are relevant to `infra-plane-integration-sdk`, classify them as compile-breaking / behavior-changing / optional, and give planners exact evidence.

Authorized evidence roots (read-only):
- Target: `/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk`
- Research root: `/home/main/Projects/Repositories/own/sdks/core`

## 2. Confirmed facts

### 2.1 Provenance and baseline

- SDK depends on `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT`; SDK version is also `2.0.0-beta-01-SNAPSHOT` (`infra-plane-integration-sdk/pom.xml:7-9, 71-75`).
- SDK migration baseline is proven: SDK reflog `infra-plane-integration-sdk/.git/logs/HEAD:104` — commit `189c5cbc` "Bumped core dependency to 2.0.0-beta-01-SNAPSHOT and migrated SDK to core 2.0.0 module APIs" (epoch 1797366713), preceded by `32c968d` "Relicensed under MIT License" and followed by `4a538526` "Updated SDK tests for core 2.0.0", `ea347ef` docs, `dcbe6a2` version bump, `871477b` GPLv2 relicense, merged to `main` via `1c72aab`.
- Core-side baseline content: core reflog (`core/.git/logs/HEAD:227-234`) shows branch `2.0.0-beta-01` cut from dev at `295d4cd` and given commits `35b245b` (MIT), `4d3e154` "Implemented the 2.0.0 module-oriented core rewrite", `e443ef8` docs, `e295a03` tests, `0458bb9` examples, `02cb6de` GPLv2 — merged into `main` as `7b8207a`. The SDK migration sits between `4d3e154` and `02cb6de`, i.e. the SDK compiled against a locally installed SNAPSHOT of that rewrite.
- Best provable baseline ref: core `7b8207a` (= merge of `2.0.0-beta-01` @ `02cb6de` into main), plus the same-day main hotfixes. Orchestrator verification: `git diff --name-only 02cb6de..7b8207a | wc -l` = `0`, so `02cb6de` and `7b8207a` have identical trees for API purposes.
- `origin/main` advanced to `1121ceb` via merge of `035aeac` (main) and `8aced6a` (dev). `git log --oneline 8aced6a..1121ceb` shows only the merge commit `1121ceb`; no extra post-dev commits exist.

### 2.2 Delta commits (post-baseline, in order)

Main hotfixes (same day as merge): `f442752` SslSetterModule whitespace; `5617723` "Restored perf typed modules after file logging rebuild tests"; `2e37adc` lifecycle race test fix; `035aeac` CI-order test isolation.

Dev wave `84e9dd0..8aced6a` (core `.git/logs/HEAD` / `git log origin/main`):
- `84e9dd0` Trigger CI on dev pushes
- `12ef508` Fixed execution admission atomicity and run-slot rollback
- `1de1c8c` Fixed cancellation checkpoint versioning and thread tracking
- `366973c` Fixed secret store rotation and clear races
- `d0e8d1e` Bounded HTTP response body buffering
- `3378d64` Fixed GC rate-limit check-and-record atomicity
- `bce099b` Evicted closed metric series on scope close
- `4f6d387` Hardened terminal command dispatch against errors and lock-held results
- `29024b0` Isolated shutdown sequence step failures
- `0f5e592` Hardened fixed-root module registry integrity
- `c15fb6a` Docs/changelog for audit-driven behavior changes
- `384e1b9` Split interfaces package into role-based subpackages
- `04d288c` Doc name corrections
- `4645419` Removed the allsec-stats command alias
- `adbb204` Added configurable HTTP client fallbacks and retry knobs
- `2d9b175` Hardened task outcomes, bootstrap validation, test reset, shutdown idempotency
- `74f0152` Advisory API compatibility check (japicmp) added to build (`core/japicmp-baseline.sh`)
- `f57c94c` Changelog
- `5cfce1b` Hardened execution lifecycle/cancellation/state tracking
- `f8504a6` OOM detection/reporting/shed guards
- `28e5b42` Async file logging with bounded queue (`AsyncFileLogSinkModule`)
- `fcaa62b` Vault JSON not retained; secret paths redacted in logs
- `db112b9` Docs
- `d079cc7` Rebuilt module registries, logging pipeline, and network layer on universal registry contracts
- `4ce5240` Reliability/fault-injection/concurrency tests
- `adfb558` Evergreen docs + doc-quality CI gates
- `738df34` Coverage/mutation/benchmark/security-scan profiles + env templates
- `b11a66b` Repo docs
- `65bd3e5` Added `LogStatus.CORE` severity
- `1474e97` Tests for tier tags and CORE severity
- `adb591c` JCStress suite
- `2702744` Usage examples + CORE log docs
- `343ea97` Whitespace
- `dfb5b79` Hardened concurrency/lifecycle/secret hygiene
- `443a53d`, `c17028e`, `3936539` tests/docs/example; `8aced6a` flaky test fix

### 2.3 Compile-breaking for the SDK

The flat `io.github.dp3510.core.interfaces` package no longer exists. `core/CHANGELOG.md` records that all `Lx*Int` contracts moved to role subpackages (`interfaces.lifecycle|commands|terminal|progress|logging|execution|configuration|performance|modules|environment|network|registry`); every importer must update imports and there are no forwarding stubs. Confirmed on disk: `core/core/src/main/java/io/github/dp3510/core/interfaces/` contains only subpackage directories.

The SDK has 37 flat `interfaces.*` imports across ~20 files, all of which fail to compile against a snapshot rebuilt from `1121ceb`/`8aced6a`:

| SDK import (flat) | New package | SDK files |
|---|---|---|
| `LxAppStarterInt` | `interfaces.lifecycle` | `main/L1AppStarter.java`; test `L1AppStarterTest.java` |
| `LxEnvironmentInt` | `interfaces.environment` | `main/L1AppStarter.java`, `builders/L1ModuleBuilderController.java`, `loaders/L1DataLoadController.java`, `loaders/env/secrets/BaseSecretsEnvLoader.java`, `.../VaultSecretsEnvLoader.java`, `.../InfrastructureSecretsEnvLoader.java`, `builders/env/modules/InfrastructureModuleBuilder.java`; tests `L1AppStarterTest.java`, `InfrastructureModuleBuilderTest.java` |
| `LxSecretStoreInt` | `interfaces.environment` | `tools/infra_plane/main/InfraPlaneAdapter.java`, `loaders/remote/secrets/InfrastructureSecretsLoader.java`, `loaders/env/secrets/{Infrastructure,Vault}SecretsEnvLoader.java`, `tools/infra_plane/request_builders/{BaseRequestsBuilder.java, AnyDataRequestsBuilder.java, OwnedEntitesRequestsBuilder.java, AdditionlRequestsBuilder.java}`; tests `VaultSecretsEnvLoaderTest.java`, `L1DataLoadControllerTest.java`, `InfrastructureSecretsEnvLoaderTest.java`, `InfrastructureSecretsLoaderTest.java`, `RequestsBuilderContractTest.java`, `FailingPutSecretStore.java`, `L1AppStarterTest.java` |
| `LxProgressControllerInt`, `LxProgressSessionInt`, `LxProgressTaskInt` | `interfaces.progress` | `main/L1AppStarter.java`; test `L1AppStarterTest.java` |
| `LxCommandInt`, `LxNonInteractiveCommandInt` | `interfaces.commands` | `commands/modules_secrets_management/LoadInfrastructureSecretsCommand.java`, `commands/main/L1HelpCommand.java`, `commands/status/{InfrastructureStatusCommand.java, L1AllCommandStatus.java}` |
| `LxAppActivityInt`, `LxStoppableInt` | `interfaces.lifecycle` | test `L1AppStarterTest.java` |
| `LxLogSinkInt` | `interfaces.logging` | test `L1AppStarterTest.java` |

All other SDK core imports resolve to paths that still exist unchanged: `core.core.{ModuleManager,CoreStarterModule}`, `modules.{MainModule,VaultModule,ClientsModule}`, `terminal.TerminalModule`, `terminal.available_commands.{main.HelpCommand,status.AllStatusCommand}`, `secrets.SecretManagerModule`, `tools.{EnvironmentModule,Output}`, `tools.debugging.{ProcessingResult,LogOutputModule}`, `tools.network.NetworkRequestSenderModule`, `tools.adapters.VaultServerAdapterModule`, `tools.progress.{TerminalProgressRunnerModule,TerminalProgressMode,TerminalProgressState,TerminalProgressStatus}`.

### 2.4 Signature/API compatibility (still compatible)

- `ModuleManager` keeps every facade method the SDK calls: `getEnvironment`, `getMainModule`, `getVaultModule`, `getClientsModule`, `getSecretManager`, `getTerminal`, `getTerminalProgressController`, `getAdditionalModules(key)`, `addAdditionalModule`, `getCustomHttpClient`, `getDefaultHttpClient`, `getTrustEveryOneHttpClient`.
- `TerminalModule.placeCommand/replaceCommand/removeCommand` retained. New commands exist: `$ gc`, `$ prf-stats`, `$ exe-stats`, `$ exe-status`, `$ log-sessions`, `$ log-audit`, `$ env`, `$ env-var`, `$ env-edit`; `$ all-stats` and `$ help` still exist so SDK `replaceCommand` calls keep working.
- `NetworkRequestSenderModule(HttpClient)` ctor and `trySend(request, bodyHandler)` retained; `VaultServerAdapterModule.fetchSecrets(client, secretManager, pathKey, tokenKey)` retained.
- `LxEnvironmentInt.parse*` methods used by SDK builders/loaders unchanged.
- `LxProgressSessionInt.advanceStep()` still exists; session/controller contracts gained optional description and parent-aware overloads and `fetchActiveStates()` — additive only.

### 2.5 Behavior-changing items for the SDK

- HTTP client fallback policy: `TRUST_EVERY_ONE_HTTP_CLIENT` is no longer an implicit fallback for core `NetworkSecretsLoaderModule.fetchSecrets` and is excluded unless `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true`. SDK `HttpClientsFallbackHandler.executeWithFallback` still tries trust-every-one whenever the client exists — SDK behavior diverges from core's hardened policy; adoption decision needed.
- HTTP response body caps: `HTTP_RESPONSE_MAX_BODY_BYTES` and `HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES`; oversized bodies fail at `[body-read]`.
- Retry knobs: `HTTP_REQUESTS_RETRY_DELAY_MS`, `_BACKOFF_BASE_MS`, `_BACKOFF_MAX_MS`, `_JITTER_MS`, `_RETRYABLE_FAILURE_STAGES` on `ClientsModule`; retry notices log `WARNING` not `MESSAGE`.
- Universal registry backing: module/command/secret stores backed by registry stores. `SecretManagerModule.put("", …)` now rejected; `placeCommand` emits more INFO lines; `storeFixedRootModule` validates type/key pairs; concrete `getRegistryStore()` accessors exist but must not be used in production.
- Secret store races fixed: rotation zeroes old arrays; vault secret paths redacted from logs; Vault JSON no longer retained.
- `ModuleManager.resetForTests()` added — SDK tests should adopt it instead of manual static-state cleanup where possible.
- `LogStatus.CORE` new enum constant — reserved for core milestones; SDK should keep using `MESSAGE` for L1 banner lines.
- Async file logging: bounded queue; hard kill can lose the tail — runtime docs note.
- OOM degraded mode: `ModuleManager.isOutOfMemoryDetected()`, `$ runtime-status`; shed guards skip progress-session creation while degraded — `L1AppStarter` progress path may get error results in degraded JVMs.
- `$ allsec-stats` alias removed — SDK never referenced it; `$ sec-stats` remains.
- Log event interception pipeline: `LogOutputModule.emitEvent`, `registerLogInterceptor` — optional adoption.
- Execution framework + perf module surface `$ exe-stats`, `$ exe-status`, `$ prf-stats`, `$ gc` — free additions surfaced through core's `$ all-stats`/help; SDK help/status outputs should be re-verified.

### 2.6 New env vars relevant to SDK env templates/docs

`CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED`, `DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED`, `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED`, `HTTP_REQUESTS_RETRY_*`, `HTTP_RESPONSE_MAX_BODY_BYTES`, `HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES`, `EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS`.

## 3. Implementation implications for planners

1. Mandatory first step: rewrite flat `interfaces.*` imports to role subpackages.
2. Rebuild/install order unchanged: `mvn install` core first, then SDK; pom version already matches.
3. Adopt `ModuleManager.resetForTests()` in SDK tests where it safely replaces manual state snapshots.
4. Decide `HttpClientsFallbackHandler` alignment: keep explicit 3-client fallback or adopt core flag-gated policy.
5. Re-verify command surface and refresh L1 help/status/docs for new core commands and removed alias.
6. Docs: mirror core per-argument docs for new env vars and update terminal docs; keep `MESSAGE` for L1 milestones.
7. Optional adoption: log interceptors, registry stores for SDK-owned collections, execution framework, build profiles.
8. All work on `dev` first per repo rules.

## 4. Contradictions, risks, and open questions

- The SDK currently compiles only if local `~/.m2` still holds the old snapshot; a fresh core install breaks compilation until imports are migrated.
- `origin/main` = `1121ceb` contains only the merge commit after `8aced6a`; no extra commits.
- `Processing` alias moved to `interfaces.lifecycle` — SDK does not import it.
- Secret-store locked-store error paths are documented as unreachable through public API today — low risk.
- Core docs still contain `docs/2.0.0/` alongside the evergreen tree; SDK should treat its `docs/2.0.0/` as frozen archive and add evergreen docs above it if mirroring.

## 5. Sources inspected

- SDK `.git/logs/HEAD`, `.git/packed-refs`, `infra-plane-integration-sdk/pom.xml`, SDK sources/tests/docs.
- Core `.git/logs/HEAD`, `.git/logs/refs/remotes/origin/main`, `.git/refs/**`, `packed-refs`, `CHANGELOG.md`, `core/core/src/main/java/io/github/dp3510/core/**`, `core/docs/2.0.0/arguments/**`, `core/japicmp-baseline.sh`.
- Orchestrator git verification: `git diff --name-only 02cb6de..7b8207a | wc -l` = `0`; `git log --oneline 8aced6a..1121ceb` = only merge `1121ceb`.
