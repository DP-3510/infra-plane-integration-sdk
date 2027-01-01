# Critique — critic-completeness-r3

- Lens: **COMPLETENESS AGAINST THE TASK** (focused re-check of the two round-2 residual findings only)
- Reviewed plan: `plan/core-main-parity/` (PLAN.md + `sections/{core-adoption,repo-parity,step-decomposition}.md` + `research/*`), last-updated 2026-12-17 (critic round-2 reconciliation), STATUS `IN_REVIEW`.
- User task under review: "read latest changes of core on main branch, update sdk code impl to use all core latest features, organize entire sdk repo as same as core in sense of tests/docs/etc, changes on dev via split commits and push."
- Prior verdict: `reviews/critic-completeness-r2.md` = CHANGES (2 low findings: whitespace-commit dispositions; superseded docs step ids in `repo-parity.md` §8).

## Verdict: APPROVE

Both r2 completeness findings are resolved, and the edits introduced no new completeness gap. The plan remains complete against the user's task.

## r2 finding resolution check

### 1. `core-adoption.md` §2.8 whitespace-commit dispositions — RESOLVED

`sections/core-adoption.md:171` now carries an explicit table row:

> `| Whitespace-only fixes (`343ea97` DebuggingModule, `f442752` SslSetterModule — verified via `git show --stat`: formatting-only diffs in core internals) | **INHERIT — no SDK surface** | ... Listed explicitly so the "every commit dispositioned" claim is literally true. |`

Cross-check against `research/core-main-changes.md`: `f442752` appears at line 23 (main hotfixes) and `343ea97` at line 58 (dev wave). Both ids are now present in the §2.8 disposition table (`core-adoption.md:159-171`), so the §2.8 preamble claim "Every commit in `research/core-main-changes.md` §2.2 now has a disposition" (line 157) is now literally true. No scope change introduced — the row is a disposition annotation, not a new step.

### 2. `repo-parity.md` §8 superseded docs step ids — RESOLVED

- The pre-split step blocks `docs-api-operations` and `docs-reference-testing-development` no longer exist as live `### Step` candidates in `repo-parity.md` §8. A full grep of the section's step headers (lines 438-786) shows only canonical ids that exist in `sections/step-decomposition.md` (`repo-root-parity`, `ci-verify-parity`, `docs-tooling`, `ci-docs-vuln-jobs`, `build-quality-profiles`, `build-release-engineering`, `expl-consumer-maven`, `expl-environment-templates`, `expl-downstream-vault`, `expl-sdk-domain`, `docs-evergreen-skeleton`, `docs-guides`, `docs-api-components`, `docs-operations`, `docs-reference-vars`, `docs-testing-development`, `docs-root-polish`).
- The only remaining mentions of the old ids are inside `docs-root-polish`'s own annotation (lines 773-774): "(canonical ids per step-decomposition.md — the pre-split `docs-api-operations` / `docs-reference-testing-development` candidates were superseded by the four split steps)". This is exactly the required-correction annotation class from r2-F2.
- `docs-root-polish` `depends_on` at `repo-parity.md:771-772` = `[docs-guides, docs-api-components, docs-operations, docs-reference-vars, docs-testing-development, expl-consumer-maven, build-release-engineering]` — **identical** to `step-decomposition.md:392`.
- `expl-consumer-maven` `depends_on` at `repo-parity.md:563` = `[ca-07, expl-environment-templates, expl-downstream-vault, expl-sdk-domain]` — **identical** to `step-decomposition.md:360`, including the `ca-07` edge the r2 review flagged as a non-blocking lag. The r2 observation is folded in and resolved.
- The four split docs steps in `repo-parity.md` §8 (lines 680-764) all declare `depends_on: [docs-evergreen-skeleton]` and disjoint `touches` (`docs/api/**`, `docs/operations/**`, `docs/reference/**`, `docs/testing/**`+`docs/development/**`), matching the consolidated machine's W6 wave shape.

## New-gap check (post-edit)

- PLAN.md ordering invariants (PLAN.md:105-107) already name the four split docs steps and the `expl-consumer-maven → docs-guides` chain; consistent with both edited files.
- The `docs-root-polish` acceptance and outputs are unchanged; no step was added, removed, or re-scoped — the revision is purely annotational/dependency-alignment, so the r2-approved 25-step/10-wave structure, stage split, and publication plan are untouched.
- No new completeness gap introduced: the edits are confined to `core-adoption.md` §2.8 (one table row) and `repo-parity.md` §8 (step-candidate id/dependency realignment). Grep confirms no dangling references to the superseded ids as live dependencies anywhere in `sections/` or `PLAN.md`.

## Non-blocking observations

- **Section-vs-machine dependency nuance (pre-existing, not introduced by this revision):** `repo-parity.md` `docs-api-components` (line 686) declares `depends_on: [docs-evergreen-skeleton]` while the canonical machine adds `ca-05` (`step-decomposition.md:300`, rationale: force STATUS.md D1-outcome check before writing fallback docs). The content is already captured — repo-parity's inputs/acceptance (lines 688-691, 697-698) instruct the implementer to check `STATUS.md` for the ca-05 outcome — and `step-decomposition.md` is declared the authoritative consolidated machine, so this is a cosmetic divergence in a secondary candidate block, not a completeness defect. No correction required for this lens.

## Open questions / unverified assumptions

- Same residuals as r1/r2, outside this lens: local-core-`dev` == `origin/main` tree-equality underpins D8/`ca-01` (ecosystem/verification critics' domain); `NVD_API_KEY` presence on the SDK repo remains an open question with a latent-safe plan path (PLAN.md open question 5).

## Recommendation to orchestrator

Completeness lens is satisfied. Both r2 findings are resolved with minimal, correctly-scoped edits; no further completeness critique round is required. Remaining critique lenses (contracts, ecosystem, step-sizing, verification) should proceed on their own schedules; if any of them requests plan edits, a final consolidated re-check of the touched sections is advisable but not mandated by this verdict.
