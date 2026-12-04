# Integration guide

How to consume `DP-3510-frameworks:infra-plane-integration-sdk` from an application. This document
covers the SDK's own contracts — core's contracts are documented in core's documentation.

---

## 1. Install

The artifact is not published to Maven Central. Install core first, then the SDK:

```bash
cd core/core && mvn clean install
cd infra-plane-integration-sdk/infra-plane-integration-sdk && mvn clean install
```

Then depend on it:

```xml
<dependency>
    <groupId>DP-3510-frameworks</groupId>
    <artifactId>infra-plane-integration-sdk</artifactId>
    <version>1.4.5-SNAPSHOT</version>
</dependency>
```

Requires core `1.4.5-SNAPSHOT` and **Java 21**.

---

## 2. Boot the stack

```java
import core.main.ModuleManager;
import infra_plane_integration_sdk.main.L1AppStarter;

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
