# CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED

## Name

`CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED`

## Type

**Boolean** — `true` or `false` (case-insensitive); core-owned, parsed by
core's `ClientsModuleBuilder`.

## Category

Core clients configuration — **pointer page** (canonical docs in core).

## Default

`true` (per core documentation).

## Purpose

Core-owned flag gating whether the custom `HttpClient`
(`ModuleManager.getCustomHttpClient()`) participates in HTTP fallback
chains.

## SDK relevance

`tools.network.HttpClientsFallbackHandler.executeWithFallback` reads this
flag from the registered `ClientsModule` — but **only when
`clientsModule != null && clientsModule.ARE_SET`**. With no module or an
unconfigured one, the SDK applies secure defaults (`custom=true`,
`default=true`, `trustEveryOne=false`) regardless of this variable. When the
flag resolves `false`, the custom client is skipped in the SDK fallback
order custom → default → trust-every-one (opt-in).

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/clients/CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md>
- Core parsing source: `core/builders/env/modules/ClientsModuleBuilder.java`
- SDK consumer:
  [../../../../api/components/HttpClientsFallbackHandler.md](../../../../api/components/HttpClientsFallbackHandler.md)

## Related variables

- [DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED.md](DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED.md)
- [TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md](TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
