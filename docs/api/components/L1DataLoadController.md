# L1DataLoadController

**Source:** `io.github.dp3510.infra_plane_integration_sdk.loaders` — `L1DataLoadController`
**Audience:** consumers embedding the SDK

## Purpose

Orchestrates infrastructure secret loading during L1 bootstrap and on demand
via the `$ ld-infr-sec` terminal command. It delegates to the concrete loaders
in [SecretLoaders.md](SecretLoaders.md).

## Contract

```java
public class L1DataLoadController {
    public L1DataLoadController();
    public L1DataLoadController(LxEnvironmentInt environment);
    public ProcessingResult<Boolean> loadEnvSecrets();
    public ProcessingResult<Boolean> loadRemoteSecrets();
}
```

Same constructor convention: no-arg uses `ModuleManager.getEnvironment()`;
the one-arg form injects an `LxEnvironmentInt` (`null` falls back to the
manager's environment).

## Loader map

| Method | Loaders run | Purpose |
|--------|-------------|---------|
| `loadEnvSecrets()` | `InfrastructureSecretsEnvLoader` | Reads `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` from env into the secret store — skipped automatically while Vault usage is enabled |
| `loadRemoteSecrets()` | `VaultSecretsEnvLoader`, then `InfrastructureSecretsLoader` | Reads `INFR_VAULT_SECRET_PATH` / `INFR_VAULT_SECRET_TOKEN` from env into the secret store, then fetches `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` from Vault — both skipped when Vault usage is disabled |

## Behavior notes

- `loadRemoteSecrets()` aborts with an `ERROR` result when `VaultSecretsEnvLoader`
  fails; `InfrastructureSecretsLoader` runs only after the vault secrets are
  staged.
- Each underlying loader enforces its own preconditions (`IS_CONNECTED_TO_INFRASTRUCTURE`,
  secret-manager presence, `VAULT_USE`) and returns `SECURITY`-level results on
  missing prerequisites — see [SecretLoaders.md](SecretLoaders.md).
- Failures are caught and returned as `EXCEPTION` results; nothing throws.

## Related

- [SecretLoaders.md](SecretLoaders.md)
- [Commands.md](Commands.md) — `$ ld-infr-sec` invokes this controller
- Frozen seed: [../../2.0.0/components/L1DataLoadController.md](../../2.0.0/components/L1DataLoadController.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
