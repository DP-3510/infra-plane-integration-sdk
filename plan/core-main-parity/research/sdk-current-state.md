# Research: sdk-current-state — infra-plane-integration-sdk inventory vs. core parity

## 1. Mandate and scope

Inventory the current state of `/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk` (target, read-only) — layout, sources, tests, docs, examples, build/CI — and identify gaps relative to the `core-main-parity` goal of mirroring core's repository structure, using `/home/main/Projects/Repositories/own/sdks/core` as the authorized read-only comparison root. No files were written or modified by the researcher.

Baseline states confirmed from the initiative's own `PLAN.md`/`STATUS.md`: SDK `dev` == `origin/dev` at `1c72aab` (`Merged 2.0.0-beta-01.`); core `origin/main` is `1121ceb`.

## 2. Confirmed facts

### 2.1 Repository layout

SDK repo root contains: `README.md`, `CHANGELOG.md`, `CODE_OF_CONDUCT.md`, `CONTRIBUTING.md`, `LICENSE`, `NOTICE`, `RELEASING.md`, `SECURITY.md`, `STYLE_GUIDE.md`, `.gitignore`, `.github/` (issue templates, `PULL_REQUEST_TEMPLATE.md`, `dependabot.yml`, `workflows/ci.yml`), `docker/README.md` (stub), `docs/2.0.0/`, `expl/README.md` (stub), `plan/` (this initiative), and the Maven module `infra-plane-integration-sdk/` — the same "repo keeps its project in a same-named subdirectory" convention as `core/core/`.

`expl/` and `docker/` are placeholders only:
- `expl/README.md:1-5` describes intended content but the directory contains only the README; no consumer example, env templates, or vault examples.
- `docker/README.md:1-5` explicitly states the library ships no containers; no dockerfiles, compose files, or env templates.

### 2.2 Main source architecture (24 Java files, one package tree `io.github.dp3510.infra_plane_integration_sdk`)

Layered L1 structure mirroring core's controller/builder/loader/setter pattern:

- `main/L1AppStarter.java` — `implements LxAppStarterInt`; `processing()` delegates to `processingWithResult()` returning `ProcessingResult<Boolean>`; boots `CoreStarterModule` first, then runs a six-step `"l1-bootstrap"` progress session via `TerminalProgressRunnerModule` over `ModuleManager.getTerminalProgressController()`. Steps: build additional modules → register commands → register `infra-plane-adapter` → `loadEnvSecrets` → `loadRemoteSecrets`. Honors `mainModule.CORE_AUTO_START` early-exit.
- `builders/L1ModuleBuilderController.java` — env-injected; registers `"infrastructure-module"` and `"infra-plane-response-parser"` via `ModuleManager.addAdditionalModule`.
- `builders/env/modules/InfrastructureModuleBuilder.java` — parses 11 env vars via `LxEnvironmentInt.parseBoolean/parseString/parsePort`, all-or-nothing `getSuccess()` check, returns `ProcessingResult<InfrastructureModule>`.
- `loaders/L1DataLoadController.java` — `loadEnvSecrets()` → `InfrastructureSecretsEnvLoader`; `loadRemoteSecrets()` → `VaultSecretsEnvLoader` then `InfrastructureSecretsLoader`.
- `loaders/env/secrets/` — `BaseSecretsEnvLoader` (vault gate via `ModuleManager.getVaultModule()`), `InfrastructureSecretsEnvLoader`, `VaultSecretsEnvLoader`; `loaders/remote/secrets/InfrastructureSecretsLoader.java` — remote fetch through `HttpClientsFallbackHandler`.
- `setters/L1CommandSetter.java` — `processingWithResult()`; warning-skips when `ModuleManager.getTerminal()` is null; `replaceCommand("$ help")`, `replaceCommand("$ all-stats")`, `placeCommand("$ infra-stats")`, `placeCommand("$ ld-infr-sec")`.
- `commands/` — `main/L1HelpCommand` (extends core `HelpCommand` text via `Output.formatSection`, implements `LxNonInteractiveCommandInt`), `status/InfrastructureStatusCommand`, `status/L1AllCommandStatus`, `modules_secrets_management/LoadInfrastructureSecretsCommand`.
- `modules/` — `InfrastructureModule` (public final config fields), `EndPointModule` (endpoint constants).
- `tools/clients/HttpClientsFallbackHandler.java` — custom → default → trust-all fallback chain with pinned `workingClient` and SECURITY log on insecure fallback.
- `tools/infra_plane/main/InfraPlaneAdapter.java` — 18 public `ProcessingResult<JsonNode>` methods; sends through `clientsFallbackHandler.executeWithFallback` → `new NetworkRequestSenderModule(client).trySend(request, bodyHandler)`.
- `tools/infra_plane/request_builders/` — `BaseRequestsBuilder` (shared `buildServerUrl`, `encodeQueryParam`, `newRequestBuilder` injecting `Request-Maker-Id`/`Auth-Clear-Key` headers from `LxSecretStoreInt`), plus `AnyDataRequestsBuilder`, `AdditionlRequestsBuilder`, `OwnedEntitesRequestsBuilder`, `RequestBodyValidator`.
- `tools/infra_plane/recovery/DocumentsRecover.java`; `tools/response_handlers/ResponseHandler.java` (uses `ModuleManager.getObjectMapper()`).

Core APIs consumed: `CoreStarterModule`, `ModuleManager`, `TerminalProgressRunnerModule`, `NetworkRequestSenderModule`, `TerminalModule`, `MainModule`, `VaultModule`, `LxEnvironmentInt`/`LxSecretStoreInt`/`LxProgress*Int`/`LxNonInteractiveCommandInt`/`LxAppStarterInt`, `EnvironmentModule`, `Output`, `ProcessingResult`/`LogStatus`, `HelpCommand`, `SecretManagerModule` (tests).

### 2.3 Tests

14 files under `src/test/java/io/github/dp3510/infra_plane_integration_sdk/`, all flat in the root package (no package mirroring): `DocumentsRecoverTest`, `HttpClientsFallbackHandlerTest`, `InfrastructureModuleBuilderTest`, `InfrastructureSecretsEnvLoaderTest`, `InfrastructureSecretsLoaderTest`, `L1AppStarterTest`, `L1CommandSetterTest`, `L1DataLoadControllerTest`, `L1ModuleBuilderControllerTest`, `RequestBodyValidatorTest`, `RequestsBuilderContractTest`, `ResponseHandlerTest`, `VaultSecretsEnvLoaderTest`, plus helper `FailingPutSecretStore`.

Quality is real: `L1AppStarterTest` snapshots/restores the full `ModuleManager` shared state in `@BeforeEach`/`@AfterEach`, ships recording progress fakes, and stubs `LogOutputModule` sink. `RequestsBuilderContractTest` asserts server-contract regressions. No `src/test/resources`, no `src/jmh`, no `@Tag` tiers, no fault-injection/jcstress/mutation harness.

### 2.4 Documentation

- `docs/2.0.0/` versioned tree only: `README.md`, `getting-started.md`, `known-issues.md`, `arguments/` (11 infrastructure vars + 2 secrets), `components/` (12 class docs + README), `terminal/`, `integration/`, `usage/`.
- Root governance docs present: CHANGELOG, CONTRIBUTING, RELEASING, SECURITY, STYLE_GUIDE, CODE_OF_CONDUCT, NOTICE.
- Missing vs core: evergreen docs tree, `docs/api/`, per-area `examples/`, architecture section, documentation standards/templates/freshness tooling.

### 2.5 Build and CI

SDK `pom.xml`: `io.github.dp-3510:infra-plane-integration-sdk:2.0.0-beta-01-SNAPSHOT`, Java 21, enforcer `[21,22)` Java / `[3.8,)` Maven, Spring Boot `4.2.0` BOM + jackson-bom `3.3.0`, dep `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT`, compiler `-Xlint:all -Werror`, surefire `useModulePath=false`, jar `Automatic-Module-Name`, JaCoCo 0.8.16.

SDK CI: single `verify` job, triggers on push/PR to `main` only + dispatch; checks out `DP-3510/core`, installs core with `-DskipTests`, runs SDK verify, uploads JaCoCo artifact.

SDK lacks core quality layers: JUnit tag tiers/profiles, JMH/jcstress/PIT/security-scan/release profiles, central-publishing, CycloneDX SBOM, japicmp baseline, explicit JaCoCo formats, docs CI job, vulnerability scan.

Confirmed bug: `.github/dependabot.yml` declares Maven `directory: /core` — should be `/infra-plane-integration-sdk`.

### 2.6 Core-side structure the SDK partially has

Core mirrors test packages to source packages plus flat cross-cutting tests and harnesses. SDK tests are flat-only — acceptable for 14 files, but package mirroring is the core convention as the suite grows.

## 3. Implementation implications for planners

1. No core API migration is needed for version alignment; the required compile fix is the flat `interfaces.*` import migration documented in `core-main-changes.md`.
2. Highest-value parity gaps: CI `dev` triggers, dependabot fix, `.gitignore`/`AGENTS.md` parity, STYLE_GUIDE SDK adaptation, docs tooling/gate, evergreen docs tree, `expl/` population, test tiers/profiles, build/release engineering parity where applicable.
3. `expl/` should include SDK-specific remote-config, remote-report, and infra-plane access-policy examples that core deliberately omits.
4. JMH/jcstress/PIT adoption for a ~24-class SDK is likely overkill unless a concrete hot/race/error surface is identified; document deferral if not adopted.
5. Version/changelog: parity work can use the existing `[2.0.0-beta-01-SNAPSHOT] - Unreleased` section unless planners decide otherwise.

## 4. Contradictions, risks, and open questions

- Dependabot misconfiguration is a defect.
- CI never runs on `dev` while repo rules mandate dev-first workflow.
- STYLE_GUIDE contains verbatim core references needing SDK adaptation.
- Whether `plan/` should be committed or gitignored needs a decision; core gitignores `plan/`.
- Docker scope: core ships a consuming-app template; SDK currently points to `docker-images`. Keeping the stub may be correct; document deferral.
- Freshness lint only scans `docs/**`; frozen `docs/2.0.0/` is exempt, so footers are needed only on new evergreen pages.
- japicmp baseline may be premature for SDK pre-release; verify behavior before mirroring.

## 5. Sources inspected

- SDK: `README.md`, `CHANGELOG.md`, `RELEASING.md`, `expl/README.md`, `docker/README.md`, `.github/{dependabot.yml,workflows/ci.yml}`, `infra-plane-integration-sdk/pom.xml`, `docs/2.0.0/**`, `plan/core-main-parity/{PLAN.md,STATUS.md}`.
- SDK sources/tests: all `src/main` files and `src/test` files listed above.
- Core: `core/pom.xml`, `.github/workflows/ci.yml`, `.github/dependabot.yml`, `.markdownlint-cli2.jsonc`, `core/japicmp-baseline.sh`, full tracked-file listings of `src/main`, `src/test`, `src/jmh`, `docs/`, `expl/`, `docker/`, `tools/docs/`.
