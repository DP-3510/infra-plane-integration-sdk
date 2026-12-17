# Remote service report example

This directory documents the SDK-domain "remote service report" feature: an application that owns a
service-report document stored inside infra-plane and reads/replaces its content through
`io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.InfraPlaneAdapter`.

Core deliberately omits this example — remote config/report are SDK concepts built on top of
core's bootstrap, not core features.

## Trigger environment variables

Parsed by `InfrastructureModuleBuilder` and stored on `InfrastructureModule`
(additional module key `"infrastructure-module"`):

| Variable | Effect |
|----------|--------|
| `IS_CONNECTED_TO_INFRASTRUCTURE` | Must be `true`; every adapter call rejects with `IS_CONNECTED_TO_INFRASTRUCTURE is false` otherwise. |
| `HAS_REMOTE_SERVICE_REPORT` | Enables the no-arg `fetchOwnedReportById()` / `replaceOwnedReportContentById(JsonNode)` overloads; the request builder also gates on it. |
| `REMOTE_SERVICE_REPORT_NAME` | Document id of the owned service report inside infra-plane. Used by the no-arg overloads. |

The remaining prerequisites are shared with every infra-plane call:

- `INFRASTRUCTURE_SERVER_PROTOCOL` / `INFRASTRUCTURE_SERVER_HOST` / `INFRASTRUCTURE_SERVER_PORT`
  build `INFRASTRUCTURE_SERVER_ADDR` (`protocol://host:port`) that prefixes every endpoint.
- `APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN` must be present in the core secret manager
  (`ModuleManager.getSecretManager()`), loaded from env by `InfrastructureSecretsEnvLoader` or
  from Vault by `InfrastructureSecretsLoader`.
- Programmatic adapter use outside a full core bootstrap requires a registered `ClientsModule`
  (see `expl/downstream/integration-expectations.md`).

## Verified adapter behavior

`InfraPlaneAdapter` exposes four report methods:

- `fetchOwnedReportById()` — uses `infrastructureModule.REMOTE_SERVICE_REPORT_NAME`; fails when
  `HAS_REMOTE_SERVICE_REPORT` is `false`.
- `fetchOwnedReportById(String id)` — fetches any report document id.
- `replaceOwnedReportContentById(JsonNode content)` — replaces the content of the report named by
  `REMOTE_SERVICE_REPORT_NAME`.
- `replaceOwnedReportContentById(String id, JsonNode content)` — replaces the content of an
  arbitrary report document id.

Requests built by `OwnedEntitesRequestsBuilder` (constants in `EndPointModule`):

- Fetch: `GET /infra-plane/service-reports/fetch-owned-by-id?id=<url-encoded id>`.
- Replace: `PUT /infra-plane/service-reports/replace-content-by-id?id=<url-encoded id>` with a
  JSON body (`Content-Type: application/json`).

Both carry the `Request-Maker-Id` header (`MainModule.APP_NAME`) and the `Auth-Clear-Key` header
from the secret manager. Responses are parsed through `ResponseHandler` into
`ProcessingResult<JsonNode>`.

## Environment template

Copy and adapt [`expl/environment/remote-config-report.env.example`](../environment/remote-config-report.env.example).
It sets the full remote-entity variant:

```bash
IS_CONNECTED_TO_INFRASTRUCTURE=true
INFRASTRUCTURE_SERVER_PROTOCOL=https
INFRASTRUCTURE_SERVER_HOST=infra-plane.example.invalid
INFRASTRUCTURE_SERVER_PORT=8443
HAS_REMOTE_SERVICE_REPORT=true
REMOTE_SERVICE_REPORT_NAME=example-app-report
APP_AUTH_CLEAR_KEY=REPLACE_ME
APP_ACCESS_TOKEN=REPLACE_ME
```

All eleven `InfrastructureModuleBuilder` variables must parse successfully for the module to load;
when the report feature is disabled keep `REMOTE_SERVICE_REPORT_NAME` set to a non-empty
placeholder such as `not-used` (the convention used in `docs/2.0.0/integration/README.md`).

## Usage sketch

```java
InfraPlaneAdapter adapter =
    (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");

// fetch the owned report
ProcessingResult<JsonNode> reportResult = adapter.fetchOwnedReportById();

// publish new content into it
JsonNode content = ...; // tools.jackson.databind.JsonNode
ProcessingResult<JsonNode> replaceResult =
    adapter.replaceOwnedReportContentById(content);
```

A failed result means the operation did not complete — do not treat a missing report as an empty
successful document.
