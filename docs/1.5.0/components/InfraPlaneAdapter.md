# InfraPlaneAdapter

`io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.main.InfraPlaneAdapter` — the facade over the
infra-plane API, registered by `L1AppStarter` as the additional module
`"infra-plane-adapter"`:

```java
InfraPlaneAdapter adapter =
    (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");
```

The constructor wires the HTTP client (`ModuleManager.getCustomHttpClient()` first), the
infrastructure configuration, the three request builders, `RequestBodyValidator`,
`ResponseHandler` and `DocumentsRecover`. Its methods follow the core conventions — a
`ProcessingResult` in, a `ProcessingResult` out, send through `HttpRequestSender` and parse
through `ResponseHandler`.

Public signatures expose `JsonNode` — since `1.5.1-beta-01-SNAPSHOT` this is the Jackson 3
`tools.jackson.databind.JsonNode` type, not the legacy `com.fasterxml.jackson.databind.JsonNode`.

`approveAccessToEndPoint(tokenId, tokenOwner, endPoint)` returns a `SECURITY`-status result on
success; a null response, a null response body or an unsuccessful send result now produces an
`ERROR` result instead of dereferencing the body blindly.
