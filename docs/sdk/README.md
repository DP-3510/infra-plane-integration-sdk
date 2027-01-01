# SDK Domain Docs

Domain documentation for the **`io.github.dp-3510:infra-plane-integration-sdk`**
L1 library: the adapters, clients, and contracts the SDK exposes to consumer
applications. These pages describe the infra-plane API surface the SDK wraps —
verified against `infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/`.

Per-class reference (signatures, constructor wiring, validation internals)
lives under [../api/components/](../api/components/); this directory documents
the endpoint families and streaming/atomic semantics a consumer actually
calls. The frozen `docs/2.0.0/` snapshot remains the point-in-time archive.

## Pages

| Page | Covers |
|------|--------|
| [infra-plane-api.md](infra-plane-api.md) | `InfraPlaneAdapter` facade — how the universal / owned / token endpoint families reach the wire, `ProcessingResult` contract, send pipeline |
| [binary-artifacts.md](binary-artifacts.md) | The five GridFS `*-binary*` endpoints, `BinaryArtifactRequestsBuilder`, end-to-end `ofInputStream` streaming on upload and download |
| [universal-collections.md](universal-collections.md) | Universal JSON endpoints for any database/collection — exist/fetch/place/replace/remove plus `upsert-by-id`, `increment-field`, `create-collection` (server-side `INFRA_PLANE_ADMIN_DATABASES` allowlist) |
| [remote-documents.md](remote-documents.md) | Owned-entity endpoints (remote config / service report) and the token access-approval endpoint |

## Related

- [../api/](../api/) — per-component API reference
- [../architecture/](../architecture/) — L1 bootstrap design
- [../guides/integration/](../guides/integration/) — consumer integration guides
- [../2.0.0/](../2.0.0/) — frozen 2.0.0 documentation snapshot

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-21
