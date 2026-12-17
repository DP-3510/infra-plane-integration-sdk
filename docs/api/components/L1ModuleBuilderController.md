# L1ModuleBuilderController

**Source:** `io.github.dp3510.infra_plane_integration_sdk.builders` — `L1ModuleBuilderController`
**Audience:** consumers embedding the SDK

## Purpose

Builds the L1 additional modules during bootstrap. It runs
`InfrastructureModuleBuilder` and, on success, stores the result under the
`ModuleManager` additional-module key `"infrastructure-module"`; it also
registers a fresh `ResponseHandler` under `"infra-plane-response-parser"`.

## Contract

```java
public class L1ModuleBuilderController {
    public L1ModuleBuilderController();
    public L1ModuleBuilderController(LxEnvironmentInt environment);
    public ProcessingResult<Boolean> buildAdditionalModules();
}
```

The constructors follow the SDK convention: the no-arg form uses
`ModuleManager.getEnvironment()`, the one-arg form injects an
`LxEnvironmentInt` (a `null` argument falls back to the manager's environment).

## Usage

```java
ProcessingResult<Boolean> result = new L1ModuleBuilderController(environment).buildAdditionalModules();
if (!result.getSuccess())
    return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, failed to build L1 additional modules.");
```

Normally invoked by `L1AppStarter` — see [L1AppStarter.md](L1AppStarter.md).

## Behavior notes

- Returns `ProcessingResult.success(..., true)` after registering both
  modules; any builder failure returns `ProcessingResult.error(..., false)`
  with `"Cannot proceed, failed to build INFRASTRUCTURE_MODULE."` — a failed
  build leaves `"infrastructure-module"` absent, so consumers see `null` from
  `ModuleManager.getAdditionalModules("infrastructure-module")`.
- The registered module keys are part of the public contract — see
  [InfrastructureModule.md](InfrastructureModule.md) for the module itself.
- Failures are caught and returned as `EXCEPTION` results; nothing throws.

## Related

- [InfrastructureModuleBuilder.md](InfrastructureModuleBuilder.md)
- [InfrastructureModule.md](InfrastructureModule.md)
- [ResponseHandler.md](ResponseHandler.md)
- Frozen seed: [../../2.0.0/components/L1ModuleBuilderController.md](../../2.0.0/components/L1ModuleBuilderController.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
