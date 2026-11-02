# L1AppStarter

`infra_plane_integration_sdk.main.L1AppStarter` — the L1 entry point.

```java
new L1AppStarter().processing();
```

Runs, in order:

1. `new CoreStarter().processing()` — the whole core (L0) bootstrap;
2. logs `<=== L1 INFRA-PLANE-INTEGRATION-SDK STARTED ===>`;
3. when core's `CORE_AUTO_START=true`:
   - `L1ModuleBuilderController.buildAdditionalConfigModules()` — builds
     `InfrastructureConfigurations` and registers `"infra-plane-response-parser"`;
   - `L1CommandSetter.processing()` — registers the L1 terminal commands;
   - registers the `"infra-plane-adapter"` additional module;
   - `L1DataLoadController` — loads env and remote secrets;
   - logs `<=== L1 INFRA-PLANE-INTEGRATION-SDK LAYER LOGS ENDS HERE ===>`.

Everything is wrapped in try/catch — failures log `EXCEPTION` results instead of throwing.
