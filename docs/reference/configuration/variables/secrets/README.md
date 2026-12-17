# Secrets variables

The four secret variables the SDK reads, all stored as `char[]` in the
`LxSecretStoreInt` secret store (`ModuleManager.getSecretManager()`) and never
logged. Which variables are required depends on two switches:

- `IS_CONNECTED_TO_INFRASTRUCTURE` (SDK-owned,
  [../infrastructure/IS_CONNECTED_TO_INFRASTRUCTURE.md](../infrastructure/IS_CONNECTED_TO_INFRASTRUCTURE.md))
- `VAULT_USE` (core-owned Vault flag — see [../core/README.md](../core/README.md))

## Load matrix

`L1DataLoadController` runs two phases during L1 bootstrap:

| Phase | Loader | Runs when | Variables |
|-------|--------|-----------|-----------|
| `loadEnvSecrets()` | `InfrastructureSecretsEnvLoader` | `VAULT_USE=false` (INFO-success skip when `true`) | `APP_AUTH_CLEAR_KEY`, `APP_ACCESS_TOKEN` |
| `loadRemoteSecrets()` step 1 | `VaultSecretsEnvLoader` | `VAULT_USE=true` (INFO-success skip when `false`) | `INFR_VAULT_SECRET_PATH`, `INFR_VAULT_SECRET_TOKEN` |
| `loadRemoteSecrets()` step 2 | `InfrastructureSecretsLoader` | `VAULT_USE=true` (INFO-success skip when `false`) | fetches `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` **from Vault**, not env |

Both loaders also require `IS_CONNECTED_TO_INFRASTRUCTURE=true`; otherwise
they fail with `LogStatus.SECURITY` errors and `loadRemoteSecrets()` aborts
the L1 start.

## Variables

| Variable | Type | Source | File |
|----------|------|--------|------|
| `APP_AUTH_CLEAR_KEY` | Secret (`char[]`) | env (no Vault) or Vault response | [APP_AUTH_CLEAR_KEY.md](APP_AUTH_CLEAR_KEY.md) |
| `APP_ACCESS_TOKEN` | Secret (`char[]`) | env (no Vault) or Vault response | [APP_ACCESS_TOKEN.md](APP_ACCESS_TOKEN.md) |
| `INFR_VAULT_SECRET_PATH` | Secret (`char[]`) | env only | [INFR_VAULT_SECRET_PATH.md](INFR_VAULT_SECRET_PATH.md) |
| `INFR_VAULT_SECRET_TOKEN` | Secret (`char[]`) | env only | [INFR_VAULT_SECRET_TOKEN.md](INFR_VAULT_SECRET_TOKEN.md) |

## Failure semantics

- Missing `APP_*` env values when `VAULT_USE=false` are **hard failures**:
  `InfrastructureSecretsEnvLoader` parses each var only when the secret store
  does not already hold it, then verifies both keys exist and returns
  `LogStatus.SECURITY` errors otherwise.
- Missing `INFR_VAULT_*` env values when `VAULT_USE=true` fail with
  `"Failed load INFR_VAULT_SECRETS."` (`LogStatus.ERROR`).
- A Vault response missing `APP_AUTH_CLEAR_KEY` or `APP_ACCESS_TOKEN` fails
  with `LogStatus.SECURITY`; after a successful load the SDK removes the
  `INFR_VAULT_SECRET_*` entries from the secret store (cleanup failure is a
  `LogStatus.WARNING`, not fatal).
- `APP_AUTH_CLEAR_KEY` is attached to every infra-plane request as the
  `Auth-Clear-Key` header by `BaseRequestsBuilder`.

## Related

- [../infrastructure/](../infrastructure/) — the module variables that gate
  secret loading.
- [../core/](../core/) — core-owned variables (`VAULT_USE`, Vault connection,
  HTTP client flags) the secret path depends on.
- [../../../../api/components/SecretLoaders.md](../../../../api/components/SecretLoaders.md)
  — component page for the four loader classes.
- [../../../../api/components/L1DataLoadController.md](../../../../api/components/L1DataLoadController.md)
  — orchestration of the two phases.
- Runnable templates:
  [expl/environment/vault-secrets.env.example](../../../../../expl/environment/vault-secrets.env.example)
  and
  [expl/environment/vault-mtls.env.example](../../../../../expl/environment/vault-mtls.env.example);
  Vault secret shape:
  [expl/vault/vault-expectations.md](../../../../../expl/vault/vault-expectations.md).

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
