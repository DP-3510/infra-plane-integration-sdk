# Downstream integration expectations

This note is the concrete integration contract for applications and upper framework layers consuming
`io.github.dp-3510:infra-plane-integration-sdk:2.0.0-beta-01-SNAPSHOT`.

The SDK is a Java 21 library JAR. It has no application `main` method, no standalone server process, no
database ownership, and no SDK-owned deployment port. The consuming application (an L2 service in the
DP-3510 layer model) owns its entry point, lifecycle, terminal decision, and deployment packaging. The
SDK's job is to wire the L1 infra-plane integration layer on top of core's L0 bootstrap.

## Maven coordinate and local installation order

Until an approved public release exists, build and install both snapshots locally before building a
downstream consumer. Install core first, then the SDK, from their repository checkouts:

```bash
mvn -B -ntp -f core/pom.xml clean install
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean install
```

The first command runs inside the `DP-3510/core` checkout (its Maven project lives in the `core/`
subdirectory); the second runs inside this SDK checkout. The SDK declares
`io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` as a compile dependency, so the consumer only needs the
SDK coordinate — but Maven must resolve the core SNAPSHOT transitively, which is why the core install
comes first.

Use this dependency in the consumer:

```xml
<dependency>
    <groupId>io.github.dp-3510</groupId>
    <artifactId>infra-plane-integration-sdk</artifactId>
    <version>2.0.0-beta-01-SNAPSHOT</version>
</dependency>
```

The dependency is also provided as [maven-dependency.example.xml](maven-dependency.example.xml) beside
this file. Do not wrap it in a second `<dependencies>` element if the target POM already has one. Change
the version only when the maintainer intentionally publishes or installs a different approved version.

## Java imports and package roots

Current source imports use two package roots:

- `io.github.dp3510.infra_plane_integration_sdk` — the SDK itself.
- `io.github.dp3510.core` — core types the SDK exposes or requires (environments, `ModuleManager`,
  `ProcessingResult`, Jackson-facing helpers).

Typical imports for L2 wiring are:

```java
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.interfaces.lifecycle.LxAppStarterInt;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.infra_plane_integration_sdk.main.L1AppStarter;
import io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.InfraPlaneAdapter;
```

The old `DP-3510-frameworks` coordinates and `core.interfaces.*` flat imports are not source- or
binary-compatible with the current artifacts. Rewriting Maven coordinates alone is insufficient:
downstream source, fully qualified references, reflection strings, and package scan strings must be
migrated and every consumer must be recompiled.

## Layer contract

The startup chain is L0 `CoreStarterModule` → L1 `L1AppStarter` → L2 consumer service. Each starter
implements core's `LxAppStarterInt` (`void processing()`); `L1AppStarter` additionally exposes
`processingWithResult()` returning `ProcessingResult<Boolean>`, which is the call an L2 service should
use so it can inspect bootstrap success before continuing.

`L1AppStarter` performs, in order: the L0 core bootstrap, the `l1-bootstrap` progress session, the
core config-module wiring (`L1ModuleBuilderController.buildCoreConfigModules()` builds core's
`SecurityModule`, `ProgressModule` and `ExecutionModule` through core's env builders and upserts
them into the typed module registry), the `InfrastructureModule` build, L1 terminal command
registration, `infra-plane-adapter` registration, environment secrets loading, and remote (Vault)
secrets loading. It only runs the L1 steps when
`MAIN_MODULE_CORE_AUTO_START=true`; with auto-start disabled it completes after the L0 bootstrap and
reports success without building SDK modules.

A minimal L2 shape is:

```java
ProcessingResult<Boolean> l1StartResult = new L1AppStarter().processingWithResult();

if (l1StartResult == null || !l1StartResult.getSuccess())
    return; // L1 already logged the failure; the L2 layer must not continue.
```

`ModuleManager` is process-wide static state, so one application process must have one clear bootstrap
owner. Do not start independent competing L1 bootstraps in one process.

### Failure and termination contract

Bootstrap failures never throw — `processingWithResult()` returns an error `ProcessingResult` and the
consumer decides what to do. Three core-owned survivable-mode variables change what happens around that
failure, and none of them governs `System.exit`:

- `MAIN_MODULE_FAILSAFE_MODE=true` engages on **any** `L1AppStarter` failure exit — failed core start,
  missing progress controller, any failed L1 step, or the outer exception path. The starter delegates to
  core's `TerminalKeepAliveModule.ensureNonDaemonTerminalAlive()`: the `TERMINAL` module is initialized
  or upgraded **non-daemon** and started so the input loop pins JVM exit for operator access, a
  `WARNING` is logged, and the original failure result is returned unchanged. The keep-alive terminal
  carries **core built-in commands only** — L1 commands (`$ infra-stats`, `$ ld-infr-sec`, …) are not
  registered because bootstrap failed before `L1CommandSetter` ran. Once engaged,
  `ModuleManager.KEEP_ALIVE_TERMINAL_ENGAGED` latches one-way, so later
  `ShutdownControllerModule.shutdown(status != 0)` calls are suppressed while the bootstrap window stays
  open. A consumer that calls `System.exit()` on the failure result still exits the process.
- `MAIN_MODULE_NEVER_TERMINATE_MODE=true` suppresses every `status != 0`
  `ShutdownControllerModule.shutdown` for the whole app lifetime; `status == 0` (`$ terminate`,
  `stop()`, `GracefulStop`) is never suppressed. It governs only shutdowns routed through
  `ShutdownControllerModule` — SDK and L2 exit paths such as raw `System.exit` bypass it entirely.
- `CORE_DEFAULT_PRESET_FALLBACK=true` applies only to core's own L0 module-group builds; it never
  reaches the SDK's direct `SecurityModule`/`ProgressModule`/`ExecutionModule` builds in
  `L1ModuleBuilderController.buildCoreConfigModules()`, so a failed direct build still fails L1
  bootstrap. Its one SDK-visible effect is indirect: a `MAIN_MODULE` L0 fallback yields
  `CORE_AUTO_START=false`, which `L1AppStarter` reports as a successful bootstrap that built no L1
  modules — a degraded bootstrap, signaled only by the fallback `WARNING`.

The full copy-and-adapt wiring example — L2 starter class, adapter lookup, and representative
owned-entity and universal data calls — is provided as
[L2ServiceWiringExample.java](L2ServiceWiringExample.java). It is review-verified documentation,
not compiled example code; adapt it inside the consuming service.

## Registered module keys

`L1AppStarter` and `L1ModuleBuilderController` register these additional modules in `ModuleManager`:

| Key | Value type | Registered by |
| --- | --- | --- |
| `infrastructure-module` | `InfrastructureModule` | `L1ModuleBuilderController.buildAdditionalModules()` |
| `infra-plane-adapter` | `InfraPlaneAdapter` | `L1AppStarter` (skipped with a warning when already registered) |
| `infra-plane-response-parser` | `ResponseHandler` | `L1ModuleBuilderController.buildAdditionalModules()` |

Fetch them with a cast, for example:

```java
InfraPlaneAdapter adapter =
    (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");
```

The `InfrastructureModule` is built from eleven required environment variables
(`IS_SERVICE`, `IS_SERVER`, `IS_CONNECTED_TO_INFRASTRUCTURE`, `INFRASTRUCTURE_SERVER_PROTOCOL`,
`INFRASTRUCTURE_SERVER_HOST`, `INFRASTRUCTURE_SERVER_PORT`, `HAS_REMOTE_CONFIG`, `REMOTE_CONFIG_NAME`,
`REMOTE_CONFIG_AUTO_LOAD`, `HAS_REMOTE_SERVICE_REPORT`, `REMOTE_SERVICE_REPORT_NAME`). If any parse
fails, `L1AppStarter` reports a failed L1 bootstrap. See
[../environment/sdk-bootstrap.env.example](../environment/sdk-bootstrap.env.example) and the sibling
templates for the full variable set, including the core-owned `MAIN_MODULE_*` and `VAULT_*` variables
the L0 bootstrap reads.

## Secrets expectations

Two secret sources exist, selected by `VAULT_USE`:

- `VAULT_USE=false`: `InfrastructureSecretsEnvLoader` reads `APP_AUTH_CLEAR_KEY` and
  `APP_ACCESS_TOKEN` from the environment into the core secret manager. Both are required when
  `IS_CONNECTED_TO_INFRASTRUCTURE=true`.
- `VAULT_USE=true`: `VaultSecretsEnvLoader` stores `INFR_VAULT_SECRET_PATH` and
  `INFR_VAULT_SECRET_TOKEN` in the secret manager, and `InfrastructureSecretsLoader` fetches
  `APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN` from the Vault KV-v2 response. The Vault path must
  contain the `/data/` API segment, and after a successful load the SDK removes the two
  `INFR_VAULT_*` entries. See [../vault/vault-expectations.md](../vault/vault-expectations.md) and
  [../vault/network-secret.example.json](../vault/network-secret.example.json).

## InfraPlaneAdapter preconditions

Every public `InfraPlaneAdapter` method runs `checkBeforeProcessing` first and fails with
`ProcessingResult.error` when any precondition is missing:

1. At least one core HTTP client is built (`ModuleManager.getCustomHttpClient()`,
   `getDefaultHttpClient()`, or `getTrustEveryOneHttpClient()`). The build flags are core-owned
   (`BUILD_CUSTOM_HTTP_CLIENT`, `BUILD_DEFAULT_HTTP_CLIENT`,
   `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT`); the trust-all client is insecure and opt-in only, and
   requires the additional build-time opt-in `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true` before
   core can build it. The SDK's fallback handler selects it only when
   `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true`.
2. `mainModule`, `infrastructureModule`, and `secretManager` are non-null.
3. `infrastructureModule.IS_CONNECTED_TO_INFRASTRUCTURE` is `true`.
4. `APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN` exist in the secret manager.

Owned-entity convenience overloads additionally require `HAS_REMOTE_CONFIG` /
`HAS_REMOTE_SERVICE_REPORT` to be `true` and use `REMOTE_CONFIG_NAME` /
`REMOTE_SERVICE_REPORT_NAME` as the document ids. The remote-config and remote-report environment
variants are covered by [../environment/remote-config-report.env.example](../environment/remote-config-report.env.example).

## Jackson alignment

The adapter API and `ResponseHandler` use Jackson 3 types — `tools.jackson.databind.JsonNode` and
`tools.jackson.databind.ObjectMapper` — resolved through the Spring Boot 4.2.0 BOM line in the SDK
POM. Consumers building request bodies or reading responses must align with that generation instead of
expecting Jackson 2 types. Obtain an `ObjectMapper` from `ModuleManager.getObjectMapper()` rather than
constructing a private instance.

## Mixed old/new artifact warning

Never mix `DP-3510-frameworks:*` artifacts and `io.github.dp-3510:*` artifacts on one application
classpath. Maven treats them as different artifacts, and the JVM treats their packages as different
binary types. Both copies can load at once, and each copy owns independent static `ModuleManager`
state, which can split environment values, modules, secrets, terminal ownership, and HTTP clients.
Remove the old coordinates from the complete dependency graph and inspect dependency trees for
transitive copies before recompiling and testing a migrated consumer.

## Canonical compilable consumer

`expl/consumer-maven` is the canonical compilable consumer example for this repository once it lands;
verify it after installing both snapshots locally:

```bash
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean install -DskipTests
mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify
```

The examples under `expl/environment/` are copy-and-adapt `.env.example` templates; see
[../README.md](../README.md) for the operator index once the consumer example is in place.
