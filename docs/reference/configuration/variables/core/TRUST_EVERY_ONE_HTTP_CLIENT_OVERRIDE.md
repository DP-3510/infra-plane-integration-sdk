# TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE

## Name

`TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`

## Type

**Boolean** — `true` or `false` (case-insensitive); core-owned, parsed by
core's `ClientsModuleBuilder`.

## Category

Core clients configuration — **pointer page** (canonical docs in core).

## Default

`false` (secure default — the trust-all client build is refused without it).

## Purpose

Second explicit opt-in for the insecure trust-every-one `HttpClient`:
`BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true` alone is not sufficient — core's
`TrustEveryOneHttpClientBuilder` refuses the build in every environment unless
**both** flags are `true`. This is a build-time gate only; nothing in the SDK
or in core's fallback path consults it at request time.

## SDK relevance

This is the build-time half of the trust-all double opt-in that the SDK's
fallback chain relies on: the trust-every-one client the
`HttpClientsFallbackHandler` may select can only exist when core built it with
both `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true` and
`TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true`. SDK handler selection is governed
exclusively by `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` (read under the
`clientsModule != null && ARE_SET` guard with secure default `false`) — the
handler never reads this OVERRIDE variable, mirroring core's use-site
semantics exactly.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/clients/TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md>
- Core parsing source: `core/builders/env/modules/ClientsModuleBuilder.java`
  (`ClientsModule.TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` field)
- SDK consumer:
  [../../../../api/components/HttpClientsFallbackHandler.md](../../../../api/components/HttpClientsFallbackHandler.md)

## Related variables

- [TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md](TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
