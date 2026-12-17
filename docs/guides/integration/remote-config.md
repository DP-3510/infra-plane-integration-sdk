# Remote configuration

Fetch the application's owned remote configuration document stored inside
infra-plane through `InfraPlaneAdapter.fetchOwnedConfigById()`. The document
id comes from `REMOTE_CONFIG_NAME`; the feature is gated by
`HAS_REMOTE_CONFIG`.

This is an SDK-domain feature with no core counterpart; the verified
operator-facing example is
[expl/remote-config/README.md](../../../expl/remote-config/README.md).

## Trigger environment variables

All names match the reference pages under
[reference/configuration/variables/](../../reference/configuration/variables/):

| Variable | Reference page | Effect |
|----------|----------------|--------|
| `IS_CONNECTED_TO_INFRASTRUCTURE` | [infrastructure/IS_CONNECTED_TO_INFRASTRUCTURE.md](../../reference/configuration/variables/infrastructure/IS_CONNECTED_TO_INFRASTRUCTURE.md) | Must be `true`; every adapter call rejects otherwise. |
| `HAS_REMOTE_CONFIG` | [infrastructure/HAS_REMOTE_CONFIG.md](../../reference/configuration/variables/infrastructure/HAS_REMOTE_CONFIG.md) | Enables the no-arg `fetchOwnedConfigById()` overload; the request builder also gates on it. |
| `REMOTE_CONFIG_NAME` | [infrastructure/REMOTE_CONFIG_NAME.md](../../reference/configuration/variables/infrastructure/REMOTE_CONFIG_NAME.md) | Document id of the owned configuration inside infra-plane. |
| `REMOTE_CONFIG_AUTO_LOAD` | [infrastructure/REMOTE_CONFIG_AUTO_LOAD.md](../../reference/configuration/variables/infrastructure/REMOTE_CONFIG_AUTO_LOAD.md) | Stored hint flag shown by `$ infra-stats`. **The SDK has no auto-loader** — nothing in `src/main` consumes it; your application calls the adapter explicitly. |
| `INFRASTRUCTURE_SERVER_PROTOCOL` / `INFRASTRUCTURE_SERVER_HOST` / `INFRASTRUCTURE_SERVER_PORT` | [infrastructure/](../../reference/configuration/variables/infrastructure/) | Build `INFRASTRUCTURE_SERVER_ADDR` (`protocol://host:port`) that prefixes the endpoint. |
| `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` | [secrets/](../../reference/configuration/variables/secrets/) | Must be present in the core secret manager. |

All eleven infrastructure variables must parse for the module to load; when
remote config is disabled keep `REMOTE_CONFIG_NAME` set to a non-empty
placeholder such as `not-set`.

Copy and adapt
[expl/environment/remote-config-report.env.example](../../../expl/environment/remote-config-report.env.example).

## Adapter calls

`InfraPlaneAdapter` exposes two overloads:

- `fetchOwnedConfigById()` — uses `infrastructureModule.REMOTE_CONFIG_NAME`;
  fails when `HAS_REMOTE_CONFIG` is `false`.
- `fetchOwnedConfigById(String id)` — fetches any config document id.

Both build `GET /infra-plane/configs/fetch-owned-by-id?id=<url-encoded id>`
(constants in `EndPointModule`), send it through
`HttpClientsFallbackHandler`, and parse the response through `ResponseHandler`
into `ProcessingResult<JsonNode>` (`tools.jackson.databind.JsonNode`). Requests
carry the `Request-Maker-Id` header (`MainModule.APP_NAME`) and the
`Auth-Clear-Key` header from the secret manager.

## Usage

```java
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.InfraPlaneAdapter;
import tools.jackson.databind.JsonNode;

InfraPlaneAdapter adapter =
    (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");

ProcessingResult<JsonNode> configResult = adapter.fetchOwnedConfigById();
if (!configResult.getSuccess())
    return ProcessingResult.error(configResult.getLogStatus(), configResult.getMessage());

JsonNode remoteConfig = configResult.getData();
```

A failed result means the fetch did not complete — do not treat a missing
document as an empty successful config.

## Related

- [integration/README.md](README.md) — shared preconditions and error model.
- [remote-report.md](remote-report.md) — the sibling remote-document feature.
- [secrets-and-vault.md](secrets-and-vault.md) — how `APP_*` credentials are
  loaded.
- [api/components/InfraPlaneAdapter.md](../../api/components/InfraPlaneAdapter.md)
  — full adapter contract.
- [api/components/InfrastructureModule.md](../../api/components/InfrastructureModule.md)
  — where the parsed variables are stored.

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
