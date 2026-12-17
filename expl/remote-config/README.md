# Remote configuration example

This directory documents the SDK-domain "remote configuration" feature: an application that owns a
configuration document stored inside infra-plane and fetches it through
`io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.InfraPlaneAdapter`.

Core deliberately omits this example — remote config/report are SDK concepts built on top of
core's bootstrap, not core features.

## Trigger environment variables

Parsed by `InfrastructureModuleBuilder` and stored on `InfrastructureModule`
(additional module key `"infrastructure-module"`):

| Variable | Effect |
|----------|--------|
| `IS_CONNECTED_TO_INFRASTRUCTURE` | Must be `true`; every adapter call rejects with `IS_CONNECTED_TO_INFRASTRUCTURE is false` otherwise. |
| `HAS_REMOTE_CONFIG` | Enables the no-arg `fetchOwnedConfigById()` overload; the request builder also gates on it. |
| `REMOTE_CONFIG_NAME` | Document id of the owned configuration inside infra-plane. Used by the no-arg overload. |
| `REMOTE_CONFIG_AUTO_LOAD` | Hint flag stored on `InfrastructureModule` and displayed by `$ infra-stats`. **The SDK has no auto-loader** — nothing in `src/main` consumes this flag to fetch the document automatically; the consuming application calls the adapter explicitly. |

The remaining prerequisites are shared with every infra-plane call:

- `INFRASTRUCTURE_SERVER_PROTOCOL` / `INFRASTRUCTURE_SERVER_HOST` / `INFRASTRUCTURE_SERVER_PORT`
  build `INFRASTRUCTURE_SERVER_ADDR` (`protocol://host:port`) that prefixes every endpoint.
- `APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN` must be present in the core secret manager
  (`ModuleManager.getSecretManager()`), loaded from env by `InfrastructureSecretsEnvLoader` or
  from Vault by `InfrastructureSecretsLoader`.
- Programmatic adapter use outside a full core bootstrap requires a registered `ClientsModule`
  (see `expl/downstream/integration-expectations.md`).

## Verified adapter behavior

`InfraPlaneAdapter` exposes two config fetch overloads:

- `fetchOwnedConfigById()` — uses `infrastructureModule.REMOTE_CONFIG_NAME`; fails when
  `HAS_REMOTE_CONFIG` is `false`.
- `fetchOwnedConfigById(String id)` — fetches any config document id.

Both build a `GET` request to
`/infra-plane/configs/fetch-owned-by-id?id=<url-encoded id>` (constants in `EndPointModule`),
send it through `HttpClientsFallbackHandler`, and parse the response through `ResponseHandler`
into `ProcessingResult<JsonNode>`. Requests carry the `Request-Maker-Id` header
(`MainModule.APP_NAME`) and the `Auth-Clear-Key` header from the secret manager.

## Environment template

Copy and adapt [`expl/environment/remote-config-report.env.example`](../environment/remote-config-report.env.example).
It sets the full remote-entity variant:

```bash
IS_CONNECTED_TO_INFRASTRUCTURE=true
INFRASTRUCTURE_SERVER_PROTOCOL=https
INFRASTRUCTURE_SERVER_HOST=infra-plane.example.invalid
INFRASTRUCTURE_SERVER_PORT=8443
HAS_REMOTE_CONFIG=true
REMOTE_CONFIG_NAME=example-app-config
REMOTE_CONFIG_AUTO_LOAD=true
APP_AUTH_CLEAR_KEY=REPLACE_ME
APP_ACCESS_TOKEN=REPLACE_ME
```

All eleven `InfrastructureModuleBuilder` variables must parse successfully for the module to load;
when remote config is disabled keep `REMOTE_CONFIG_NAME` set to a non-empty placeholder such as
`not-used` (the convention used in `docs/2.0.0/integration/README.md`).

## Usage sketch

```java
InfraPlaneAdapter adapter =
    (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");

ProcessingResult<JsonNode> configResult = adapter.fetchOwnedConfigById();
if (!configResult.getSuccess())
    return ProcessingResult.error(configResult.getLogStatus(), configResult.getMessage());

JsonNode remoteConfig = configResult.getData();
```

A failed result means the fetch did not complete — do not treat a missing document as an empty
successful config.
