# Changelog

All notable changes to the infra-plane-integration-sdk are documented in this file.

## [1.5.0-SNAPSHOT] - Unreleased

### Changed

- Updated to core `1.5.0-SNAPSHOT`.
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
