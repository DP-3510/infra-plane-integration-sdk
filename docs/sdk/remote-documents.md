# Remote documents and access tokens

**Source:** `io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders.OwnedEntitesRequestsBuilder` + `AdditionlRequestsBuilder` — backed by `InfraPlaneAdapter` owned-entity and token methods
**Audience:** consumers loading their remote config / service report and managing endpoint access

## Purpose

Two small endpoint families sit outside the universal `/universal/*` tree:

- **Owned entities** — the application's own remote documents (its remote
  configuration and remote service report) under `/infra-plane/configs/*`
  and `/infra-plane/service-reports/*`. These are the documents a consumer
  app loads at startup via the remote-config / remote-report reload flow.
- **Tokens** — `/infra-plane/tokens/approve-access-to-end-point`, the
  access-policy approval call.

## Owned entities

| Adapter method | Endpoint | HTTP | Notes |
|----------------|----------|------|-------|
| `fetchOwnedConfigById()` / `fetchOwnedConfigById(id)` | `/configs/fetch-owned-by-id?id=...` | GET | no-arg overload resolves `InfrastructureModule.REMOTE_CONFIG_NAME` |
| `fetchOwnedReportById()` / `fetchOwnedReportById(id)` | `/service-reports/fetch-owned-by-id?id=...` | GET | no-arg overload resolves `REMOTE_SERVICE_REPORT_NAME` |
| `replaceOwnedReportContentById(content)` / `replaceOwnedReportContentById(id, content)` | `/service-reports/replace-content-by-id?id=...` | PUT | JSON body |

Gating is configuration-driven, not ACL-driven: every builder method first
checks the matching `InfrastructureModule` flag —
`HAS_REMOTE_CONFIG` / `HAS_REMOTE_SERVICE_REPORT` — and returns a `WARNING`
result ("this application doesn't have it") when the consumer did not
configure a remote document. The no-arg overloads additionally require the
corresponding `*_NAME` field to be non-null; the default-constructed module
carries `"not-set"` sentinels with both flags `false`.

```mermaid
flowchart LR
    subgraph OwnedEntitesRequestsBuilder
        FC[fetchOwnedConfigById] --> CFG[/configs/fetch-owned-by-id/]
        FR[fetchOwnedReportById] --> SR1[/service-reports/fetch-owned-by-id/]
        RR[replaceOwnedReportContentById] --> SR2[/service-reports/replace-content-by-id/]
    end
    subgraph AdditionlRequestsBuilder
        AP[approveAccessToEndPoint] --> TK[/tokens/approve-access-to-end-point/]
    end
    CFG & SR1 & SR2 & TK --> IP[(infra-plane REST API)]
```

## Access approval

`approveAccessToEndPoint(tokenId, tokenOwner, endPoint)` issues a **GET** to
`/infra-plane/tokens/approve-access-to-end-point?endPoint=<url-encoded>` with
the token carried in headers — `Token-Owner: <tokenOwner>` and
`Id: <tokenId>` — added through `BaseRequestsBuilder.buildRequest`'s custom
header support. It is the only endpoint family that passes custom headers;
all others rely on the standard `Request-Maker-Id` / `Auth-Clear-Key` pair.
Returns `ProcessingResult<Boolean>` rather than `JsonNode`.

## Contract notes

- All methods return `ProcessingResult`; flag-gated rejections are
  `WARNING`, argument failures `WARNING`/`ERROR`, transport/parse failures
  `ERROR`/`EXCEPTION`. Nothing throws.
- The owned-entity reads are GETs with the document id as a query parameter;
  the report-content replace is the family's only write (PUT + JSON body).

## Usage

```java
InfraPlaneAdapter adapter =
    (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");

// loads the app's remote config document (id from REMOTE_CONFIG_NAME)
ProcessingResult<JsonNode> config = adapter.fetchOwnedConfigById();

// publishes a new remote service report
ProcessingResult<JsonNode> report = adapter.replaceOwnedReportContentById(
    reportId, contentNode);

// approves a token's access to an endpoint
ProcessingResult<Boolean> approved =
    adapter.approveAccessToEndPoint(tokenId, tokenOwner, "/infra-plane/universal/fetch-by-id");
```

## Related

- [infra-plane-api.md](infra-plane-api.md) — adapter facade and send pipeline
- [universal-collections.md](universal-collections.md) — universal JSON endpoints
- [../api/components/InfraPlaneAdapter.md](../api/components/InfraPlaneAdapter.md) — full signatures
- [../api/components/RequestBuilders.md](../api/components/RequestBuilders.md) — `OwnedEntitesRequestsBuilder` / `AdditionlRequestsBuilder` internals
- [../api/components/EndPointModule.md](../api/components/EndPointModule.md) — endpoint constants
- [../guides/integration/remote-config.md](../guides/integration/remote-config.md) — consumer remote-config flow
- [../guides/integration/remote-report.md](../guides/integration/remote-report.md) — consumer remote-report flow
- [../guides/integration/access-policy.md](../guides/integration/access-policy.md) — access-policy guide

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-21
