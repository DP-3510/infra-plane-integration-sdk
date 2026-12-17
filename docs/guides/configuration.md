# Configuration

How the SDK is configured: which environment variables it reads, who parses
them, and where the canonical per-variable reference lives. This page is an
overview and index — the authoritative details are the pages under
[reference/configuration/](../reference/configuration/).

## Ownership model

The SDK parses **15 environment variables of its own**, split into two groups:

- **11 infrastructure variables** parsed by
  `builders.env.modules.InfrastructureModuleBuilder` into
  `modules.InfrastructureModule` (registered as `"infrastructure-module"`).
  All eleven are required and non-empty when
  `MAIN_MODULE_CORE_AUTO_START=true`; `tryToLoad()` builds the module only when
  every parse succeeds, otherwise the L1 bootstrap fails with
  `"Failed to build INFRASTRUCTURE_MODULE."`.
- **4 secret variables** parsed by the secret loaders:
  `APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN` (env or Vault response) plus
  `INFR_VAULT_SECRET_PATH` and `INFR_VAULT_SECRET_TOKEN` (env only, Vault
  path).

Everything else — `MAIN_MODULE_*`, `DEBUGGING_MODULE_*`, `VAULT_*`,
`NTW_VAULT_*`, keystore/truststore, HTTP-client build and retry variables —
is **core-owned**: core builders and loaders parse it during the L0 bootstrap
that `L1AppStarter` runs first. The SDK surfaces the core variables it depends
on as pointer pages under
[reference/configuration/variables/core/](../reference/configuration/variables/core/).

## Variable groups at a glance

| Group | Count | Parsed by | Reference |
|-------|-------|-----------|-----------|
| Infrastructure | 11 | `InfrastructureModuleBuilder` | [variables/infrastructure/](../reference/configuration/variables/infrastructure/) |
| Secrets | 4 | `InfrastructureSecretsEnvLoader`, `VaultSecretsEnvLoader`, `InfrastructureSecretsLoader` | [variables/secrets/](../reference/configuration/variables/secrets/) |
| Core-owned pointers | 11 surfaced | core builders/loaders | [variables/core/](../reference/configuration/variables/core/) |

The full index with types, requirements, and parse-source citations is
[reference/configuration/variables/README.md](../reference/configuration/variables/README.md).
Conventions (command naming, `ProcessingResult` statuses) live under
[reference/conventions/](../reference/conventions/).

## Choosing an environment template

The SDK reads no `.env` files itself. Copy a template from
[expl/environment/](../../expl/environment/) into an operator-managed file,
fill in real values there, and export the variables (or inject them through
core's `EnvironmentModule`).

| Template | Use when |
|----------|----------|
| [sdk-bootstrap.env.example](../../expl/environment/sdk-bootstrap.env.example) | Minimal full SDK boot; `VAULT_USE=false`, env secrets |
| [infrastructure-http.env.example](../../expl/environment/infrastructure-http.env.example) | Plain-HTTP infra-plane transport; TLS vars unset |
| [vault-secrets.env.example](../../expl/environment/vault-secrets.env.example) | `VAULT_USE=true`; `APP_*` secrets come from the Vault response |
| [vault-mtls.env.example](../../expl/environment/vault-mtls.env.example) | Vault plus mTLS (`NTW_VAULT_*`, `KEY_STORE_*`, `TRUST_STORE_*`) |
| [remote-config-report.env.example](../../expl/environment/remote-config-report.env.example) | `HAS_REMOTE_CONFIG` / `HAS_REMOTE_SERVICE_REPORT` enabled |

All eleven infrastructure variables must parse successfully for the module to
load; when a remote feature is disabled keep its `*_NAME` variable set to a
non-empty placeholder such as `not-set`.

## Secrets selection

`VAULT_USE` (core-owned) selects the secret source:

- `VAULT_USE=false` → `APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN` are read
  from the environment by `InfrastructureSecretsEnvLoader`.
- `VAULT_USE=true` → `INFR_VAULT_SECRET_PATH` and `INFR_VAULT_SECRET_TOKEN`
  are read from the environment by `VaultSecretsEnvLoader`, then
  `InfrastructureSecretsLoader` fetches `APP_AUTH_CLEAR_KEY` /
  `APP_ACCESS_TOKEN` from the Vault KV-v2 response.

Both secret paths require `IS_CONNECTED_TO_INFRASTRUCTURE=true`. The full
matrix and failure semantics are in
[reference/configuration/variables/secrets/README.md](../reference/configuration/variables/secrets/README.md)
and the guide [integration/secrets-and-vault.md](integration/secrets-and-vault.md).

## Runtime editing and reload

No-argument consumers use the runtime environment maintained by core, so
values edited with core's `$ env-edit` terminal command are visible to reload
operations. `$ ld-infr-sec` re-runs the secret-loading pipeline on demand —
see [operations/terminal.md](../operations/terminal.md).

## Related

- [getting-started.md](getting-started.md) — bootstrap walkthrough.
- [integration/README.md](integration/README.md) — remote features that the
  `HAS_REMOTE_*` variables enable.
- [api/components/InfrastructureModuleBuilder.md](../api/components/InfrastructureModuleBuilder.md)
  — the parsing source for the eleven infrastructure variables.
- Frozen 2.0.0 seed:
  [docs/2.0.0/usage/configuration-and-secrets.md](../2.0.0/usage/configuration-and-secrets.md)
  and [docs/2.0.0/arguments/](../2.0.0/arguments/).

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
