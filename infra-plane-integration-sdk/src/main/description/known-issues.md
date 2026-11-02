# Known issues and surprising behaviour

As of SDK `1.4.0`. Each entry states the observable behaviour and the workaround.

---

### `HAS_REMOTE_SERVICE_REPORT` mirrors `HAS_REMOTE_CONFIG`

`InfrastructureConfigurationsBuilder.tryToLoad()` passes `hasRemoteConfigResult.getData()` into
the `HAS_REMOTE_SERVICE_REPORT` parameter of the constructor, so whatever `HAS_REMOTE_CONFIG`
is set to, `HAS_REMOTE_SERVICE_REPORT` gets the same value (and the real
`hasRemoteServiceReportResult` is parsed but never used beyond validation).

**Workaround.** Treat `HAS_REMOTE_SERVICE_REPORT` as unreliable — gate report loading on
`REMOTE_SERVICE_REPORT_NAME` having a meaningful value instead.

---

### `AdditionlRequestsBuilder` and `OwnedEntitesRequestsBuilder` ignore their constructor arguments

Both constructors accept `MainConfigurations`, `InfrastructureConfigurations` and
`SecretManager` but then read everything from `ModuleManager` instead — including
`infrastructure-configurations` from the additional modules. The parameters are dead.

**Workaround.** Make sure `"infrastructure-configurations"` is registered in `ModuleManager`
before using these builders, or use `AnyDataRequestsBuilder`, which honours its constructor
arguments.

---

### `L1DataLoadController.loadEnvSecrets()` runs the remote loader

`loadEnvSecrets()` calls `InfrastructureSecretsLoader` (the remote/Vault one), while the env
reader `InfrastructureSecretsEnvLoader` is only invoked through
`$ load-infr-secrets` or `loadRemoteSecrets()`'s companion `VaultSecretsEnvLoader`. In the
normal `L1AppStarter` sequence both methods run, so the secrets still load — just later than
the method name suggests.

**Workaround.** Call both methods, or use `$ load-infr-secrets` to force the env path.

---

### `DocumentsRecover` is marked `// TO FINISH`

The class comment says `// TO FINISH` — id extraction works (objects via `_id`, arrays via
value nodes) but no recovery logic beyond `extractIdsFromBodyRequest(...)` exists yet.
