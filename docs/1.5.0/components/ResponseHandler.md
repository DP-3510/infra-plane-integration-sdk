# ResponseHandler

`io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers.ResponseHandler` — parses infra-plane
responses into `ProcessingResult`:

```java
ProcessingResult<JsonNode> handleResult = responseHandler.handle(httpResponse);
```

`JsonNode` and `ObjectMapper` are Jackson 3 types — `tools.jackson.databind.JsonNode` and
`tools.jackson.databind.ObjectMapper` — since `1.5.1-beta-01-SNAPSHOT`. The same applies to
`ModuleManager.getObjectMapper()`, which returns the Jackson 3 `ObjectMapper`.

Checks the status code (200 expected, otherwise an `ERROR` result), parses the body with
`ModuleManager.getObjectMapper()` and converts the wire format —
`{ success, logStatus, message, stackTrace, data }` — back into a `ProcessingResult`, including
the throwable reconstruction from `stackTrace` for failed calls.

Registered by `L1ModuleBuilderController` as the additional module
`"infra-plane-response-parser"`.
