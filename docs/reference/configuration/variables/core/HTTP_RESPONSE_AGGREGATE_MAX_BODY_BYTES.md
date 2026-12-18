# HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES

## Name

`HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES`

## Type

**Long (bytes)**; core-owned, parsed by core's `ClientsModuleBuilder` via
`parseBytes`, so values may carry a decimal `KB`/`MB`/`GB` suffix
(1000-based; a suffix-less value is a strict byte count).

## Category

Core clients configuration — **pointer page** (canonical docs in core).

## Default

`1073741824` (1 GiB — `ClientsModule.DEFAULT_HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES`).

## Purpose

Core-owned aggregate body size cap across `ClientsModule`-managed HTTP
responses; complements the per-response
[HTTP_RESPONSE_MAX_BODY_BYTES.md](HTTP_RESPONSE_MAX_BODY_BYTES.md).

## SDK relevance

Inherited by all SDK HTTP traffic (infra-plane requests via
`InfraPlaneAdapter`, Vault fetches via `InfrastructureSecretsLoader`). The
SDK does not parse or override this variable.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/clients/HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES.md>
- Core parsing source: `core/builders/env/modules/ClientsModuleBuilder.java`

## Related variables

- [HTTP_RESPONSE_MAX_BODY_BYTES.md](HTTP_RESPONSE_MAX_BODY_BYTES.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
