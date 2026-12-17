# HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS

## Name

`HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS`

## Type

**Long (milliseconds)**; core-owned, parsed by core's `ClientsModuleBuilder`.

## Category

Core clients configuration — **pointer page** (canonical docs in core).

## Default

`0` — no cap; the exponential backoff grows unbounded up to `Long.MAX_VALUE`
saturation.

## Purpose

Core-owned cap on the exponential retry backoff for `ClientsModule`-managed
HTTP sends.

## SDK relevance

Inherited by all SDK HTTP traffic (infra-plane requests via
`InfraPlaneAdapter`, Vault fetches via `InfrastructureSecretsLoader`). The
SDK does not parse or override this variable.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/clients/HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS.md>
- Core parsing source: `core/builders/env/modules/ClientsModuleBuilder.java`

## Related variables

- [HTTP_REQUESTS_RETRY_DELAY_MS.md](HTTP_REQUESTS_RETRY_DELAY_MS.md)
- [HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS.md](HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS.md)
- [HTTP_REQUESTS_RETRY_JITTER_MS.md](HTTP_REQUESTS_RETRY_JITTER_MS.md)
- [HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES.md](HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
