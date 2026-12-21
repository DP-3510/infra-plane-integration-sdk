# EndPointModule

**Source:** `io.github.dp3510.infra_plane_integration_sdk.modules` — `EndPointModule`
**Audience:** consumers calling the infra-plane API

## Purpose

Static `String` constants for every infra-plane REST endpoint the SDK's
request builders actually use. Applications never hardcode paths — request
builders concatenate `INFRASTRUCTURE_SERVER_ADDR + ROOT_END_POINT + <entity
root> + <end point>`.

## Contract

```java
public class EndPointModule {
    public static final String ROOT_END_POINT = "/infra-plane";
    // configs
    public static final String CONFIGS_ROOT_END_POINT = "/configs";
    public static final String CONFIGS_FETCH_OWNED_BY_ID_END_POINT = "/fetch-owned-by-id";
    // tokens
    public static final String TOKENS_ROOT_ENDPOINT = "/tokens";
    public static final String TOKENS_APPROVE_ACCESS_TO_END_POINT_END_POINT = "/approve-access-to-end-point";
    // service reports
    public static final String SERVICE_REPORTS_ROOT_END_POINT = "/service-reports";
    public static final String SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT = "/fetch-owned-by-id";
    public static final String SERVICE_REPORTS_REPLACE_CONTENT_BY_ID_END_POINT = "/replace-content-by-id";
    // universal
    public static final String UNIVERSAL_ROOT_ENDPOINT = "/universal";
    public static final String UNIVERSAL_EXIST_BY_ID_END_POINT = "/exist-by-id";
    public static final String UNIVERSAL_EXIST_MANY_BY_ID_END_POINT = "/exist-many-by-id";
    public static final String UNIVERSAL_FETCH_BY_ID_END_POINT = "/fetch-by-id";
    public static final String UNIVERSAL_FETCH_MANY_BY_ID_END_POINT = "/fetch-many-by-id";
    public static final String UNIVERSAL_FETCH_IDS_BY_TIME_RANGE_END_POINT = "/fetch-ids-by-time-range";
    public static final String UNIVERSAL_FETCH_DOCS_BY_TIME_RANGE_END_POINT = "/fetch-docs-by-time-range";
    public static final String UNIVERSAL_PLACE_END_POINT = "/place";
    public static final String UNIVERSAL_PLACE_MANY_END_POINT = "/place-many";
    public static final String UNIVERSAL_REPLACE_BY_ID_END_POINT = "/replace-by-id";
    public static final String UNIVERSAL_REPLACE_MANY_BY_ID_END_POINT = "/replace-many-by-id";
    public static final String UNIVERSAL_REMOVE_BY_ID_END_POINT = "/remove-by-id";
    public static final String UNIVERSAL_REMOVE_MANY_BY_ID_END_POINT = "/remove-many-by-id";
}
```

## Endpoint groups

| Group | Endpoints | Used by |
|-------|-----------|---------|
| configs | `GET /infra-plane/configs/fetch-owned-by-id?id=` | `OwnedEntitesRequestsBuilder.fetchOwnedConfigById` |
| tokens | `GET /infra-plane/tokens/approve-access-to-end-point?endPoint=` | `AdditionlRequestsBuilder.approveAccessToEndPoint` |
| service reports | `GET .../fetch-owned-by-id?id=`, `PUT .../replace-content-by-id?id=` | `OwnedEntitesRequestsBuilder.fetchOwnedServiceReportById`, `replaceOwnedServiceReportContentById` |
| universal | `exist(-many)-by-id`, `fetch(-many)-by-id`, `fetch-ids-by-time-range`, `fetch-docs-by-time-range`, `place(-many)`, `replace(-many)-by-id`, `remove(-many)-by-id` under `/infra-plane/universal` | `AnyDataRequestsBuilder` — per-entity CRUD and paged time-range scans for any database/collection |

Per-entity CRUD goes through the universal endpoints; the old per-entity
constants were removed as dead code.

## Related

- [RequestBuilders.md](RequestBuilders.md) — builders that compose these paths
- [InfraPlaneAdapter.md](InfraPlaneAdapter.md) — the public facade
- Frozen seed: [../../2.0.0/components/EndPointModule.md](../../2.0.0/components/EndPointModule.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-21
