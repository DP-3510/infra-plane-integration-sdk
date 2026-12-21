# Critique — critic-completeness-r2

- Lens: **COMPLETENESS AGAINST THE TASK**
- Reviewed plan: `plan/core-main-parity/` (PLAN.md + `sections/{core-adoption,repo-parity,step-decomposition}.md` + `research/*`), last-updated 2026-12-17 (critic round-1 reconciliation), STATUS `IN_REVIEW`.
- User task under review: "read latest changes of core on main branch, update sdk code impl to use all core latest features, organize entire sdk repo as same as core in sense of tests/docs/etc, changes on dev via split commits and push."
- Prior verdict: `reviews/critic-completeness-r1.md` = CHANGES (4 findings).

## Verdict: CHANGES (minor)

All four r1 completeness findings are substantively resolved. Two small residual defects remain — both are one-line plan edits, neither requires restructuring. The plan is otherwise complete against the task.

## r1 finding resolution check

1. **r1-F1 (core dev-wave dispositions) — RESOLVED with a two-commit residue.** `sections/core-adoption.md` §2.8 now carries an explicit disposition table covering every substantive commit in `research/core-main-changes.md` §2.2: async file logging `28e5b42`/`5617723` → INHERIT (core-internal, no SDK surface); the execution/lifecycle/registry hardening cluster (`12ef508`, `1de1c8c`, `366973c`, `3378d64`, `bce099b`, `4f6d387`, `29024b0`, `0f5e592`, `5cfce1b`, `d079cc7`, `dfb5b79`, `d0e8d1e`) → INHERIT; `adbb204` split into ADOPT (§2.2)/INHERIT (§2.5); `LogStatus.CORE`, OOM, secret-redaction, `resetForTests` cluster, interfaces split all dispositioned; the docs/CI/build/test-infra commits deferred to repo-parity. The async-file-logging caveat is even propagated into `docs-operations` outputs (`step-decomposition.md:319`). See finding 1 below for the only residue.
2. **r1-F2 (stale `build-security-scan` id) — RESOLVED.** `repo-parity.md` `ci-docs-vuln-jobs` now declares `depends_on: [ci-verify-parity, docs-tooling, build-quality-profiles]` (line 503); grep for `build-security-scan` returns hits only inside `reviews/` and the `step-decomposition.md` reconciliation note explicitly stating no such id exists (line 12). A *different* stale-id residue exists — see finding 2.
3. **r1-F3 (env-template coverage) — RESOLVED.** `expl/environment/` now ships five templates: `sdk-bootstrap`, `infrastructure-http` (plain-http transport variant on SDK-owned `INFRASTRUCTURE_SERVER_PROTOCOL`), `vault-secrets`, `vault-mtls` (VAULT + `NTW_VAULT_*` + core mTLS vars), `remote-config-report`; `file-logging` deferred with explicit rationale (core-runtime concern, `repo-parity.md` §5 lines 356-364). Verified against `core/expl/environment/` on disk (core ships `basic-bootstrap`, `plain-http`, `file-logging`, `vault-mtls`).
4. **r1-F4 (`ca-01` writes into read-only core root) — RESOLVED.** PLAN.md non-goals now carry the explicit D8 exception (PLAN.md:24), `ca-01` acceptance re-confirms HEAD + clean `git status --short`, and `final-gate` re-checks the research root (step-decomposition.md:416).

## Post-split completeness check (new scope introduced by r1 revisions)

- Docs steps split cleanly: `docs-api-operations` → `docs-api-components` + `docs-operations`; `docs-reference-testing-development` → `docs-reference-vars` + `docs-testing-development`. All four carry `depends_on: [docs-evergreen-skeleton]`, disjoint `touches`, and `docs-root-polish` depends on all four plus `docs-guides`, `expl-consumer-maven`, `build-release-engineering` (step-decomposition.md:390). Wave map W5–W9 is consistent: 25 steps total, stage split 8 impl / 5 tests / 5 expl / 7 docs — matches PLAN.md §Cost scale.
- `docs-api-components` correctly inherits the §2.5 `ClientsModule`-precondition advisory (step-decomposition.md:300,304); `docs-operations` inherits the async-file-logging caveat (line 319); `docs-reference-vars` covers the new core env vars as pointer pages (line 334). No orphaned handoffs from `core-adoption.md` §2.5/§6 open-question 4 — ownership is confirmed by `docs-api-components`/`docs-guides` inputs.
- Publication plan unchanged and correct: split logical commits on `dev`, single push after `final-gate`, explicit no-`main`/no-PR non-goals — satisfies the dev-first repo rule and the user's "changes on dev via split commits and push" requirement.

## Findings (by severity)

### 1. Low — Two core commits still lack an explicit disposition; §2.8's "every commit" claim is literally false

**Location**: `sections/core-adoption.md` §2.8 preamble ("Every commit in `research/core-main-changes.md` §2.2 now has a disposition", line 157) and disposition table (lines 159-170).

**Evidence**: cross-checking the §2.2 commit list against the §2.8 table, two commits appear in neither the table nor any §2.x decision:

- `343ea97` "Fixed trailing whitespace in DebuggingModule." (dev wave, listed at `research/core-main-changes.md:58`)
- `f442752` "Fixed trailing whitespace in SslSetterModule." (main hotfix, listed at `research/core-main-changes.md:23`)

Both verified via `git show --stat` in the authorized core root: whitespace-only edits, zero SDK surface. They are almost certainly covered in spirit by the deferred row's "core-only" catch-all, but the table's exhaustive claim and the r1 requirement ("explicit dispositions for all core dev-wave changes") argue for naming them.

**Required correction**: append `343ea97` and `f442752` (or a grouped "whitespace-only commits `343ea97`, `f442752` → INHERIT, no SDK surface") entry to the §2.8 table — one line, no scope change.

### 2. Low — `repo-parity.md` §8 retains superseded unsplit docs step ids

**Location**: `sections/repo-parity.md` lines 674-738 (`docs-api-operations`, `docs-reference-testing-development` step candidates) and line 725 (`docs-root-polish` `depends_on: [docs-guides, docs-api-operations, docs-reference-testing-development, ...]`).

**Evidence**: the consolidated machine (`step-decomposition.md`) split these into four steps and updated `docs-root-polish`'s `depends_on` accordingly (line 390). `repo-parity.md` §8 still presents the pre-split ids as live candidates with `docs-root-polish` depending on ids that do not exist in the authoritative machine — the same stale-id defect class as r1-F2, now in the docs-step domain introduced by the r1 revision. The step-decomposition reconciliation note (line 10) records the split, so the machine is unambiguous, but a fresh implementer reading only `repo-parity.md` §8 would see an inconsistent dependency graph.

**Required correction**: annotate the two superseded step blocks in `repo-parity.md` §8 (e.g., "SUPERSEDED by consolidated machine: split into `docs-api-components`+`docs-operations` / `docs-reference-vars`+`docs-testing-development`") and update `docs-root-polish`'s `depends_on` there to the four new ids — mirroring how the file already handles the `ci-verify-parity` split option (lines 471-473).

## Non-blocking observations

- `repo-parity.md` §8 `expl-consumer-maven` (line 560) `depends_on` omits `ca-07`, which the consolidated machine correctly adds (step-decomposition.md:358). Same source-section lag class as finding 2 but lower impact (the machine is authoritative and the omission is conservative — fewer deps, not wrong ones). Fold into the finding-2 correction sweep.
- D1 (HTTP fallback flag-gating) remains the only behavior-changing approval gate; correctly marked `[NEEDS-APPROVAL]` with a defined descope path. Not a completeness defect.

## Open questions / unverified assumptions

- The orchestrator's tree-equality claim (local core `dev` == `origin/main` `1121ceb`) still underpins D8/`ca-01`; acceptance partially re-verifies (HEAD + clean status, not tree diff). Same residual as r1-F4 — ecosystem/verification critics' domain, not blocking here.
- Whether `NVD_API_KEY` exists on the SDK repo remains unverified (PLAN.md open question 5); the plan correctly makes the OWASP lane latent-safe.

## Recommendation to orchestrator

Planner micro-revision: apply findings 1–2 (both are single-line/annotation edits; no step restructuring, no scope change). After that, completeness against the task is satisfied — a focused re-check of the two edits suffices; no further full critique round required unless the edits unexpectedly expand scope.
