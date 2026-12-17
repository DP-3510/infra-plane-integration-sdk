# HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES

## Name

`HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES`

## Type

**Stage list** (core-defined format); core-owned, parsed by core's
`ClientsModuleBuilder`.

## Category

Core clients configuration — **pointer page** (canonical docs in core).

## Default

Empty — all failure stages are retryable.

## Purpose

Core-owned filter selecting which HTTP failure stages (connect, send, receive,
body-read, ...) are eligible for retry on `ClientsModule`-managed sends.

## SDK relevance

Inherited by all SDK HTTP traffic (infra-plane requests via
`InfraPlaneAdapter`, Vault fetches via `InfrastructureSecretsLoader`). The
SDK does not parse or override this variable; stage names and parsing rules
are defined by core.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/clients/HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES.md>
- Core parsing source: `core/builders/env/modules/ClientsModuleBuilder.java`

## Related variables

- [HTTP_REQUESTS_RETRY_DELAY_MS.md](HTTP_REQUESTS_RETRY_DELAY_MS.md)
- [HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS.md](HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS.md)
- [HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS.md](HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS.md)
- [HTTP_REQUESTS_RETRY_JITTER_MS.md](HTTP_REQUESTS_RETRY_JITTER_MS.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
