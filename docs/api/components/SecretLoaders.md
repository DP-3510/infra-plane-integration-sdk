# Secret loaders

**Source:** `io.github.dp3510.infra_plane_integration_sdk.loaders.*` — group page covering `BaseSecretsEnvLoader`, `InfrastructureSecretsEnvLoader`, `VaultSecretsEnvLoader`, `InfrastructureSecretsLoader`
**Audience:** consumers configuring secrets

## Purpose

The SDK loads infrastructure credentials into core's `LxSecretStoreInt`
secret manager through two paths: environment variables (default) and Vault
(opt-in via `VAULT_USE`). All loaders are invoked by
[L1DataLoadController.md](L1DataLoadController.md) during bootstrap and by the
`$ ld-infr-sec` terminal command.

## Class inventory

| Class | Package | Role |
|-------|---------|------|
| `BaseSecretsEnvLoader` | `loaders.env.secrets` | `abstract` base: owns the `LxEnvironmentInt`, the `VAULT_USE` skip gate, and the `tryToLoad`/message contract |
| `InfrastructureSecretsEnvLoader` | `loaders.env.secrets` | Loads `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` from env; skipped while Vault usage is enabled |
| `VaultSecretsEnvLoader` | `loaders.env.secrets` | Loads `INFR_VAULT_SECRET_PATH` / `INFR_VAULT_SECRET_TOKEN` from env into the secret store; skipped while Vault usage is disabled |
| `InfrastructureSecretsLoader` | `loaders.remote.secrets` | Fetches `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` from Vault and stores them; not an env loader — run after `VaultSecretsEnvLoader` |

## Environment variables

| Variable | Consumed by | Notes |
|----------|-------------|-------|
| `APP_AUTH_CLEAR_KEY` | `InfrastructureSecretsEnvLoader` (env path), `InfrastructureSecretsLoader` (Vault response field), `InfraPlaneAdapter` / request builders (as `Auth-Clear-Key` header) | Required for any infra-plane call |
| `APP_ACCESS_TOKEN` | `InfrastructureSecretsEnvLoader`, `InfrastructureSecretsLoader` (Vault response field), `InfraPlaneAdapter.checkBeforeProcessing` | Presence-checked by the adapter; never sent as a header |
| `INFR_VAULT_SECRET_PATH` | `VaultSecretsEnvLoader` → secret store → `VaultServerAdapterModule.fetchSecrets` | Vault KV path (core appends `/data/data`) |
| `INFR_VAULT_SECRET_TOKEN` | same chain | Vault token (`X-Vault-Token` header) |

Per-variable reference pages live under
[../../reference/configuration/variables/](../../reference/configuration/variables/)
(`secrets/` for the four secret variables, `infrastructure/` for the module
variables that gate loading); the frozen seeds are
[../../2.0.0/arguments/secrets/](../../2.0.0/arguments/secrets/) and
[../../2.0.0/arguments/infrastructure/](../../2.0.0/arguments/infrastructure/).

## Behavior notes

- **Vault gate:** `BaseSecretsEnvLoader.processing()` checks
  `ModuleManager.getVaultModule().VAULT_USE` first —
  `InfrastructureSecretsEnvLoader` skips when it is `true`,
  `VaultSecretsEnvLoader` skips when it is `false` or the vault module is
  absent. Skips return `INFO` success.
- **Connection gate:** both env loaders and the remote loader require
  `InfrastructureModule.IS_CONNECTED_TO_INFRASTRUCTURE == true`
  (fetched via the `"infrastructure-module"` additional module); violations
  return `SECURITY` errors.
- `InfrastructureSecretsEnvLoader.tryToLoad()` only writes a secret when it is
  not already present in the store, then fails with `SECURITY` if either key
  is still missing — it never overwrites an existing secret.
- `InfrastructureSecretsLoader` requires the two `INFR_VAULT_SECRET_*` keys in
  the secret store, fetches through `HttpClientsFallbackHandler` + core's
  `VaultServerAdapterModule`, extracts the `/data/data` node, requires both
  `APP_*` fields, stores them, then **removes** the `INFR_VAULT_SECRET_*`
  keys (cleanup failure downgrades to `WARNING`). See
  [HttpClientsFallbackHandler.md](HttpClientsFallbackHandler.md) for the HTTP
  path and its `ClientsModule` precondition.
- All methods return `ProcessingResult<Boolean>`; failures are `ERROR` or
  `SECURITY`, exceptions are caught into `EXCEPTION` results.

## Related

- [L1DataLoadController.md](L1DataLoadController.md)
- [Commands.md](Commands.md) — `$ ld-infr-sec`
- [HttpClientsFallbackHandler.md](HttpClientsFallbackHandler.md)
- [InfrastructureModule.md](InfrastructureModule.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
