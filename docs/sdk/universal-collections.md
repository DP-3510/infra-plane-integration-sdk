# Universal collection endpoints

**Source:** `io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders.AnyDataRequestsBuilder` — backed by `InfraPlaneAdapter` universal methods
**Audience:** consumers reading/writing arbitrary database/collection documents

## Purpose

The universal family addresses **any** database/collection pair through
`/infra-plane/universal/*` — the caller supplies `dataBaseName` and
`collectionName` on every call. All methods POST a JSON body (or carry
arguments as query params) except the two GET-style read endpoints
(`exist-by-id`-family are POSTs; only `fetch-binary` is a GET — see
[binary-artifacts.md](binary-artifacts.md)).

## Endpoint map

| Adapter method | Endpoint | Notes |
|----------------|----------|-------|
| `existDocById(id, db, coll)` | `/universal/exist-by-id` | single `_id` existence probe |
| `existDocsById(ids, db, coll)` | `/universal/exist-many-by-id` | batch existence probe |
| `fetchDocById(id, db, coll)` | `/universal/fetch-by-id` | single document fetch |
| `fetchDocsById(ids, db, coll)` | `/universal/fetch-many-by-id` | batch fetch |
| `fetchIdsByTimeRange(request, db, coll)` | `/universal/fetch-ids-by-time-range` | ids inside a time range |
| `fetchDocsByTimeRange(request, db, coll)` | `/universal/fetch-docs-by-time-range` | documents inside a time range |
| `placeDoc(document, db, coll)` / `placeDocs(documents, db, coll)` | `/universal/place` / `/universal/place-many` | insert |
| `replaceDocById(document, db, coll)` / `replaceDocsById(documents, db, coll)` | `/universal/replace-by-id` / `/universal/replace-many-by-id` | replace by `_id` |
| `removeDocById(id, db, coll)` / `removeDocsById(ids, db, coll)` | `/universal/remove-by-id` / `/universal/remove-many-by-id` | delete |
| `upsertDocById(document, db, coll)` | `/universal/upsert-by-id` | atomic upsert — see below |
| `incrementDocField(request, db, coll)` | `/universal/increment-field` | atomic `$inc` — see below |
| `createCollection(indexes, db, coll)` | `/universal/create-collection` | provisioning — see below |

## Atomic and provisioning extensions

These three endpoints were added as approved infra-plane API surface and
replace older exist-then-write patterns:

- **`upsertDocById`** — POST `/universal/upsert-by-id`. The `document` body
  **MUST contain `_id`**; the server performs a single
  `replaceOne(upsert=true)` round trip instead of an exist-then-place
  double call.
- **`incrementDocField`** — POST `/universal/increment-field`. The `request`
  body is serialized verbatim as `{"id", "field", "delta"}`; `delta` must be
  an integral number. The server runs an atomic `$inc` via
  `findOneAndUpdate` and returns the new value.
- **`createCollection`** — POST `/universal/create-collection`. Idempotent
  namespace provisioning. `indexes` may be `null` (a no-body POST) or a
  `JsonNode` array serialized as `{"indexes":[...]}`; each index entry
  carries `keys` plus optional `name` / `unique` / `sparse` /
  `expireAfterSeconds`.

## `create-collection` server-side gate

`/universal/create-collection` is **not** covered by the per-collection
access policy — it is gated by the infra-plane server's
`INFRA_PLANE_ADMIN_DATABASES` environment allowlist (comma-separated `*`,
`dbName`, or `dbName.collectionName` entries; unset denies every call,
fail-closed). The SDK passes the request through unchanged; whether the call
succeeds depends on server configuration, not on the SDK. See the
infra-plane repository's `expl/environment/infra-plane-admin.env.example`
for the canonical format.

```mermaid
flowchart TD
    Call[createCollection indexes, db, coll] --> Build[AnyDataRequestsBuilder.createCollection]
    Build -->|indexes == null| NoBody[no-body POST]
    Build -->|indexes != null| Wrap["body indexes array wrapped"]
    NoBody --> Send[POST /infra-plane/universal/create-collection?dataBaseName&collectionName]
    Wrap --> Send
    Send --> Server{server allowlist check<br/>INFRA_PLANE_ADMIN_DATABASES}
    Server -->|db/coll not allowed| Deny[403-style error envelope]
    Server -->|allowed| Provision[idempotent create + indexes]
```

## Contract notes

- Every call returns `ProcessingResult<JsonNode>`; `null`, missing, empty
  container, or empty-string bodies are rejected with `WARNING` before any
  request is sent (`RequestBodyValidator.validate`).
- For `upsertDocById` the `_id` requirement is enforced server-side; the SDK
  validates only that `document` is a non-empty JSON value.
- Transport failures surface as `ERROR`/`EXCEPTION` results; nothing throws.

## Usage

```java
InfraPlaneAdapter adapter =
    (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");

// atomic upsert — document must contain "_id"
ProcessingResult<JsonNode> upserted = adapter.upsertDocById(
    documentNode, "quant_metrics", "daily");

// atomic increment — {"id","field","delta"}, delta integral
ProcessingResult<JsonNode> incremented = adapter.incrementDocField(
    incrementRequestNode, "quant_metrics", "daily");

// provisioning — null indexes sends a no-body POST
ProcessingResult<JsonNode> created = adapter.createCollection(
    indexesNode, "quant_models", "artifacts");
```

## Related

- [infra-plane-api.md](infra-plane-api.md) — adapter facade and send pipeline
- [binary-artifacts.md](binary-artifacts.md) — GridFS endpoints on the same `/universal` root
- [remote-documents.md](remote-documents.md) — the owned-entity endpoints
- [../api/components/InfraPlaneAdapter.md](../api/components/InfraPlaneAdapter.md) — full signatures
- [../api/components/RequestBuilders.md](../api/components/RequestBuilders.md) — `AnyDataRequestsBuilder` internals
- [../api/components/EndPointModule.md](../api/components/EndPointModule.md) — endpoint constants

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-21
