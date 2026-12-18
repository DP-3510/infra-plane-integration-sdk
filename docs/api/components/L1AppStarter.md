# L1AppStarter

**Source:** `io.github.dp3510.infra_plane_integration_sdk.main` — `L1AppStarter`
**Audience:** consumers embedding the SDK

## Purpose

The L1 entry point. `L1AppStarter` implements core's `LxAppStarterInt`: it first
boots the whole core (L0) layer through `CoreStarterModule`, then — inside a
seven-step `l1-bootstrap` progress session — wires the core config modules,
builds the L1 modules, registers
the terminal commands, registers the `"infra-plane-adapter"` additional module,
and loads environment and remote secrets.

## Contract

```java
public class L1AppStarter implements LxAppStarterInt {
    public L1AppStarter();
    public L1AppStarter(LxEnvironmentInt environment);
    public void processing();
    public ProcessingResult<Boolean> processingWithResult();
}
```

The no-argument constructor uses `ModuleManager.getEnvironment()`; the
one-argument constructor injects an `LxEnvironmentInt` for tests or embedded
hosts. `processing()` delegates to `processingWithResult()`.

## Usage

```java
new L1AppStarter().processing();            // void, kept for compatibility
new L1AppStarter().processingWithResult();  // ProcessingResult<Boolean>
```

## Bootstrap sequence

Inside `TerminalProgressRunnerModule.processing("l1-bootstrap", 7, task)`:

1. `new CoreStarterModule(null, environment).processingWithResult()` — L0
   bootstrap; on failure the L1 layer stops with an `ERROR` result.
2. `ModuleManager.getTerminalProgressController()` must be non-null, else an
   `ERROR` result.
3. Log `<=== L1 INFRA-PLANE-INTEGRATION-SDK STARTED ===>` and advance step 1.
4. When `MainModule.CORE_AUTO_START` is `false`, return success immediately —
   the progress runner still finalizes at 100%.
5. `L1ModuleBuilderController.buildCoreConfigModules()` — builds core's
   `SecurityModule`, `ProgressModule` and `ExecutionModule` through core's own
   env builders and upserts them into the typed module registry via
   `ModuleManager.getModuleRegistry().storeModule(...)`; on failure the L1
   layer stops with an `ERROR` result. This step runs before the L1 additional
   modules because SDK modules and tools may consume them (execution engine,
   security token issuance, terminal progress rendering).
6. `L1ModuleBuilderController.buildAdditionalModules()` — builds
   `InfrastructureModule` and registers `"infra-plane-response-parser"`.
7. `L1CommandSetter.processingWithResult()` — registers L1 terminal commands
   (warning-skipped when the terminal module is absent).
8. Register `"infra-plane-adapter"` via `ModuleManager.addAdditionalModule` —
   an already-registered adapter is a `WARNING`, not a failure.
9. `L1DataLoadController` — `loadEnvSecrets()` then `loadRemoteSecrets()`,
   advancing the progress after each step.
10. On success, log
   `<=== L1 INFRA-PLANE-INTEGRATION-SDK LAYER LOGS ENDS HERE ===>` — printed
   only when every integration step succeeded.

## Behavior notes

- `ProcessingResult<Boolean>` reports `true` only when every integration step
  succeeded; a failed core-config-module build, secret load, command
  registration, or adapter registration produces `false` with an `ERROR`
  result while the runner still finalizes progress (`FAILED` state, not
  `INTERRUPTED`).
- The three core config modules are retrievable as typed modules after
  bootstrap — for example
  `ModuleManager.getModule(SecurityModule.class)` — each with `ARE_SET=true`.
  They are registered in core's typed module registry, not in the
  additional-module map, so they do not appear under
  `ModuleManager.getAdditionalModules(...)`.
- If the terminal progress controller is absent the starter fails cleanly —
  core's OOM-degraded mode (no live progress sessions) therefore yields an
  `ERROR` result, not a crash.
- Everything is wrapped in try/catch: failures return `EXCEPTION` results
  instead of throwing.
- Progress rendering and the single final progress output are owned by core —
  see core's progress contract (pointer in [interfaces.md](../interfaces.md)).

## Related

- [L1ModuleBuilderController.md](L1ModuleBuilderController.md)
- [L1CommandSetter.md](L1CommandSetter.md)
- [L1DataLoadController.md](L1DataLoadController.md)
- [InfraPlaneAdapter.md](InfraPlaneAdapter.md)
- Frozen seed: [../../2.0.0/components/L1AppStarter.md](../../2.0.0/components/L1AppStarter.md)
- Runnable example: [../../../expl/consumer-maven/](../../../expl/consumer-maven/)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
