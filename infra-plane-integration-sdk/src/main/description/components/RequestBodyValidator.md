# RequestBodyValidator

`infra_plane_integration_sdk.tools.infra_plane.request_builders.RequestBodyValidator` — a small
guard used before sending a request body:

```java
ProcessingResult<String> validationResult = requestBodyValidator.validate(body, "tokenId");
if (!validationResult.getSuccess())
    return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, request body is invalid.");
```

Fails with a `WARNING` for a `null`, missing or empty `JsonNode` body; succeeds otherwise.
