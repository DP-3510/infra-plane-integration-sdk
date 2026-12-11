# Infra-Plane Integration SDK Documentation

Documentation for the **io.github.dp-3510:infra-plane-integration-sdk** library, current version
`1.5.1-beta-01-SNAPSHOT`. This `docs/1.5.0` tree documents the coordinated unreleased `1.5.x` beta
line; the directory name is kept for path stability while the line moved to `1.5.1-beta-01-SNAPSHOT`.

The SDK is the **L1** layer built on top of [core](https://github.com/DP-3510/core)
(L0). It connects an application to the infra-plane service: it builds the infrastructure
configuration, loads infrastructure secrets (env or Vault), registers the L1 terminal commands
and provides request builders, response handling and document recovery for the infra-plane
HTTP API.

Since `1.4.5` the SDK runs on core's modern API: result-returning bootstrap
methods, `Environment` injection for configuration and secrets, the corrected `VaultServerAdapter`
name, and status-returning singular module registration.

The `1.5.x` line is fully migrated: the SDK depends on `io.github.dp-3510:core:1.5.1-beta-01-SNAPSHOT`,
imports `io.github.dp3510.core.*`, uses the Spring Boot `4.2.0` BOM, and uses Jackson 3
`tools.jackson.core:jackson-databind`. `JsonNode`/`ObjectMapper` in SDK public signatures are
`tools.jackson.databind.*` types — a downstream API break for consumers still on Jackson 2.
Earlier `1.5.0-beta-01-SNAPSHOT` notes describing deferred migration debt are historical and were
resolved by the `1.5.1` migration.

## What this library is

- A **library JAR** — no `main` method, no Spring context of its own.
- An **integration layer**: it wraps the infra-plane REST API into `ProcessingResult`-returning
  tools and shares itself with the application through `ModuleManager`.
- **Environment driven** for its own configuration, exactly like core — with injectable
  `io.github.dp3510.core.tools.Environment` support, so tests and upper layers are not forced to
  mutate process environment variables.
- **Progress reporting** — L1 bootstrap shows a six-step `l1-bootstrap` progress line owned by
  core's terminal progress module (see [integration](integration/README.md)).

## Documentation map

| Section | Location | Description |
|---------|----------|-------------|
| **Getting started** | [getting-started.md](getting-started.md) | Build an L1-integrated application from zero |
| **Usage guides** | [usage/](usage/) | Configuration, secrets, HTTP integration, terminal usage |
| **Boot contracts (environment variables)** | [arguments/](arguments/) | One file per variable — type, purpose, examples |
| **Components** | [components/](components/) | Detailed docs for each class |
| **Terminal commands** | [terminal/](terminal/) | L1 commands added on top of core's terminal |
| **Integration guide** | [integration/](integration/) | How to consume the SDK from an application |
| **Known issues** | [known-issues.md](known-issues.md) | Where behaviour differs from what the naming implies |

## Quick start (for consuming applications)

```java
import io.github.dp3510.core.main.ModuleManager;
import io.github.dp3510.infra_plane_integration_sdk.main.L1AppStarter;

public class Main {
    public static void main(String[] args) {
        // 1. Start core (L0) and the SDK (L1) in one call
        ModuleManager.initTerminal();
        new L1AppStarter().processing();

        // 2. Terminal commands of both layers are registered
        ModuleManager.getTerminal().start();
    }
}
```

Configuration can be injected instead of process environment variables:

```java
import io.github.dp3510.core.tools.Environment;
import io.github.dp3510.infra_plane_integration_sdk.main.L1AppStarter;

new L1AppStarter(Environment.of(values)).processing();
```

## Version

`1.5.1-beta-01-SNAPSHOT`. The SDK POM requires
`io.github.dp-3510:core:1.5.1-beta-01-SNAPSHOT`; install core locally (`mvn -B -ntp -f core/pom.xml
clean install` from the core repository root) until the artifacts are published.
