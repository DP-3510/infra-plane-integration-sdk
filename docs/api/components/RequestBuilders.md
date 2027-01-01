# Request builders

**Source:** `io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders` — group page covering `BaseRequestsBuilder`, `AnyDataRequestsBuilder`, `BinaryArtifactRequestsBuilder`, `OwnedEntitesRequestsBuilder`, `AdditionlRequestsBuilder`
**Audience:** consumers extending the request pipeline

## Purpose

Four builders produce `java.net.http.HttpRequest` objects for the
infra-plane API. They never touch the network — `InfraPlaneAdapter` sends the
built request through `HttpClientsFallbackHandler` /
`NetworkRequestSenderModule`.

## Class inventory

| Class | Extends | Covers |
|-------|---------|--------|
| `BaseRequestsBuilder` | — (`abstract`) | Shared plumbing: `buildServerUrl`, `encodeQueryParam`, `newRequestBuilder`, `buildRequest`, `buildGetRequest`, `buildJsonPostRequest`, `buildJsonPutRequest`, `buildNoBodyPostRequest`, `buildStreamingPostRequest` |
| `AnyDataRequestsBuilder` | `BaseRequestsBuilder` | Universal endpoints — exist / fetch / place / replace / remove, single and many, for any database/collection, plus `upsertById` / `incrementField` / `createCollection` |
| `BinaryArtifactRequestsBuilder` | `BaseRequestsBuilder` | Universal GridFS binary endpoints — `placeBinary` (streaming octet-stream POST), `fetchBinary` (GET), `fetchBinaryMetadata` / `checkBinaryExistanceById` / `removeBinary` (no-body POSTs) |
| `OwnedEntitesRequestsBuilder` | `BaseRequestsBuilder` | The application's own remote config / service report documents |
| `AdditionlRequestsBuilder` | `BaseRequestsBuilder` | Special endpoints — currently only `approveAccessToEndPoint` |

All concrete builders take `(MainModule, InfrastructureModule,
LxSecretStoreInt)` through their constructors and are normally wired by
`InfraPlaneAdapter` — instantiate them directly only when extending the
pipeline.

## Shared request shape

Every request carries:

- URI = `INFRASTRUCTURE_SERVER_ADDR + EndPointModule path` — see
  [EndPointModule.md](EndPointModule.md);
- headers `Request-Maker-Id: <MainModule.APP_NAME>` and
  `Auth-Clear-Key: <APP_AUTH_CLEAR_KEY secret>` (added by
  `newRequestBuilder`; missing secret → `SECURITY` error);
- `Content-Type: application/json` on POST/PUT;
- query parameters (`dataBaseName`, `collectionName`, `id`, `endPoint`)
  URL-encoded UTF-8 via `encodeQueryParam`;
- custom headers supported by `buildRequest` (`headerNames`/`headerValues`
  must be equal length — used for `Token-Owner`/`Id` on the tokens endpoint).

## Method signatures

All methods return `ProcessingResult<HttpRequest>`:

```java
// AnyDataRequestsBuilder — universal endpoints
checkExistanceById / checkExistanceManyById / fetchById / fetchManyById /
fetchIdsByTimeRange / fetchDocsByTimeRange /
place / placeMany / replaceById / replaceManyById / removeById / removeManyById /
upsertById / incrementField / createCollection
    (JsonNode id|ids|request|document|documents|indexes, String dataBaseName, String collectionName)

// BinaryArtifactRequestsBuilder — GridFS binary endpoints
placeBinary(InputStream|byte[] content, String artifactId, String contentType,
    String sha256, JsonNode metadata, boolean overwrite,
    String dataBaseName, String collectionName)
fetchBinary / fetchBinaryMetadata / checkBinaryExistanceById / removeBinary
    (String artifactId, String dataBaseName, String collectionName)

// OwnedEntitesRequestsBuilder — own documents (GET fetch, PUT replace)
fetchOwnedConfigById() / fetchOwnedConfigById(String configId)
fetchOwnedServiceReportById() / fetchOwnedServiceReportById(String serviceReportId)
replaceOwnedServiceReportContentById(String content)
replaceOwnedServiceReportContentById(String id, JsonNode content)

// AdditionlRequestsBuilder — tokens
approveAccessToEndPoint(String tokenId, String tokenOwner, String endPoint)
```

The no-arg `OwnedEntitesRequestsBuilder` fetch/replace overloads resolve the
id from `InfrastructureModule.REMOTE_CONFIG_NAME` /
`REMOTE_SERVICE_REPORT_NAME` and return a `WARNING` error when the matching
`HAS_REMOTE_CONFIG` / `HAS_REMOTE_SERVICE_REPORT` flag is `false`.

`fetchIdsByTimeRange` and `fetchDocsByTimeRange` are POST builders for the
paged time-range scan endpoints (`/infra-plane/universal/fetch-ids-by-time-range`,
`/infra-plane/universal/fetch-docs-by-time-range`). Their `request` argument
is serialized verbatim as the JSON body — the scan-request contract
(`timeField`, `fromInclusive`, `toExclusive`, optional `limit`/`cursor`) is
documented on
[InfraPlaneAdapter.md](InfraPlaneAdapter.md#time-range-scan-methods).

`upsertById`, `incrementField` and `createCollection` are the POST builders
for the approved atomic/provisioning endpoints
(`/universal/upsert-by-id`, `/universal/increment-field`,
`/universal/create-collection`). `upsertById` and `incrementField` serialize
their `JsonNode` argument verbatim as the body; `createCollection` wraps a
non-null `indexes` array as `{"indexes":[...]}` and sends a **no-body** POST
when `indexes` is `null` (the server body is optional).

`BinaryArtifactRequestsBuilder` covers the GridFS endpoints. `placeBinary`
streams the payload through `BodyPublishers.ofInputStream` with
`Content-Type: application/octet-stream` — the publisher reports an unknown
content length, so the request goes out chunked and the payload is never
materialized as a `String`/`byte[]` envelope (the `byte[]` overload wraps
the array in a `ByteArrayInputStream` for the same streaming wire shape).
`fetchBinary` is a GET; `fetchBinaryMetadata`, `checkBinaryExistanceById`
and `removeBinary` are POSTs with every argument (`dataBaseName`,
`collectionName`, `id`) as URL-encoded query parameters and **no request
body** — built through `BaseRequestsBuilder.buildNoBodyPostRequest` /
`buildStreamingPostRequest`.

## Behavior notes

- Builders validate inputs and return `ProcessingResult` — they never send
  requests and never throw; exceptions are caught into `EXCEPTION` results.
- `JsonNode` bodies are serialized with `toString()`; `id`-style parameters
  use `asString()`.
- Binary uploads stream: `placeBinary` never uses `ofString`/`ofByteArray`
  body publishers, and `fetchBinary` responses are consumed through
  `HttpResponse.BodyHandlers.ofInputStream` on the adapter side.
- Supported methods are GET, POST, PUT only — anything else is an `ERROR`
  result.

## Related

- [InfraPlaneAdapter.md](InfraPlaneAdapter.md) — the facade that consumes these builders
- [EndPointModule.md](EndPointModule.md) — endpoint constants
- [RequestBodyValidator.md](RequestBodyValidator.md)
- Frozen seed: [../../2.0.0/components/RequestBuilders.md](../../2.0.0/components/RequestBuilders.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-21
