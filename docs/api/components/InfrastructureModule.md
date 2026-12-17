# InfrastructureModule

**Source:** `io.github.dp3510.infra_plane_integration_sdk.modules` — `InfrastructureModule`
**Audience:** consumers, operators

## Purpose

The L1 infrastructure module — an immutable snapshot of the SDK's
infrastructure configuration, built by `InfrastructureModuleBuilder` and
stored by `L1ModuleBuilderController` under the `ModuleManager` additional-module
key `"infrastructure-module"`. Same pattern as core's modules: `public final`
fields, no-arg defaults, `ARE_SET` flag.

## Contract

```java
public class InfrastructureModule {
    public final boolean IS_SERVICE;
    public final boolean IS_SERVER;
    public final boolean IS_CONNECTED_TO_INFRASTRUCTURE;
    public final String INFRASTRUCTURE_SERVER_PROTOCOL;
    public final String INFRASTRUCTURE_SERVER_HOST;
    public final int INFRASTRUCTURE_SERVER_PORT;
    public final String INFRASTRUCTURE_SERVER_ADDR; // computed: protocol://host:port
    public final boolean HAS_REMOTE_CONFIG;
    public final String REMOTE_CONFIG_NAME;
    public final boolean REMOTE_CONFIG_AUTO_LOAD;
    public final boolean HAS_REMOTE_SERVICE_REPORT;
    public final String REMOTE_SERVICE_REPORT_NAME;
    public final boolean ARE_SET;
}
```

| Field | Meaning |
|-------|---------|
| `IS_SERVICE` / `IS_SERVER` | application role markers |
| `IS_CONNECTED_TO_INFRASTRUCTURE` | master switch for secret loading and infra-plane communication — gates `InfrastructureSecretsEnvLoader`, `InfrastructureSecretsLoader`, `VaultSecretsEnvLoader`, and every `InfraPlaneAdapter` call |
| `INFRASTRUCTURE_SERVER_PROTOCOL` / `HOST` / `PORT` | folded into the computed `INFRASTRUCTURE_SERVER_ADDR` (`protocol://host:port`) used by all request builders |
| `HAS_REMOTE_CONFIG`, `REMOTE_CONFIG_NAME`, `REMOTE_CONFIG_AUTO_LOAD` | remote configuration document ownership. `REMOTE_CONFIG_AUTO_LOAD` is a stored hint flag — the SDK has **no** auto-loader; consumers must call `InfraPlaneAdapter.fetchOwnedConfigById()` themselves |
| `HAS_REMOTE_SERVICE_REPORT`, `REMOTE_SERVICE_REPORT_NAME` | remote service report document ownership |

## Usage

```java
InfrastructureModule module =
    (InfrastructureModule) ModuleManager.getAdditionalModules("infrastructure-module");
```

The no-arg constructor produces `ARE_SET = false` with `"not-set"` defaults;
the full constructor sets `ARE_SET = true`. Printed by the `$ infra-stats`
terminal command — see [Commands.md](Commands.md).

## Behavior notes

- `INFRASTRUCTURE_SERVER_ADDR` is computed in the constructor from the three
  server fields; it is not independently settable.
- Fields are `final` — the module is a snapshot, not a live config.

## Related

- [InfrastructureModuleBuilder.md](InfrastructureModuleBuilder.md)
- [InfraPlaneAdapter.md](InfraPlaneAdapter.md)
- [Commands.md](Commands.md) — `$ infra-stats` output
- Frozen seed: [../../2.0.0/components/InfrastructureModule.md](../../2.0.0/components/InfrastructureModule.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
