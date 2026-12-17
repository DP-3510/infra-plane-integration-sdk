# Remote service report

Read and replace the application's owned remote service-report document stored
inside infra-plane through `InfraPlaneAdapter`. The document id comes from
`REMOTE_SERVICE_REPORT_NAME`; the feature is gated by
`HAS_REMOTE_SERVICE_REPORT`.

This is an SDK-domain feature with no core counterpart; the verified
operator-facing example is
[expl/remote-report/README.md](../../../expl/remote-report/README.md).

## Trigger environment variables

All names match the reference pages under
[reference/configuration/variables/](../../reference/configuration/variables/):

| Variable | Reference page | Effect |
|----------|----------------|--------|
| `IS_CONNECTED_TO_INFRASTRUCTURE` | [infrastructure/IS_CONNECTED_TO_INFRASTRUCTURE.md](../../reference/configuration/variables/infrastructure/IS_CONNECTED_TO_INFRASTRUCTURE.md) | Must be `true`; every adapter call rejects otherwise. |
| `HAS_REMOTE_SERVICE_REPORT` | [infrastructure/HAS_REMOTE_SERVICE_REPORT.md](../../reference/configuration/variables/infrastructure/HAS_REMOTE_SERVICE_REPORT.md) | Enables the no-arg `fetchOwnedReportById()` / `replaceOwnedReportContentById(JsonNode)` overloads; the request builder also gates on it. |
| `REMOTE_SERVICE_REPORT_NAME` | [infrastructure/REMOTE_SERVICE_REPORT_NAME.md](../../reference/configuration/variables/infrastructure/REMOTE_SERVICE_REPORT_NAME.md) | Document id of the owned service report inside infra-plane. |
| `INFRASTRUCTURE_SERVER_PROTOCOL` / `INFRASTRUCTURE_SERVER_HOST` / `INFRASTRUCTURE_SERVER_PORT` | [infrastructure/](../../reference/configuration/variables/infrastructure/) | Build `INFRASTRUCTURE_SERVER_ADDR` (`protocol://host:port`) that prefixes the endpoint. |
| `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` | [secrets/](../../reference/configuration/variables/secrets/) | Must be present in the core secret manager. |

All eleven infrastructure variables must parse for the module to load; when
the report feature is disabled keep `REMOTE_SERVICE_REPORT_NAME` set to a
non-empty placeholder such as `not-set`.

Copy and adapt
[expl/environment/remote-config-report.env.example](../../../expl/environment/remote-config-report.env.example).

## Adapter calls

`InfraPlaneAdapter` exposes four report methods:

- `fetchOwnedReportById()` — uses
  `infrastructureModule.REMOTE_SERVICE_REPORT_NAME`; fails when
  `HAS_REMOTE_SERVICE_REPORT` is `false`.
- `fetchOwnedReportById(String id)` — fetches any report document id.
- `replaceOwnedReportContentById(JsonNode content)` — replaces the content of
  the report named by `REMOTE_SERVICE_REPORT_NAME`.
- `replaceOwnedReportContentById(String id, JsonNode content)` — replaces the
  content of an arbitrary report document id.

Requests are built by `OwnedEntitesRequestsBuilder` (constants in
`EndPointModule`):

- Fetch: `GET /infra-plane/service-reports/fetch-owned-by-id?id=<url-encoded id>`.
- Replace: `PUT /infra-plane/service-reports/replace-content-by-id?id=<url-encoded id>`
  with a JSON body (`Content-Type: application/json`).

Both carry the `Request-Maker-Id` header (`MainModule.APP_NAME`) and the
`Auth-Clear-Key` header from the secret manager; responses are parsed through
`ResponseHandler` into `ProcessingResult<JsonNode>`.

## Usage

```java
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.InfraPlaneAdapter;
import tools.jackson.databind.JsonNode;

InfraPlaneAdapter adapter =
    (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");

// fetch the owned report
ProcessingResult<JsonNode> reportResult = adapter.fetchOwnedReportById();

// publish new content into it
JsonNode content = ...; // tools.jackson.databind.JsonNode
ProcessingResult<JsonNode> replaceResult =
    adapter.replaceOwnedReportContentById(content);
```

A failed result means the operation did not complete — do not treat a missing
report as an empty successful document.

## Related

- [integration/README.md](README.md) — shared preconditions and error model.
- [remote-config.md](remote-config.md) — the sibling remote-document feature.
- [secrets-and-vault.md](secrets-and-vault.md) — how `APP_*` credentials are
  loaded.
- [api/components/RequestBuilders.md](../../api/components/RequestBuilders.md)
  — request-builder group including `OwnedEntitesRequestsBuilder`.

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
