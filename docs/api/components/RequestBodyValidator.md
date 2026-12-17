# RequestBodyValidator

**Source:** `io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders` — `RequestBodyValidator`
**Audience:** consumers extending the request pipeline

## Purpose

Small guard run by `InfraPlaneAdapter` before sending a `JsonNode` request
body — rejects null, missing, and empty bodies so no invalid request reaches
the wire.

## Contract

```java
public class RequestBodyValidator {
    public ProcessingResult<String> validate(JsonNode body, String argumentName);
}
```

`JsonNode` is the Jackson 3 `tools.jackson.databind.JsonNode` type.

## Usage

```java
ProcessingResult<String> validation = requestBodyValidator.validate(body, "document");
if (!validation.getSuccess())
    return ProcessingResult.error(validation.getLogStatus(), validation.getMessage());
```

## Behavior notes

- Returns `WARNING` errors — `"Variable [<argumentName>] is null/empty,
  request was not sent."` — for a `null` node, a missing/null node, an empty
  container, or an empty string.
- `isEmpty()` is true for every scalar node, so only containers and text are
  checked for emptiness — scalar bodies (numbers, booleans) pass.
- Success returns `ProcessingResult.success(LogStatus.INFO, "Request body is
  valid.")`.

## Related

- [RequestBuilders.md](RequestBuilders.md)
- [InfraPlaneAdapter.md](InfraPlaneAdapter.md)
- Frozen seed: [../../2.0.0/components/RequestBodyValidator.md](../../2.0.0/components/RequestBodyValidator.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
