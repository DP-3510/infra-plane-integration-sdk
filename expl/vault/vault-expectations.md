# Vault expectations for SDK infrastructure secrets

The SDK can load its infra-plane credentials (`APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN`) from
HashiCorp Vault KV v2. Vault is optional and is selected by the core-owned `VAULT_USE` variable:

- `VAULT_USE=false`: `InfrastructureSecretsEnvLoader` reads `APP_AUTH_CLEAR_KEY` and
  `APP_ACCESS_TOKEN` directly from the environment into the core secret manager. Both are required
  when `IS_CONNECTED_TO_INFRASTRUCTURE=true`; see
  [../environment/sdk-bootstrap.env.example](../environment/sdk-bootstrap.env.example).
- `VAULT_USE=true`: `InfrastructureSecretsEnvLoader` is skipped. `VaultSecretsEnvLoader` instead
  stores `INFR_VAULT_SECRET_PATH` and `INFR_VAULT_SECRET_TOKEN` from the environment into the secret
  manager, and `InfrastructureSecretsLoader` fetches the two credentials from Vault. In this mode the
  `APP_*` values must NOT be placed in the environment file; see
  [../environment/vault-secrets.env.example](../environment/vault-secrets.env.example) and
  [../environment/vault-mtls.env.example](../environment/vault-mtls.env.example).

All values in the examples under `expl/` are placeholders, reserved example names, or safe documented
defaults. Real Vault tokens, clear keys, access tokens, private keys, operator hosts, and
operator-local paths must never be committed to this repository.

## Address and authentication expectations

The Vault connection itself is core-owned (`VAULT_PROTOCOL`, `VAULT_HOST`, `VAULT_PORT`, assembled
into `VaultModule.VAULT_ADDR`); the SDK does not parse those variables itself. The SDK-owned
variables are:

- `INFR_VAULT_SECRET_PATH` — the KV-v2 secret path, read by `VaultSecretsEnvLoader` via
  `environment.parseCharArray` and stored in the secret manager under the same key.
- `INFR_VAULT_SECRET_TOKEN` — the Vault token sent in the `X-Vault-Token` request header, stored the
  same way.

For Vault KV v2, the secret path must already contain the KV-v2 API `data` segment. The example path
is `secret/data/example-application/infrastructure`. The adapter constructs the request as
`<VAULT_ADDR>/v1/<INFR_VAULT_SECRET_PATH>`.

## Expected KV-v2 response shape

`VaultServerAdapterModule.fetchSecrets` (core) reads the JSON pointer `/data/data` exactly. That node
must contain non-empty string values for both SDK secrets:

- `APP_AUTH_CLEAR_KEY`
- `APP_ACCESS_TOKEN`

See [network-secret.example.json](network-secret.example.json) for the exact placeholder response
shape. Despite the file name (kept for parity with core's `expl/vault/` layout), this file models the
SDK's infrastructure-credential response, not core's keystore/truststore-password response. The file
models a Vault response; it is not itself a `vault kv put` write payload. A missing `/data/data`
node, a missing key, an empty value, a non-200 Vault response, or a request failure makes remote
infrastructure-secret loading fail; the SDK does not invent fallback credentials.

## HTTP-client selection order

`InfrastructureSecretsLoader` sends the Vault request through `HttpClientsFallbackHandler`, which
tries the available secure clients before any insecure fallback, in this order:

1. the built custom TLS HTTP client, when present;
2. the built default secure JDK HTTP client, when present;
3. the trust-all HTTP client only when it was explicitly built.

The trust-all fallback is insecure and opt-in only. Core builds the trust-all client only
under a double build-time opt-in (`BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true` together with
`TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true`), and the SDK's `HttpClientsFallbackHandler` selects
it only when `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true`. It trusts any certificate and
disables hostname verification; prefer adding the Vault server CA or certificate chain to the
truststore and do not use the trust-all fallback in production.

## Secret lifecycle expectations

`VaultSecretsEnvLoader` requires `IS_CONNECTED_TO_INFRASTRUCTURE=true` before it will store the two
`INFR_VAULT_*` values; `InfrastructureSecretsLoader` applies the same gate before fetching. After a
successful response, the loader puts `APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN` into the core secret
manager, then removes `INFR_VAULT_SECRET_PATH` and `INFR_VAULT_SECRET_TOKEN` from it. This removal
happens only after successful loading; a cleanup failure is logged as a warning and does not undo the
loaded credentials. Failed loading leaves the failure visible through `ProcessingResult` and does not
provide usable credentials — every `InfraPlaneAdapter` call then fails its
`checkBeforeProcessing` secret checks.

## Copyable example

Use [../environment/vault-secrets.env.example](../environment/vault-secrets.env.example) as the
environment starting point, or [../environment/vault-mtls.env.example](../environment/vault-mtls.env.example)
when mTLS client certificates are also required. Replace the reserved example host, Vault path,
certificate paths, and `REPLACE_ME` token only in an operator-created private copy.

## Related documentation

- [Vault secrets environment template](../environment/vault-secrets.env.example)
- [Vault + mTLS environment template](../environment/vault-mtls.env.example)
- [Infrastructure secrets environment loader](../../infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/loaders/env/secrets/InfrastructureSecretsEnvLoader.java)
- [Vault secrets environment loader](../../infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/loaders/env/secrets/VaultSecretsEnvLoader.java)
- [Remote infrastructure secrets loader](../../infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/loaders/remote/secrets/InfrastructureSecretsLoader.java)
- [Downstream integration expectations](../downstream/integration-expectations.md)
- Core-side Vault contract: `VaultServerAdapterModule` and core's own
  `expl/vault/vault-expectations.md` in the `DP-3510/core` repository.
