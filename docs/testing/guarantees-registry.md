# Engineering Guarantees Registry

**Source:** `io.github.dp-3510:infra-plane-integration-sdk` — whole artifact (registry spans `main/`, `builders/`, `loaders/`, `setters/`, `commands/`, `modules/`, `tools/`)
**API surface:** [api/](../api/) component and group pages
**Audience:** contributors, reviewers, integrators auditing behavioral guarantees

## Purpose

This page is the published, condensed form of the Engineering Guarantees
Registry for the SDK. Every row maps one engineering guarantee to the code
that enforces it and the test class(es) that prove it, so reviewers and
consumers can answer "what does the SDK promise, and what proves the
promise?" without re-deriving coverage from the test tree.

Core-owned guarantees the SDK inherits (HTTP retry policy, response body
caps, secret-store wiping, terminal rendering) are enforced and proven in the
core repository — they are noted where the SDK's surface depends on them,
but their proving tests live in `DP-3510/core`, not here.

## How to read the status column

| Status | Meaning |
|--------|---------|
| `covered` | Dedicated test class(es) exist, pass in `mvn clean verify`, and assert the guarantee's observable contract. |
| `partial` | Coverage is indirect, thin, or in-flight — never silently upgraded. See the note column for what is missing. |
| `documented-limitation` | An accepted, documented bound of the guarantee (a recorded decision, not a defect). Tests pin the current behavior where they exist. |

Test class names are short forms; test sources live under
`infra-plane-integration-sdk/src/test/java/io/github/dp3510/infra_plane_integration_sdk/`
in subpackages mirroring the `src/main` package layout (see
[README.md](README.md)). Enforcing entries name the primary class.

## L1 bootstrap & lifecycle

| Guarantee | Enforcing code | Proving test(s) | Status |
|-----------|----------------|-----------------|--------|
| `L1AppStarter` boots the L0 core layer first via `CoreStarterModule` and aborts with an error `ProcessingResult` when core bootstrap fails. | `main.L1AppStarter.processingWithResult` | `L1AppStarterTest` (`processingIsVoidAndProcessingWithResultReturnsBooleanResult`, `fullBootstrapWithoutTerminalSucceedsWithWarningSkip`) | covered |
| The L1 pipeline runs inside a `TerminalProgressRunnerModule` session named `l1-bootstrap` and emits the `<=== L1 INFRA-PLANE-INTEGRATION-SDK ... ===>` `LogStatus.MESSAGE` banners. | `main.L1AppStarter` progress task | `L1AppStarterTest` (`RecordingProgress`/`RecordingProgressController` fakes) | covered |
| `MAIN_MODULE_CORE_AUTO_START=false` short-circuits the L1 pipeline with a success result after the core step. | `main.L1AppStarter` `CORE_AUTO_START` gate | `L1AppStarterTest.autoStartDisabledReturnsSuccessAfterFirstStep` | covered |
| A failed L1 integration step (command setter, adapter registration, env or remote secret load) turns the whole bootstrap result into an error — no silent partial success. | `main.L1AppStarter` `integrationStepsFailed` aggregation | `L1AppStarterTest.missingAuthClearKeyFailsBootstrapWithoutInterruption` | covered |
| `L1ModuleBuilderController` builds `InfrastructureModule` from the environment and registers the `"infrastructure-module"` and `"infra-plane-response-parser"` additional modules; build failure aborts with an error result. | `builders.L1ModuleBuilderController.buildAdditionalModules` | `L1ModuleBuilderControllerTest` (`buildsAdditionalModulesIntoModuleManager`, `failsWhenEnvironmentVariablesAreMissing`) | covered |
| `L1ModuleBuilderController.buildCoreConfigModules` explicitly builds core's `SecurityModule`, `ProgressModule` and `ExecutionModule` through core's env builders and upserts them into the typed module registry (`storeModule`) during `l1-bootstrap`, before the L1 additional modules; the upsert is idempotent, a build/register failure aborts bootstrap with an `ERROR` result, and all three are retrievable via `ModuleManager.getModule(...)` with `ARE_SET=true`. | `builders.L1ModuleBuilderController.buildCoreConfigModules` + `placeCoreConfigModule`; invoked from `main.L1AppStarter` | `L1ModuleBuilderControllerTest` (`buildsCoreConfigModulesIntoModuleManager`, `coreConfigModulesWiringIsIdempotent`, `failsCoreConfigModulesOnInvalidEnvironmentValue`); `L1AppStarterTest.fullBootstrapWithoutTerminalSucceedsWithWarningSkip` asserts all three typed modules | covered |
| `"infra-plane-adapter"` is registered exactly once; a pre-existing registration logs a WARNING skip, a failed registration fails the bootstrap. | `main.L1AppStarter` adapter-registration block | `L1AppStarterTest` full-bootstrap test asserts the registered module key | covered |
| `MAIN_MODULE_FAILSAFE_MODE=true` keeps a non-daemon terminal alive on every `L1AppStarter` failure exit (core start, L1 steps, exception path) via core's `TerminalKeepAliveModule`, returning the original failure result; the keep-alive terminal carries core built-ins only — no L1 commands — and an engaged keep-alive suppresses later `status != 0` shutdowns. `MAIN_MODULE_NEVER_TERMINATE_MODE` governs `ShutdownControllerModule.shutdown` only; neither flag reaches `System.exit`. | `main.L1AppStarter.tryFailsafeTerminalKeepAlive` + core `TerminalKeepAliveModule`/`ShutdownControllerModule` | `L1AppStarterTest` failsafe block (`failsafeModeKeepsTerminalAliveOnCoreStartFailure`, `failsafeModeKeepsTerminalAliveOnL1BootstrapFailure`, `failsafeModeAbsentLeavesTerminalUninitializedOnCoreStartFailure`, `failsafeModeFalseLeavesTerminalUninitializedOnL1BootstrapFailure`, `failsafeModeUnparsableFallsBackToDisabled`, `failsafeModeDoesNotEngageOnAutoStartDisabledSuccess`) | covered |
| `CORE_DEFAULT_PRESET_FALLBACK` is core-owned and applies only to core's L0 module-group builds; the SDK pins that it never reaches the direct `builder.build()` calls in `buildCoreConfigModules()` — a failed Security/Progress/Execution build still fails L1 bootstrap. | `builders.L1ModuleBuilderController.buildCoreConfigModules` (direct `build()` calls) | `L1ModuleBuilderControllerTest.coreDefaultPresetFallbackDoesNotRescueDirectBuilds` | covered |
| `L1CommandSetter` registers `$ help` and `$ all-stats` via `replaceCommand` and `$ infra-stats` / `$ ld-infr-sec` via `placeCommand`; a null terminal module is a WARNING skip, not a failure. | `setters.L1CommandSetter.processingWithResult` + per-group methods | `L1CommandSetterTest` (`absentTerminalIsWarningSkippedWithoutFailure`, `voidProcessingDelegatesWithoutThrowing`, `helpCommandTextContainsCoreAndSdkSectionsWithoutRemovedAlias`) | covered |
| Test isolation uses `ModuleManager.resetForTests()` in `@BeforeEach`/`@AfterEach` of every mutating test class, with all `ModuleManager` fakes reinstalled post-reset inside `@BeforeEach`. | `ModuleManager.resetForTests` (core); adoption in all 12 mutating SDK test classes | Whole suite green under `mvn clean verify` (103 tests) | covered |

## HTTP transport & client fallback

| Guarantee | Enforcing code | Proving test(s) | Status |
|-----------|----------------|-----------------|--------|
| HTTP client fallback honors core `ClientsModule` `*_FALLBACK_ENABLED` flags **only** when `clientsModule != null && clientsModule.ARE_SET`; a missing or unconfigured module applies secure defaults (`custom=true`, `default=true`, `trustEveryOne=false`). | `tools.network.HttpClientsFallbackHandler.executeWithFallback` (ARE_SET guard) | `HttpClientsFallbackHandlerTest` (`skipsTrustEveryOneClientByDefault`, `skipsDisabledTrustEveryOneClient`, `usesTrustEveryOneClientOnlyWhenEnabled`, `skipsDisabledCustomClient`, `skipsDisabledDefaultClient`, `appliesSecureDefaultsForNonConfiguredClientsModule`) | covered |
| The insecure `TRUST_EVERY_ONE_HTTP_CLIENT` is opt-in only and emits a `LogStatus.SECURITY` notice when actually used. | `tools.network.HttpClientsFallbackHandler` candidate block + SECURITY log | `HttpClientsFallbackHandlerTest.usesTrustEveryOneClientOnlyWhenEnabled` (asserts the captured SECURITY line) | covered |
| The trust-all client can exist only when core's build-time double opt-in is satisfied — `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true` together with `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true`, enforced by core's `TrustEveryOneHttpClientBuilder` — and the SDK handler may select it only when `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true` under the `ARE_SET` guard; the handler does not consult OVERRIDE at the use site. | core `TrustEveryOneHttpClientBuilder.build` (build-time gate, proven in core's suite) + `tools.network.HttpClientsFallbackHandler` `*_FALLBACK_ENABLED` consult | `HttpClientsFallbackHandlerTest` flag matrix (`skipsTrustEveryOneClientByDefault`, `skipsDisabledTrustEveryOneClient`, `usesTrustEveryOneClientOnlyWhenEnabled`, `appliesSecureDefaultsForNonConfiguredClientsModule`) | documented-limitation |
| A previously successful client is pinned (`workingClient`) and reused without re-probing; a pinned-client failure clears the pin and falls back; identical clients shared between modules are not duplicated. | `tools.network.HttpClientsFallbackHandler` `workingClient` fast path + identity dedup | `HttpClientsFallbackHandlerTest` (`reusesEstablishedClientWithoutReprobing`, `pinnedClientFailureClearsPinAndFallsBack`, `doesNotDuplicateClientsSharedBetweenModules`) | covered |
| Fallback walks the enabled candidates in order (custom → default → trust-every-one), skipping the just-failed pinned client, and returns the last failure result when every client fails; no available client is an error result, never an exception. | `tools.network.HttpClientsFallbackHandler` candidate loop | `HttpClientsFallbackHandlerTest` (`fallsBackThroughClientsUntilOneSucceeds`, `failsWhenNoClientIsAvailable`, `reportsMissingClients`, `thrownExceptionFallsThroughToNextClient`) | covered |
| `InfraPlaneAdapter` refuses requests with named `ERROR`/`SECURITY` results when required modules or secrets are absent: null `mainModule`/`infrastructureModule`/`IS_CONNECTED_TO_INFRASTRUCTURE`, missing `APP_AUTH_CLEAR_KEY`/`APP_ACCESS_TOKEN` in the secret store, or a missing HTTP client. | `tools.adapters.infra_plane.InfraPlaneAdapter.checkBeforeProcessing` | `RequestsBuilderContractTest.missingClearKeyPropagatesSecurityLogStatus` plus adapter-construction coverage inside `L1AppStarterTest` | partial |
| Programmatic `InfraPlaneAdapter`/secrets-loader HTTP use requires a core-registered `ClientsModule`: since core `adbb204` the 2-arg `NetworkRequestSenderModule.trySend` hard-requires it, so calls outside a full core bootstrap fail every request. | core `NetworkRequestSenderModule` (enforced in core, not SDK code) | No SDK-side test — the precondition is documented in [api/components/InfraPlaneAdapter.md](../api/components/InfraPlaneAdapter.md) | documented-limitation |
| End-to-end HTTP behavior against a real infra-plane server (TLS, mTLS, Vault transport) is not exercised by unit tests; the transport path is proven against in-process fake `HttpClient`s and the bootstrap path by `expl/consumer-maven`. | n/a — coverage boundary | `HttpClientsFallbackHandlerTest` (fake clients), `expl/consumer-maven` local bootstrap test | documented-limitation |

## Request building & body validation

| Guarantee | Enforcing code | Proving test(s) | Status |
|-----------|----------------|-----------------|--------|
| `RequestBodyValidator` rejects null bodies, missing/null nodes, and empty objects/arrays/strings, and accepts populated objects, non-empty strings, and numeric scalars. | `tools.adapters.infra_plane.request_builders.RequestBodyValidator.validate` | `RequestBodyValidatorTest` (9 tests) | covered |
| Request builders URL-encode path/query parameters (including the approve-access endpoint token param and owned-entity ids) and use `PUT` for replace operations, matching the server contract. | `tools.adapters.infra_plane.request_builders.{Base,AnyData,OwnedEntites,Additionl}RequestsBuilder` | `RequestsBuilderContractTest` (`replaceManyByIdUsesPutAsServerExpects`, `replaceByIdUsesPutAsServerExpects`, `approveAccessToEndPointSendsTokenHeadersInCorrectOrder`, `queryParamsAreUrlEncoded`, `approveAccessEndPointParamIsUrlEncoded`, `ownedEntityIdParamIsUrlEncoded`) | covered |
| Null/invalid builder inputs produce error `ProcessingResult`s — never thrown exceptions — and a missing `APP_AUTH_CLEAR_KEY` propagates its `SECURITY` log status to the caller. | `tools.adapters.infra_plane.request_builders.*` + `InfraPlaneAdapter.validateRequestBody` | `RequestsBuilderContractTest` (`nullBodyReturnsErrorResultInsteadOfThrowing`, `nullTokenHeaderReturnsErrorResultInsteadOfThrowing`, `nullJsonNodeIdReturnsErrorResultInsteadOfThrowing`, `nullJsonNodeContentReturnsErrorResultInsteadOfThrowing`, `missingClearKeyPropagatesSecurityLogStatus`) | covered |

## Response handling & recovery

| Guarantee | Enforcing code | Proving test(s) | Status |
|-----------|----------------|-----------------|--------|
| `ResponseHandler` unwraps the infra-plane response envelope: success returns the data node, a failed envelope returns an error carrying the stack trace when present, and a non-success HTTP status fails before parsing with the response body included. | `tools.response_handlers.ResponseHandler` | `ResponseHandlerTest` (`successfulEnvelopeReturnsDataNode`, `failedEnvelopeWithoutStackTraceReturnsError`, `failedEnvelopeWithStackTraceIsCarried`, `nonSuccessStatusCodeFailsBeforeParsing`, `nonSuccessStatusCodeIncludesResponseBody`) | covered |
| Malformed input to the response path degrades to error results: non-envelope bodies produce a meaningful error, a missing `ObjectMapper` returns an error result, and an unknown `LogStatus` value returns an error result. | `tools.response_handlers.ResponseHandler` | `ResponseHandlerTest` (`nonEnvelopeBodyProducesMeaningfulError`, `missingObjectMapperReturnsErrorResult`, `unknownLogStatusReturnsErrorResult`) | covered |
| `DocumentsRecover` extracts `_id` values from arbitrary JSON: top-level ids, ids nested in objects/arrays, scalar-array elements ignored, and deep nesting does not overflow the stack; a null body is rejected. | `tools.adapters.infra_plane.recovery.DocumentsRecover` | `DocumentsRecoverTest` (7 tests incl. `deepNestingDoesNotOverflowStack`, `nullBodyIsRejected`) | covered |

## Secret loading

| Guarantee | Enforcing code | Proving test(s) | Status |
|-----------|----------------|-----------------|--------|
| `InfrastructureSecretsEnvLoader` loads `APP_ACCESS_TOKEN`/`APP_AUTH_CLEAR_KEY` from the environment into the secret store; missing values fail, and a missing secret manager or failed `put` fails with `SECURITY`. | `loaders.env.secrets.InfrastructureSecretsEnvLoader` (+ `BaseSecretsEnvLoader`) | `InfrastructureSecretsEnvLoaderTest` (5 tests) | covered |
| `VaultSecretsEnvLoader` is gated on `VAULT_USE` and `IS_CONNECTED_TO_INFRASTRUCTURE`: disabled Vault skips with success, a disconnected application fails, missing Vault secrets fail, and secret-manager problems are `SECURITY`. | `loaders.env.secrets.VaultSecretsEnvLoader` | `VaultSecretsEnvLoaderTest` (7 tests) | covered |
| `InfrastructureSecretsLoader` loads remote (Vault) secrets into the store, aborts **before** putting anything when the clear key is missing, and reports `SECURITY` for a missing secret manager or failed `put`. | `loaders.remote.secrets.InfrastructureSecretsLoader` | `InfrastructureSecretsLoaderTest` (4 tests) | covered |
| `L1DataLoadController` orchestrates the two phases — `loadEnvSecrets()` then `loadRemoteSecrets()` — and each phase's failure is reported to the bootstrap aggregation. | `loaders.L1DataLoadController` | `L1DataLoadControllerTest` (`loadEnvSecretsLoadsEnvironmentSecrets`, `loadEnvSecretsFailsWhenSecretsAreMissing`) | covered |

## Configuration & command surface

| Guarantee | Enforcing code | Proving test(s) | Status |
|-----------|----------------|-----------------|--------|
| `InfrastructureModuleBuilder` parses all eleven `INFRASTRUCTURE_*`/`IS_*`/`REMOTE_*` variables into `InfrastructureModule`; any missing or invalid variable fails the build, and `REMOTE_SERVICE_REPORT_NAME` does not silently mirror `REMOTE_CONFIG_NAME`. | `builders.env.modules.InfrastructureModuleBuilder` | `InfrastructureModuleBuilderTest` (4 tests) | covered |
| The L1 help command appends the `INFRA-PLANE-INTEGRATION-SDK commands` section (listing `$ all-stats`, `$ infra-stats`, `$ ld-infr-sec`) to core's help text; the removed core alias `$ allsec-stats` is not referenced anywhere in the SDK. | `commands.main.L1HelpCommand`; `setters.L1CommandSetter` | `L1HelpCommandTest` (`commandTextContainsSdkSectionAndRegisteredCommands`, `commandTextDoesNotContainRemovedAlias`, `processingPrintsCommandTextWithoutThrowing`), `L1CommandSetterTest.helpCommandTextContainsCoreAndSdkSectionsWithoutRemovedAlias` + repo-wide `grep -rn "allsec" src` gate | covered |
| `EndPointModule` endpoint path constants and `InfrastructureModule`'s composed `INFRASTRUCTURE_SERVER_ADDR` and secure no-arg defaults are stable contracts consumed by the request builders. | `modules.EndPointModule`, `modules.InfrastructureModule` | `EndPointModuleTest` (5 tests), `InfrastructureModuleTest` (3 tests) | covered |
| `LoadInfrastructureSecretsCommand` runs both secret-load phases through `L1DataLoadController` and reports an `ERROR` result on failure without throwing. | `commands.modules_secrets_management.LoadInfrastructureSecretsCommand.processing` | `LoadInfrastructureSecretsCommandTest.processingDelegatesToDataLoadControllerWithoutThrowing` | partial |
| `$ all-stats` delegates to core `AllStatusCommand` (which aggregates core runtime stats) plus the SDK `InfrastructureStatusCommand`. | `commands.status.L1AllCommandStatus`, `commands.status.InfrastructureStatusCommand` | `L1CommandSetterTest` registration assertions; stats output verified in `L1AppStarterTest` bootstrap | partial |
| Core-owned HTTP knobs the SDK inherits — `HTTP_REQUESTS_RETRY_*`, `HTTP_RESPONSE_*_MAX_BODY_BYTES`, the `*_HTTP_CLIENT_FALLBACK_ENABLED` trio, and the `HTTP_BODY_READER_*` pool/queue/backpressure knobs — are parsed and enforced by core modules; the SDK consumes them through `ClientsModule`/`ModuleManager` getters. | core `ClientsModule`, `NetworkRequestSenderModule`, `HttpResponseBodyReaderModule` | Proven in core's suite; SDK-side consumption proven by `HttpClientsFallbackHandlerTest` flag tests | documented-limitation |

## Build, test & release infrastructure

| Guarantee | Enforcing code | Proving test(s) | Status |
|-----------|----------------|-----------------|--------|
| The default `verify` run excludes tests tagged `slow`, `concurrency`, `integration`; the four opt-in profiles (`slow-tests`, `concurrency-tests`, `integration-tests`, `all-tests`) re-include tiers on demand. No test carries a tag yet, so default and `-Pall-tests` currently run the same set. | `infra-plane-integration-sdk/pom.xml` `test.excluded.groups` + profiles | Profile wiring verified by pom inspection; tier semantics documented in [README.md](README.md) | documented-limitation |
| JaCoCo coverage is advisory-only (HTML/XML/CSV under `target/site/jacoco/`) with no thresholds; CI uploads the report as an artifact. | `infra-plane-integration-sdk/pom.xml` jacoco plugin; `.github/workflows/ci.yml` | `mvn clean verify` generates the report; CI artifact path matches | covered |
| A CycloneDX SBOM (`target/bom.{xml,json}`) is generated on every `package`. | `infra-plane-integration-sdk/pom.xml` cyclonedx-maven-plugin `makeAggregateBom` | `mvn clean verify` produces `target/bom.xml`/`bom.json` | covered |
| Vulnerability scanning is opt-in: `-Psecurity-scan` runs OWASP dependency-check with `failBuildOnCVSS=7` and requires `NVD_API_KEY`; the CI `vulnerability-scan` job adds an ungated Trivy lane and a weekly OWASP lane that repeats the core SNAPSHOT install prelude. | `infra-plane-integration-sdk/pom.xml` `security-scan` profile; `.github/workflows/ci.yml` | CI lanes defined and gated; not executed locally without `NVD_API_KEY` | covered |
| The `release` profile (sources, javadoc, GPG signing) is maintainer-only and never runs in CI; central-publishing metadata is inert until a maintainer deploys with credentials. | `infra-plane-integration-sdk/pom.xml` `release` profile + `central-publishing-maven-plugin` | Pom inspection; process boundary documented in [RELEASING.md](../../RELEASING.md) | documented-limitation |
| The blocking docs gate (`bash tools/docs/check-docs.sh`: markdownlint, link check, mermaid, freshness incl. this registry's Status enum) runs as the `docs` CI job on every push/PR. | `tools/docs/check-docs.sh`; `.github/workflows/ci.yml` `docs` job | `bash tools/docs/check-docs.sh` exits 0 locally and in CI | covered |

## Related

- [README.md](README.md) — suite layout, test tiers, and the post-reset fake reinstall convention
- [development/onboarding.md](../development/onboarding.md) — how to run the proving suites
- [development/maintenance.md](../development/maintenance.md) — registry review and freshness rules
- [api/README.md](../api/README.md) — the public surface under test
- [operations/terminal.md](../operations/terminal.md) — the L1 command surface
- [operations/known-issues.md](../operations/known-issues.md) — documented bounds some rows reference

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-19
