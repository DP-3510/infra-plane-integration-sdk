# TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED

## Name

`TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED`

## Type

**Boolean** — `true` or `false` (case-insensitive); core-owned, parsed by
core's `ClientsModuleBuilder`.

## Category

Core clients configuration — **pointer page** (canonical docs in core).

## Default

`false` — secure default; the insecure trust-every-one client is opt-in only.

## Purpose

Core-owned flag gating whether the trust-every-one `HttpClient`
(`ModuleManager.getTrustEveryOneHttpClient()`) may participate in HTTP
fallback chains. Core excludes it by default; the SDK mirrors that policy.

## SDK relevance

`HttpClientsFallbackHandler.executeWithFallback` reads this flag from the
registered `ClientsModule` only when `clientsModule.ARE_SET`; with no module
or an unconfigured one the secure default `false` applies and the
trust-every-one client is never selected. When the flag is `true` **and** the
client exists, it is tried last in the fallback order; a successful request
through it emits a `LogStatus.SECURITY` notice ("insecure
TRUST_EVERY_ONE_HTTP_CLIENT fallback").

The client itself is gated upstream by core's build-time double opt-in:
`TrustEveryOneHttpClientBuilder` refuses the build unless both
`BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true` and
`TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true` are set, in every environment.
Without that pair `ModuleManager.getTrustEveryOneHttpClient()` returns
`null`, so this flag alone cannot make the insecure client reachable — the
effective chain is OVERRIDE + BUILD (client exists) → FALLBACK_ENABLED
(handler may select it). The handler does not consult OVERRIDE at the use
site.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/clients/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md>
- Core parsing source: `core/builders/env/modules/ClientsModuleBuilder.java`
- SDK consumer:
  [../../../../api/components/HttpClientsFallbackHandler.md](../../../../api/components/HttpClientsFallbackHandler.md)

## Related variables

- [CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md](CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md)
- [DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED.md](DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
