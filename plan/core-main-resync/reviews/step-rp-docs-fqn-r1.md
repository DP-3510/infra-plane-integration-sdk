# Review — step `rp-docs-fqn` (round 1)

- Step: `rp-docs-fqn` — stage `docs` — initiative `core-main-resync`
- Date: 2026-12-17
- Verdict: **CHANGES_REQUESTED**

## Evidence inspected (produced by reviewer, not reused)

- `git status --short` / `git diff --check` — clean.
- Repo-wide gate (exact PLAN.md acceptance form):
  `grep -rn "tools\.clients\|tools\.infra_plane" . --include='*.md' --include='*.java' | grep -v -e "docs/2.0.0/" -e "plan/" -e "target/" -e "CHANGELOG.md" -e "docs/MIGRATION_MAP.md"` → **prints nothing** (verified myself).
- Extended sweep beyond the literal gate:
  - `grep -rn "tools/clients\|tools/infra_plane" . --include='*.md' --include='*.java'` (slash form) → **5 stale hits** (see F1).
  - `grep -rn "infra_plane\.main\|adapters\.infra_plane\.main"` → **4 hits, 2 stale** (see F2).
  - `grep -rn "l2-service-wiring"` → zero hits outside exemptions (rename fallout fully fixed).
- `bash tools/docs/check-docs.sh` → **exit 0** ("docs checks: OK"; markdownlint 0 issues/133 files; links OK with 1 pre-existing frozen `docs/2.0.0/` KNOWN-VIOLATION excluded).
- Actual package tree verified: `tools/network/HttpClientsFallbackHandler.java`; `tools/adapters/infra_plane/{InfraPlaneAdapter.java, recovery/DocumentsRecover.java, request_builders/{Base,AnyData,OwnedEntites,Additionl}RequestsBuilder.java, RequestBodyValidator.java}`; `tools/response_handlers/ResponseHandler.java` unchanged. The `tools.infra_plane.main` level was indeed dropped.
- `docs/MIGRATION_MAP.md` diff — old→new table and affected-class list match the real tree exactly; old FQNs named verbatim (correct exemption class per round-3 ruling).
- `docs/testing/guarantees-registry.md` diff — FQN column re-pointed correctly (`tools.network.*`, `tools.adapters.infra_plane.*`); OVERRIDE row verified against core evidence root `/home/main/Projects/Repositories/own/sdks/core`: `core/src/main/java/io/github/dp3510/core/builders/clients/TrustEveryOneHttpClientBuilder.java` refuses build unless BOTH `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` and `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` are true; SDK `HttpClientsFallbackHandler.java:66,110` consults only `*_FALLBACK_ENABLED` under the `ARE_SET` guard — row wording accurate, `documented-limitation` status defensible. Test counts verified: `grep -c "@Test"` over `src/test` = **93**; `resetForTests` in exactly **12** test files — both claims correct.
- `STYLE_GUIDE.md:237` → `tools.network.HttpClientsFallbackHandler` ✓.
- `docs/guides/getting-started.md:144` + `docs/architecture/README.md:25` → `L2ServiceWiringExample.java` ✓ (rename fallout closed).
- `**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17` present on every touched `docs/**` page (checked all 22 modified docs files).
- `docs/testing/README.md` deviation (suite-layout rewrite inside `docs/**`) — acceptable in principle; content has an error, see F3.

## Findings

### Blocking

1. **Stale slash-form package paths survive the sweep** — the acceptance gate only matches dotted FQNs (`tools\.infra_plane`), so path-form references were missed:
   - `docs/reference/configuration/variables/secrets/APP_AUTH_CLEAR_KEY.md:55` — `tools/infra_plane/request_builders/BaseRequestsBuilder.java:51-59` → should be `tools/adapters/infra_plane/request_builders/BaseRequestsBuilder.java`.
   - `docs/reference/configuration/variables/secrets/APP_AUTH_CLEAR_KEY.md:56` — `tools/infra_plane/main/InfraPlaneAdapter.java:108-109` → should be `tools/adapters/infra_plane/InfraPlaneAdapter.java` (verify line numbers still hold post-move).
   - `docs/reference/configuration/variables/secrets/APP_ACCESS_TOKEN.md:56` — same stale `tools/infra_plane/main/InfraPlaneAdapter.java` path.
   These pages are inside the step's repo-wide gate domain even though not named in `touches`; the step goal ("every non-frozen doc reference matches the post-ca-03/ca-04 package tree") is violated. Recommend also extending the verification grep to the slash form (`tools/infra_plane|tools/clients`) so the class of miss cannot recur.

2. **Wrong dotted FQN introduced by the sweep** — `tools.adapters.infra_plane.main.InfraPlaneAdapter` retains the dropped `.main` level:
   - `docs/api/README.md:30`
   - `docs/api/components/README.md:37`
   Correct form: `tools.adapters.infra_plane.InfraPlaneAdapter` (verified against the real package `io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane`). This is a newly-written incorrect reference, not a leftover.

3. **`docs/testing/README.md` suite-layout count is wrong** — states "sixteen `*Test` classes plus one shared helper … seventeen files total". Actual: **17 `*Test` classes + `FailingPutSecretStore` = 18 files** (verified by `find`/`grep -c @Test`; every `*Test.java` has ≥1 `@Test`). The previous text said 13+1=14; ca-08 added 4 tests → 17+1=18. One-line factual fix; the guarantees-registry's "93 tests / 12 mutating classes" claims are correct and unaffected.

### Non-blocking observations

- The implementer's MIGRATION_MAP exemption deviation is consistent with the round-3 orchestrator ruling (migration record must name old FQNs verbatim) — ratified, no action.
- `docs/api/components/HttpClientsFallbackHandler.md` correctly untouched by this step (owned by `rp-docs-trust-all`); gate confirms it carries no old FQN.
- `docs/reference/configuration/variables/secrets/*` pages carry `**Last verified:**` footers already; bumping them when fixing F1 keeps freshness accurate.

## Re-review

A second pass **is required** after fixes — F1/F2 are acceptance-gate-adjacent correctness defects in the step's core deliverable, and F3 is a factual error in an edited file. All fixes are mechanical (3 files + 1 count line); re-review should be quick: re-run the extended greps (dotted AND slash forms), confirm the two README FQNs, recount the test tree, re-run `check-docs.sh`.
