# Review — step `rp-docs-core-vars` (round 1)

- Step id: `rp-docs-core-vars`
- Stage: docs
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED**

## Evidence inspected

**Artifacts (all read in full):**
- `docs/reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md` (new, 55 lines)
- `docs/reference/configuration/variables/core/HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS.md` (new, 63 lines)
- `docs/reference/configuration/variables/core/HTTP_BODY_READER_POOL_SIZE.md` (new, 50 lines)
- `git diff` of `docs/reference/configuration/variables/README.md` and `docs/reference/configuration/variables/core/README.md` (both modified, in scope)
- `git diff` of `docs/reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md` (sibling `rp-docs-trust-all` change, already APPROVED r1 — confirmed its "Related variables" section still lists only CUSTOM_/DEFAULT_, **no OVERRIDE link added**; CUSTOM_/DEFAULT_ pages show zero diff → unchanged, exemption honored)
- `git status --short` → step touches exactly the 5 schema files (3 `??` new pages, 2 `M` READMEs) plus `plan/` STATUS (gitignored)

**Commands run by reviewer (own evidence, not reused):**
- `markdownlint-cli2` on the 5 touched files → **0 issues in 0 files** (lint=0)
- `check-links.py` on the 5 touched files → **OK (5 files, 0 violations)** (links=0)
- `check-mermaid.mjs` on the 5 touched files → **OK (0 blocks)** (mermaid=0)
- `check-freshness.py` on the 5 touched files → **OK (5 files, 0 issues)** (fresh=0)
- Repo-wide `check-links.py` → exactly **1 broken link**: `docs/guides/getting-started.md:144` → `../../expl/downstream/l2-service-wiring.example.java` (target renamed to `L2ServiceWiringExample.java` by sibling `rp-expl-fqn`; `docs/` outside this step's touches — known orchestrator-disposition item, not this step's defect). Note: earlier sibling evidence listed 3 broken links; `rp-expl-fqn` has since landed its expl-side link fixes, leaving only this one.

**Cross-checks vs core (read-only evidence root):**
- `core/core/src/main/java/io/github/dp3510/core/builders/env/modules/ClientsModuleBuilder.java:140-173` — parses `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` (default false), `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` (default false), `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` (default false, SEC-001 comment "second explicit opt-in ... refuses unless BOTH"), `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS` (default false, "keeps POST-like requests single-attempt"), `HTTP_BODY_READER_POOL_SIZE` (default `ClientsModule.DEFAULT_HTTP_BODY_READER_POOL_SIZE`)
- `core/core/src/main/java/io/github/dp3510/core/modules/ClientsModule.java:21-24` — `DEFAULT_HTTP_BODY_READER_POOL_SIZE = 4`
- `core/core/src/main/java/io/github/dp3510/core/tools/network/NetworkRequestSenderModule.java:100` — `MAX_BODY_READER_POOL_SIZE = 64`; `:1286-1291` — `<=0` → default 4, `>64` → clamped to 64 (builder also `validatePositiveLong` at ClientsModuleBuilder:226, so effective range 1–64 — page claim "default 4, clamped 1–64" accurate)
- `NetworkRequestSenderModule.java:302-331` — `isIdempotentMethod` treats GET/HEAD/OPTIONS/PUT/DELETE/TRACE as idempotent (POST excluded); `isDefinitelyPreSendStage` = DNS_RESOLVE/CONNECT/TLS_HANDSHAKE; `isRetryPermittedForMethod`/`resolveEffectiveMaxAttempts` confirm: non-idempotent + flag false → `maxAttempts=1`, even with opt-in only pre-send stages retry
- Canonical core var pages exist: `core/docs/reference/configuration/variables/clients/{TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE,HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS,HTTP_BODY_READER_POOL_SIZE}.md` — all 3 URLs in the new pages resolve to real files

**SDK request-method verification (independent, not trusting page text):**
- `tools/adapters/infra_plane/request_builders/AnyDataRequestsBuilder.java` — `buildJsonPostRequest` at :46,:69,:92,:115,:138,:161,:230,:253 = checkExistance×2, fetch×2, place×2, **remove×2**; `buildJsonPutRequest` at :184,:207 = replaceById/replaceManyById only. Page claim "whole AnyDataRequestsBuilder non-replace surface incl. read-shaped fetch/checkExistance/remove builds POST" — **exact**
- `OwnedEntitesRequestsBuilder.java` — `buildGetRequest` :44,:67,:88,:111; `buildJsonPutRequest` :134,:158 → GET/PUT only ✓
- `AdditionlRequestsBuilder.java` — single method `approveAccessToEndPoint`, `"GET"` at :56 → GET only; page's "GET/PUT only" union claim accurate ✓
- `BaseRequestsBuilder.java:85-95` — method dispatch POST/PUT/GET only; no DELETE/TRACE emitted by SDK
- Vault path: `InfrastructureSecretsLoader` delegates to core `VaultServerAdapterModule` — all sends still traverse core `NetworkRequestSenderModule`, so "decides retry behavior for every infra-plane and Vault request" holds

## Acceptance criteria check (PLAN.md rp-docs-core-vars)

1. ✅ 3 new pages exist in established pointer format (Name/Type/Category/Default/Purpose/SDK relevance/Canonical documentation/Related variables + `**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17` as last non-empty line on all 3).
2. ✅ Both index READMEs list all 3 new vars (core/README "Trust-all build opt-in" group + retry/body rows; variables/README core-owned table rows) and explicitly name `ROOT_PROTECTION_*`, `DEBUGGING_MODULE_CORE_*`, `FILE_LOGGING_CORE_*` as documented-in-core-only.
3. ✅ Every touched `.md` passes the per-file gate stages (lint/links/mermaid/freshness all exit 0 on the 5 files). Repo-wide `check-docs.sh` exits 1 ONLY on the sibling-caused `getting-started.md:144` broken link — outside touches, recorded known issue.

## Content accuracy spot-checks

- OVERRIDE page: build-time gate semantics correct — `TrustEveryOneHttpClientBuilder` refuses build unless both flags true (core ClientsModuleBuilder:140-147 comment confirms); "handler never reads this OVERRIDE variable" matches ca-05 mirror-core disposition and SDK `HttpClientsFallbackHandler` (approved r1 evidence: zero OVERRIDE refs in SDK src/main).
- RETRY page: POST-only collapse wording is the corrected §1.4/critic-round semantics — PUT keeps retry (idempotent per RFC 9110), GET/DELETE keep retry; the page correctly widens "POST-only" to "all SDK calls built as POST" per the assignment's verified builder facts.
- BODY_READER_POOL_SIZE page: default 4, range 1–64, shared streaming body-reader pool — all verified against core source above.
- Relative link `../../../../api/components/HttpClientsFallbackHandler.md` from `variables/core/` resolves correctly (check-links.py confirms).

## Findings

None blocking.

## Non-blocking observations

1. `HTTP_BODY_READER_POOL_SIZE.md` says "clamped to the range `1`–`64`"; strictly, core falls back to default 4 for `<=0` (NetworkRequestSenderModule:1286-1287) rather than clamping to 1 — but the builder's `validatePositiveLong` rejects `<=0` before it reaches the sender, so the documented range is effectively exact. No change needed.
2. `variables/README.md` retry-row wording "opt-in retry for POST-built SDK calls" is slightly compressed (the flag retries *non-idempotent methods*; POST is what the SDK builds) — accurate in context, acceptable for a table cell.

## Second pass required?

No. All acceptance criteria satisfied with independent evidence.
