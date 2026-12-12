# Changelog

All notable changes to the infra-plane-integration-sdk are documented in this file.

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
- L1 terminal commands now use canonical names `$ infrastructure-stats` and
  `$ load-infrastructure-secrets`; `$ infr-stats` and `$ load-infr-secrets` remain registered as
  hidden backward-compatibility aliases and are no longer shown in help or documentation.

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
