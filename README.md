# DP-3510 Infra Plane Integration SDK

`io.github.dp-3510:infra-plane-integration-sdk` is the Java 21 **L1 integration layer** between
[DP-3510 core](https://github.com/DP-3510/core) (L0) and the infra-plane server.
It boots on top of core, builds the infrastructure configuration, loads infrastructure secrets
from the environment or Vault, registers L1 terminal commands, and wraps the infra-plane REST API
into `ProcessingResult`-returning request builders, response handling, and document recovery —
so L2 services can focus on domain logic instead of rewriting integration plumbing.

Historically, version `1.4.5` migrated the SDK onto core `1.4.5` and its modern API and fixed every
then-known server-contract bug in the request builders.

The current SDK development artifact is `2.0.0-beta-01-SNAPSHOT`. It is fully migrated onto the
current core line: the POM declares `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT`, all sources
import `io.github.dp3510.core.*`, and the SDK uses the Spring Boot `4.2.0` BOM with Jackson 3
`tools.jackson.core:jackson-databind` and Boot-managed JUnit.

Jackson 3 is a downstream API break for L2 consumers: the `JsonNode` and `ObjectMapper` types in
the SDK's public signatures (`InfraPlaneAdapter`, the request builders, `RequestBodyValidator`,
`DocumentsRecover` and `ResponseHandler`) are now `tools.jackson.databind.*`, not the legacy
`com.fasterxml.jackson.databind.*` types. `ModuleManager.getObjectMapper()` likewise returns the
Jackson 3 `ObjectMapper`.

L1 bootstrap now reports progress through core's terminal progress module: `L1AppStarter` runs
the seven-step `l1-bootstrap` session via `TerminalProgressRunnerModule` after the core layer finishes,
so core (L0) and L1 progress never overlap. `processing()` remains `void` for compatibility, while
the new `processingWithResult()` methods return `ProcessingResult<Boolean>` so callers can inspect
the real bootstrap outcome. When the terminal is absent (non-interactive or not initialized),
command registration is warning-skipped instead of failing.

## Historical notes: what was new in 1.4.5

- Migrated onto core's modern API: result-returning bootstrap,
  `LxEnvironmentInt`/`EnvironmentModule` injection, corrected
  `VaultServerAdapterModule`, and status-returning singular module registration.
- Core bootstrap failures now stop the L1 layer instead of being silently ignored.
- Configuration and secrets can be injected through `Environment`, so tests and upper layers
  are not forced to mutate process environment variables.
- Secret loaders and module builders return `ProcessingResult` status instead of `void`.
- HTTP client fallback chains now include the secure default client before the insecure
  trust-all client (custom -> default -> trust-all).

### Fixed server-contract bugs

- `replaceManyById` sends **PUT** instead of POST (the server endpoint is `@PutMapping`;
  every call previously failed with 405).
- `approveAccessToEndPoint` sends `Token-Owner` and `Id` headers in the correct order;
  they were previously swapped, making token authorization impossible.

### Fixed internal bugs

- `L1DataLoadController.loadEnvSecrets()` invokes the environment secrets loader instead of the
  remote Vault loader — environment secrets now load during bootstrap when Vault is disabled.
- `HAS_REMOTE_SERVICE_REPORT` no longer mirrors `HAS_REMOTE_CONFIG`.
- `OwnedEntitesRequestsBuilder` and `AdditionlRequestsBuilder` honour their constructor arguments.
- `ResponseHandler` no longer fabricates `Throwable("null")` stack traces.

The full list of behaviour changes lives in [CHANGELOG.md](CHANGELOG.md) and
[docs/2.0.0/known-issues.md](docs/2.0.0/known-issues.md).

## What is new in 2.0.0

- Migrated to core `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT`: module-orientation
  contracts (`Module`-suffixed modules, `Lx*Int` role interfaces, typed `ModuleManager`
  accessors), the `tools/network/` request sender and the Spring Boot `4.2.0` BOM.
- SDK-internal `configs/` terminology renamed to `modules/` end-to-end:
  `InfrastructureModule`, `EndPointModule`, `InfrastructureModuleBuilder`, the
  `"infrastructure-module"` additional-module key and the `modules_secrets_management`
  command group — mirroring core's configs→modules rename.
- L1 terminal commands follow the `infr` scope code; the command registry lives in
  [docs/operations/terminal.md](docs/operations/terminal.md) (frozen seed:
  [docs/2.0.0/terminal/](docs/2.0.0/terminal/README.md)).
- L1 bootstrap explicitly builds and registers core's `SecurityModule`,
  `ProgressModule` and `ExecutionModule` through core's own env builders
  (`L1ModuleBuilderController.buildCoreConfigModules()`), so the SDK owns the
  `SECURITY_*`, `TERMINAL_PROGRESS_*` and `EXECUTION_MODULE_*` configuration
  surfaces instead of relying on the L0 auto-build alone; the `l1-bootstrap`
  progress session runs seven steps.

## Historical notes: what was new in 1.5.0

- No-argument environment consumers use the L0 runtime environment from `ModuleManager`, so values
  edited through `$ edit-env` are observed by secret reload operations.
- L1 help and status commands are non-interactive terminal modules and remain available while an
  L0 command is active.

## Historical notes: what was new in 1.5.1

- Migrated to then-current core `io.github.dp-3510:core:1.5.1-beta-01-SNAPSHOT` and the
  `io.github.dp3510.core.*` packages; the legacy `DP-3510-frameworks:core` artifact is no longer
  supported.
- Migrated to Jackson 3 (`tools.jackson.core:jackson-databind`); all `JsonNode`/`ObjectMapper`
  types in public SDK signatures are now `tools.jackson.databind.*` — see the Jackson 3 note
  above.
- Aligned the dependency generation with core: Spring Boot `4.2.0` BOM, Boot-managed JUnit,
  Surefire `3.6.1`.
- L1 bootstrap reports progress through core's terminal progress module (six-step
  `l1-bootstrap` session after the L0 session ends) and exposes additive `processingWithResult()`
  APIs on `L1AppStarter` and `L1CommandSetter`.
- Terminal progress rendering is owned by core; see core's documentation for the progress footer,
  fallback, and interruption semantics the SDK inherits.

## Requirements

- Java 21
- Maven 3.8+ for building from source
- Core dependency: `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` (installed locally until the
  artifacts are published)

## Build and test

Run the canonical verification command from the repository root:

```bash
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify
```

The build treats compiler warnings as errors, runs JUnit tests, and produces a JaCoCo report at
`infra-plane-integration-sdk/target/site/jacoco/index.html`.

The `2.0.0-beta-01-SNAPSHOT` line depends on the equally-versioned
`io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT`, which is not published to Maven Central yet —
install it from the [core](https://github.com/DP-3510/core) source tree first
(`mvn -B -ntp -f core/pom.xml clean install` run inside the core checkout). The full prerequisite
list and the runnable consumer example are in the
[getting-started guide](docs/guides/getting-started.md) and the [expl/](expl/README.md) examples.

## Usage

The usage examples below use the migrated `io.github.dp3510.core.*` imports.

```java
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.infra_plane_integration_sdk.main.L1AppStarter;

ModuleManager.initTerminal();
new L1AppStarter().processing();   // boots core (L0) and the SDK (L1)
ModuleManager.getTerminal().start();
```

To inspect the bootstrap outcome, use the result-returning API:

```java
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.infra_plane_integration_sdk.main.L1AppStarter;

ProcessingResult<Boolean> result = new L1AppStarter().processingWithResult();
```

Injectable configuration:

```java
import io.github.dp3510.core.tools.EnvironmentModule;

new L1AppStarter(EnvironmentModule.of(values)).processing();
```

See the [integration guide](docs/guides/integration/README.md) for boot contracts, environment
variables, and request-builder examples; runnable consumer examples live under
[expl/](expl/README.md).

## Documentation

Current-version documentation lives in the evergreen tree indexed by
[docs/README.md](docs/README.md):

- [Guides](docs/guides/) — getting started, configuration, and infra-plane integration
  (remote config, remote report, access policy, secrets/Vault)
- [API reference](docs/api/) — public component pages plus a pointer to core's `Lx*Int`
  contract reference
- [Operations](docs/operations/) — L1 terminal commands, known issues, platform support
- [Reference](docs/reference/) — every SDK-owned environment variable, core-owned pointer pages,
  and conventions
- [Testing](docs/testing/) — suite layout, test tiers, and the guarantees registry
- [Development](docs/development/) — onboarding, documentation versioning, and maintenance

The frozen point-in-time snapshot of the `2.0.0` documentation line remains at
[docs/2.0.0](docs/2.0.0/README.md):

- [arguments/](docs/2.0.0/arguments/) — boot contracts, one file per environment variable
- [components/](docs/2.0.0/components/) — class-by-class reference
- [terminal/](docs/2.0.0/terminal/) — L1 terminal commands
- [integration/](docs/2.0.0/integration/) — consumer integration guide
- [known-issues.md](docs/2.0.0/known-issues.md) — surprising behaviour and its history

## License

Licensed under the [Apache License, Version 2.0](LICENSE).
Copyright 2026 Dmytro Pylypenko — see [NOTICE](NOTICE).
