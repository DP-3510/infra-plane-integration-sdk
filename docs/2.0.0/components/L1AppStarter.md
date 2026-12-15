# L1AppStarter

`io.github.dp3510.infra_plane_integration_sdk.main.L1AppStarter` — the L1 entry point.

```java
new L1AppStarter().processing();            // void, kept for compatibility
new L1AppStarter().processingWithResult();  // ProcessingResult<Boolean>
```

Both methods boot the same sequence; `processing()` delegates to `processingWithResult()`.
The no-argument constructor uses the runtime `LxEnvironmentInt` from
`ModuleManager.getEnvironment()`; `new L1AppStarter(environment)` injects one for tests or
embedded hosts.

## Sequence

1. `new CoreStarterModule(null, environment).processingWithResult()` — the whole core (L0) bootstrap.
   If it fails, the L1 layer stops with an `ERROR` result instead of continuing blind.
2. Fetches `ModuleManager.getTerminalProgressController()` and runs the six-step
   `l1-bootstrap` session through `TerminalProgressRunnerModule`. The L0 and L1 progress sessions are
   sequential — the L1 session starts only after core bootstrap finished, so two live progress
   footers never overlap.
3. Inside the progress task, in order:
   - logs `<=== L1 INFRA-PLANE-INTEGRATION-SDK STARTED ===>` and advances step 1;
   - when core's `CORE_AUTO_START=false`, returns success immediately — the configured path
     completed, so the runner still finalizes the progress at 100%;
   - `L1ModuleBuilderController.buildAdditionalModules()` — builds
     `InfrastructureModule` and registers `"infra-plane-response-parser"`;
   - `L1CommandSetter.processingWithResult()` — registers the L1 terminal commands (warning-skipped
     when the terminal module is absent);
   - registers the `"infra-plane-adapter"` additional module;
   - `L1DataLoadController` — loads env and remote secrets, advancing the progress after each
     step;
   - when every integration step succeeded, logs
     `<=== L1 INFRA-PLANE-INTEGRATION-SDK LAYER LOGS ENDS HERE ===>` — the marker is printed
     only on success, after the failure check.

## Result semantics

- `ProcessingResult<Boolean>` reports `true` only when every integration step succeeded;
  a failed secret load, command registration, or adapter registration produces `false` with an
  `ERROR` result while still running the runner's finalization (`FAILED` progress state, not
  `INTERRUPTED`).
- An already-registered adapter is a `WARNING`, not a failure; a registration that neither
  placed nor found the module is an error.
- Progress rendering, interruption (`$ interrupt` is not applicable during bootstrap), and the
  single final progress output are owned by core — see core's progress documentation. In
  non-interactive mode there are no live frames; only the final state is emitted.

Everything is wrapped in try/catch — failures return `EXCEPTION` results instead of throwing.
