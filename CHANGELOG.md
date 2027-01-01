# Changelog

All notable changes to the infra-plane-integration-sdk are documented in this file.

## [2.0.0-beta-01-SNAPSHOT] - Unreleased

### Added

- `InfraPlaneAdapter` surface for the approved infra-plane universal API
  expansion: GridFS binary-artifact methods (`placeBinaryArtifact` for
  `InputStream` and `byte[]`, `fetchBinaryArtifact` returning a streamed
  `BinaryArtifactContent`, `fetchBinaryArtifactMetadata`,
  `existBinaryArtifactById`, `removeBinaryArtifactById`) backed by the new
  `BinaryArtifactRequestsBuilder`, plus the JSON endpoints `createCollection`,
  `upsertDocById` and `incrementDocField`. Binary payloads stream end to
  end — `BodyPublishers.ofInputStream` uploads and
  `HttpResponse.BodyHandlers.ofInputStream` downloads; payloads are never
  buffered as `String`/`byte[]` envelopes. `fetch-binary` is a GET whose
  `200` streams raw `application/octet-stream` while every non-2xx carries
  the JSON error envelope, parsed by the new `ResponseHandler.handleBinary`.
- Evergreen documentation tree under `docs/` — guides (getting-started,
  configuration, integration), API component reference, operations
  (terminal commands, known issues, platform support), configuration-variable
  reference, testing guarantees registry, and development docs — enforced by
  the `tools/docs/check-docs.sh` markdownlint/link/Mermaid/freshness gate. The
  frozen `docs/2.0.0/` snapshot is unchanged.
- Runnable and documentation examples under `expl/`: environment
  `.env.example` templates, downstream and Vault expectations,
  SDK-domain remote-config/remote-report/access-policy notes, and a
  compilable `expl/consumer-maven` consumer example.
- Repository governance files: `AGENTS.md` and an SDK-adapted `STYLE_GUIDE.md`.
- Maven quality profiles: opt-in test tiers (`slow-tests`,
  `concurrency-tests`, `integration-tests`, `all-tests`), a `-Psecurity-scan`
  OWASP dependency-check profile, CycloneDX SBOM generation, a maintainer-only
  `-Prelease` profile (sources/Javadoc/GPG), and Maven Central publishing
  metadata.
- CI coverage for the `dev` branch, a patch-whitespace gate, a blocking docs
  check job, and a weekly vulnerability scan (Trivy plus the gated OWASP lane).
- Core environment-variable reference pointer pages for
  `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`, `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`
  and `HTTP_BODY_READER_POOL_SIZE` under
  `docs/reference/configuration/variables/core/`, plus an `interfaces.security`
  record in the unused-contract-groups list of `docs/api/interfaces.md`.
- Package-mirrored test tree under `src/test` (13 test classes moved into
  directories matching their production packages) and new coverage for the
  trust-all flag matrix, the POST-method retry pinning and the previously
  uncovered `L1HelpCommand`, `EndPointModule`, `InfrastructureModule` and
  `LoadInfrastructureSecretsCommand` classes — 93 tests in total.
- L1 bootstrap now explicitly builds and registers core's `SecurityModule`,
  `ProgressModule` and `ExecutionModule` through core's own env builders and
  `ModuleManager.getModuleRegistry().storeModule`, so the SDK owns the wiring
  of the `SECURITY_*`, `TERMINAL_PROGRESS_*` and `EXECUTION_MODULE_*`
  configuration surfaces instead of relying on the L0 auto-build alone. The
  `l1-bootstrap` progress session now runs seven steps, and three new unit
  tests bring the suite to 96 tests in total.
- Deployable `.env` presets under `docker/<preset>/` covering only the
  SDK's own L1 env surface (the 11 infrastructure variables and the SDK
  secret variables): `minimal`, `env-secrets`, `vault-secrets`,
  `remote-config` and `remote-config-report`, each a self-contained
  directory with per-file `.md` rationale. Core module env vars remain the
  L0 deployment's responsibility.
- `L1AppStarter` now honors core's `MAIN_MODULE_FAILSAFE_MODE` on every
  bootstrap failure exit (core-start failure, missing progress controller,
  L1-step failure and the outer exception path): when enabled, a
  non-daemon keep-alive terminal stays alive for operator access via
  `TerminalKeepAliveModule.ensureNonDaemonTerminalAlive()` and the original
  failure result is returned unchanged. The keep-alive terminal carries
  core built-in commands only — L1 commands are not registered on it.
- Documentation for core's survivable-mode and console-gating env surface:
  pointer pages for `MAIN_MODULE_FAILSAFE_MODE`,
  `MAIN_MODULE_NEVER_TERMINATE_MODE`, `CORE_DEFAULT_PRESET_FALLBACK`,
  `DEBUGGING_MODULE_CORE_EVENT_OUT_PUT` and
  `FILE_LOGGING_CORE_EVENT_OUT_PUT`, plus the new toggles and mode flags in
  all five `expl/environment/*.env.example` templates.
- Universal time-range scan access to any database/collection: new
  `EndPointModule` constants `UNIVERSAL_FETCH_IDS_BY_TIME_RANGE_END_POINT`
  (`/fetch-ids-by-time-range`) and
  `UNIVERSAL_FETCH_DOCS_BY_TIME_RANGE_END_POINT` (`/fetch-docs-by-time-range`)
  under `/infra-plane/universal`, new POST request builders
  `AnyDataRequestsBuilder.fetchIdsByTimeRange` /
  `AnyDataRequestsBuilder.fetchDocsByTimeRange`, and new facade methods
  `InfraPlaneAdapter.fetchIdsByTimeRange` /
  `InfraPlaneAdapter.fetchDocsByTimeRange` returning
  `ProcessingResult<JsonNode>` (server-side gated by the `READ` permission on
  the target collection). The request body is a `JsonNode` scan request
  `{ "timeField", "fromInclusive", "toExclusive", "limit"?, "cursor"? }` —
  `timeField` names a top-level numeric field holding the event time in
  microseconds, `fromInclusive`/`toExclusive` are required boxed-long bounds
  (`>=` / `<`), `limit` is optional and clamps at the server ceiling of 10000,
  and `cursor` is the opaque continuation token from a previous page's
  `nextCursor`. The ids variant answers `{ "ids", "nextCursor", "hasMore" }`;
  the docs variant answers `{ "documents", "nextCursor", "hasMore" }`. Six new
  request-builder contract tests cover POST method, encoded
  `dataBaseName`/`collectionName` query params, serialized body, headers and
  error propagation; the suite runs 109 tests in total. Note the transport
  boundary: malformed request JSON or wrong JSON types are rejected by the
  server with an HTTP 4xx/5xx BEFORE the `ProcessingResult` envelope, so
  consumers must tolerate HTTP-level failures in addition to `success=false`
  payloads.

### Changed

- Relicensed from GPLv2 to the Apache License, Version 2.0.
- All core `interfaces.*` imports migrated to core's role subpackages
  (`interfaces.lifecycle`, `interfaces.environment`, `interfaces.progress`,
  `interfaces.commands`, `interfaces.logging`).
- `HttpClientsFallbackHandler` now honors the core `ClientsModule`
  `*_HTTP_CLIENT_FALLBACK_ENABLED` flags with core's `ARE_SET` guard: the
  insecure trust-every-one client is used only when
  `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true`; a missing or
  unconfigured `ClientsModule` applies the secure defaults (custom and
  default enabled, trust-all disabled).
- Tests isolate `ModuleManager` state through core's
  `ModuleManager.resetForTests()` instead of hand-rolled snapshot/restore.
- Migrated the SDK artifact to `2.0.0-beta-01-SNAPSHOT` for the coordinated `2.0.0`
  beta line.
- Migrated to core `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` and its renamed
  module-orientation API surface (`core.core.*` packages, `MainModule`/`VaultModule`
  typed accessors, `LxEnvironmentInt`, `LxSecretStoreInt`, `LxProgress*Int` progress
  family, `NetworkRequestSenderModule`, `TerminalModule`, `CommandSetterModule` and
  the `core.tools.network`/`core.tools.debugging` trees). Pre-2.0.0 core artifacts and
  the `core.main`/`core.configs` packages are no longer supported.
- Renamed the SDK-internal `configs/` package and `*Configurations` classes to
  `modules/` and `*Module` (`InfrastructureModule`, `EndPointModule`,
  `InfrastructureModuleBuilder`), the `buildAdditionalConfigModules` step to
  `buildAdditionalModules`, the module key `"infrastructure-configurations"` to
  `"infrastructure-module"`, and the secrets command group to
  `modules_secrets_management`. SDK-owned environment variable names are unchanged.
- Request builders and `InfraPlaneAdapter` now propagate `ProcessingResult` log
  statuses (`SECURITY`, `WARNING`) through the build/send/response pipeline instead
  of flattening failures to `ERROR`.
- Secret loaders (`InfrastructureSecretsLoader`, `InfrastructureSecretsEnvLoader`,
  `VaultSecretsEnvLoader`) check `LxSecretStoreInt` put/remove results and require
  the vault secret keys to be present instead of silently storing empty secrets.
- Rebuilt against core `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` installed
  from core `origin/main` `e9de3c8` (dev tree verified equal to `origin/main`
  before the build); the core version is unchanged — this is a SNAPSHOT
  replacement resync, not a version bump.
- `tools.clients` renamed to `tools.network` and `tools.infra_plane.*` reorganized
  under `tools.adapters.infra_plane.*` (the old `.main` level was dropped) — a
  consumer-visible import change for direct SDK class consumers, recorded in
  `docs/MIGRATION_MAP.md`.
- The insecure trust-every-one HTTP client is now a documented three-flag opt-in:
  core's build-time `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` and
  `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` gates plus the SDK-side
  `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` selector. The fallback handler
  consults only the fallback flag at use site, mirroring core semantics.
- Non-idempotent SDK calls — every request the builders emit as POST (all
  `AnyDataRequestsBuilder` methods except the PUT-built `replace*` pair,
  including `place`/`placeMany` and the POST-shaped
  fetch/checkExistance/remove calls) — now run as a single attempt under core's
  retry/idempotency gate; PUT, GET and DELETE keep full retry. Consumers can opt
  back in via core's `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS=true`.
- All 10 GitHub Actions `uses:` references in CI are pinned to commit SHAs, and
  the Maven Enforcer Java range widened from `[21,22)` to `[21,)`.
- Docs and `expl/` examples updated for the package renames, the trust-all
  double opt-in and the retry env surface, including the rename of
  `expl/downstream/l2-service-wiring.example.java` to
  `expl/downstream/L2ServiceWiringExample.java`.
- Resynced to core `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` installed
  from core `origin/main` `d8510f2` (security/reliability hardening wave);
  the core version is unchanged — this is a SNAPSHOT replacement resync, not
  a version bump.
- Core's HTTP body-reader backpressure is now inherited: when a sender's
  bounded body-reader queue is saturated, core rejects the send with a
  `WARNING` `ProcessingResult` instead of blocking, tunable through core's
  `HTTP_BODY_READER_QUEUE_CAPACITY` (default 256),
  `HTTP_BODY_READER_WAIT_ENABLED` and `HTTP_BODY_READER_WAIT_MILLIS`
  variables. The SDK creates one sender per request, so the queue bound is
  per-send and rejection is practically unreachable for SDK traffic.
- Core added two abstract `parseBytes` methods to `LxEnvironmentInt` —
  breaking-adjacent for consumers: any third-party implementation of that
  interface must now implement them or fail to compile. The SDK implements
  nothing of that interface and is unaffected. Core's
  `HTTP_RESPONSE_MAX_BODY_BYTES` and `HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES`
  variables now accept decimal `KB`/`MB`/`GB` suffixes.
- Build and CI aligned with core: `jackson-bom` `3.3.1`, Surefire `3.7.0` and
  OWASP dependency-check `13.1.0`, and all GitHub Actions `uses:` references
  re-pinned to the new commit SHAs (checkout `v7.0.1`, setup-java `v6.3.0`,
  setup-node `v7.2.0`, upload-artifact `v7.0.2`).
- Documentation updated for the explicit core config-module wiring, the
  HTTP body-reader queue saturation semantics, the `KB`/`MB`/`GB` suffix
  parsing of `HTTP_RESPONSE_*_BODY_BYTES`, and the new `HTTP_BODY_READER_*`
  variables in `expl/environment/vault-mtls.env.example`.
- Resynced to core `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` installed
  from core `origin/main` `fb9c09e`; the core version is unchanged — this is
  a SNAPSHOT replacement resync, not a version bump.
- Core's per-module `*_IS_CUSTOM` env-builder flags are now inherited: each of
  the twelve core module env builders parses a `<MODULE>_IS_CUSTOM` boolean
  (default `true`); `false` rebuilds the module against an empty environment —
  pure defaults, ignoring every sibling module variable — and an invalid
  non-empty value fails the module build. No SDK code change was required:
  L1's explicit wiring reuses the same core builders, so the SDK-owned
  `SECURITY_MODULE_IS_CUSTOM`, `TERMINAL_PROGRESS_IS_CUSTOM` and
  `EXECUTION_MODULE_IS_CUSTOM` flags gate the three L1-wired config modules
  (`SecurityModule`, `ProgressModule`, `ExecutionModule`), and an invalid
  value fails L1 bootstrap; the other nine flags are core-only.
- Documentation updated for the three SDK-visible `*_IS_CUSTOM` flags: pointer
  pages under `docs/reference/configuration/variables/core/` plus the
  configuration index and `expl/environment/sdk-bootstrap.env.example`
  updates.

## [1.5.1-beta-01-SNAPSHOT] - Unreleased

### Changed

- Migrated the SDK artifact to `1.5.1-beta-01-SNAPSHOT` for the coordinated `1.5.x` beta line.
- Migrated to current core `io.github.dp-3510:core:1.5.1-beta-01-SNAPSHOT` and the
  `io.github.dp3510.core.*` packages; the pre-migration `DP-3510-frameworks:core` artifact and
  `core.*` imports are no longer supported.
- Migrated to Jackson 3: the direct dependency is now `tools.jackson.core:jackson-databind`,
  managed by the Spring Boot `4.2.0` BOM. This is a downstream API break — `JsonNode` and
  `ObjectMapper` in SDK public signatures (`InfraPlaneAdapter`, request builders,
  `RequestBodyValidator`, `DocumentsRecover`, `ResponseHandler`) are
  `tools.jackson.databind.*` types, and `ModuleManager.getObjectMapper()` returns the Jackson 3
  `ObjectMapper`.
- Aligned the dependency generation with core: Spring Boot `4.2.0` BOM, JUnit managed by the BOM,
  and Surefire `3.6.1`.
- Added additive `processingWithResult()` APIs on `L1AppStarter` and `L1CommandSetter` returning
  `ProcessingResult<Boolean>`; the existing `void processing()` methods delegate to them.
- L1 bootstrap now runs a six-step `l1-bootstrap` progress session through core's
  `TerminalProgressRunner` after the L0 session completes; terminal command registration is
  warning-skipped when the terminal module is absent.
- No-argument environment consumers now use the L0 core runtime environment from `ModuleManager`,
  so `$ edit-env` plus secret reloads can observe terminal edits in the L1 layer.
- L1 help and status commands implement `LxNonInteractiveCommandInt`, keeping them available while
  an interactive command is active in the terminal.
- L1 help and infrastructure status output now use the strict core `Output` block format and colored
  module-integration status summaries.
- L1 terminal commands now use canonical names `$ infra-stats` and
  `$ ld-infr-sec`; the former `$ infrastructure-stats`, `$ infr-stats`,
  `$ load-infrastructure-secrets` and `$ load-infr-secrets` names are no longer registered.
- Request builders now URL-encode (`URLEncoder`, UTF-8) every query parameter
  (`dataBaseName`, `collectionName`, `id`, `endPoint`) when composing request URIs, so names
  containing reserved characters no longer corrupt the URL.
- Extracted `BaseRequestsBuilder` in `...tools.infra_plane.request_builders` holding the shared
  `buildServerUrl` / `encodeQueryParam` / request-builder plumbing; `AnyDataRequestsBuilder`,
  `AdditionlRequestsBuilder` and `OwnedEntitesRequestsBuilder` now extend it.
- Extracted `BaseSecretsEnvLoader` in `...loaders.env.secrets`; `InfrastructureSecretsEnvLoader`
  and `VaultSecretsEnvLoader` now share the vault gate, exception wrapper and
  `infrastructure-configurations` lookup, keeping only their skip rules and `tryToLoad`.
- `HttpClientsFallbackHandler` now treats a failing pinned `workingClient` like any other
  candidate: an exception or an unsuccessful result falls through to the
  custom -> default -> trust-all chain instead of returning the pinned failure.
- `ResponseHandler.checkResponseStatus` includes a truncated (200 chars) response body in the
  error message for non-200 statuses.
- `L1AppStarter` logs `<=== L1 INFRA-PLANE-INTEGRATION-SDK LAYER LOGS ENDS HERE ===>` only after
  every integration step succeeded, and adapter registration now warns when the adapter is
  already registered while a registration that neither placed nor found the module is an error.
- `EndPointConfigurations` was pruned to the constants the request builders actually use; the
  dead per-entity `exist-by-id` / `fetch-by-id` / `place` / `replace-by-id` / `remove-by-id`
  constants are gone — per-entity traffic goes through the universal end points.

### Fixed

- `approveAccessToEndPoint` no longer dereferences a possibly null response: it returns `ERROR`
  results for a null response, a null response body and an unsuccessful send result before
  reading the boolean, replacing the previous `asBoolean()`/`toString()` unwrap that could
  throw `NullPointerException`.
- `HttpClientsFallbackHandler` no longer lets an exception thrown by one HTTP client abort the
  fallback chain — each client attempt is wrapped and converted into an `EXCEPTION`
  `ProcessingResult`, and the failed pinned client is skipped in the candidate loop.
- `InfrastructureSecretsLoader.requireText` returned an empty string for missing Vault keys,
  silently storing empty `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` secrets; it now returns
  `ProcessingResult` errors and the load fails when either key is absent from the Vault
  response.
- `InfrastructureSecretsEnvLoader` now fails fast when `APP_ACCESS_TOKEN` is missing, matching
  the existing `APP_AUTH_CLEAR_KEY` check — a missing token previously passed silently and
  broke every authenticated request later.
- `ResponseHandler.handle` masked malformed responses — a null response or uri, an empty body,
  or a body missing the `{ success, logStatus, message }` envelope fields produced
  `NullPointerException`s or bogus unwraps; these cases now return `ERROR` results carrying a
  truncated body excerpt.

## [1.5.0-beta-01-SNAPSHOT] - Unreleased

### Changed

- Updated the SDK artifact version to `1.5.0-beta-01-SNAPSHOT` for the coordinated beta development line.
- Updated to core `1.5.0-SNAPSHOT`; this pre-migration dependency is deferred migration debt and is
  not a compatibility claim for current `io.github.dp-3510:core:1.5.0-beta-01-SNAPSHOT`. Deferred
  dependency-generation debt also includes the Spring Boot `3.5.11` BOM, direct Jackson 2
  `com.fasterxml.jackson.core:jackson-databind`, and seven production files with Jackson 2 imports.
- No-argument environment consumers now use the L0 core runtime environment from `ModuleManager`,
  so `$ edit-env` plus secret reloads can observe terminal edits in the L1 layer.
- L1 help and status commands implement `LxNonInteractiveCommandInt`, keeping them available while
  an interactive command is active in the terminal.
- L1 help and infrastructure status output now use the strict core `Output` block format and colored
  module-integration status summaries.

## [1.5.0-SNAPSHOT] - 2026-12-05

### Changed

- Updated to core `1.5.0-SNAPSHOT` and migrated to its modern API.
- `L1AppStarter` starts core through `processingWithResult()` and stops the L1 layer when the
  core layer fails, instead of continuing blind.
- `L1AppStarter`, `L1ModuleBuilderController`, `L1DataLoadController`,
  `InfrastructureConfigurationsBuilder`, `InfrastructureSecretsEnvLoader` and
  `VaultSecretsEnvLoader` accept an injectable `core.tools.Environment`; no-argument
  constructors keep using `Environment.system()`.
- `L1ModuleBuilderController.buildAdditionalConfigModules()`, `L1DataLoadController` methods and
  all secret loaders now return `ProcessingResult` status instead of `void`.
- Module registration uses the status-returning singular `addAdditionalModule` instead of the
  deprecated plural form.
- Vault secret fetching uses the corrected `core.tools.adapters.VaultServerAdapter` instead of
  the deprecated misspelled class.
- `InfrastructureSecretsEnvLoader` fails fast when `APP_AUTH_CLEAR_KEY` cannot be loaded, and
  vault-dependent loaders skip cleanly when Vault usage is disabled.
- Build infrastructure aligned with core: Maven Enforcer, compiler `-Xlint:all -Werror`,
  Surefire, JaCoCo, JUnit 5.

### Fixed

- `replaceManyById` now sends PUT instead of POST, matching the server's
  `@PutMapping` — the call previously always failed with 405.
- `approveAccessToEndPoint` now sends `Token-Owner` as the token owner and `Id` as the clear
  token id; both headers were previously swapped, making token authorization impossible.
- `L1DataLoadController.loadEnvSecrets()` now invokes the environment secrets loader instead of
  the remote Vault loader, so environment secrets load during bootstrap when Vault is disabled.
- `HAS_REMOTE_SERVICE_REPORT` no longer mirrors `HAS_REMOTE_CONFIG`; the correct parse result is
  passed to the constructor.
- `InfraPlaneAdapter` and `InfrastructureSecretsLoader` now include the secure default HTTP
  client in their fallback chain (custom -> default -> trust-all) instead of jumping straight
  to the insecure trust-all client.
- `ResponseHandler` no longer wraps error responses in a bogus `Throwable("null")` when the
  server serializes a null stack trace.
- `OwnedEntitesRequestsBuilder` and `AdditionlRequestsBuilder` now honour their constructor
  arguments instead of discarding them and re-reading global state.

## [1.4.0] - previous line

Initial documented version. Environment-driven infrastructure configuration, env/Vault secret
loading, request builders for the infra-plane HTTP API, response handling and L1 terminal
commands on core `1.3.0`.
