# Review — step `rp-changelog` (stage: docs), round r2

- Date: 2026-12-18
- Verdict: **APPROVED**
- Scope: focused re-review of the single r1 blocking finding only, per r1
  recommendation. No other re-verification performed.

## Evidence inspected (produced by reviewer)

1. **`git diff CHANGELOG.md`** — the retry-collapse bullet now reads:

   > "Non-idempotent SDK calls — every request the builders emit as POST (all
   > `AnyDataRequestsBuilder` methods except the PUT-built `replace*` pair,
   > including `place`/`placeMany` and the POST-shaped
   > fetch/checkExistance/remove calls) — now run as a single attempt under
   > core's retry/idempotency gate; PUT, GET and DELETE keep full retry.
   > Consumers can opt back in via core's
   > `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS=true`."

   Cross-checked against r1-verified code facts
   (`AnyDataRequestsBuilder.java` `buildJsonPostRequest` at :46,69,92,115,138,
   161,230,253 = 8 methods; `buildJsonPutRequest` only :184,207 =
   `replaceById`/`replaceManyById`; `OwnedEntitesRequestsBuilder` GET/PUT only;
   `AdditionlRequestsBuilder` GET):

   - **Coverage accurate**: "all `AnyDataRequestsBuilder` methods except the
     PUT-built `replace*` pair" = exactly the 8 POST-built methods; the
     parenthetical names `place`/`placeMany` plus fetch/checkExistance/remove —
     matches the ca-06 docs handoff ("the `AnyDataRequestsBuilder` surface incl.
     `place`/`placeMany` and the POST read/remove calls, not 'POST writes'
     only"). Read-shaped POST calls no longer mislabeled as "writes".
   - **Exclusion accurate**: `replace*` pair correctly described as PUT-built.
   - **POST-only constraint honored**: collapse stated for POST-built requests
     only; "PUT, GET and DELETE keep full retry" retained; no "POST/PUT"
     claim anywhere.
   - Only this bullet differs from the r1-reviewed text; all other entries
     unchanged (spot-checked diff hunks — identical to r1 evidence).
2. **Gates (reviewer-run)** — `bash tools/docs/check-docs.sh` → **exit 0**
   ("docs checks: OK", freshness OK); `git diff --check` → clean (exit 0).

## Findings

None. The r1 blocking finding is resolved; style, grouping, and all other
entries were verified accurate in r1 and are unchanged.

## Acceptance criteria check (PLAN.md `rp-changelog`)

- [x] Entries are short capitalized sentences ending with periods, matching
      existing style — PASS.
- [x] `bash tools/docs/check-docs.sh` exits 0 — PASS (reviewer-run, exit 0).
- [x] Entries describe landed reality — PASS (retry-collapse scope now matches
      the 8-method POST surface per ca-06's recorded decision).

## Another review pass

Not required — step approved.
