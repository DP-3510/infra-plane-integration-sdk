# infra-plane-integration-sdk docker env presets

Ready-to-deploy `.env` presets for consumers of the SDK (L1 layer),
following the preset convention used by `quant-research-engine` and
`infra-plane`: each preset directory is self-contained — a `README.md`
plus one `.env` file per env group, each with a sibling `.md` explaining
why every value was chosen.

This is a library SDK: there is **no** `docker-compose.yml`, no `.env`
container variables and no runnable artifact — a compose file would imply
an app this repo does not ship. Presets configure **only the SDK-owned env
surface**: the 11 `InfrastructureModuleBuilder` variables
(`infrastructure.env`) and the SDK secret variables (`secrets.env`).

## Scope boundary — L1 only

Core module env vars (`MAIN_MODULE_*`, `VAULT_*`, `DEBUGGING_*`,
`FILE_LOGGING_*`, `EXECUTION_MODULE_*`, `TERMINAL_PROGRESS_*`, `PERF_*`,
`SSL_*`, `*_MODULE_*`, …) are **not** part of these presets — they belong
to the L0 deployment and are covered by core's own
`docker/java-21/core-env/` templates and filled examples. L2 consumer-app
variables are likewise out of scope. Where a preset depends on a core flag
(e.g. `VAULT_USE`), it is documented in comments and `.md` files only —
the consumer's L0 configuration decides it.

## Preset layout

```text
docker/<preset>/
├── README.md             what the preset configures, when to use it,
│                         what the consumer must still supply
├── infrastructure.env    the 11 non-secret SDK vars, filled for the scenario
├── infrastructure.md     table: variable | value | why this exact value
├── secrets.env           secret placeholders (REPLACE_ME) or Vault
│                         pointers; comment-only when unneeded
└── secrets.md            per-variable rationale for the secret path
```

## Presets

| Preset | Secret path | Remote documents | When to use |
|--------|-------------|------------------|-------------|
| `minimal/` | none (`IS_CONNECTED_TO_INFRASTRUCTURE=false`) | off | SDK embedded without infra-plane calls; first boot / smoke test |
| `env-secrets/` | `APP_AUTH_CLEAR_KEY`/`APP_ACCESS_TOKEN` from env | off | Standard deployment, `VAULT_USE=false` on the L0 side |
| `vault-secrets/` | `INFR_VAULT_SECRET_PATH`/`TOKEN` → Vault KV-v2 | off | Vault-managed secrets (`VAULT_USE=true` on the L0 side) |
| `remote-config/` | env secrets | config document | Consumers fetching their owned config via `fetchOwnedConfigById()` |
| `remote-config-report/` | env secrets | config + report documents | Fullest SDK surface: config fetch plus report fetch/replace |

The annotated, commented equivalents of the same surface live in
`expl/environment/` (`sdk-bootstrap.env.example` etc.); these presets are
the deployable form.

## Usage

```bash
# copy the preset's env files into the consumer's env source
cp docker/<preset>/infrastructure.env /path/to/your-app.env
cat docker/<preset>/secrets.env >> /path/to/your-app.env   # if present
# edit the REPLACE_ME values (endpoint, document names, secrets), then deploy
```

`minimal/secrets.env` is comment-only — copy both files unconditionally.

## What stays operator-side

- **Secrets** — presets ship `REPLACE_ME` placeholders only. Secret values
  are held as `char[]` and wiped after startup; they must never appear in
  logs or committed files.
- **Infra-plane endpoint and document names** — `INFRASTRUCTURE_SERVER_*`
  and `REMOTE_*_NAME` must match the real deployment.
- **Core (L0) env** — every `*_MODULE_*`/`VAULT_*`/`MAIN_MODULE_*` var is
  the consumer's responsibility (core's `docker/java-21/core-env/`).

Container images and deployment environment templates for the wider
ecosystem are maintained in the `docker-images` repository; this directory
keeps repository-local presets and notes only.
