# Infra-plane API surface

**Source:** `io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane` — `InfraPlaneAdapter`
**Audience:** consumers calling the infra-plane REST API through the SDK

## Purpose

`InfraPlaneAdapter` is the single facade over the infra-plane REST API. It is
registered under the `ModuleManager` additional-module key
`"infra-plane-adapter"` by `L1AppStarter`, and every public method returns a
`ProcessingResult` — nothing throws. The adapter validates arguments and
request bodies, delegates `HttpRequest` construction to the request-builder
family, sends through `HttpClientsFallbackHandler` /
`NetworkRequestSenderModule`, and parses the response envelope through
`ResponseHandler`.

## Endpoint families

| Family | Builder | Adapter methods | Wire shape |
|--------|---------|-----------------|------------|
| Universal JSON | `AnyDataRequestsBuilder` | `existDoc*`, `fetchDoc*`, `fetch*ByTimeRange`, `placeDoc*`, `replaceDoc*`, `removeDoc*`, `upsertDocById`, `incrementDocField`, `createCollection` | POST under `/infra-plane/universal/*` (+ two GETs) |
| Binary artifacts | `BinaryArtifactRequestsBuilder` | `placeBinaryArtifact`, `fetchBinaryArtifact`, `fetchBinaryArtifactMetadata`, `existBinaryArtifactById`, `removeBinaryArtifactById` | see [binary-artifacts.md](binary-artifacts.md) |
| Owned entities | `OwnedEntitesRequestsBuilder` | `fetchOwnedConfigById`, `fetchOwnedReportById`, `replaceOwnedReportContentById` | see [remote-documents.md](remote-documents.md) |
| Tokens / access | `AdditionlRequestsBuilder` | `approveAccessToEndPoint` | see [remote-documents.md](remote-documents.md) |

## Send pipeline

```mermaid
flowchart LR
    Caller[Consumer] --> Adapter[InfraPlaneAdapter]
    Adapter --> Validate[validateInputArgs + RequestBodyValidator]
    Validate -->|reject| ResultErr[ProcessingResult error<br/>WARNING / ERROR]
    Validate -->|ok| Builder[Request builders<br/>AnyData / BinaryArtifact /<br/>OwnedEntites / Additionl]
    Builder -->|ProcessingResult HttpRequest| Send[sendRaw]
    Send --> Fallback[HttpClientsFallbackHandler<br/>+ NetworkRequestSenderModule]
    Fallback -->|BodyHandlers.ofString| JSON[ResponseHandler.handle<br/>JSON envelope -> JsonNode]
    Fallback -->|BodyHandlers.ofInputStream| Bin[ResponseHandler.handleBinary<br/>BinaryArtifactContent stream]
    JSON --> Result[ProcessingResult JsonNode / Boolean]
    Bin --> Result
```

The JSON surface uses `HttpResponse.BodyHandlers.ofString()`; the single
binary download uses `HttpResponse.BodyHandlers.ofInputStream()` so the
payload is never buffered whole. See
[binary-artifacts.md](binary-artifacts.md) for the streaming contract.

## Contract notes

- `JsonNode` is the Jackson 3 `tools.jackson.databind.JsonNode` type.
- `fetchBinaryArtifact` is the only method returning
  `ProcessingResult<BinaryArtifactContent>`; `approveAccessToEndPoint`
  returns `ProcessingResult<Boolean>`; everything else returns
  `ProcessingResult<JsonNode>`.
- Rejected inputs surface as `WARNING`/`ERROR` results before any request is
  sent; transport and parse failures surface as `ERROR`/`EXCEPTION`.
  Callers must check `getSuccess()` — nothing throws.
- Every request carries `Request-Maker-Id: <MainModule.APP_NAME>` and
  `Auth-Clear-Key: <APP_AUTH_CLEAR_KEY secret>` headers added by
  `BaseRequestsBuilder.newRequestBuilder`; a missing secret fails with a
  `SECURITY` result.

## Usage

```java
InfraPlaneAdapter adapter =
    (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");

ProcessingResult<JsonNode> result =
    adapter.fetchDocById(idNode, "my_db", "my_collection");

if (!result.getSuccess()) {
    // handle result.getLogStatus() / getMessage()
}
```

## Related

- [binary-artifacts.md](binary-artifacts.md) — GridFS endpoints and streaming
- [universal-collections.md](universal-collections.md) — universal JSON endpoints
- [remote-documents.md](remote-documents.md) — owned entities and tokens
- [../api/components/InfraPlaneAdapter.md](../api/components/InfraPlaneAdapter.md) — full signature reference
- [../api/components/RequestBuilders.md](../api/components/RequestBuilders.md) — request-builder internals
- [../api/components/ResponseHandler.md](../api/components/ResponseHandler.md) — response envelope parsing

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-21
