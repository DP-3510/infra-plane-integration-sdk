# minimal — SDK env preset

Standalone profile: the SDK runs inside a consumer application that does
**not** connect to infra-plane. `IS_CONNECTED_TO_INFRASTRUCTURE=false` makes
every secret env var optional — both secret loaders reject early and the
adapter refuses all calls, but the L1 module still builds and parses.

## When to use

- Consumer apps that embed the SDK but never call `InfraPlaneAdapter`.
- First boot / smoke test of the L1 bootstrap path.

## What the consumer must still supply

Everything outside the SDK's own surface is the consumer's (L0/L2)
responsibility: all `MAIN_MODULE_*`, `VAULT_*`, `SSL_*`, `*_MODULE_*`,
`PERF_*`, `DEBUGGING_*`, `FILE_LOGGING_*` core vars and any app-specific
vars. This preset ships **only** the 11 `InfrastructureModuleBuilder`
variables and the SDK secret variables — see `infrastructure.md` and
`secrets.md` for per-value rationale.

## Deploy

Copy `infrastructure.env` and `secrets.env` into the consumer's env source
(compose `env_file`, systemd `EnvironmentFile`, `--env-file`, …). No edits
are required for this preset — `secrets.env` is comment-only on purpose.
