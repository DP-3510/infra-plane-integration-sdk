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

Bounds the shared thread pool core's `NetworkRequestSenderModule` uses to
read streaming HTTP response bodies. Requests beyond the pool size queue
until a reader thread frees up; the per-request stall timeout still applies
while queued.

## SDK relevance

All SDK HTTP sends — infra-plane requests through `InfraPlaneAdapter` and
Vault secret fetches through `InfrastructureSecretsLoader` — run on core's
sender, so this pool bounds concurrent streaming body reads across SDK
traffic. It sits in the same category as the already-documented
`HTTP_RESPONSE_MAX_BODY_BYTES` / `HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES`
body budgets; the SDK exposes no knob of its own.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/clients/HTTP_BODY_READER_POOL_SIZE.md>
- Core parsing source: `core/builders/env/modules/ClientsModuleBuilder.java`
  (`ClientsModule.HTTP_BODY_READER_POOL_SIZE` field)

## Related variables

- [HTTP_RESPONSE_MAX_BODY_BYTES.md](HTTP_RESPONSE_MAX_BODY_BYTES.md)
- [HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES.md](HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
