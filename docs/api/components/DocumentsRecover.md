# DocumentsRecover

**Source:** `io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.recovery` — `DocumentsRecover`
**Audience:** consumers recovering documents after partial batch failures

## Purpose

Extracts document ids from request bodies — used to recover documents
referenced by a partially failed batch operation. Instantiated by
`InfraPlaneAdapter` (field `documentRecover`); currently no adapter method
exposes it publicly.

## Contract

```java
public class DocumentsRecover {
    public DocumentsRecover();
    public boolean validateInputArgs(JsonNode requestBody);
    public ProcessingResult<List<String>> extractIdsFromBodyRequest(JsonNode requestBody);
}
```

`JsonNode` is the Jackson 3 `tools.jackson.databind.JsonNode` type.

## Usage

```java
ProcessingResult<List<String>> idsResult = documentsRecover.extractIdsFromBodyRequest(body);
if (!idsResult.getSuccess())
    return ProcessingResult.error(LogStatus.ERROR, "Cannot proceed with documents recovery.");
List<String> ids = idsResult.getData();
```

## Behavior notes

- `extractIdsFromBodyRequest` performs an iterative depth-first walk
  (`ArrayDeque` stack — no recursion) over objects and arrays, collecting
  every `_id` field value found in object nodes.
- Duplicate ids are skipped (`ids.contains` check); `null`/missing nodes are
  ignored.
- A `null` request body fails `validateInputArgs` and returns an `ERROR`
  result; traversal exceptions return `EXCEPTION` results.
- Traversal uses the Jackson 3 API — `.values()` returns a collection, so
  iteration goes through `.values().iterator()`.

## Related

- [InfraPlaneAdapter.md](InfraPlaneAdapter.md)
- Frozen seed: [../../2.0.0/components/DocumentsRecover.md](../../2.0.0/components/DocumentsRecover.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
