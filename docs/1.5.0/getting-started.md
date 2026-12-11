# Getting started with the infra-plane integration SDK from zero

This guide shows how to build an L1 application integration on
`io.github.dp-3510:infra-plane-integration-sdk:1.5.1-beta-01-SNAPSHOT`. The SDK depends on
`io.github.dp-3510:core:1.5.1-beta-01-SNAPSHOT` and imports `io.github.dp3510.core.*`.

## 1. Understand the layer

The SDK is not a standalone application. It is the L1 integration layer between:

```text
L0 core             configuration, secrets, terminal, logging, HTTP clients
L1 integration SDK  infra-plane configuration, secrets, REST request builders
L2 application      service-specific business logic
```

The SDK boots core first, builds `InfrastructureConfigurations`, loads infrastructure secrets, registers L1 terminal commands, and exposes integration modules through `ModuleManager`.

## 2. Install dependencies

Both artifacts are snapshots; install core first, then the SDK. Each repository keeps its Maven
project in a nested module directory with the same name, so run each command from that
repository's root:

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

Application dependency:

```xml
<dependency>
    <groupId>io.github.dp-3510</groupId>
    <artifactId>infra-plane-integration-sdk</artifactId>
    <version>1.5.1-beta-01-SNAPSHOT</version>
</dependency>
```

The SDK itself depends on `io.github.dp-3510:core:1.5.1-beta-01-SNAPSHOT` and uses the Spring
Boot `4.2.0` BOM with Jackson 3 `tools.jackson.core:jackson-databind`.

## 3. Minimal application bootstrap

```java
import io.github.dp3510.core.main.ModuleManager;
import io.github.dp3510.infra_plane_integration_sdk.main.L1AppStarter;

public class Main {
    public static void main(String[] args) {
        ModuleManager.initTerminal();

        new L1AppStarter().processing();

        ModuleManager.getTerminal().start();
    }
}
```

`L1AppStarter` starts L0 core before building L1 modules. If core startup fails, the L1 layer stops instead of continuing with incomplete infrastructure.

Use `processingWithResult()` when the caller needs the real outcome:

```java
ProcessingResult<Boolean> l1Result = new L1AppStarter().processingWithResult();
if (!l1Result.getSuccess())
    return; // or handle the failure explicitly
```

After core startup, `L1AppStarter` runs the `l1-bootstrap` progress session through core's
`TerminalProgressRunner`; rendering and interruption handling are owned by core.

## 4. Minimal infrastructure configuration

Typical environment values:

```bash
# core
CORE_AUTO_START=true
APP_NAME=my-service
IS_APP_ACTIVE=false

# infrastructure identity
IS_SERVICE=true
IS_SERVER=false
IS_CONNECTED_TO_INFRASTRUCTURE=true

# infra-plane server connection
INFRASTRUCTURE_SERVER_PROTOCOL=https
INFRASTRUCTURE_SERVER_HOST=infra-plane.local
INFRASTRUCTURE_SERVER_PORT=50004

# remote entities
HAS_REMOTE_CONFIG=false
REMOTE_CONFIG_AUTO_LOAD=false
REMOTE_CONFIG_NAME=not-set
HAS_REMOTE_SERVICE_REPORT=false
REMOTE_SERVICE_REPORT_NAME=not-set
```

Exact argument contracts are documented in [arguments/](../arguments/).

## 5. Infrastructure secrets

The SDK expects application authentication material through the configured secret chain. Depending on Vault usage, secrets are loaded from the runtime environment or remotely through Vault.

Important examples:

```bash
APP_AUTH_CLEAR_KEY=not-set
APP_ACCESS_TOKEN=not-set
INFR_VAULT_SECRET_PATH=secret/data/apps/my-service/infrastructure
INFR_VAULT_SECRET_TOKEN=not-set
```

Do not commit real values. Use deployment-local env files or Vault.

## 6. Inject configuration for tests or embedded use

```java
import io.github.dp3510.core.tools.Environment;
import io.github.dp3510.infra_plane_integration_sdk.main.L1AppStarter;

import java.util.HashMap;
import java.util.Map;

Map<String, String> values = new HashMap<>();
values.put("CORE_AUTO_START", "false");
values.put("APP_NAME", "test-service");
values.put("IS_SERVICE", "true");
values.put("IS_SERVER", "false");
values.put("IS_CONNECTED_TO_INFRASTRUCTURE", "false");

new L1AppStarter(Environment.of(values)).processing();
```

No-argument consumers use the runtime environment stored in core `ModuleManager`. Values edited with `$ edit-env` are therefore visible to reload operations.

## 7. Use integration modules

Integration objects are shared through core `ModuleManager`. Retrieve the infrastructure configuration module by its registered key where existing SDK contracts require it, and prefer typed modules for new application-specific abstractions.

Operational code should use the SDK request builders/adapters instead of hand-building HTTP requests. They already integrate core HTTP-client fallback behavior and `ProcessingResult` status handling.

## 8. Terminal commands

The SDK registers L1 commands on top of core terminal commands:

```text
$ infrastructure-stats / $ infr-stats
$ load-infr-secrets
$ all-stats
```

`$ all-stats` includes core sections and the infrastructure section. Output uses strict blocks and colored module statuses:

```text
[INFRASTRUCTURE_CONFIGURATIONS] => [LOADED]
[SERVICE] => [ACTIVE]
[SERVER] => [DISABLED]
[INFRASTRUCTURE_CONNECTION] => [INACTIVE]
```

## 9. Error handling

Follow the core operational-result model. SDK methods return `ProcessingResult` where the operation can fail. Application code should check `getSuccess()` and stop or degrade explicitly instead of continuing blind.

## 10. Recommended L2 startup shape

```java
public class Main {
    public static void main(String[] args) {
        ModuleManager.initTerminal();
        new L1AppStarter().processing();

        // Register L2 modules and terminal commands.
        // Start business processing only after required modules are present.

        ModuleManager.getTerminal().start();
    }
}
```

L2 should not rebuild core HTTP clients, duplicate secret loading, or bypass SDK request builders. Compose the lower-layer modules instead.
