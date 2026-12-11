# DocumentsRecover

`io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.recovery.DocumentsRecover` — extracts document
ids from request bodies:

```java
ProcessingResult<List<String>> idsResult = documentsRecover.extractIdsFromBodyRequest(body);
```

Recurses through objects (collecting every `_id` field) and arrays (collecting value nodes),
returning all found ids — used to recover documents referenced by a partially failed batch
operation. `JsonNode` traversal uses the Jackson 3 API (`tools.jackson.databind.JsonNode`) since
`1.5.1-beta-01-SNAPSHOT`; `.values()` returns a collection, so iterator consumers use
`.values().iterator()`.
