# Secrets and Vault

How the SDK loads the `APP_*` infrastructure credentials during L1 bootstrap,
and how the core-owned `VAULT_USE` switch selects between environment secrets
and Vault KV-v2 retrieval.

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

All four are SDK-owned secret variables stored as `char[]` in the
`LxSecretStoreInt` secret store (`ModuleManager.getSecretManager()`), never
logged. Reference pages:

| Variable | Source | Reference |
|----------|--------|-----------|
| `APP_AUTH_CLEAR_KEY` | env (no Vault) or Vault response | [secrets/APP_AUTH_CLEAR_KEY.md](../../reference/configuration/variables/secrets/APP_AUTH_CLEAR_KEY.md) |
| `APP_ACCESS_TOKEN` | env (no Vault) or Vault response | [secrets/APP_ACCESS_TOKEN.md](../../reference/configuration/variables/secrets/APP_ACCESS_TOKEN.md) |
| `INFR_VAULT_SECRET_PATH` | env only | [secrets/INFR_VAULT_SECRET_PATH.md](../../reference/configuration/variables/secrets/INFR_VAULT_SECRET_PATH.md) |
| `INFR_VAULT_SECRET_TOKEN` | env only | [secrets/INFR_VAULT_SECRET_TOKEN.md](../../reference/configuration/variables/secrets/INFR_VAULT_SECRET_TOKEN.md) |

`VAULT_USE` itself is core-owned — see
[reference/configuration/variables/core/](../../reference/configuration/variables/core/)
and the canonical core documentation it points to. `APP_AUTH_CLEAR_KEY` is
attached to every infra-plane request as the `Auth-Clear-Key` header by
`BaseRequestsBuilder`.

## Failure semantics

- Missing `APP_*` env values when `VAULT_USE=false` are **hard failures**:
  `InfrastructureSecretsEnvLoader` verifies both keys exist and returns
  `LogStatus.SECURITY` errors otherwise.
- Missing `INFR_VAULT_*` env values when `VAULT_USE=true` fail with
  `"Failed load INFR_VAULT_SECRETS."` (`LogStatus.ERROR`).
- A Vault response missing `APP_AUTH_CLEAR_KEY` or `APP_ACCESS_TOKEN` fails
  with `LogStatus.SECURITY`; after a successful load the SDK removes the
  `INFR_VAULT_SECRET_*` entries from the secret store (cleanup failure is a
  `LogStatus.WARNING`, not fatal).

## Environment templates

| Template | Secret setup |
|----------|--------------|
| [expl/environment/sdk-bootstrap.env.example](../../../expl/environment/sdk-bootstrap.env.example) | `VAULT_USE=false`; `APP_*` placeholders in env |
| [expl/environment/vault-secrets.env.example](../../../expl/environment/vault-secrets.env.example) | `VAULT_USE=true`; `APP_*` come from the Vault response |
| [expl/environment/vault-mtls.env.example](../../../expl/environment/vault-mtls.env.example) | Vault plus mTLS (`NTW_VAULT_*`, keystore/truststore) |

## Vault expectations

The Vault path must contain the `/data/` API segment (KV-v2), requests send
the `X-Vault-Token` header, and the response `/data/data` must contain
`APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN`. The full contract and a
placeholder response are under [expl/vault/](../../../expl/vault/):
[vault-expectations.md](../../../expl/vault/vault-expectations.md) and
[network-secret.example.json](../../../expl/vault/network-secret.example.json).

## Runtime reload

`$ ld-infr-sec` re-runs both secret phases on demand — env secrets first, then
the Vault phases when `VAULT_USE=true`. Failure aborts with
`"Cannot proceed, failed to load vault secrets."` or
`"Cannot proceed, infrastructure secrets loading failed."` depending on the
phase. See [operations/terminal.md](../../operations/terminal.md) for the
exact pipeline semantics.

## Related

- [integration/README.md](README.md) — shared adapter preconditions.
- [remote-config.md](remote-config.md) / [remote-report.md](remote-report.md)
  / [access-policy.md](access-policy.md) — features that consume these
  credentials.
- [api/components/SecretLoaders.md](../../api/components/SecretLoaders.md) —
  the four loader classes.
- [api/components/L1DataLoadController.md](../../api/components/L1DataLoadController.md)
  — orchestration of the two phases.
- [configuration.md](../configuration.md) — the full variable overview.

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
