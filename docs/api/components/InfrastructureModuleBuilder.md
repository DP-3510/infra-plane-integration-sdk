# InfrastructureModuleBuilder

**Source:** `io.github.dp3510.infra_plane_integration_sdk.builders.env.modules` — `InfrastructureModuleBuilder`
**Audience:** consumers configuring the SDK

## Purpose

Parses the eleven SDK-owned infrastructure environment variables through the
core `LxEnvironmentInt` contract and builds an `InfrastructureModule`. Every
variable must parse successfully — a single failure makes `tryToLoad()` return
`null`.

## Contract

```java
public class InfrastructureModuleBuilder {
    public InfrastructureModuleBuilder();
    public InfrastructureModuleBuilder(LxEnvironmentInt environment);
    public ProcessingResult<InfrastructureModule> processing();
}
```

Same constructor convention as the other SDK builders: no-arg uses
`ModuleManager.getEnvironment()`; the one-arg form injects an environment
(`null` falls back to the manager's).

## Environment variables

All eleven are parsed with `parseBoolean`, `parseString`, or `parsePort`;
none has an SDK-side default — a missing or unparsable value fails the whole
build. Per-variable reference pages live under
[../../reference/configuration/variables/infrastructure/](../../reference/configuration/variables/infrastructure/);
the frozen per-var pages are the earlier seed:
[../../2.0.0/arguments/infrastructure/](../../2.0.0/arguments/infrastructure/).

| Variable | Parsed as | Feeds |
|----------|-----------|-------|
| `IS_SERVICE` | boolean | `InfrastructureModule.IS_SERVICE` |
| `IS_SERVER` | boolean | `InfrastructureModule.IS_SERVER` |
| `IS_CONNECTED_TO_INFRASTRUCTURE` | boolean | `InfrastructureModule.IS_CONNECTED_TO_INFRASTRUCTURE` |
| `INFRASTRUCTURE_SERVER_PROTOCOL` | string | `INFRASTRUCTURE_SERVER_PROTOCOL`, `INFRASTRUCTURE_SERVER_ADDR` |
| `INFRASTRUCTURE_SERVER_HOST` | string | `INFRASTRUCTURE_SERVER_HOST`, `INFRASTRUCTURE_SERVER_ADDR` |
| `INFRASTRUCTURE_SERVER_PORT` | port | `INFRASTRUCTURE_SERVER_PORT`, `INFRASTRUCTURE_SERVER_ADDR` |
| `HAS_REMOTE_CONFIG` | boolean | `HAS_REMOTE_CONFIG` |
| `REMOTE_CONFIG_NAME` | string | `REMOTE_CONFIG_NAME` |
| `REMOTE_CONFIG_AUTO_LOAD` | boolean | `REMOTE_CONFIG_AUTO_LOAD` (stored hint — no SDK auto-loader) |
| `HAS_REMOTE_SERVICE_REPORT` | boolean | `HAS_REMOTE_SERVICE_REPORT` |
| `REMOTE_SERVICE_REPORT_NAME` | string | `REMOTE_SERVICE_REPORT_NAME` |

A runnable template covering all eleven is
[../../../expl/environment/sdk-bootstrap.env.example](../../../expl/environment/sdk-bootstrap.env.example).

## Behavior notes

- `processing()` returns `ProcessingResult.success(..., module)` on success and
  `ProcessingResult.error(LogStatus.ERROR, "Failed to build INFRASTRUCTURE_MODULE.")`
  when any variable fails to parse; exceptions return `EXCEPTION` results.
- `L1ModuleBuilderController` registers the built module under
  `"infrastructure-module"` — see
  [L1ModuleBuilderController.md](L1ModuleBuilderController.md).

## Related

- [InfrastructureModule.md](InfrastructureModule.md)
- [SecretLoaders.md](SecretLoaders.md) — secret env vars (`APP_*`, `INFR_VAULT_*`)
- Frozen seed pages: [../../2.0.0/arguments/infrastructure/](../../2.0.0/arguments/infrastructure/)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
