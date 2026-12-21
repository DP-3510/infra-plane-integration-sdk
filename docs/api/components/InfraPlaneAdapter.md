# InfraPlaneAdapter

**Source:** `io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane` — `InfraPlaneAdapter`
**Audience:** consumers calling the infra-plane API

## Purpose

The facade over the infra-plane REST API. `L1AppStarter` registers it under
the `ModuleManager` additional-module key `"infra-plane-adapter"`. The
constructor wires the HTTP fallback handler, `MainModule`,
`InfrastructureModule`, the secret manager, the three request builders,
`RequestBodyValidator`, `ResponseHandler`, and `DocumentsRecover`.

## Contract

All public methods return `ProcessingResult<JsonNode>` except
`approveAccessToEndPoint`, which returns `ProcessingResult<Boolean>`.
`JsonNode` is the Jackson 3 `tools.jackson.databind.JsonNode` type, not the
legacy `com.fasterxml.jackson` one.

```java
// ANY DATA — universal endpoints, any database/collection
ProcessingResult<JsonNode> existDocById(JsonNode id, String dataBaseName, String collectionName);
ProcessingResult<JsonNode> existDocsById(JsonNode ids, String dataBaseName, String collectionName);
ProcessingResult<JsonNode> fetchDocById(JsonNode id, String dataBaseName, String collectionName);
ProcessingResult<JsonNode> fetchDocsById(JsonNode ids, String dataBaseName, String collectionName);
ProcessingResult<JsonNode> fetchIdsByTimeRange(JsonNode request, String dataBaseName, String collectionName);
ProcessingResult<JsonNode> fetchDocsByTimeRange(JsonNode request, String dataBaseName, String collectionName);
ProcessingResult<JsonNode> placeDoc(JsonNode document, String dataBaseName, String collectionName);
ProcessingResult<JsonNode> placeDocs(JsonNode documents, String dataBaseName, String collectionName);
ProcessingResult<JsonNode> replaceDocById(JsonNode document, String dataBaseName, String collectionName);
ProcessingResult<JsonNode> replaceDocsById(JsonNode documents, String dataBaseName, String collectionName);
ProcessingResult<JsonNode> removeDocById(JsonNode id, String dataBaseName, String collectionName);
ProcessingResult<JsonNode> removeDocsById(JsonNode ids, String dataBaseName, String collectionName);

// OWNED ENTITIES — the application's own remote documents
ProcessingResult<JsonNode> fetchOwnedConfigById(String id);
ProcessingResult<JsonNode> fetchOwnedConfigById();          // uses REMOTE_CONFIG_NAME
ProcessingResult<JsonNode> fetchOwnedReportById(String id);
ProcessingResult<JsonNode> fetchOwnedReportById();          // uses REMOTE_SERVICE_REPORT_NAME
ProcessingResult<JsonNode> replaceOwnedReportContentById(String id, JsonNode content);
ProcessingResult<JsonNode> replaceOwnedReportContentById(JsonNode content); // uses REMOTE_SERVICE_REPORT_NAME

// ADDITIONAL
ProcessingResult<Boolean> approveAccessToEndPoint(String tokenId, String tokenOwner, String endPoint);
```

The no-argument `fetchOwnedConfigById()` / `fetchOwnedReportById()` /
`replaceOwnedReportContentById(JsonNode)` overloads resolve the document id
from `InfrastructureModule.REMOTE_CONFIG_NAME` /
`REMOTE_SERVICE_REPORT_NAME` and fail when the matching `HAS_*` flag is
`false`.

## Usage

```java
InfraPlaneAdapter adapter =
    (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");

ProcessingResult<JsonNode> result =
    adapter.fetchDocById(idNode, "my-db", "my-collection");
if (!result.getSuccess())
    return ProcessingResult.error(result.getLogStatus(), result.getMessage());
```

## Preconditions (`checkBeforeProcessing`)

Every public method first verifies, in order:

1. `HttpClientsFallbackHandler.existClients()` — at least one HTTP client object exists.
2. `responseHandler` non-null.
3. `mainModule` non-null (`SECURITY`).
4. `infrastructureModule` non-null and `IS_CONNECTED_TO_INFRASTRUCTURE == true`.
5. `secretManager` non-null (`SECURITY`).
6. `APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN` present in the secret store (`SECURITY`).

Any failure returns `ProcessingResult.error(LogStatus.ERROR, "Cannot proceed.")`
— the concrete reason is logged with its own status before that.

### `ClientsModule`-registered precondition (programmatic use)

Two core requirements apply to the HTTP path:

- **Registered `ClientsModule`:** since core `adbb204`, the 2-arg
  `NetworkRequestSenderModule.trySend(request, bodyHandler)` overload used by
  `sendRequest` hard-requires `ModuleManager.getClientsModule()` to be
  non-null and returns an error otherwise. In the normal L1 bootstrap path
  this is satisfied because `CoreStarterModule` registers `CLIENTS_MODULE`
  before `L1AppStarter` runs. **Consumers calling `InfraPlaneAdapter` or
  `InfrastructureSecretsLoader` without a full core bootstrap get request
  errors on every call** — run `new L1AppStarter(...).processingWithResult()`
  (or an equivalent core bootstrap) first.
- **Fallback flags:** `HttpClientsFallbackHandler` honors the
  `CUSTOM_/DEFAULT_/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` flags only
  when the registered `ClientsModule` has `ARE_SET == true`; otherwise secure
  defaults apply (trust-all disabled). See
  [HttpClientsFallbackHandler.md](HttpClientsFallbackHandler.md).

## Request pipeline

`checkBeforeProcessing` → `validateInputArgs` (non-null args) →
`RequestBodyValidator.validate` for `JsonNode` bodies → request builder →
`sendRequest`: `HttpClientsFallbackHandler.executeWithFallback` wrapping
`NetworkRequestSenderModule.trySend` → `ResponseHandler.handle` converts the
`{ success, logStatus, message, stackTrace, data }` envelope back into a
`ProcessingResult<JsonNode>`.

`approveAccessToEndPoint` additionally interprets the parsed body as a boolean
and returns `SECURITY`-status results — success logs `"Successfully approved
access to endpoint [...]"`, a `false` body returns an `ERROR` result with the
same token details.

### Body-reader queue saturation (core-owned)

Core's `NetworkRequestSenderModule` reads streaming response bodies on a
bounded per-sender queue. When that queue is saturated, core fails the send
with `ProcessingResult.error` carrying `LogStatus.WARNING` and a
`body-reader-queue-full` local cause — a normal failed result, never an
exception — and `sendRequest` propagates the status and message to the caller
unchanged.

Through `InfraPlaneAdapter` this rejection is practically unreachable:
`sendRequest` builds a fresh `NetworkRequestSenderModule` inside the fallback
operation for every request, so each send owns a fresh reader queue. The bound
becomes reachable only if core later shares sender instances across sends.
The controlling knobs are core-owned — `HTTP_BODY_READER_QUEUE_CAPACITY`
(default `256`), `HTTP_BODY_READER_WAIT_ENABLED` (default `false`) and
`HTTP_BODY_READER_WAIT_MILLIS` (default `0`) — alongside the already-surfaced
`HTTP_BODY_READER_POOL_SIZE`; canonical detail lives in core's clients
variable docs.

## Time-range scan methods

`fetchIdsByTimeRange` and `fetchDocsByTimeRange` are the paged-scan variants
of the universal read endpoints. They POST to
`/infra-plane/universal/fetch-ids-by-time-range` and
`/infra-plane/universal/fetch-docs-by-time-range` respectively, with
`dataBaseName`/`collectionName` as URL-encoded query parameters. The server
requires the `READ` permission on the target collection.

The `request` argument is a `JsonNode` scan request:

```json
{
  "timeField": "timestampUs",
  "fromInclusive": 1735689600000000,
  "toExclusive": 1735776000000000,
  "limit": 1000,
  "cursor": "<opaque token from a previous page's nextCursor>"
}
```

- `timeField` — required; the top-level numeric field path holding the event
  time in microseconds (long). `_id`, `..` segments and edge dots are
  rejected server-side.
- `fromInclusive` / `toExclusive` — required boxed longs; the scan covers
  `timeField >= fromInclusive` and `timeField < toExclusive`.
- `limit` — optional page size; absent falls back to the server default,
  values above 10000 are clamped to the 10000 ceiling.
- `cursor` — optional opaque continuation token (Base64-url
  `"<lastTimeUs>:<lastId>"`); absent or empty starts at the first page, and
  the token must be passed back verbatim — never construct or parse it.

The response envelope's `data` payload is a page object: the ids variant
returns `{ "ids": [...], "nextCursor": "...", "hasMore": bool }`, the docs
variant returns `{ "documents": [...], "nextCursor": "...", "hasMore":
bool }`. Loop while `hasMore` is `true`, feeding `nextCursor` into the next
request's `cursor` field.

**Transport boundary caveat:** the request body is deserialized by the
server before its `ProcessingResult` envelope applies — malformed JSON or
wrong JSON types (for example a string where a long is expected) produce an
HTTP 4xx/5xx transport failure, not a `success=false` payload. Quoted
numerics such as `"123"` are Jackson-coerced and accepted. Callers must
tolerate HTTP-level failures in addition to envelope errors. Application
errors inside the contract (missing bounds, bad `timeField`, malformed
`cursor`, denied permission) still arrive as `ProcessingResult` results
with their own `LogStatus`.

## Behavior notes

- `JsonNode` bodies that are `null`, missing, empty containers, or empty
  strings are rejected with `WARNING` before any request is sent.
- `ResponseHandler` requires HTTP 200; non-200 responses produce `ERROR`
  results carrying a 200-char-truncated body excerpt. Bodies missing the
  result-envelope fields are rejected the same way.
- Exceptions are caught into `EXCEPTION` results; nothing throws.

## Related

- [RequestBuilders.md](RequestBuilders.md)
- [RequestBodyValidator.md](RequestBodyValidator.md)
- [ResponseHandler.md](ResponseHandler.md)
- [HttpClientsFallbackHandler.md](HttpClientsFallbackHandler.md)
- [SecretLoaders.md](SecretLoaders.md)
- [EndPointModule.md](EndPointModule.md)
- Frozen seed: [../../2.0.0/components/InfraPlaneAdapter.md](../../2.0.0/components/InfraPlaneAdapter.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-21
