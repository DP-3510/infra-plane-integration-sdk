# Critic review — VERIFICATION AND PUBLICATION REALISM (round 2)

- Initiative: `core-main-parity`
- Reviewed plan version: `PLAN.md` + `sections/{core-adoption,repo-parity,step-decomposition}.md` + `STATUS.md` as of 2026-12-17 (STATUS: IN_REVIEW; "critic round 1 addressed; critic round 2 pending")
- Lens: verification-command exactness/discovery, gate sufficiency, publication realism (split commits, `origin/dev` push, no `main` promotion)
- Prior verdict: `reviews/critic-verification-r1.md` — CHANGES (1 blocking, 3 moderate, 2 minor)
- Verdict: **APPROVE**

## Resolution check against r1 findings

### R1-F1 (BLOCKING) — OWASP lane core SNAPSHOT prelude: RESOLVED

The revised plan now carries the prelude in all three places it must appear:

- `PLAN.md` §Proposed structure CI bullet (line 66): "the OWASP lane MUST repeat the core checkout + `clean install -DskipTests` prelude because core `2.0.0-beta-01-SNAPSHOT` is unpublished and `dependency-check-maven` cannot resolve it otherwise."
- `sections/repo-parity.md` §2 (lines 131-140): full SDK-specific deviation block specifying checkout `DP-3510/core` into `core-repo/`, `mvn -B -ntp -f core-repo/core/pom.xml clean install -DskipTests`, gated by `steps.nvd-key.outputs.available == 'true' && (github.event_name == 'schedule' || github.event_name == 'workflow_dispatch')` alongside `setup-java`.
- `sections/step-decomposition.md` step `ci-docs-vuln-jobs` (lines 267, 272, 275): title, outputs, and acceptance all name the prelude and the exact gate condition, with the unpublished-SNAPSHOT rationale.

I re-verified the gate condition against `core/.github/workflows/ci.yml:137-149`: core's `setup-java` step in the `vulnerability-scan` job carries exactly `if: steps.nvd-key.outputs.available == 'true' && (github.event_name == 'schedule' || github.event_name == 'workflow_dispatch')`, so "alongside the existing setup-java step that carries that `if:`" is accurate. The SDK prelude needs a second `actions/checkout` of `DP-3510/core` into `core-repo/` (the job's first checkout is the SDK repo itself, needed ungated for Trivy) — the plan states this explicitly. The step's `depends_on: [ci-verify-parity, docs-tooling, build-quality-profiles]` correctly orders it after the `-Psecurity-scan` profile and docs job exist. `NVD_API_KEY` absence is now recorded as open question 5 (PLAN.md line 182) with the correct note that the prelude fix is required regardless.

### R1-F2 (MODERATE) — Non-compiling intermediate commits: RESOLVED

`PLAN.md` §Publication plan was rewritten (lines 150-158):

- Item 1 now mandates the `interfaces.*` import migration as **ONE commit covering BOTH `src/main` and `src/test`**, explicitly "recorded decision, not a deviation" — matches the mutual-dependency analysis.
- Item 4 bundles pom profiles + `tools/docs` + `.markdownlint-cli2.jsonc` + CI docs/vuln jobs into one commit "so no commit references tooling/profiles that do not yet exist" — the atomicity concern is stated.
- The vague item 7 ("test:/tests — …where separable") is eliminated; test-tier notes are folded into commits 2/4 explicitly.
- The preamble (line 150) states the realistic invariant: "no commit may knowingly break compilation of the tree at that point" while acknowledging single-push means intermediate commits never run CI (D3). This is honest and correct — I verified the SDK `ci.yml` currently triggers on `[main]` only and the plan's D3 reasoning (final tree contains the migration before CI first runs on `dev`) is sound.

Commit-order realism re-checked after the docs-step split: commits 5 (evergreen docs) and 6 (`expl/`) land after commit 4 which introduces the `docs` CI job and the lint gate — every `.md` in commits 5/6 is gate-covered at push time, and expl `.md` files written earlier in working-tree order are covered retroactively by the `docs-tooling` whole-tree acceptance. No ordering violation.

### R1-F3 (MODERATE) — Markdown-lint blast radius: RESOLVED

- `PLAN.md` §Conventions line 51 adds the repo-wide lint-clean convention explicitly (root files, `expl/**`, `docs/**`; proactive lint-clean before the gate exists; frozen-docs override fallback).
- `sections/step-decomposition.md` cross-cutting conventions (line 16) repeat it for every step.
- Acceptance notes added where r1 required: `repo-root-parity` (line 153), `expl-environment-templates` (line 199), `expl-downstream-vault` (line 215), `expl-sdk-domain` (line 261), `expl-consumer-maven` (line 366); `docs-tooling` acceptance (line 230) re-verifies the whole tree including pre-existing `.md`.
- `sections/repo-parity.md` §4 (lines 282-294) carries the full blast-radius analysis matching `list-md-files.sh` behavior (verified: `git ls-files '*.md'` + `--others --exclude-standard`, lines 12-13 of the script).

### R1-F4 (MODERATE) — Frozen `docs/2.0.0/` lint fallback: RESOLVED

`sections/repo-parity.md` §4 (lines 273-280) now has an explicit "Frozen-tree fallback (explicit, not assumed)" procedure: run the gate once, resolve pre-existing violations via justified commented SDK-scoped `.markdownlint-cli2.jsonc` overrides, never edit frozen content; recommends a one-shot sizing run during planning. Mirrored in `docs-tooling` acceptance (step-decomposition line 229) and cross-cutting convention line 17.

### R1-F5 (MINOR) — Stale ca-01 instructions: RESOLVED

`sections/core-adoption.md` ca-01 step now carries "Rationale (PLAN.md D8, supersedes this section's earlier temp-clone default)" (line 226), inputs cite D8 and the consolidated step, §5 verification commands use the in-place path `mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests` (line 329), and open question 3 is marked RESOLVED (line 378). The temp clone is retained only as an explicitly-gated fallback (risk note, line 367).

### R1-F6 (MINOR) — Verification nits: RESOLVED

- `git diff --check` untracked-file gap now stated in PLAN.md line 143 and `final-gate` acceptance (line 415), with reliance on CI's `git diff --check "$base_sha...HEAD"` acknowledged.
- `tools/docs` file count corrected to 9 tracked files incl. `README.md` (step-decomposition line 225; I verified `git ls-files tools/docs/` in core = 9).
- `expl/consumer-maven` CI-non-coverage note added (PLAN.md line 142; step line 367).

## Re-verified commands and gates (no regressions introduced)

- All Maven commands retain the exact `-f` form; no root aggregator exists (verified: SDK root has no `pom.xml`; `infra-plane-integration-sdk/pom.xml` is the project). Core install path `core/core/pom.xml` correct.
- Neither pom declares `<repositories>`/`distributionManagement` (verified by grep — empty output), confirming the unpublished-SNAPSHOT premise behind the OWASP prelude.
- Docs gate commands `npm ci --prefix tools/docs` + `bash tools/docs/check-docs.sh` match `core/.github/workflows/ci.yml:84,90` verbatim; Node 22 setup matches line 78.
- Core CI whitespace gate (`fetch-depth: 0`, `git diff --check` + base-SHA diff, lines 27-46) and `[main, dev]`-equivalent trigger intent, `permissions: contents: read` (line 14), cron `'0 5 * * 1'` (line 11) all match what the plan ports.
- SDK `ci.yml` verify-job core prelude path `core-repo/core/pom.xml` confirmed at `.github/workflows/ci.yml:20-33`.
- Publication plan: work branch `dev`, single push to `origin/dev`, no `main` promotion, green-`dev`-CI precondition — all consistent with repo AGENTS.md rules and the global git-workflow rule.

## Findings

No blocking or moderate findings. Two informational notes (non-blocking, no correction required):

1. **INFO** — `expl-sdk-domain` shares wave W4 with `docs-tooling`; its `.md` outputs cannot be gate-verified by `docs-tooling`'s acceptance if truly concurrent. The cross-cutting lint-clean convention (proactive house style + `docs-tooling` whole-tree re-verification) covers this; ordering is acceptable as designed.
2. **INFO** — Publication commit 4 intentionally bundles three concerns (pom profiles, `tools/docs`, CI jobs) to preserve atomicity; this deviates from strict one-concern-per-commit but is explicitly justified in the plan and matches the "earlier commits provide what later ones use" rule.

## Open questions / unverified assumptions

- `NVD_API_KEY` presence on the SDK repo remains unverified (carried as PLAN.md open question 5) — latent vs. active risk only; the prelude fix is required either way and is now planned.
- Local Node 22/python3/Chrome toolchain for the docs gate assumed present; unchanged from r1.
- In-place core build writing `target/` into the authorized read-only root is accepted per D8 with a `git status --short` cleanliness gate — reasonable, and the temp-clone fallback is preserved.

## Round recommendation

No further critique round required for this lens. All r1 verification/publication findings are resolved with exact commands and gates verified against the repositories. The plan is sound for approval from the verification-and-publication-realism perspective; other lenses' verdicts remain the orchestrator's concern.
