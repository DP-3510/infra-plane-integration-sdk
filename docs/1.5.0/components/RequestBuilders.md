# Request builders

`io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.request_builders` — three builders producing
`java.net.http.HttpRequest` objects for the infra-plane API:

| Builder | Covers |
|---------|--------|
| `AnyDataRequestsBuilder` | the universal end points: exist / fetch / place / replace / remove, single and many, for any database/collection |
| `AdditionlRequestsBuilder` | special end points, e.g. `approveAccessToEndPoint` for token management |
| `OwnedEntitesRequestsBuilder` | the application's own remote config / service report documents (`fetchOwnedConfigById()` etc.) |

Every request carries `Content-Type: application/json`, `Request-Maker-Id: <APP_NAME>` and
`Auth-Clear-Key: <secret>` headers. All three builders take their dependencies
(`MainConfigurations`, `InfrastructureConfigurations`, `SecretManager`) through the
constructor and extend `BaseRequestsBuilder`, which owns the shared plumbing:
`buildServerUrl`, `newRequestBuilder`, `buildRequest` and the GET/POST/PUT helpers.

Query parameters (`dataBaseName`, `collectionName`, `id`, `endPoint`) are URL-encoded with
`URLEncoder` (UTF-8) via `encodeQueryParam` before the URI is composed, so names containing
reserved characters cannot corrupt the request URL.

All methods validate and return `ProcessingResult<HttpRequest>` — they never touch the network
themselves. Request-body parameters are `JsonNode` — since `1.5.1-beta-01-SNAPSHOT` the Jackson 3
`tools.jackson.databind.JsonNode` type.
