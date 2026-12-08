# DP-3510 Infra Plane Integration SDK

`DP-3510-frameworks:infra-plane-integration-sdk` is the Java 21 **L1 integration layer** between
[DP-3510 core](https://github.com/DP-3510/core) (L0) and the infra-plane server.
It boots on top of core, builds the infrastructure configuration, loads infrastructure secrets
from the environment or Vault, registers L1 terminal commands, and wraps the infra-plane REST API
into `ProcessingResult`-returning request builders, response handling, and document recovery —
so L2 services can focus on domain logic instead of rewriting integration plumbing.

Version `1.4.5` migrates the SDK onto core `1.4.5` and its modern API, and fixes every known
server-contract bug in the request builders. The current development artifact is `1.5.0-SNAPSHOT`
running on core `1.5.0-SNAPSHOT`.

## What is new in 1.4.5

- Runs on core `1.5.0-SNAPSHOT` and uses its modern API: result-returning bootstrap,
  `core.tools.Environment` injection, corrected `VaultServerAdapter`, and status-returning
  singular module registration.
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
[docs/1.5.0/known-issues.md](docs/1.5.0/known-issues.md).

## What is new in 1.5.0

- No-argument environment consumers use the L0 runtime environment from `ModuleManager`, so values
  edited through `$ edit-env` are observed by secret reload operations.
- L1 help and status commands are non-interactive terminal modules and remain available while an
  L0 command is active.

## Requirements

- Java 21
- Maven 3.8+ for building from source
- `DP-3510-frameworks:core:1.5.0-SNAPSHOT` installed locally (`mvn install` in core first)

## Build and test

```bash
cd infra-plane-integration-sdk
mvn clean verify
```

The build treats compiler warnings as errors, runs JUnit tests, and produces a JaCoCo report at
`infra-plane-integration-sdk/target/site/jacoco/index.html`.

## Usage

```java
import core.main.ModuleManager;
import infra_plane_integration_sdk.main.L1AppStarter;

ModuleManager.initTerminal();
new L1AppStarter().processing();   // boots core (L0) and the SDK (L1)
ModuleManager.getTerminal().start();
```

Injectable configuration:

```java
import core.tools.Environment;

new L1AppStarter(Environment.of(values)).processing();
```

See the [integration guide](docs/1.5.0/integration/README.md) for boot contracts, environment
variables, and request-builder examples.

## Documentation

Versioned documentation lives in [docs/1.5.0](docs/1.5.0/README.md):

- [arguments/](docs/1.5.0/arguments/) — boot contracts, one file per environment variable
- [components/](docs/1.5.0/components/) — class-by-class reference
- [terminal/](docs/1.5.0/terminal/) — L1 terminal commands
- [integration/](docs/1.5.0/integration/) — consumer integration guide
- [known-issues.md](docs/1.5.0/known-issues.md) — surprising behaviour and its history

## License

Licensed under the [Apache License, Version 2.0](LICENSE).
Copyright 2026 Dmytro Pylypenko — see [NOTICE](NOTICE).
