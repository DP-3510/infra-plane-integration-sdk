# infra-plane-integration-sdk env presets

Ready-to-use `.env` presets for consumers of the SDK (L1 layer). Each preset
directory contains the SDK-owned env files — `infrastructure.env` and
`secrets.env` — already filled with concrete values for one deployment
scenario. Copy the files into your deployment's env source (compose
`env_file`, systemd `EnvironmentFile`, container `--env-file`, …) and start
the application.

These presets configure **only the SDK's own env surface** — the 11
`InfrastructureModuleBuilder` variables and the SDK secret variables. All
core module settings (`MAIN_MODULE_*`, `VAULT_*`, `SSL_*`, `*_MODULE_*`,
`PERF_*`, …) remain the responsibility of the L0 deployment and are covered
by core's own `docker/java-21/core-env/` templates and filled examples; the
L2 application's domain settings are its own. Presets never set core vars —
where a preset depends on one (e.g. `VAULT_USE`), it is documented in
comments only.

The annotated per-scenario references remain in `expl/environment/`
(`sdk-bootstrap.env.example` etc.); these presets are their deployable
equivalents covering the SDK-owned subset.

## Presets

| Preset | What it configures | When to use |
|--------|--------------------|-------------|
| `minimal/` | `IS_CONNECTED_TO_INFRASTRUCTURE=false`; remote features off | SDK embedded in an app that does not talk to infra-plane, or first boot / smoke test |
| `env-secrets/` | Connected over https; `APP_AUTH_CLEAR_KEY`/`APP_ACCESS_TOKEN` from process env | Standard deployment without Vault (`VAULT_USE=false`) |
| `vault-secrets/` | Connected over https; `INFR_VAULT_SECRET_PATH`/`INFR_VAULT_SECRET_TOKEN` point at the Vault KV-v2 document holding `APP_AUTH_CLEAR_KEY`/`APP_ACCESS_TOKEN` | Vault-managed secrets (`VAULT_USE=true` on the core side) |
| `remote-config/` | `env-secrets/` base plus `HAS_REMOTE_CONFIG=true` with `REMOTE_CONFIG_NAME` and `REMOTE_CONFIG_AUTO_LOAD=true` | Apps that fetch their owned config document from infra-plane |
| `remote-config-report/` | `remote-config/` base plus `HAS_REMOTE_SERVICE_REPORT=true` with `REMOTE_SERVICE_REPORT_NAME` | Apps that also fetch/replace their owned service report document |

`REMOTE_CONFIG_AUTO_LOAD` is advisory only — no SDK loader consumes it;
consumers fetch documents explicitly via `InfraPlaneAdapter`. It documents
intent for operators reading `$ infra-stats`.

## Quick deploy

```bash
# env_file list / EnvironmentFile / --env-file — pick your mechanism:
cp docker/env-presets/<preset>/infrastructure.env /path/to/your-app.env
cat docker/env-presets/<preset>/secrets.env >> /path/to/your-app.env   # if present
# edit the REPLACE_ME values, then deploy
```

`secrets.env` is absent-content in `minimal/` (no secrets required) — copy
both files unconditionally; `minimal/secrets.env` contains comments only.

## What to edit per preset

- **All presets:** `INFRASTRUCTURE_SERVER_HOST`/`PORT`/`PROTOCOL` in
  `infrastructure.env` — point at the real infra-plane endpoint.
  `IS_SERVICE`/`IS_SERVER` reflect the deployment role.
- **`env-secrets/`, `remote-config/`, `remote-config-report/`:**
  `secrets.env` — replace `REPLACE_ME_APP_AUTH_CLEAR_KEY` and
  `REPLACE_ME_APP_ACCESS_TOKEN` with the real credentials issued by
  infra-plane.
- **`vault-secrets/`:** `secrets.env` — set `INFR_VAULT_SECRET_PATH` to the
  KV-v2 `/data/` document path containing `APP_AUTH_CLEAR_KEY` and
  `APP_ACCESS_TOKEN`, and `INFR_VAULT_SECRET_TOKEN` to a valid Vault token.
  Read `expl/vault/vault-expectations.md` first. The core side must run with
  `VAULT_USE=true` and reachable `VAULT_HOST`.
- **`remote-config/`, `remote-config-report/`:** `REMOTE_CONFIG_NAME` /
  `REMOTE_SERVICE_REPORT_NAME` must match the document ids that exist on
  infra-plane for this application.

## Secrets warning

Presets contain `REPLACE_ME`-style placeholder secrets only — never realistic
credential values. Replace them before deploy, and never commit the edited
copies or any file containing real secrets. Secret values are held as
`char[]` and wiped after startup; they must never appear in logs.

## Related documentation

- Annotated scenario templates: `expl/environment/` — index in `expl/README.md`.
- Per-variable reference: `docs/reference/configuration/variables/`.
- Vault contract: `expl/vault/vault-expectations.md`,
  `expl/vault/network-secret.example.json`.
- Core env surface (L0 responsibility): core repo `docker/java-21/core-env/`.
