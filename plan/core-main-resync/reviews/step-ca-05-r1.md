# Review — step ca-05 (round 1)

- Step id: `ca-05`
- Stage: implementation (AMENDED per user gate OQ-2 = MIRROR-CORE-EXACTLY)
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED**

## Amended goal under review

Per `STATUS.md` line 8 (OQ-2 resolution) and the deviation-log entry (STATUS.md
"Deviation log", 2026-12-17 ca-05 AMENDMENT): the SDK `HttpClientsFallbackHandler`
must mirror core's `NetworkSecretsLoaderModule` fallback block **exactly** — consult
only the `*_FALLBACK_ENABLED` flags under the `clientsModule != null && ARE_SET`
guard with secure defaults; **no** SDK-side `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`
use-site consult. OVERRIDE is enforced by core at build time only
(`TrustEveryOneHttpClientBuilder`). The step was re-scoped to a mirror-audit + test
alignment, so "no production change + 1 test" is judged against that amended goal,
not the original stricter-check schema text in `sections/core-adoption.md` §2.1/§7.

## Evidence inspected (all produced by this reviewer, not reused)

1. **Mirror claim — VERIFIED verbatim.**
   - SDK `infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/tools/network/HttpClientsFallbackHandler.java:51-67`
     vs core `core/src/main/java/io/github/dp3510/core/loaders/remote/secrets/NetworkSecretsLoaderModule.java:22-38`:
     identical comment block, identical secure defaults
     (`custom=true, default=true, trustEveryOne=false`), identical
     `clientsModule != null && clientsModule.ARE_SET` guard, and identical reads of
     `CUSTOM_/DEFAULT_/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` only.
   - Candidate ordering custom → default → trust-every-one and dedup semantics are
     equivalent: SDK inline `!= customHttpClient && != defaultHttpClient` checks
     (`:79,:85`) ≡ core's `isClientQueued` scan over previously-queued slots
     (`:50,:56,:81-92`). SDK-only extras (volatile `workingClient` pinned fast path
     `:33-49`, `failedPinnedClient` skip `:97-98`) are pre-existing SDK behavior,
     unchanged by this step, and outside the mirrored flag block.
   - **No OVERRIDE consult in either use site**: `grep -rn TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE
     infra-plane-integration-sdk/src` → zero hits in `src/main`, one comment-only hit in
     the test (`:285`). Core `src/main` consults OVERRIDE only inside
     `TrustEveryOneHttpClientBuilder.build()` (`:33-35`, SECURITY refusal) — build-time
     gate confirmed. Mirror is exact.

2. **`git diff -M` on the test file** — only ca-04's package-decl/import change plus
   ONE added test method `skipsDisabledTrustEveryOneClient` (~18 lines, `:281-296`).
   No existing assertion touched or weakened. The test correctly exercises the
   missing flag-matrix cell: ARE_SET module with
   `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=false` → trust-all skipped,
   `assertFalse(result.getSuccess())`, exactly 2 invocations (custom, default),
   symmetric with `skipsDisabledCustomClient`/`skipsDisabledDefaultClient`.

3. **Handler file UNCHANGED by ca-05** — `git diff -M` on
   `tools/network/HttpClientsFallbackHandler.java` shows only the ca-03 package-decl
   rename (`tools.clients` → `tools.network`); zero logic edits. `git status
   --porcelain` shows the `RM` rename entry only.

4. **OVERRIDE=false proof embedded in existing tests** — verified independently:
   the test helper `installClientsModule` (`HttpClientsFallbackHandlerTest.java:55-76`)
   uses core's 14-arg `ClientsModule` ctor (`ClientsModule.java:176-224`), which
   delegates through the 21-arg ctor (`:226-286`) terminating with
   `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=false` (`:282`). Yet tests like
   `fallsBackThroughClientsUntilOneSucceeds` (`:94-`) install trust-all fallback
   `=true` and successfully use the trust-all client — proving OVERRIDE is irrelevant
   at the SDK use site, i.e. the mirror semantics hold. No OVERRIDE assertions added,
   correctly.

5. **Tests re-run by reviewer**:
   - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test -Dtest=HttpClientsFallbackHandlerTest`
     → BUILD SUCCESS, **Tests run: 13, Failures: 0, Errors: 0, Skipped: 0** (3.294 s,
     finished 22:06:57).
   - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` → BUILD SUCCESS,
     **Tests run: 79, Failures: 0, Errors: 0, Skipped: 0** (78 + 1 new).

6. **Deviation log entry exists** — STATUS.md "Deviation log" carries the
   2026-12-17 ca-05 AMENDMENT entry recording the OQ-2 descope and its downstream
   consequences for `rp-docs-trust-all`/`rp-docs-core-vars`.

## Findings

None blocking.

## Non-blocking observations

- `sections/core-adoption.md` §2.1 and the §7 ca-05 step schema still describe the
  ORIGINAL stricter use-site OVERRIDE consult (lines 39-75, 312-323). The
  authoritative amendment lives in STATUS.md (OQ-2 resolution + deviation log), and
  the deviation entry explicitly directs downstream docs steps to describe core's
  actual semantics. Recommend the orchestrator annotate §2.1/§7 (or record in STATUS
  that section text is superseded) so a later step does not re-introduce the
  descoped check. Plan-artifact staleness only — no code impact.
- The amended goal's remaining surface is fully addressed: mirror audit (done,
  evidence in verification log), flag-matrix symmetry (all three
  `*_FALLBACK_ENABLED` cells now covered), secure-defaults and non-ARE_SET-module
  cells already covered by pre-existing tests (`appliesSecureDefaultsForNonConfiguredClientsModule`
  etc.). Nothing in the amended goal remains unaddressed.

## Second review pass

Not required — no changes requested.
