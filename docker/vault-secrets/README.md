# vault-secrets — SDK env preset

Connected profile with Vault-managed secrets: instead of `APP_*` env vars,
the SDK reads `INFR_VAULT_SECRET_PATH` / `INFR_VAULT_SECRET_TOKEN`, fetches
the Vault KV-v2 document, and loads `APP_AUTH_CLEAR_KEY` /
`APP_ACCESS_TOKEN` from it. Requires `VAULT_USE=true` plus reachable
`VAULT_HOST`/`VAULT_PROTOCOL`/`VAULT_PORT` on the core (L0) side.

## When to use

- Deployments that centralize secrets in Vault (the L0 deployment already
  runs `VAULT_USE=true`).
- Any consumer that must not place credentials in plain env files.

## What the consumer must still supply

All core (L0) env vars — including `VAULT_USE=true`, `VAULT_HOST`,
`VAULT_PROTOCOL`, `VAULT_PORT`, `SSL_*`, `*_MODULE_*` — are the consumer's
responsibility, covered by core's `docker/java-21/core-env/` templates. This
preset ships **only** the SDK-owned surface. The Vault document layout is
described in `expl/vault/vault-expectations.md` — read it first.

## Deploy

1. Copy both `.env` files into the consumer's env source.
2. Set `INFRASTRUCTURE_SERVER_HOST`/`PORT`/`PROTOCOL` to the real endpoint.
3. Replace the two `REPLACE_ME_*` values in `secrets.env` — the document path
   must point at a KV-v2 `/data/` entry containing `APP_AUTH_CLEAR_KEY` and
   `APP_ACCESS_TOKEN`, and the token must be a valid Vault token.
