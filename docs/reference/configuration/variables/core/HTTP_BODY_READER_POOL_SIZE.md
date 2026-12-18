# HTTP_BODY_READER_POOL_SIZE

## Name

`HTTP_BODY_READER_POOL_SIZE`

## Type

**Long** — positive integer; core-owned, parsed by core's
`ClientsModuleBuilder`.

## Category

Core clients configuration — **pointer page** (canonical docs in core).

## Default

`4` (clamped to the range `1`–`64`).

## Purpose

Bounds the thread pool a `NetworkRequestSenderModule` instance uses to read
streaming HTTP response bodies — the executor is per sender instance, not
globally shared. Requests beyond the pool size queue as pending body-reader
tasks; that queue is separately bounded by core's
`HTTP_BODY_READER_QUEUE_CAPACITY` (default `256`), and a saturated queue
rejects the send with a `WARNING` `ProcessingResult` unless
`HTTP_BODY_READER_WAIT_ENABLED=true` makes it wait up to
`HTTP_BODY_READER_WAIT_MILLIS` for capacity first — see
[../../../../api/components/InfraPlaneAdapter.md](../../../../api/components/InfraPlaneAdapter.md)
for the SDK-side contract.

## SDK relevance

All SDK HTTP sends — infra-plane requests through `InfraPlaneAdapter` and
Vault secret fetches through `InfrastructureSecretsLoader` — run on core's
sender, so this pool bounds concurrent streaming body reads. Because the SDK
constructs a fresh `NetworkRequestSenderModule` per request, each send gets
its own pool instance in practice. It sits in the same category as the
already-documented
`HTTP_RESPONSE_MAX_BODY_BYTES` / `HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES`
body budgets; the SDK exposes no knob of its own.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/clients/HTTP_BODY_READER_POOL_SIZE.md>
- Core parsing source: `core/builders/env/modules/ClientsModuleBuilder.java`
  (`ClientsModule.HTTP_BODY_READER_POOL_SIZE` field)

## Related variables

- `HTTP_BODY_READER_QUEUE_CAPACITY` / `HTTP_BODY_READER_WAIT_ENABLED` /
  `HTTP_BODY_READER_WAIT_MILLIS` — core-owned queue bound and opt-in wait;
  documented in core's clients variable tree (no SDK pointer page).
- [HTTP_RESPONSE_MAX_BODY_BYTES.md](HTTP_RESPONSE_MAX_BODY_BYTES.md)
- [HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES.md](HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
