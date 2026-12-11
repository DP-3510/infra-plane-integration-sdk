# EndPointConfigurations

`io.github.dp3510.infra_plane_integration_sdk.configs.EndPointConfigurations` — static `String` constants of
every infra-plane REST end point, grouped per entity:

- `ROOT_END_POINT` — `/infra-plane`;
- services, configs, tokens, service reports — per entity: `exist-by-id`, `fetch-by-id`,
  `fetch-all`, `fetch-owned-by-id`, `fetch-owned-list`, `place`, `replace-by-id`,
  `replace-content-by-id` (service reports), `remove-by-id`;
- universal — the batch variants: `exist-many-by-id`, `fetch-many-by-id`, `place-many`,
  `replace-many-by-id`, `remove-many-by-id`.

Request builders concatenate `INFRASTRUCTURE_SERVER_ADDR + ROOT_END_POINT + <entity root> +
<end point>`, so applications never hardcode paths.
