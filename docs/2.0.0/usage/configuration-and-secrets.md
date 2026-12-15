# Configuration and secrets usage

## InfrastructureModule

The SDK builds the `InfrastructureModule` from the runtime `LxEnvironmentInt`. It describes whether the application is a service or server, whether it connects to infrastructure, how to reach the infra-plane server, and which remote config/report entities exist.

## Environment injection

Construct `L1AppStarter`, builders, and loaders with `EnvironmentModule.of(map)` in tests or embedded hosts. No-argument production usage reads the runtime environment maintained by core.

## Secret chain

Environment secrets are loaded first. Vault-backed loading is used when Vault is enabled and the required Vault path/token material exists. Loader failures are returned as `ProcessingResult` failures instead of being silently ignored.

## Runtime editing

Use core `$ env-edit` for runtime-editable values, then invoke the appropriate reload command or rebuild operation. L1 no-argument consumers use the same runtime environment object exposed by core.
