# remote-config — SDK env preset

`env-secrets` profile plus the owned remote-config document: the consumer
fetches its configuration from infra-plane via
`InfraPlaneAdapter.fetchOwnedConfigById()`. Remote service report stays off.

## When to use

- Consumer apps that keep their owned config document on infra-plane and
  fetch it at runtime (or via `$`-commands re-fetch).

## What the consumer must still supply

All core (L0) env vars — `VAULT_USE=false`, `MAIN_MODULE_*`, `SSL_*`,
`*_MODULE_*`, etc. — are the consumer's responsibility. This preset ships
**only** the SDK-owned surface. The remote document itself must exist on
infra-plane under `REMOTE_CONFIG_NAME` — see `expl/remote-config/README.md`.

## Deploy

1. Copy both `.env` files into the consumer's env source.
2. Set `INFRASTRUCTURE_SERVER_HOST`/`PORT`/`PROTOCOL` to the real endpoint.
3. Set `REMOTE_CONFIG_NAME` to the document id that exists on infra-plane.
4. Replace the two `REPLACE_ME_*` secrets in `secrets.env`.
