# Review — step `docs-root-polish` (round 1)

- Step id: `docs-root-polish`
- Stage: docs
- Review round: r1
- Date: 2026-12-17
- Reviewer: independent subagent reviewer
- Verdict: **APPROVED**

## Evidence inspected

- Amended step definition: `plan/core-main-parity/sections/step-decomposition.md` lines 387-403 (`touches`: `README.md`, `RELEASING.md`, `CONTRIBUTING.md`, `SECURITY.md`, `CHANGELOG.md`, `docs/README.md`) and `sections/repo-parity.md` §1.5 (lines 66-75), §1.6 (lines 77-82), §1.7 (lines 84-99); PLAN decisions D4/D7.
- `git status --short` / `git diff --stat`: exactly the 5 tracked root `.md` files modified (`README.md` +35/−?, `RELEASING.md` +189, `CONTRIBUTING.md` +7/−2, `SECURITY.md` +10/−4, `CHANGELOG.md` +32) plus untracked `docs/README.md` (whole evergreen tree is untracked pending publication — consistent with all prior docs steps). No edits outside `touches`; `git status --short docs/2.0.0/` and `git diff --stat docs/2.0.0/` both empty — frozen tree untouched.
- `README.md` read in full (184 lines): canonical build command `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` at line 109; core-SNAPSHOT install prelude at lines 115-120 (`-f core/pom.xml` inside core checkout — correct for core's same-named-subdir layout); Documentation section leads with `docs/README.md` evergreen index (lines 159-170) and keeps the frozen `docs/2.0.0` block explicitly labeled (lines 172-179); per-area evergreen links — terminal → `docs/operations/terminal.md` (line 71), integration → `docs/guides/integration/README.md` (line 153), getting-started → `docs/guides/getting-started.md` (line 120); `expl/README.md` pointers at lines 120 and 155. Remaining `docs/2.0.0/*` links are either the preserved frozen block or historical 1.4.5 notes — consistent with §1.5.
- `RELEASING.md` read in full (200 lines): every §1.7 skeleton element present — current status (lines 8-15), expanded maintainer prerequisites incl. namespace/GPG/Portal-token/credential shapes and `central` server-id note matching `publishingServerId` (lines 17-65), release-time version decision with coordinated-versioning/D7 lockstep note (lines 67-88), japicmp deferral note tied to D4/first published `2.0.0-beta-01` tag (lines 90-93), local validation command set = core install prelude + SDK `-f` verify + `tools/docs/check-docs.sh` + `git diff --check` (lines 95-113), unsigned `-Prelease -Dgpg.skip=true` shape validation (lines 115-126), artifact checks incl. CycloneDX `bom.xml` (lines 128-138), publication outline (lines 140-166), immutability/rollback (lines 186-191), no-automation/secrets stance (lines 193-200).
- `docs/README.md` read in full (66 lines): IA status table marks guides/api/operations/reference/testing/development/templates `populated` with real page links; `architecture/` correctly stays `skeleton — content pages planned` (no architecture content step exists in the decomposition); reading order de-planned with real targets; footer `**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17` present as last line. Every linked target verified to exist on disk (scripted existence check over 28 paths — zero MISSING).
- `CHANGELOG.md` diff: `[2.0.0-beta-01-SNAPSHOT] - Unreleased` gained `### Added` (evergreen docs, expl/, AGENTS.md/STYLE_GUIDE, quality profiles, CI docs/vuln jobs) and `### Changed` (role-subpackage imports, ca-05 flag-gated fallback, `resetForTests()`) parity-wave entries; no version bump (D7-consistent).
- `CONTRIBUTING.md` diff: verify-only per §1.6 plus one added checklist item `bash tools/docs/check-docs.sh` matching the new blocking CI docs job — acceptable polish, no name/path drift found.
- `SECURITY.md` diff: trust-all bullet now states fallback use requires `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true` on the core `ClientsModule` in addition to `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true`, both default `false`. Independently verified against `HttpClientsFallbackHandler.java:61-66,85` (ARE_SET-guarded flag resolution, secure default `false`, trust-all candidate gated) and core `ClientsModuleBuilder.java:142` (`environment.parseBoolean("TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED", false)`).
- Reviewer-produced verification: `bash tools/docs/check-docs.sh` rerun → **exit 0** (markdownlint 130 files / 0 issues; check-links OK, 1 pre-existing frozen KNOWN-VIOLATION `docs/2.0.0/getting-started.md:108`; mermaid 1 block OK; freshness 76 scanned / 36 exemptions / 0 warnings). `git diff --check` on the five tracked touched files → clean. `grep -nP ' $|\t'` on all six touched files → no matches (covers untracked `docs/README.md` which `git diff --check` cannot see).

## Acceptance criteria check (step-decomposition lines 396-402)

1. README build command is canonical `-f` form — **met** (README.md:109).
2. README docs index links `docs/README.md` evergreen index and keeps frozen `docs/2.0.0` link — **met** (README.md:159-179).
3. `docs/README.md` no longer lists completed areas as "planned"; links real evergreen pages — **met** (all populated rows verified against on-disk files; architecture correctly remains skeleton).
4. RELEASING.md contains §1.7 skeleton incl. japicmp deferral (D4), coordinated-versioning (D7), and local-validation command set — **met** (all sections verified above).
5. CHANGELOG `[2.0.0-beta-01-SNAPSHOT] - Unreleased` gains parity-wave entries under Added/Changed — **met**.
6. `bash tools/docs/check-docs.sh` exits 0 — **met** (reviewer-rerun, exit 0).

## Findings by severity

**Blocking:** none.

**Non-blocking observations:**

1. Stale "(skeleton; content pages planned)" cross-references remain in sibling area READMEs outside this step's `touches`: `docs/development/README.md:18-19` (guides), `docs/operations/README.md:29-32` (guides + reference), `docs/reference/README.md:40-41` (guides), and planned-page tables inside `docs/architecture/README.md:16-22` (legitimate — no architecture content step exists). The guides/reference/api areas they point at are now populated, so the parenthetical text is factually stale, though all links still resolve and the canonical index (`docs/README.md`, in `touches`) is accurate. Assessment: **acceptable for final-gate, not blocking for this step** — these files are outside the amended `touches`, no acceptance criterion covers them, and `final-gate` is verification-only (`touches: []`) so it cannot fix them either. Recommend the orchestrator either record this as accepted residue or route a trivial amendment/micro-fix before publication; it should not trigger another review pass for `docs-root-polish` itself.
2. README.md:59 (historical 1.4.5 notes) still links frozen `docs/2.0.0/known-issues.md` rather than the evergreen `docs/operations/known-issues.md`; harmless in a historical section and arguably intentional (frozen record of 1.4.5-era issues). No action needed.

## Verification evidence produced by this reviewer

- `bash tools/docs/check-docs.sh` → exit 0 (output reproduced above).
- `git status --short docs/2.0.0/` empty; `git diff --stat docs/2.0.0/` empty.
- `git diff --check` on touched tracked files → clean; manual whitespace/tab grep on all six touched files → clean.
- File-existence check of all `docs/README.md` link targets → 0 missing.
- SECURITY.md env-var/flag claims verified against `HttpClientsFallbackHandler.java` and core `ClientsModuleBuilder.java:142`.

## Another review pass required?

No. All acceptance criteria are satisfied with reviewer-produced evidence; the only residue is the out-of-scope stale area-README cross-references noted above, which the orchestrator may handle as a micro-fix or accepted residue before `final-gate`/publication.
