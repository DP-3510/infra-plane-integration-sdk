# RequestBodyValidator

`io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.request_builders.RequestBodyValidator` — a small
guard used before sending a request body:

```java
ProcessingResult<String> validationResult = requestBodyValidator.validate(body, "tokenId");
if (!validationResult.getSuccess())
    return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, request body is invalid.");
```

Fails with a `WARNING` for a `null`, missing or empty `JsonNode` body; succeeds otherwise.
`JsonNode` is the Jackson 3 `tools.jackson.databind.JsonNode` type since `1.5.1-beta-01-SNAPSHOT`.
