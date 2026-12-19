# L1ModuleBuilderController

**Source:** `io.github.dp3510.infra_plane_integration_sdk.builders` — `L1ModuleBuilderController`
**Audience:** consumers embedding the SDK

## Purpose

Builds the L1 additional modules during bootstrap. It runs
`InfrastructureModuleBuilder` and, on success, stores the result under the
`ModuleManager` additional-module key `"infrastructure-module"`; it also
registers a fresh `ResponseHandler` under `"infra-plane-response-parser"`.

`buildCoreConfigModules()` is the second entry point: it builds core's three
process-wide configuration modules — `SecurityModule`, `ProgressModule` and
`ExecutionModule` (the `SECURITY_TOKEN_*`, `TERMINAL_PROGRESS_*` and
`EXECUTION_MODULE_*` env surfaces) — through core's own
`SecurityModuleBuilder` / `ProgressModuleBuilder` / `ExecutionModuleBuilder`
and upserts each into the typed module registry via
`ModuleManager.getModuleRegistry().storeModule(...)`, the same path core's
`ModuleBuilderControllerModule.placeModuleByType` uses for L0-built modules.
`L1AppStarter` invokes it before `buildAdditionalModules()` so SDK modules
and tools can consume the config modules during their own build.

## Contract

```java
public class L1ModuleBuilderController {
    public L1ModuleBuilderController();
    public L1ModuleBuilderController(LxEnvironmentInt environment);
    public ProcessingResult<Boolean> buildAdditionalModules();
    public ProcessingResult<Boolean> buildCoreConfigModules();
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
- `buildCoreConfigModules()` returns `ProcessingResult.success(..., true)`
  only after all three modules are built **and** verified retrievable via
  `ModuleManager.getModule(...)`; a failed build or registration returns an
  `ERROR` result naming the module — `"Cannot proceed, failed to build
  SECURITY_MODULE."` / `"Cannot proceed, failed to register SECURITY_MODULE."`
  (same pattern for `PROGRESS_MODULE` and `EXECUTION_MODULE`). The upsert is
  idempotent — a
  repeated bootstrap replaces the stored instance with an identical
  env-derived one — and an SDK-provided `LxEnvironmentInt` overrides the L0
  values exactly like any other consumer-provided environment.
- `CORE_DEFAULT_PRESET_FALLBACK` is **not** applied here: the three modules
  are built via direct `builder.build()` calls, which never consult the
  flag (it is parsed only inside core's `ModuleBuilderControllerModule`
  L0 group builds). A failed Security/Progress/Execution build still fails
  L1 bootstrap with no default-preset fallback — pinned by the
  `coreDefaultPresetFallbackDoesNotRescueDirectBuilds` test.
- The registered module keys are part of the public contract — see
  [InfrastructureModule.md](InfrastructureModule.md) for the module itself.
- Failures are caught and returned as `EXCEPTION` results; nothing throws.

## Related

- [InfrastructureModuleBuilder.md](InfrastructureModuleBuilder.md)
- [InfrastructureModule.md](InfrastructureModule.md)
- [ResponseHandler.md](ResponseHandler.md)
- Frozen seed: [../../2.0.0/components/L1ModuleBuilderController.md](../../2.0.0/components/L1ModuleBuilderController.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-19
