# EndPointConfigurations

`io.github.dp3510.infra_plane_integration_sdk.configs.EndPointConfigurations` — static `String` constants of
the infra-plane REST end points actually used by the request builders:

- `ROOT_END_POINT` — `/infra-plane`;
- configs — `CONFIGS_ROOT_END_POINT` (`/configs`) plus `CONFIGS_FETCH_OWNED_BY_ID_END_POINT`
  (`/fetch-owned-by-id`);
- tokens — `TOKENS_ROOT_ENDPOINT` (`/tokens`) plus
  `TOKENS_APPROVE_ACCESS_TO_END_POINT_END_POINT` (`/approve-access-to-end-point`);
- service reports — `SERVICE_REPORTS_ROOT_END_POINT` (`/service-reports`) plus
  `SERVICE_REPORTS_FETCH_OWNED_BY_ID_END_POINT` and
  `SERVICE_REPORTS_REPLACE_CONTENT_BY_ID_END_POINT` (`/replace-content-by-id`);
- universal — `UNIVERSAL_ROOT_ENDPOINT` (`/universal`) plus the single-document
  `exist-by-id` / `fetch-by-id` / `place` / `replace-by-id` / `remove-by-id` and the batch
  `exist-many-by-id` / `fetch-many-by-id` / `place-many` / `replace-many-by-id` /
  `remove-many-by-id` variants.

Per-entity CRUD goes through the universal end points — the old per-entity
`exist-by-id` / `fetch-by-id` / `place` / `replace-by-id` / `remove-by-id` constants were
removed as dead code.

Request builders concatenate `INFRASTRUCTURE_SERVER_ADDR + ROOT_END_POINT + <entity root> +
<end point>`, so applications never hardcode paths.
