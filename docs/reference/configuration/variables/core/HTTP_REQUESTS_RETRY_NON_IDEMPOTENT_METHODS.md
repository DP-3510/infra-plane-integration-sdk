# HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS

## Name

`HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`

## Type

**Boolean** — `true` or `false` (case-insensitive); core-owned, parsed by
core's `ClientsModuleBuilder`.

## Category

Core clients configuration — **pointer page** (canonical docs in core).

## Default

`false` (secure default — non-idempotent requests are sent exactly once).

## Purpose

Explicit opt-in allowing core's `NetworkRequestSenderModule` to retry HTTP
methods that are not idempotent (anything other than
`GET`/`HEAD`/`OPTIONS`/`PUT`/`DELETE`/`TRACE` — e.g. `POST`). With the flag
`true`, non-idempotent retries are still restricted to provably pre-send
failure stages (`dns-resolve`, `connect`, `tls-handshake`); ambiguous
post-send failures are never retried for non-idempotent methods.

## SDK relevance

All SDK sends go through core's `NetworkRequestSenderModule`, so this flag
decides retry behavior for every infra-plane and Vault request. Under the
default `false`, every SDK call **built as POST** collapses to
`maxAttempts=1` — that is the whole `AnyDataRequestsBuilder` surface except
`replaceById`/`replaceManyById`: `checkExistance*`, `fetch*`, `place*`,
`placeMany*`, and `remove*` all build POST (including the read-shaped fetch
and check calls). `replace*` builds PUT, and `OwnedEntitesRequestsBuilder` /
`AdditionlRequestsBuilder` send GET/PUT only, so PUT/GET/DELETE keep the full
retry policy — PUT is idempotent per RFC 9110. Operators who need POST
retries must set this core-owned flag explicitly.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/clients/HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS.md>
- Core parsing source: `core/builders/env/modules/ClientsModuleBuilder.java`
  (`ClientsModule.HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS` field)
- Retry enforcement:
  `core/.../tools/network/NetworkRequestSenderModule.java`
  (`isIdempotentMethod`, `resolveEffectiveMaxAttempts`,
  `isRetryPermittedForMethod`)

## Related variables

- [HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES.md](HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES.md)
- [HTTP_REQUESTS_RETRY_DELAY_MS.md](HTTP_REQUESTS_RETRY_DELAY_MS.md)
- [HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS.md](HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS.md)
- [HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS.md](HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS.md)
- [HTTP_REQUESTS_RETRY_JITTER_MS.md](HTTP_REQUESTS_RETRY_JITTER_MS.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
