# Review — step `ca-06` (stage: tests), round r1

- Date: 2026-12-17
- Verdict: **APPROVED**

## Evidence inspected

1. **Test diff** — `git diff` on
   `infra-plane-integration-sdk/src/test/java/.../request_builders/RequestsBuilderContractTest.java`:
   only additions are `placeUsesPostAsServerExpects` (line ~80) and
   `placeManyUsesPostAsServerExpects` (line ~99), each asserting
   `requestResult.getData().method()` equals `"POST"`. Remaining diff lines are the
   package/FQN move fallout from `ca-04` (package decl + import cleanup), not this
   step's weakening. Pre-existing PUT pins
   `replaceManyByIdUsesPutAsServerExpects` / `replaceByIdUsesPutAsServerExpects`
   retained untouched. No assertions removed or weakened.
2. **Sender construction audit (own grep)** —
   `grep -rn "new NetworkRequestSenderModule" infra-plane-integration-sdk/src/main`
   → exactly ONE hit: `tools/adapters/infra_plane/InfraPlaneAdapter.java:140`
   (`new NetworkRequestSenderModule(client).trySend(...)` inside
   `clientsFallbackHandler.executeWithFallback`). Matches acceptance.
3. **Wider POST-surface claim (own read)** —
   `AnyDataRequestsBuilder.java`: `buildJsonPostRequest` at lines 46, 69, 92, 115,
   138, 161, 230, 253 (checkExistance*, fetch*, place*, remove* — 8 methods);
   `buildJsonPutRequest` only at 184, 207 (`replaceById`/`replaceManyById`).
   `BaseRequestsBuilder.java:132` maps `buildJsonPostRequest` → `"POST"`,
   `:147` → `"PUT"`, `:117` → `"GET"`. `OwnedEntitesRequestsBuilder` GET at
   44/67/88/111, PUT at 134/158; `AdditionlRequestsBuilder` GET at ~53-56.
   The implementer's refinement — ALL non-`replace*` `AnyDataRequestsBuilder`
   methods build POST, wider than the plan's `place`/`placeMany` shorthand — is
   **accurate** and was properly recorded in `STATUS.md` as "Audit refinement vs
   plan shorthand" plus a docs handoff correcting the wording for
   `rp-docs-core-vars`/`rp-changelog`.
4. **Core side (read-only evidence root)** —
   `core/core/src/main/java/io/github/dp3510/core/tools/network/NetworkRequestSenderModule.java`:
   `isIdempotentMethod` (:319-331) lists GET/HEAD/OPTIONS/**PUT**/DELETE/TRACE as
   idempotent; `resolveEffectiveMaxAttempts` (:372-388) returns `maxAttempts`
   for idempotent methods or env opt-in, else `1`; `isRetryPermittedForMethod`
   (:349-366) restricts opted-in non-idempotent retries to pre-send stages.
   PUT-idempotent / POST-only-collapse claims confirmed.
5. **STATUS.md decision record** — ca-06 entry (~lines 205-255) records: single
   construction site, explicit-client ctor retained (fallback chain requires
   it), retry inheritance via `ClientsModule` env (`resolveRetryPolicy`
   :229-245, body caps :185-223), POST-only `maxAttempts=1` collapse with the
   wider-surface refinement, Vault GET path keeps full retry, consumers opt in
   via `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`, and the docs handoff.
   All four acceptance-record items present.
6. **Test run (own evidence)** — reviewer ran
   `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` → **BUILD SUCCESS**,
   `Tests run: 93, Failures: 0, Errors: 0, Skipped: 0` (finished
   2026-12-17T22:09:56+01:00). `RequestsBuilderContractTest` report: 13 tests,
   0 failures — includes the 2 new POST pins. (Implementer's "81" was the suite
   count at ca-06 execution time; later same-wave steps added tests — current
   on-disk surefire reports and my run both show 93 green.)

## Acceptance criteria check (PLAN.md ca-06 + core-adoption.md §ca-06)

- [x] Exactly one direct `new NetworkRequestSenderModule` in `src/main`
      (`InfraPlaneAdapter.java:140`); Vault path delegates to core
      `VaultServerAdapterModule.fetchSecrets` — verified.
- [x] `request.method()` assertions pin POST for `place`/`placeMany` and PUT for
      `replace*` — new tests added; PUT pins already existed and were cited.
- [x] `mvn test` exits 0 — independently re-run green (93 tests).
- [x] `STATUS.md` records ctor retention, POST-only single-attempt collapse,
      PUT/GET full retry, and the `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`
      opt-in — all present, with the accurate wider-surface refinement.

## Findings

None blocking.

## Non-blocking observations

- The plan's acceptance shorthand said "only SDK POST calls (`place`/`placeMany`)";
  reality is wider (all non-`replace*` `AnyDataRequestsBuilder` methods emit
  POST, including read-shaped `fetch*`/`checkExistance*` and `remove*`). The
  implementer recorded this correctly rather than silently matching the
  shorthand — good audit behavior. Downstream docs steps
  (`rp-docs-core-vars`, `rp-changelog`) must use the wider wording; the STATUS
  handoff already says so, and `PLAN.md:478,554` were already amended to
  "POST-only" phrasing consistent with this.
- Test count in the implementer note (81) predates later same-wave additions;
  current suite is 93 — not a discrepancy, just timing.

## Re-review required?

No — no changes requested.
