# Review — step `ci-verify-parity` (review round r1)

- Date: 2026-12-17
- Stage: implementation
- Review round: r1
- Reviewer: independent subagent (task-to-impl reviewer role)
- Verdict: **APPROVED**

## Acceptance criteria checked (step-decomposition.md `ci-verify-parity`)

1. `grep -n 'branches' .github/workflows/ci.yml` shows `[main, dev]` for push and pull_request.
   - Verified: line 5 `branches: [main, dev]` under `push:`; line 7 `branches: [main, dev]` under `pull_request:`.
2. File contains `permissions: contents: read`, the "Check patch whitespace" step with `git diff --check`, `fetch-depth: 0`, and the core checkout/`mvn -B -ntp -f core-repo/core/pom.xml clean install -DskipTests` prelude unchanged.
   - Verified: `permissions:` block at lines 10–11; `fetch-depth: 0` at line 22; "Check patch whitespace" step at lines 24–40 containing `git diff --check` (line 29) and `git diff --check "$base_sha...HEAD"` (line 39); "Checkout core" (`repository: DP-3510/core`, `path: core-repo`, lines 42–46) and "Install core" (`mvn -B -ntp -f core-repo/core/pom.xml clean install -DskipTests`, line 56) unchanged in the diff; SDK verify command (line 59) and JaCoCo upload (lines 61–66) unchanged.

## Evidence inspected (reviewer-produced)

- `git diff -- .github/workflows/ci.yml`: +40/−17 lines, single file; diff shows only: `[main]`→`[main, dev]` ×2, added top-level `permissions: contents: read`, added `fetch-depth: 0` to "Checkout SDK", inserted whitespace step. No other changes.
- `git diff --check -- .github/workflows/ci.yml` → clean (no whitespace errors in the change).
- Whitespace block compared against `/home/main/Projects/Repositories/own/sdks/core/.github/workflows/ci.yml` lines 30–46 (authorized read-only root): the SDK step body (env vars `PR_BASE_SHA`/`PUSH_BEFORE_SHA`, zero-SHA guard, `base_sha...HEAD` triple-dot diff) is byte-identical to core's block — genuine parity, not an approximation.
- YAML validity: `python3 -c "import yaml; yaml.safe_load(...)"` → YAML OK (reused implementer claim, independently re-run).
- Scope check: `grep -n 'schedule\|docs:\|vulnerability\|trivy' .github/workflows/ci.yml` → no matches; only the single `verify` job exists. No docs/vuln jobs, no schedule trigger, no `if: github.event_name != 'schedule'` guards — correctly deferred to `ci-docs-vuln-jobs` per step `touches` ("verify job + triggers + permissions only").
- `repo-parity.md` §2 target shape confirms schedule/docs/vuln jobs belong to later steps; step-decomposition `touches` for this step excludes them. Absence is correct, not a gap.

## Findings

- Blocking: none.
- Non-blocking observations:
  - The bare `git diff --check` (working-tree vs index) is a no-op in a fresh CI checkout; it is copied verbatim from core, so parity is preserved — leave as is.
  - `workflow_dispatch:` trigger retained unchanged (matches plan; core keeps it too).

## Implementer report reconciliation

All implementer claims verified independently: `[main, dev]` triggers, `permissions: contents: read`, `fetch-depth: 0`, whitespace gate, unchanged core prelude, no docs/vuln jobs. No deviations detected.

## Recommendation

Step `ci-verify-parity` is approved. No further review pass required for this step. `ci-docs-vuln-jobs` (W5) will add schedule/docs/vuln jobs later and should verify the `if: github.event_name != 'schedule'` guards at that time.
