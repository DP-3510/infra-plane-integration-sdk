# Integration guide

How to consume `io.github.dp-3510:infra-plane-integration-sdk` from an application. This document
covers the SDK's own contracts — core's contracts are documented in core's documentation.

---

## 1. Install

The artifact is not published to Maven Central. The current SDK artifact version is
`1.5.1-beta-01-SNAPSHOT`, and it depends on migrated core
`io.github.dp-3510:core:1.5.1-beta-01-SNAPSHOT`. Install both locally — core first, then the SDK —
until the artifacts are published. Each repository keeps its Maven project in a nested module
directory with the same name, so run each command from that repository's root:

```bash
# inside the core repository, from the repository root
cd core
mvn -B -ntp clean install
```

```bash
# inside the infra-plane-integration-sdk repository, from the repository root
cd infra-plane-integration-sdk
mvn -B -ntp clean install
```

Then depend on it:

```xml
<dependency>
    <groupId>io.github.dp-3510</groupId>
    <artifactId>infra-plane-integration-sdk</artifactId>
    <version>1.5.1-beta-01-SNAPSHOT</version>
</dependency>
```

Requires **Java 21** and `io.github.dp-3510:core:1.5.1-beta-01-SNAPSHOT`. The SDK uses the Spring
Boot `4.2.0` BOM and Jackson 3 `tools.jackson.core:jackson-databind`; `JsonNode`/`ObjectMapper` in
SDK public signatures are `tools.jackson.databind.*` types.

---

## 2. Boot the stack

```java
import io.github.dp3510.core.main.ModuleManager;
import io.github.dp3510.infra_plane_integration_sdk.main.L1AppStarter;

public class Main {
    public static void main(String[] args) {
        ModuleManager.initTerminal();          // terminal first, so commands can register
        new L1AppStarter().processing();       // core (L0) + SDK (L1)

        ModuleManager.getTerminal().start();   // keeps the JVM alive
    }
}
```

`L1AppStarter.processing()` starts core internally, so one call boots both layers. Everything
the SDK builds lands in `ModuleManager`:

| Additional module key | Content |
|----------------------|---------|
| `"infrastructure-configurations"` | `InfrastructureConfigurations` |
| `"infra-plane-response-parser"` | `ResponseHandler` |
| `"infra-plane-adapter"` | `InfraPlaneAdapter` |

### Result API and progress

Use `processingWithResult()` when the caller needs the real bootstrap outcome:

```java
ProcessingResult<Boolean> l1Result = new L1AppStarter().processingWithResult();
```

Both `processing()` and `processingWithResult()` exist on `L1AppStarter` and `L1CommandSetter`;
the `void` methods delegate to the result-returning ones.

After core bootstrap completes, `L1AppStarter` runs a six-step `l1-bootstrap` progress session
through core's `TerminalProgressRunner` (`ModuleManager.getTerminalProgressController()`). The L0
and L1 sessions are sequential — never two live progress footers at once. All rendering,
interruption handling, and final output are owned by core; the SDK contains no ANSI or footer
logic. If the terminal module is absent, L1 command registration is warning-skipped and bootstrap
still succeeds.

---

## 3. Set the environment (boot contracts)

Core's variables plus the SDK's own (see [arguments/](../arguments/)):

```bash
# core: CORE_AUTO_START, IS_APP_ACTIVE, APP_NAME, debugging toggles, network, vault, clients...

# SDK:
IS_SERVICE=true
IS_SERVER=false
IS_CONNECTED_TO_INFRASTRUCTURE=true
INFRASTRUCTURE_SERVER_PROTOCOL=https
INFRASTRUCTURE_SERVER_HOST=infra-plane.internal
INFRASTRUCTURE_SERVER_PORT=8443
HAS_REMOTE_CONFIG=true
REMOTE_CONFIG_NAME=my-app-config
REMOTE_CONFIG_AUTO_LOAD=true
HAS_REMOTE_SERVICE_REPORT=false
REMOTE_SERVICE_REPORT_NAME=not-used

# secrets (when VAULT_USE=false):
APP_AUTH_CLEAR_KEY=clear-key-value
APP_ACCESS_TOKEN=access-token-value
```

---

## 4. Talk to infra-plane

```java
InfraPlaneAdapter adapter =
    (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");

// or build requests yourself:
AnyDataRequestsBuilder builder = new AnyDataRequestsBuilder(
    ModuleManager.getMainConfigurations(),
    (InfrastructureConfigurations) ModuleManager.getAdditionalModules("infrastructure-configurations"),
    ModuleManager.getSecretManager()
);
ProcessingResult<HttpRequest> requestResult = builder.place(document, "my-db", "my-collection");
```

Send through core's `HttpRequestSender`, parse through `ResponseHandler` — both follow the
`ProcessingResult` conventions.

---

## 5. Terminal progress — inherited core behavior

The L1 `l1-bootstrap` session inherits core's progress semantics and limitations:

- In interactive mode the progress line is a continuously recomposed footer row above the input
  prompt — not a permanently fixed screen row.
- In simple/non-interactive mode there are no live frames; only the final progress state is
  emitted.
- Terminal resize is unsupported — the width is read once when the session starts.
- `$ interrupt` red/final behavior is guaranteed only for commands composed through core's
  `TerminalProgressCommandAdapter`; direct session users must follow core's documented
  finalization discipline.

See core's documentation for the full progress API, renderer modes, and state model.
