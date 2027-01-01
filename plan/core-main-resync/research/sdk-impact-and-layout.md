# Research: SDK impact & layout analysis for core-main resync

## 1. Mandate and scope

Assess (a) impact on `infra-plane-integration-sdk` (dev @ f66a1a4) of core API changes on latest `main`, and (b) code-organization gaps vs core conventions. Authorized roots: SDK repo (artifact writes) and `…/sdks/core` (read-only).

**Caveat:** subagent had no git exec capability — core was inspected on its `dev` working tree. Orchestrator verified afterward: `git diff origin/main dev` is empty, so dev tree ≡ origin/main tree; all core evidence below is valid for `origin/main` @ `817ba0a`.

## 2. Confirmed facts

### 2.1 Versions
- SDK depends on `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` — `infra-plane-integration-sdk/pom.xml:76-79`. SDK itself is `2.0.0-beta-01-SNAPSHOT` (pom:9).
- Core is also `2.0.0-beta-01-SNAPSHOT` — `core/core/pom.xml:10`. No version bump needed; resync = rebuild/install new SNAPSHOT.
- Core now resolves its version from `core-version.properties` via `CoreVersion.get()` (`core/.../core/CoreVersion.java:11-33`); no `MainConfigurations.CORE_VERSION` coupling affects the SDK.

### 2.2 SDK usage of core surfaces
- **HTTP clients / trust-all fallback:** `tools/clients/HttpClientsFallbackHandler.java` reads `ModuleManager.getCustomHttpClient()/getDefaultHttpClient()/getTrustEveryOneHttpClient()` (lines 21-23, 51-53) and `ModuleManager.getClientsModule()` → `ClientsModule.ARE_SET`, `CUSTOM_/DEFAULT_/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` (lines 57-67). All getters/fields exist in core: `ModuleManager.java:262,515,522,529`; `ClientsModule.java:29,34,39,68`.
  - **Gap:** core `ClientsModule` now has `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` double opt-in (`ClientsModule.java:45`) plus retry fields (`HTTP_REQUESTS_RETRY_*`, `HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES`, `HTTP_BODY_READER_POOL_SIZE`, lines 47-67). The SDK fallback honors only `*_FALLBACK_ENABLED`; it does **not** consult `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` before selecting the trust-all client — decide whether that is intentional (build-time vs send-time guard) or a security resync item.
- **NetworkRequestSenderModule:** `InfraPlaneAdapter.java:16,137-141` calls `new NetworkRequestSenderModule(client).trySend(request, bodyHandler)`. `NetworkRequestSenderModule(HttpClient)` still exists (`tools/network/NetworkRequestSenderModule.java:130`), `trySend(HttpRequest, BodyHandler)` at :455/:467. Core added a no-arg ctor that resolves `ModuleManager.getPreferredHttpClient()` at send time (`:121-134,169-179`) — SDK's manual client iteration is compatible but does not use the new preferred-client path.
- **Secrets:** `ModuleManager.getSecretManager()` → `LxSecretStoreInt` (`ModuleManager.java:443`; used at `InfraPlaneAdapter.java:57`, `InfrastructureSecretsLoader.java:56,91`, env loaders). `secretManager.put(name, char[])` / `exist` / `remove` used with `char[]` (`InfrastructureSecretsLoader.java:61,66,96,128-129`) — matches `LxSecretStoreInt` in `interfaces/environment/`.
- **Registry:** no SDK reference to `core.registry.*`, `RegistryManager`, or `RegistryUnlockToken` — grep clean. SDK tests use `ModuleManager.getModuleRegistry().storeModule(LxSecretStoreInt.class, …)` (e.g. `InfrastructureSecretsEnvLoaderTest.java:111`); `getModuleRegistry()` exists at `ModuleManager.java:83`. Core still contains `registry/RegistryModule.java`, `registry/RegistryManagerModule.java`, `security/RegistryUnlockTokenTypeModule.java` on main — SDK unaffected.
- **Terminal/commands:** `ModuleManager.getTerminal()` (`ModuleManager.java:951`), `TerminalModule.placeCommand/replaceCommand` (`TerminalModule.java:134,159`) — used by `setters/L1CommandSetter.java:22,56,72,77,93`.
- **ModuleManager additional modules:** `getAdditionalModules`/`addAdditionalModule` (`ModuleManager.java:411,415`) — used at `L1AppStarter.java:83-88`, `L1ModuleBuilderController.java:37,40`, `InfraPlaneAdapter.java:55`, `InfrastructureStatusCommand.java:19`, loaders.
- **Logging:** `ProcessingResult`/`LogStatus` throughout; `LogOutputModule.getInstance().printCommandOutput` (`commands/main/L1HelpCommand.java:9,42`); `core.tools.Output` imported by help/status commands. No SDK use of `LogEventCategory`, `FileLoggingModule`, or core-events channel — no impact.
- **Progress:** `L1AppStarter.java:48-55` uses `ModuleManager.getTerminalProgressController()` (`ModuleManager.java:578`), `TerminalProgressRunnerModule`, `LxProgressSessionInt/TaskInt` — all present.
- **Other:** `CoreStarterModule(String, LxEnvironmentInt)` ctor exists (`CoreStarterModule.java:38`); `VaultServerAdapterModule.fetchSecrets(HttpClient, LxSecretStoreInt, String, String)` matches (`tools/adapters/VaultServerAdapterModule.java:25-30`); `ModuleManager.getObjectMapper()` (:508) used by `ResponseHandler.java:74`; `interfaces.*` role subpackages (environment, lifecycle, logging, progress) all present.

**Conclusion:** no compile-breaking core API surface found for every symbol the SDK references. The resync's substantive item is behavioral — the trust-all `OVERRIDE` flag and the new preferred-client/retry machinery.

### 2.3 Package organization vs core
SDK packages (24 files): `builders/{,env/modules}`, `commands/{main,modules_secrets_management,status}`, `loaders/{,env/secrets,remote/secrets}`, `main`, `modules`, `setters`, `tools/{clients,infra_plane/{main,recovery,request_builders},response_handlers}`.
Core top-level packages: `builders/{,clients,env/modules}`, `core`, `execution`, `interfaces/*` (11 role subpackages), `lifecycle`, `loaders/{env/secrets,remote/secrets}`, `modules/{,perf}`, `registry`, `secrets`, `security`, `setters`, `terminal`, `tools/{adapters,debugging,network,performance,progress,security}`.

Divergences:
- SDK has no `interfaces/` — `HttpClientsFallbackHandler.ClientOperationInt` is a nested interface; core convention would place SPIs in an `interfaces` package.
- `HttpClientsFallbackHandler` lives in `tools/clients/`; core puts HTTP-client construction under `builders/clients/` and server adapters under `tools/adapters/` — consider `tools/adapters/` for `InfraPlaneAdapter` (currently `tools/infra_plane/main/`).
- No `configs/` package: `InfrastructureModule` doubles as the env-config module.
- Typo'd identifiers persisted per style rule (`AdditionlRequestsBuilder`, `OwnedEntitesRequestsBuilder`).

### 2.4 Test organization
- SDK: 14 test files, **all flat** in the root test package; one helper (`FailingPutSecretStore`).
- Core: mirrors main package tree, plus `fault/` harness (`fault/http/StubHttpClient`, `ScriptedHttpClient`, `HangingHttpClient`; `fault/modules/` fakes; `FaultPolicy`, `ModuleFaultSupport`), `jcstress/` stress tests, root-level `TestSupport`, and `src/jmh/java` benchmarks.
- SDK pom already has identical tag-tier profiles and JaCoCo config (`infra-plane-integration-sdk/pom.xml:49-53, 171-199, 297-323` vs core `pom.xml:50-53, 244-272, 444-470`). **SDK lacks:** japicmp baseline (`core/japicmp-baseline.sh`, `pom.xml:274-330`), JMH (`benchmarks` profile, jmh deps, src/jmh), JCStress (`jcstress` profile + `jcstress/` tests), PIT `mutation` profile (`pom.xml:530-588`), `build-helper` extra test sourceSet.

### 2.5 Docs tree
- SDK `docs/`: `2.0.0/`, `api/`, `architecture/`, `development/`, `guides/`, `operations/`, `reference/`, `DOCUMENTATION_STANDARDS.md`, `MIGRATION_MAP.md`.
- Core `docs/` adds top-level `core/` (bootstrap, execution, logging, modules, network, performance, terminal) and `testing/`; has `reference/conventions/`. Both keep `tools/docs/check-docs.sh` toolchain. SDK could add a `docs/testing/` page mirroring core once tiers are used.

### 2.6 CI
- Same three jobs (verify, docs, vulnerability-scan), same schedule/filters. **Gaps:** core pins all actions by SHA (`ci.yml:26,49,59,76,109`); SDK uses floating tags `@v4`, `@v0.36.0` (`sdk ci.yml:26,49,55,68,82,85,109,118,151,163`). SDK correctly adds core checkout+`mvn install -DskipTests` steps — CI already builds against core `main` HEAD.

### 2.7 expl/
- SDK `expl/` mirrors core's (`consumer-maven`, `docker/`, `downstream/`, `environment/`, `vault/`) and adds `access-policy/`, `remote-config/`, `remote-report/` guides. Parity is good; no structural gap.

## 3. Implementation implications for planners

1. Resync is primarily **verification + behavior alignment**, not API repair: run SDK build against `origin/main` core to confirm; every SDK-referenced symbol exists on dev.
2. Decide on `TRUST_EVERYONE_HTTP_CLIENT_OVERRIDE` handling in `HttpClientsFallbackHandler` (security invariant).
3. Consider migrating `InfraPlaneAdapter`/`InfrastructureSecretsLoader` to no-arg `NetworkRequestSenderModule` + `getPreferredHttpClient()` to inherit core's retry policy — or document why the manual fallback is retained.
4. Organization hardening options: `tools/adapters/InfraPlaneAdapter`, an `interfaces/` (or `spi/`) package, mirrored test packages, `fault/` harness adoption for fallback tests, pinned CI SHAs, and optionally japicmp/jcstress/JMH scaffolding for parity.

## 4. Contradictions, risks, and open questions

- `RegistryUnlockToken` NOT deleted on main (present in `security/RegistryUnlockTokenTypeModule.java` and registry classes) — earlier assumption corrected.
- SDK `processing()`/`processingWithResult()` dual-method pattern vs core `Lx*Int` contracts — verify `LxAppStarterInt` signature on main unchanged.
- Whether adopting `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` in SDK fallback is required is a user decision, not a research finding.

## 5. Sources inspected

SDK: `infra-plane-integration-sdk/pom.xml`; `src/main/java` (all 24 files, esp. `tools/clients/HttpClientsFallbackHandler.java`, `tools/infra_plane/main/InfraPlaneAdapter.java`, `loaders/remote/secrets/InfrastructureSecretsLoader.java`, `main/L1AppStarter.java`, `setters/L1CommandSetter.java`); `src/test/java` (14 files); `docs/`; `.github/workflows/ci.yml`; `expl/`; `tools/docs/`.
Core (dev tree ≡ origin/main): `core/pom.xml`; `core/core/ModuleManager.java`, `CoreStarterModule.java`, `CoreVersion.java`; `modules/ClientsModule.java`; `tools/network/NetworkRequestSenderModule.java`; `tools/adapters/VaultServerAdapterModule.java`; `terminal/TerminalModule.java`; `tools/` + `interfaces/` trees; `src/test/java` tree; `src/jmh`; `japicmp-baseline.sh`; `docs/`; `.github/workflows/ci.yml`; `expl/`.
