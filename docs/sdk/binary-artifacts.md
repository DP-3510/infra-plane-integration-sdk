# Binary artifacts (GridFS)

**Source:** `io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders.BinaryArtifactRequestsBuilder` — backed by `InfraPlaneAdapter` `*BinaryArtifact*` methods
**Audience:** consumers storing or retrieving binary payloads through infra-plane

## Purpose

The SDK exposes five GridFS-backed endpoints under
`/infra-plane/universal/*-binary*`. Payloads stream end to end: uploads go out
through `HttpRequest.BodyPublishers.ofInputStream` (chunked, unknown content
length — never materialized as a `String`/`byte[]` envelope) and the single
download is consumed through `HttpResponse.BodyHandlers.ofInputStream`, so RAM
stays O(chunk) regardless of artifact size.

## Endpoint map

| Adapter method | Endpoint | HTTP | Request body | Response |
|----------------|----------|------|--------------|----------|
| `placeBinaryArtifact(InputStream\|byte[], ...)` | `/universal/place-binary` | POST | `application/octet-stream` stream | `ProcessingResult<JsonNode>` |
| `fetchBinaryArtifact(artifactId, db, coll)` | `/universal/fetch-binary` | **GET** | none | `ProcessingResult<BinaryArtifactContent>` |
| `fetchBinaryArtifactMetadata(artifactId, db, coll)` | `/universal/fetch-binary-metadata` | POST | none (query params only) | `ProcessingResult<JsonNode>` |
| `existBinaryArtifactById(artifactId, db, coll)` | `/universal/exist-binary-by-id` | POST | none (query params only) | `ProcessingResult<JsonNode>` |
| `removeBinaryArtifactById(artifactId, db, coll)` | `/universal/remove-binary` | POST | none (query params only) | `ProcessingResult<JsonNode>` |

`fetch-binary` is the one deliberate GET exception to the all-POST universal
convention; the other four carry every argument as a URL-encoded query
parameter (`dataBaseName`, `collectionName`, `id`, plus `contentType`,
`sha256`, `metadata`, `overwrite` on `place-binary` when set).

## Streaming contract

```mermaid
sequenceDiagram
    participant C as Consumer
    participant A as InfraPlaneAdapter
    participant B as BinaryArtifactRequestsBuilder
    participant S as infra-plane (GridFS)

    C->>A: placeBinaryArtifact(InputStream, artifactId, ...)
    A->>B: placeBinary(content, ...)
    B->>S: POST /universal/place-binary<br/>BodyPublishers.ofInputStream (chunked)
    S-->>A: JSON envelope
    A-->>C: ProcessingResult JsonNode

    C->>A: fetchBinaryArtifact(artifactId, db, coll)
    A->>B: fetchBinary(artifactId, ...)
    B->>S: GET /universal/fetch-binary
    S-->>A: 200 application/octet-stream<br/>BodyHandlers.ofInputStream
    A-->>C: ProcessingResult BinaryArtifactContent<br/>(open InputStream — caller MUST close)
```

- **Upload:** the `InputStream` is consumed exactly once by the HTTP client —
  callers must not reuse it. The `byte[]` overload wraps the array in a
  `ByteArrayInputStream` so the wire shape stays the streaming publisher.
- **Download:** `BinaryArtifactContent.getContent()` returns the open
  response `InputStream`; the caller **must close it**.
  `getContentLength()` is `-1` when the server sent no `Content-Length`, and
  `getContentType()` is the stored content type (`null` when absent).
- **Errors on download:** a `200` streams raw octet-stream with no envelope;
  every non-2xx response carries the JSON `ProcessingResult` error envelope,
  which `ResponseHandler.handleBinary` parses (error body read is bounded at
  64 KiB). A non-2xx status never surfaces as success even if the envelope
  claims it.

## Validation

`RequestBodyValidator` enforces, before anything is sent:

- `artifactId` must be non-null and non-blank on every endpoint;
- `content` must be a non-null `InputStream` (presence-only — an `InputStream`
  cannot be size-checked without consuming it) or a non-null, non-empty
  `byte[]` on the buffered overload;
- `dataBaseName` / `collectionName` go through the standard
  `validateInputArgs` path.

Violations return `WARNING` results; build/transport failures return
`ERROR`/`EXCEPTION`.

## Usage

```java
InfraPlaneAdapter adapter =
    (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");

// upload — stream once, do not reuse 'content'
ProcessingResult<JsonNode> placed = adapter.placeBinaryArtifact(
    contentStream, "model-weights-7", "application/octet-stream",
    sha256Hex, metadataNode, true, "quant_models", "artifacts");

// download — always close the stream
ProcessingResult<BinaryArtifactContent> fetched =
    adapter.fetchBinaryArtifact("model-weights-7", "quant_models", "artifacts");
if (fetched.getSuccess()) {
    try (InputStream in = fetched.getData().getContent()) {
        // read the payload
    }
}
```

## Related

- [infra-plane-api.md](infra-plane-api.md) — adapter facade and send pipeline
- [universal-collections.md](universal-collections.md) — the JSON universal endpoints
- [../api/components/InfraPlaneAdapter.md](../api/components/InfraPlaneAdapter.md) — full signatures
- [../api/components/RequestBuilders.md](../api/components/RequestBuilders.md) — `BinaryArtifactRequestsBuilder` internals
- [../api/components/ResponseHandler.md](../api/components/ResponseHandler.md) — `handleBinary` envelope parsing
- [../api/components/EndPointModule.md](../api/components/EndPointModule.md) — endpoint constants

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-21
