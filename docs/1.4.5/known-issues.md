# Known issues and surprising behaviour

As of SDK `1.4.5`. Each entry states the observable behaviour and the workaround.

---

### `DocumentsRecover` is marked `// TO FINISH`

The class comment says `// TO FINISH` — id extraction works (objects via `_id`, arrays via
value nodes) but no recovery logic beyond `extractIdsFromBodyRequest(...)` exists yet.

---

## Fixed in 1.4.5

The following issues existed in `1.4.0` and were fixed in `1.4.5`:

- **`HAS_REMOTE_SERVICE_REPORT` mirrored `HAS_REMOTE_CONFIG`** — `InfrastructureConfigurationsBuilder`
  passed `hasRemoteConfigResult.getData()` into the `HAS_REMOTE_SERVICE_REPORT` constructor
  parameter. The correct parse result is now used.
- **`AdditionlRequestsBuilder` and `OwnedEntitesRequestsBuilder` ignored their constructor
  arguments** — both builders now honour the passed `MainConfigurations`,
  `InfrastructureConfigurations` and `SecretManager` instead of re-reading them from
  `ModuleManager`.
- **`L1DataLoadController.loadEnvSecrets()` ran the remote loader** — it now invokes
  `InfrastructureSecretsEnvLoader`, so with Vault disabled `APP_AUTH_CLEAR_KEY` and
  `APP_ACCESS_TOKEN` load from the environment during bootstrap.
- **`replaceManyById` sent POST instead of PUT** — the server's universal replace-many endpoint
  is `@PutMapping`; the builder now uses PUT, so the call no longer fails with 405.
- **`approveAccessToEndPoint` sent swapped token headers** — `Token-Owner` now carries the token
  owner and `Id` the clear token id, matching the server contract.
- **The secure default HTTP client was skipped** — `InfraPlaneAdapter` and
  `InfrastructureSecretsLoader` now fall back custom -> default -> trust-all, so properly
  validating TLS is used before the insecure client.
