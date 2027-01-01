# Review — step `rp-changelog` (stage: docs), round r1

- Date: 2026-12-18
- Verdict: **CHANGES_REQUESTED**

## Evidence inspected (produced by reviewer, not reused)

1. **`git diff CHANGELOG.md`** — read every new entry (2 bullets under
   `[2.0.0-beta-01-SNAPSHOT] - Unreleased` → Added, 7 bullets under Changed).
2. **Package names** — `git status` RM entries confirm
   `tools/clients/HttpClientsFallbackHandler.java` → `tools/network/` and
   `tools/infra_plane/*` → `tools/adapters/infra_plane/*` (old `.main` level
   dropped). Entry wording accurate.
3. **Flag names verbatim** — `HttpClientsFallbackHandler.java:66` consults
   `clientsModule.TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` only (with the
   `clientsModule != null && clientsModule.ARE_SET` guard at :61-67); the other
   three flags (`BUILD_TRUST_EVERY_ONE_HTTP_CLIENT`,
   `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`,
   `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`) are core-side — consistent with
   the ca-05 OQ-2 mirror-core semantics and the pointer pages landed by
   `rp-docs-core-vars`.
4. **Core SHA claim** — `git -C /home/main/Projects/Repositories/own/sdks/core
   rev-parse origin/main` → `e9de3c89032ea2e286821b2334ebcae4a8d8d978`
   (reviewer-run). Matches the entry's `e9de3c8` claim; ca-10 r1 review
   independently proved dev tree ≡ origin/main.
5. **Test count** — `grep -rn "@Test" src/test/java | wc -l` → **93**
   (reviewer-run); matches "93 tests in total". The 4 newly covered classes
   named in the entry exist as new test files:
   `commands/main/L1HelpCommandTest.java`,
   `commands/modules_secrets_management/LoadInfrastructureSecretsCommandTest.java`,
   `modules/EndPointModuleTest.java`, `modules/InfrastructureModuleTest.java`.
   "13 test classes moved" matches the 13 `RM` test-file entries in `git status`.
6. **CI pin count** — `grep -c "uses:" .github/workflows/ci.yml` → **10**;
   `grep "uses:" | grep -v "@[0-9a-f]\{40\}"` → empty (all pinned). Entry
   accurate.
7. **Enforcer range** — `git diff infra-plane-integration-sdk/pom.xml` shows
   `[21,22)` → `[21,)`. Accurate.
8. **POST/PUT retry claim** — `AnyDataRequestsBuilder.java`:
   `buildJsonPostRequest` at :46,69,92,115,138,161,230,253 (8 methods);
   `buildJsonPutRequest` only at :184,207 (`replaceById`/`replaceManyById`);
   `place`/`placeMany` confirmed POST-built (:138,:161 via `buildJsonPostRequest`).
   `OwnedEntitesRequestsBuilder` GET :44,67,88,111 / PUT :134,158;
   `AdditionlRequestsBuilder` GET. Core `isIdempotentMethod` treats PUT as
   idempotent (verified in ca-06 r1 review, core
   `NetworkRequestSenderModule.java:319-331`).
9. **Gates (reviewer-run)** — `bash tools/docs/check-docs.sh` → **exit 0**
   ("docs checks: OK", markdownlint 0 issues/133 files, links/mermaid/freshness
   OK); `git diff --check` → clean (exit 0).
10. **Style** — entries are bullet fragments matching existing convention,
    capitalized, ending with periods; grouped sensibly under existing
    Added/Changed sections.

## Findings (ordered by severity)

### Blocking

1. **Retry-collapse scope misstated — narrows POST surface to
   `place`/`placeMany` "writes".** The Changed entry reads:

   > "Non-idempotent SDK calls — the POST-built `place`/`placeMany` writes —
   > now run as a single attempt under core's retry/idempotency gate; PUT, GET
   > and DELETE keep full retry."

   Landed reality (verified above, and recorded as ca-06's "Audit refinement vs
   plan shorthand" in `STATUS.md` ~:695-703): **all 8 non-`replace*`
   `AnyDataRequestsBuilder` methods build POST** — `checkExistanceById`,
   `checkExistanceManyById`, `fetchById`, `fetchManyById`, `place`,
   `placeMany`, `removeById`, `removeManyById` — so every one of them collapses
   to `maxAttempts=1`, including read-shaped POST queries. ca-06's explicit docs
   handoff for this step (`STATUS.md` ~:713-716) instructs: describe the
   collapse as applying to SDK calls built as **POST** (the
   `AnyDataRequestsBuilder` surface incl. `place`/`placeMany` **and the POST
   read/remove calls**), "not 'POST writes' only". The current wording both
   omits 6 of the 8 affected methods and mislabels read calls as "writes".
   Suggested fix (implementer wording): e.g. "Non-idempotent SDK calls — every
   request the builders emit as POST (all `AnyDataRequestsBuilder` methods
   except the PUT-built `replace*` pair, incl. `place`/`placeMany` and the
   POST-shaped fetch/checkExistance/remove calls) — now run as a single
   attempt under core's retry/idempotency gate; PUT, GET and DELETE keep full
   retry."

   The POST-only constraint itself IS honored (PUT explicitly keeps retry; no
   "POST/PUT" claim) — the defect is scope accuracy, not the PUT correction.

### Non-blocking observations

- "PUT, GET and DELETE keep full retry" is accurate per core
  `isIdempotentMethod`; the SDK emits no DELETE-built requests, but the
  statement is about method semantics and is harmless.
- Everything else in both sections verified accurate against landed state.

## Acceptance criteria check (PLAN.md `rp-changelog`)

- [x] Entries are short capitalized sentences ending with periods, matching
      existing style — PASS.
- [x] `bash tools/docs/check-docs.sh` exits 0 — PASS (reviewer-run, exit 0).
- [ ] Entries describe landed reality per `depends_on` rationale and the
      ca-06 docs handoff — **FAIL** on the retry-collapse bullet (finding 1).
      All other entries pass.

## Another review pass

Yes — one focused re-review of the corrected bullet (r2) after the implementer
fixes finding 1. No other re-verification needed; all other claims already
verified.
