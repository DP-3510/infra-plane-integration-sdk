# Step review — repo-root-parity (round 1)

- Step id: `repo-root-parity`
- Stage: implementation
- Review round: r1
- Date: 2026-12-17
- Reviewer: independent subagent reviewer
- Verdict: **APPROVED**

## Evidence inspected

- Plan contract: `plan/core-main-parity/sections/step-decomposition.md` (step `repo-root-parity`, lines 142-157) and `sections/repo-parity.md` §1 (lines 17-64) / §4 lint convention (lines 282-294).
- Diff: `git diff .gitignore .github/dependabot.yml STYLE_GUIDE.md` (full, inspected line-by-line) and new file `AGENTS.md` (full read).
- Core sources (authorized read-only): `/home/main/Projects/Repositories/own/sdks/core/AGENTS.md`, `/home/main/Projects/Repositories/own/sdks/core/.gitignore`.
- Implementer evidence reused and independently re-verified: `git status --short`, `git diff --check`, greps below, `git check-ignore plan`.

## Acceptance criteria check

1. `grep -n 'directory' .github/dependabot.yml` — verified: line 4 `directory: /infra-plane-integration-sdk` (maven), line 10 `directory: /` (github-actions unchanged). Matches §1.3.
2. `.gitignore` entries — verified all present: `**/target/` (line 3), `.m2/` (30), `.env` (33), `*.env` (34), `plan/` (37), `node_modules/` (40), `__pycache__/` (41). File is a byte-level superset of core's `.gitignore` minus only `jcstress-results-*.bin.gz` (line 40 of core), which §1.2 explicitly defers. Bare `target/` retained, matching core. `git check-ignore plan` confirms `plan/` is now ignored.
3. `STYLE_GUIDE.md` — verified: zero `core/pom.xml` occurrences; canonical command is `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` (line 218). Title → `# Infra Plane Integration SDK Style Guide`; §1 "existing SDK codebase"; §2 "this repository's operational output"; §5 import-section bullets correctly inverted for SDK semantics (`// core` = `io.github.dp3510.core.*` main dependency populated, `// sdk` normally empty, `// own` = `io.github.dp3510.infra_plane_integration_sdk.*`); §8 "SDK library code"; §10 skeleton package → `io.github.dp3510.infra_plane_integration_sdk.tools.example` with an `// own` import example. Remaining `core` tokens are only the `// core` section comments and `io.github.dp3510.core.*` imports — all legitimate.
4. `AGENTS.md` — verified: 7 lines, verbatim port of core `AGENTS.md` with only the repository name changed to `DP-3510/infra-plane-integration-sdk`, exactly per §1.1.
5. Markdownlint-cleanliness (proactive, gate absent) — verified: no trailing whitespace in `AGENTS.md`/`STYLE_GUIDE.md` (`grep ' $'` empty), no tabs, fenced code blocks balanced (10 backtick fences = 5 pairs), no markdown links requiring resolution, no freshness-footer requirement (root files outside `docs/`). House-style long lines are covered by the globally relaxed MD013 per §4.
6. `git status --short` — verified: step-owned files are `M .gitignore`, `M .github/dependabot.yml`, `M STYLE_GUIDE.md`, `?? AGENTS.md`; `plan/` no longer listed (gitignored). The remaining `M infra-plane-integration-sdk/src/**` entries are the pre-existing approved ca-02/ca-03/ca-04 outputs per STATUS.md rows 34-36 — not this step's scope and not a deviation.
7. `git diff --check` — clean (re-run by reviewer, empty output).

## Findings by severity

- **Blocking:** none.
- **Non-blocking observations:**
  - `STYLE_GUIDE.md` §10 skeleton imports `HttpClientsFallbackHandler` (the `// own` example) but `ExampleHandler` never uses it — an unused import in an illustrative skeleton. Harmless and arguably intentional to show the section, but a future touch could either use the import or pick a class the skeleton references. Does not violate any acceptance criterion; `docs-tooling`/`docs-root-polish` may revisit.
  - `STATUS.md` implementer note says "all acceptance greps green" — accurate; the claim that `plan/` is ignored is independently confirmed via `git check-ignore`.

## Verification evidence produced by this reviewer

- `git diff` of the three modified root files — inspected in full.
- Read of new `AGENTS.md` and core `AGENTS.md`/`.gitignore` for parity comparison.
- Greps: `directory` in dependabot.yml; required `.gitignore` patterns; `core/pom.xml` and stray `core` references in `STYLE_GUIDE.md`; trailing whitespace/tabs; fence count.
- `git check-ignore plan` → ignored; `git diff --check` → clean.

## Another review pass required?

No. All acceptance criteria are satisfied with independently produced evidence. The step is APPROVED.
