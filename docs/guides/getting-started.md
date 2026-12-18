# Getting started

Boot an application on `io.github.dp-3510:infra-plane-integration-sdk`
`2.0.0-beta-01-SNAPSHOT` from zero: install the snapshots, add the dependency,
write a minimal L2 entry point, and point it at an infra-plane server.

The SDK is the **L1** layer between core (L0) and your application (L2). It is
a library JAR — it has no `main` method of its own; your application owns the
entry point and calls `L1AppStarter`.

## Prerequisites

- **Java 21** and Maven 3.8+ (the POM enforces `[21,22)` and `[3.8,)`).
- Both DP-3510 artifacts are `-SNAPSHOT` and are not published to Maven
  Central, so install them locally — core first, then the SDK. Each repository
  keeps its Maven project in a same-named subdirectory:

```bash
# inside the core repository checkout
mvn -B -ntp -f core/pom.xml clean install -DskipTests

# inside the infra-plane-integration-sdk repository checkout
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean install -DskipTests
```

The SDK declares `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` as a compile
dependency; Maven resolves it transitively once the core install has run.

## Add the dependency

```xml
<dependency>
    <groupId>io.github.dp-3510</groupId>
    <artifactId>infra-plane-integration-sdk</artifactId>
    <version>2.0.0-beta-01-SNAPSHOT</version>
</dependency>
```

A ready-to-copy snippet lives at
[expl/downstream/maven-dependency.example.xml](../../expl/downstream/maven-dependency.example.xml).
The SDK uses the Spring Boot `4.2.0` BOM and Jackson 3
(`tools.jackson.databind.*`) — see
[expl/downstream/integration-expectations.md](../../expl/downstream/integration-expectations.md)
for the full integration contract.

## Minimal bootstrap

```java
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.infra_plane_integration_sdk.main.L1AppStarter;
import io.github.dp3510.core.tools.debugging.ProcessingResult;

public class Main {
    public static void main(String[] args) {
        ModuleManager.initTerminal();

        ProcessingResult<Boolean> l1Result =
            new L1AppStarter().processingWithResult();

        if (l1Result == null || !l1Result.getSuccess())
            return; // L1 already logged the failure; do not continue.

        ModuleManager.getTerminal().start();
    }
}
```

`L1AppStarter.processingWithResult()` boots core (L0) first, then runs the L1
steps in order inside the `l1-bootstrap` progress session: the core config
modules (`SecurityModule`, `ProgressModule`, `ExecutionModule`) are built and
registered, then the `InfrastructureModule` build, L1 terminal command
registration, the `infra-plane-adapter` registration, environment secrets
loading, and remote (Vault) secrets loading. It only builds SDK modules when
`MAIN_MODULE_CORE_AUTO_START=true`.

After a successful bootstrap the L1 layer has registered these
`ModuleManager` additional-module keys:

| Key | Value |
|-----|-------|
| `"infrastructure-module"` | `InfrastructureModule` |
| `"infra-plane-adapter"` | `InfraPlaneAdapter` |
| `"infra-plane-response-parser"` | `ResponseHandler` |

Fetch them with a cast, for example
`(InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter")`.

The three core config modules are not additional modules — they live in
core's typed module registry and are fetched by type, for example
`ModuleManager.getModule(SecurityModule.class)` (same for `ProgressModule`
and `ExecutionModule`), each with `ARE_SET=true` after bootstrap.

## Runnable example

The verified, compilable consumer lives at
[expl/consumer-maven/](../../expl/consumer-maven/) — a minimal Maven project
whose `Main` performs exactly the bootstrap above and asserts the three module
keys registered. To run it:

```bash
# install both snapshots locally first (commands above), then:
mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify
```

There is no root aggregator POM, so CI never builds `expl/consumer-maven`; the
local `clean verify` is its gate. The operator index for every example under
`expl/` is [expl/README.md](../../expl/README.md).

## Environment

The SDK reads no `.env` files itself — supply values as process environment
variables or inject them through core's `EnvironmentModule`. Copy one of the
templates under [expl/environment/](../../expl/environment/) and export the
variables before running:

- `sdk-bootstrap.env.example` — minimal full SDK boot.
- `infrastructure-http.env.example` — plain-HTTP transport variant.
- `vault-secrets.env.example` / `vault-mtls.env.example` — Vault secret and
  mTLS variants.
- `remote-config-report.env.example` — remote config/report variant.

Every SDK-owned variable has a reference page under
[reference/configuration/variables/](../reference/configuration/variables/);
the eleven required infrastructure variables are listed in
[reference/configuration/variables/infrastructure/README.md](../reference/configuration/variables/infrastructure/README.md)
and must all parse for the L1 layer to start.

## Secrets

Infrastructure secrets (`APP_AUTH_CLEAR_KEY`, `APP_ACCESS_TOKEN`, and the
Vault pair `INFR_VAULT_SECRET_PATH` / `INFR_VAULT_SECRET_TOKEN`) are loaded
during L1 bootstrap by the secret loaders selected through `VAULT_USE`. See
[integration/secrets-and-vault.md](integration/secrets-and-vault.md) for the
load matrix, and [expl/vault/](../../expl/vault/) for the Vault secret shape.

## Verify the running layer

Once the terminal is running, the SDK registers the L1 commands
`$ infra-stats`, `$ ld-infr-sec`, plus core's `$ help` and `$ all-stats`
replacement. See [operations/terminal.md](../operations/terminal.md) for the
full command surface.

## Next steps

- [configuration.md](configuration.md) — environment-variable overview and
  template selection.
- [integration/README.md](integration/README.md) — remote configuration,
  remote service report, access policy, and secrets/Vault usage.
- [api/README.md](../api/README.md) — the public component reference.
- [expl/downstream/L2ServiceWiringExample.java](../../expl/downstream/L2ServiceWiringExample.java)
  — a copy-and-adapt L2 starter.
- Frozen 2.0.0 seed:
  [docs/2.0.0/getting-started.md](../2.0.0/getting-started.md).

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
