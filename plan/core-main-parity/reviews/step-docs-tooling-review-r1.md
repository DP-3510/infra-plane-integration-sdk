# Review — step `docs-tooling` (round r1)

- Step id: `docs-tooling`
- Stage: implementation
- Review round: r1
- Date: 2026-12-17
- Reviewer: independent reviewer subagent
- Verdict: **APPROVED**

## Evidence inspected

### Files / artifacts

- `tools/docs/` — 9 files present, inventory matches `git -C core ls-files tools/docs` exactly: `check-docs.sh`, `check-freshness.py`, `check-links.py`, `check-mermaid.mjs`, `list-md-files.sh`, `package.json`, `package-lock.json`, `puppeteer-config.json`, `README.md`.
- `.markdownlint-cli2.jsonc` (repo root, new file).
- Per-file diffs against `/home/main/Projects/Repositories/own/sdks/core/tools/docs/` (read-only authorized root):
  - `check-docs.sh` — header comment adapted to `DP-3510/infra-plane-integration-sdk`; `ROOT` resolution and 4-stage structure unchanged.
  - `list-md-files.sh`, `check-freshness.py`, `puppeteer-config.json` — byte-identical to core (verified via `diff`, zero output). `check-freshness.py` contains no `DP-3510/core` references, so no header adaptation was required; upstream `doc-07b` epic-id references in its docstring are retained verbatim (implementer-noted, harmless).
  - `check-links.py` — header adapted; `PLANNED_TARGETS` emptied (correct — SDK has no planned doc dirs); new `FROZEN_BROKEN_TARGETS = {"docs/arguments"}` mechanism added with an explanatory comment block; `known` tuple extended 3→4 elements to carry a per-reason label (`planned doc dir` / `frozen docs defect`), improving output clarity.
  - `check-mermaid.mjs` — header adapted; tmpdir prefix `core-docs-mermaid-` → `sdk-docs-mermaid-`.
  - `package.json` — `name` → `sdk-docs-checks`, description adapted; pinned devDeps `markdownlint-cli2@0.24.2` and `@mermaid-js/mermaid-cli@12.2.0` identical to core; `"check": "./check-docs.sh"` script kept.
  - `package-lock.json` — regenerated, not copied: lockfileVersion 3, `name` = `sdk-docs-checks` in both root and `packages[""]` entries (verified by JSON parse); devDeps match `package.json`.
  - `README.md` — repo name adapted, core-specific references removed (`docs/core/http-clients.md` override mention, `doc-05`/`D25`/`doc-08d`/`doc-07b` narration), `FROZEN_BROKEN_TARGETS` documented in the `check-links.py` stage description; "Local usage" section unchanged.
- `.markdownlint-cli2.jsonc` vs `core/.markdownlint-cli2.jsonc`: global relaxations (MD013/MD014/MD024-siblings/MD033/MD038/MD041/MD060) copied verbatim; `docs/2.0.0/**` frozen-tree override kept with one justified addition (`MD001: false`, commented — `docs/2.0.0/known-issues.md` line 1 `#` → line 8 `###` is a real h1→h3 jump, verified); `docs/templates/**` override kept; core-specific file overrides (`docs/core/http-clients.md`, `docs/api/components/ProcessingResult.md`) correctly DROPPED per §4 (no SDK counterpart exists — `docs/api/` does not exist yet).

### Commands run by this reviewer (own evidence, not reused)

- `npm ci --prefix tools/docs` → exit 0 (Node v24.19.0 / npm 11.19.0 locally; CI targets Node 22 — lockfile-driven install, low risk; puppeteer postinstall blocked by local allowScripts policy, same as implementer reported).
- `bash tools/docs/check-docs.sh` → exit 0: markdownlint 50 files / 0 issues; check-links 50 files / 1 KNOWN-VIOLATION (`docs/2.0.0/getting-started.md:108: ../arguments/ (frozen docs defect)`); check-mermaid 0 blocks OK; check-freshness 0 files / 35 exemptions OK; `docs checks: OK`.
- `git ls-files tools/docs` → empty (nothing tracked yet; step is uncommitted). `git check-ignore -v tools/docs/node_modules` → `.gitignore:40:node_modules/` — node_modules cannot be tracked. `git check-ignore -v plan` → `.gitignore:37:plan/` — plan markdown excluded from lint corpus as ordering required.
- Frozen-defect verification: `docs/2.0.0/getting-started.md:108` links `[arguments/](../arguments/)`; resolves to `docs/arguments` which is ABSENT while intended sibling `docs/2.0.0/arguments/` EXISTS — genuine frozen-content bug, correctly excused rather than editing frozen docs.
- Whitespace hygiene on new files: no trailing whitespace, no tabs in `tools/docs/*` scripts/config/README or `.markdownlint-cli2.jsonc`.
- Scope check: `git status --short` shows this step's footprint is exactly `?? tools/` + `?? .markdownlint-cli2.jsonc`; all other modifications/untracked dirs belong to already-reviewed prior steps (`repo-root-parity`, `expl-*`, `ca-*`, `build-*`, `ci-*`). No out-of-scope edits.

## Findings

### Blocking

None.

### Non-blocking observations

1. `FROZEN_BROKEN_TARGETS` in `check-links.py` excuses the resolved target `docs/arguments` regardless of the source file — a future evergreen page (e.g. under `docs/guides/`) that links to `docs/arguments` would be silently reported as a "frozen docs defect" rather than a broken link. Scoping the excuse to sources under `docs/2.0.0/` would be tighter, but the current corpus has exactly one legitimate case, the mechanism is documented in both the script header comment and `tools/docs/README.md`, and a future docs step can tighten it. Not a violation of the §4 fallback, which asks only for "justified SDK-scoped" resolution.
2. `MD001: false` is relaxed for the whole `docs/2.0.0/**` glob rather than only `known-issues.md`. This is the minimal expressible form given the override structure (a narrower `docs/2.0.0/known-issues.md` override placed before the broad one would also work under markdownlint-cli2 first-match semantics, which the config comment already documents). Frozen-tree exemption makes the over-relaxation harmless; the reason is commented inline.
3. Local verification ran on Node v24 vs the CI-pinned Node 22 (per §4 "Node 22 in CI"). `npm ci` is lockfile-driven and exited 0; mermaid rendering was exercised (0 blocks in current corpus, so puppeteer/Chrome path is untested locally — the postinstall was blocked). First mermaid-bearing docs step (`docs-evergreen-skeleton` onward) should confirm `mmdc` works in CI; this is inherent to the step ordering, not a defect of this step.
4. `check-freshness.py` docstring retains upstream `doc-07b`/audit-EPIC references verbatim. Harmless internal-history references; plan §4 required verbatim port "except header comments naming DP-3510/core" and this file names no repo.

## Acceptance-criteria check (step-decomposition.md `docs-tooling`)

- `npm ci --prefix tools/docs` succeeds → **verified, exit 0** (reviewer-rerun).
- `bash tools/docs/check-docs.sh` exits 0 on the current tree; frozen `docs/2.0.0/**` resolved via justified overrides/mechanisms, never content edits → **verified, exit 0, 50 files**; `git status`/`git diff` show zero modifications under `docs/2.0.0/` attributable to this step.
- Repo-wide check: root files, `expl/**`, `docs/2.0.0/**` all in the 50-file lint corpus → **verified** from gate output.
- `git ls-files tools/docs` lists no `node_modules` → **verified** (empty output; `node_modules/` gitignored).
- Touches respected: `tools/docs/**` + `.markdownlint-cli2.jsonc` only → **verified**.

## Another review pass required?

No. All acceptance criteria are met with reviewer-produced evidence; findings are non-blocking observations only.
