# env-secrets — SDK env preset

Connected profile without Vault: the SDK talks to infra-plane over https and
reads `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` directly from process env.
This is the standard deployment shape when the L0 side runs with
`VAULT_USE=false`.

## When to use

- Default production/dev deployment against a reachable infra-plane.
- Any consumer that cannot or does not use Vault for its two SDK secrets.

## What the consumer must still supply

All core (L0) env vars — `MAIN_MODULE_*`, `VAULT_USE=false`, `SSL_*`,
`*_MODULE_*`, `PERF_*`, etc. — are the consumer's responsibility, covered by
core's own `docker/java-21/core-env/` templates. This preset ships **only**
the SDK-owned surface (`infrastructure.env` + `secrets.env`).

## Deploy

1. Copy both `.env` files into the consumer's env source.
2. Set `INFRASTRUCTURE_SERVER_HOST`/`PORT`/`PROTOCOL` to the real
   infra-plane endpoint.
3. Replace the two `REPLACE_ME_*` secrets in `secrets.env` — see
   `secrets.md`. Never commit the edited copies.
