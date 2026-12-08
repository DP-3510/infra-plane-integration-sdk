# ResponseHandler

`infra_plane_integration_sdk.tools.response_handlers.ResponseHandler` — parses infra-plane
responses into `ProcessingResult`:

```java
ProcessingResult<JsonNode> handleResult = responseHandler.handle(httpResponse);
```

Checks the status code (200 expected, otherwise an `ERROR` result), parses the body with
`ModuleManager.getObjectMapper()` and converts the wire format —
`{ success, logStatus, message, stackTrace, data }` — back into a `ProcessingResult`, including
the throwable reconstruction from `stackTrace` for failed calls.

Registered by `L1ModuleBuilderController` as the additional module
`"infra-plane-response-parser"`.
