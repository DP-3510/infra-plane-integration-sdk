# DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED

## Name

`DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED`

## Type

**Boolean** — `true` or `false` (case-insensitive); core-owned, parsed by
core's `ClientsModuleBuilder`.

## Category

Core clients configuration — **pointer page** (canonical docs in core).

## Default

`true` (per core documentation).

## Purpose

Core-owned flag gating whether the default `HttpClient`
(`ModuleManager.getDefaultHttpClient()`) participates in HTTP fallback
chains — in core's `NetworkSecretsLoaderModule.fetchSecrets` and in the SDK's
`HttpClientsFallbackHandler`.

## SDK relevance

`HttpClientsFallbackHandler.executeWithFallback` reads this flag from the
registered `ClientsModule` only when `clientsModule.ARE_SET`; otherwise the
secure default `true` applies. When `false`, the default client is skipped in
the SDK fallback order custom → default → trust-every-one (opt-in); duplicate
client instances are deduplicated before selection.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/clients/DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED.md>
- Core parsing source: `core/builders/env/modules/ClientsModuleBuilder.java`
- SDK consumer:
  [../../../../api/components/HttpClientsFallbackHandler.md](../../../../api/components/HttpClientsFallbackHandler.md)

## Related variables

- [CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md](CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md)
- [TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md](TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
