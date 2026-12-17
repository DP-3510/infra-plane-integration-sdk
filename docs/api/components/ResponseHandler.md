# ResponseHandler

**Source:** `io.github.dp3510.infra_plane_integration_sdk.tools.response_handlers` — `ResponseHandler`
**Audience:** consumers extending the request pipeline

## Purpose

Parses infra-plane HTTP responses back into `ProcessingResult`. Registered
by `L1ModuleBuilderController` under the `ModuleManager` additional-module
key `"infra-plane-response-parser"` and used by `InfraPlaneAdapter.sendRequest`
after every send.

## Contract

```java
public class ResponseHandler {
    public ProcessingResult<JsonNode> handle(HttpResponse<String> response);
}
```

`JsonNode`/`ObjectMapper` are Jackson 3 types —
`tools.jackson.databind.JsonNode` / `tools.jackson.databind.ObjectMapper`;
`ModuleManager.getObjectMapper()` returns the Jackson 3 mapper.

## Usage

```java
ProcessingResult<JsonNode> handleResult = responseHandler.handle(httpResponse);
```

## Behavior notes

- Requires HTTP status `200` — any other status produces an `ERROR` result
  carrying the status code and a body excerpt truncated to 200 chars.
- Parses the body with `ModuleManager.getObjectMapper()` and requires the
  result-envelope fields `success`, `logStatus`, `message`; a body missing
  them is rejected with an `ERROR` result plus truncated body.
- Converts the wire envelope `{ success, logStatus, message, stackTrace, data }`
  back into a `ProcessingResult`: `logStatus` is mapped through
  `LogStatus.valueOf` (unknown values → `ERROR`); on failure the `stackTrace`
  string is reconstructed into a `Throwable` payload.
- Null response, null `response.uri()`, null body, or null object mapper all
  produce `ERROR` results — nothing throws.

## Related

- [InfraPlaneAdapter.md](InfraPlaneAdapter.md)
- [L1ModuleBuilderController.md](L1ModuleBuilderController.md) — registers `"infra-plane-response-parser"`
- Frozen seed: [../../2.0.0/components/ResponseHandler.md](../../2.0.0/components/ResponseHandler.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
