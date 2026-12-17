# HTTP_REQUESTS_RETRY_DELAY_MS

## Name

`HTTP_REQUESTS_RETRY_DELAY_MS`

## Type

**Long (milliseconds)**; core-owned, parsed by core's `ClientsModuleBuilder`.

## Category

Core clients configuration — **pointer page** (canonical docs in core).

## Default

`0` — retry immediately (the historical fixed-delay behavior).

## Purpose

Core-owned fixed delay applied between HTTP request retries on
`ClientsModule`-managed sends.

## SDK relevance

The SDK issues HTTP through core's clients/`HttpClient` stack, so infra-plane
and Vault requests inherit this retry policy. The SDK's own
`HttpClientsFallbackHandler` adds client-level fallback on top; it does not
re-implement retry delays.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/clients/HTTP_REQUESTS_RETRY_DELAY_MS.md>
- Core parsing source: `core/builders/env/modules/ClientsModuleBuilder.java`
  (`ClientsModule.HTTP_REQUESTS_RETRY_*` fields)

## Related variables

- [HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS.md](HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS.md)
- [HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS.md](HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS.md)
- [HTTP_REQUESTS_RETRY_JITTER_MS.md](HTTP_REQUESTS_RETRY_JITTER_MS.md)
- [HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES.md](HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
