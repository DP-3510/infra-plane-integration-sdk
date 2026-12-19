# remote-config-report — SDK env preset

`remote-config` profile plus the owned remote-service report: the consumer
fetches its config document AND fetches/replaces its service report document
via `InfraPlaneAdapter.fetchOwnedReportById()` /
`replaceOwnedReportContentById()`. This is the fullest SDK surface.

## When to use

- Consumer apps that publish/read their owned service report on
  infra-plane in addition to remote config.

## What the consumer must still supply

All core (L0) env vars — `VAULT_USE=false`, `MAIN_MODULE_*`, `SSL_*`,
`*_MODULE_*`, etc. — are the consumer's responsibility. This preset ships
**only** the SDK-owned surface. Both remote documents must exist on
infra-plane under the configured names — see `expl/remote-config/README.md`
and `expl/remote-report/README.md`.

## Deploy

1. Copy both `.env` files into the consumer's env source.
2. Set `INFRASTRUCTURE_SERVER_HOST`/`PORT`/`PROTOCOL` to the real endpoint.
3. Set `REMOTE_CONFIG_NAME` and `REMOTE_SERVICE_REPORT_NAME` to document ids
   that exist on infra-plane for this app.
4. Replace the two `REPLACE_ME_*` secrets in `secrets.env`.
