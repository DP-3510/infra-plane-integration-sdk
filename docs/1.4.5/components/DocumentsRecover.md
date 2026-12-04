# DocumentsRecover

`infra_plane_integration_sdk.tools.infra_plane.recovery.DocumentsRecover` — extracts document
ids from request bodies:

```java
ProcessingResult<List<String>> idsResult = documentsRecover.extractIdsFromBodyRequest(body);
```

Recurses through objects (collecting every `_id` field) and arrays (collecting value nodes),
returning all found ids — used to recover documents referenced by a partially failed batch
operation.
