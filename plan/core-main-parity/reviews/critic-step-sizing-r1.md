# Critic review — step sizing and dependency correctness

- Initiative: `core-main-parity`
- Lens: STEP SIZING AND DEPENDENCY CORRECTNESS
- Reviewed: `PLAN.md` (STATUS: IN_REVIEW, 2026-12-16) + `sections/step-decomposition.md` (24 steps, W0–W8), cross-checked against `sections/core-adoption.md`, `sections/repo-parity.md`, `research/*.md`, `STATUS.md`
- Verdict: **CHANGES**

## Findings (ordered by severity)

### 1. MEDIUM — `expl-consumer-maven` rewrites `expl/README.md` before sibling `expl/` steps have run

- Location: `sections/step-decomposition.md` step `expl-consumer-maven` (lines ~317-330); wave map W3/W4/W6.
- Evidence: `expl-consumer-maven` outputs include "`expl/README.md` index update" and repo-parity §5 defines `expl/README.md` as "index of examples". But `expl-environment-templates` (W3), `expl-downstream-vault` (W3), and `expl-sdk-domain` (W4) create the other `expl/` directories, and `expl-consumer-maven` sits in W6 with `depends_on: [ca-07]` only. The README index cannot accurately cover examples that either do not exist yet (W3/W4 steps may still be in flight in earlier waves — actually they precede W6, so they exist, but nothing *orders* them before `expl-consumer-maven`) — more precisely, `depends_on` does not record the dependency, so a scheduler honoring only `depends_on` could run `expl-consumer-maven` in parallel with W3/W4 expl steps and produce an incomplete index.
- Correction: add `depends_on: [ca-07, expl-environment-templates, expl-downstream-vault, expl-sdk-domain]` to `expl-consumer-maven`, or move the `expl/README.md` index rewrite into `docs-root-polish`/a dedicated late expl step.

### 2. MEDIUM — `docs-guides` consumes `expl/consumer-maven` outputs without depending on it

- Location: `sections/step-decomposition.md` step `docs-guides` (lines ~272-284).
- Evidence: `inputs` lists "`expl/consumer-maven` outputs" and acceptance requires the getting-started guide to link the consumer example, but `depends_on: [docs-evergreen-skeleton, expl-sdk-domain]` omits `expl-consumer-maven`. Both are in W6, so they run in parallel — the guide would be written against an example module that may not exist yet.
- Correction: either add `depends_on: expl-consumer-maven` (serializing part of W6) or remove the `expl/consumer-maven` input/link requirement and let `docs-root-polish`/a follow-up reconcile links. Pick one and make `inputs`/`depends_on` consistent.

### 3. MEDIUM — Two docs steps exceed one-session sizing; "acceptable split" notes do not split them

- Location: `docs-api-operations` (lines ~286-299) and `docs-reference-testing-development` (lines ~301-315); PLAN.md "Cost scale" acknowledges them as "largest single steps".
- Evidence: `docs-reference-testing-development` must produce ~13 per-env-var pages + core-var pointer pages + conventions + testing/{README,guarantees-registry} + development/{README,onboarding,versioning,maintenance} — that is 4+ area trees and well over one focused session for a fresh-context agent. `docs-api-operations` covers `docs/api/**` + `docs/operations/**` including "every public class has a components page". Both carry "acceptable split: … in two sessions if needed", which concedes the sizing violation while leaving the step unsplit.
- Correction: split now — e.g. `docs-reference-vars` (reference/**) and `docs-testing-development` (testing+development); `docs-api-components` and `docs-operations`. Update wave map, `docs-root-polish.depends_on`, and `final-gate` inputs accordingly. If the orchestrator prefers to keep them whole, that is an explicit risk acceptance that must be recorded, not left implicit.

### 4. LOW — PLAN non-goal "No writes to the core repository" contradicts `ca-01`'s in-place core build

- Location: `PLAN.md` line 24 (non-goals) vs decision D8 (line 164) and step `ca-01` (lines 23-36).
- Evidence: D8/`ca-01` run `mvn -B -ntp -f .../core/core/pom.xml clean install -DskipTests` inside `/home/main/Projects/Repositories/own/sdks/core`, which writes `target/` into the authorized read-only research root. `ca-01` acceptance tolerates "only untracked `target/` artifacts", but PLAN.md's blanket "No writes to the core repository (core is a read-only research root)" is literally false under the chosen approach (the original `core-adoption.md` §4 default was a `/tmp` clone precisely to avoid this).
- Correction: amend the non-goal wording to "no source/history writes to core; build artifacts (`target/`) under the in-place build are permitted per D8" — or revert to the temp-clone default. Not a sizing issue per se, but it is a plan-internal inconsistency a step implementer will trip on.

### 5. LOW — `ca-07` hard-depends on approval-gated `ca-05` without a descope path in `depends_on`

- Location: step `ca-07` `depends_on: [ca-04, ca-05, ca-06]` (line 114) vs `ca-05` descope clause (line 85).
- Evidence: if D1 is rejected, `ca-05` is descoped to "no production change; drop new flag tests". `ca-07`'s dependency list still names it; a strict scheduler would block `ca-07` on a step that produces no changes. The plan implies the descope is recorded in `STATUS.md`, which mitigates, but the dependency edge should be annotated (e.g. "ca-05 (or its recorded descope)").
- Correction: annotate the edge or note in `ca-07` inputs that a D1-rejected `ca-05` satisfies the dependency trivially.

## What checks out (justification basis)

- **Schema completeness**: all 24 steps carry every required field (`id`, `stage`, `title`, `goal`, `depends_on`, `touches`, `inputs`, `outputs`, `acceptance`, `size`); stage values are all valid enum members.
- **Compile-break ordering**: `ca-01 → ca-02 → ca-03` correctly precedes every step whose acceptance runs `mvn verify`/`test` (W3+). `grep` gates are exact and consistent with `core-adoption.md` §1.3.
- **Wave disjointness**: W3 and W4 `touches` domains are file-level disjoint (`src/test/**` ca-04 vs. named test files ca-05/ca-06 are serialized via `depends_on`; pom edits serialized `build-quality-profiles → build-release-engineering`; `ci.yml` edits serialized `ci-verify-parity → ci-docs-vuln-jobs`). No same-wave `touches` overlap found.
- **Docs/tooling/CI ordering**: `repo-root-parity → docs-tooling` correctly captures the `.gitignore plan/` ordering requirement (repo-parity §4 line ~241); `docs-tooling + build-quality-profiles → ci-docs-vuln-jobs` is correct (docs job needs `tools/docs`; OWASP lane needs `-Psecurity-scan`); `docs-evergreen-skeleton → {docs-guides, docs-api-operations, docs-reference-testing-development}` and `→ docs-root-polish → final-gate` is sound.
- **Publication**: correctly excluded from steps; `step-decomposition.md` line 3 states it explicitly and no step contains commit/push work. Publication plan lives in `PLAN.md` §Publication.
- **Acyclicity**: dependency graph is a DAG; wave numbering is consistent with `depends_on` edges (verified each edge maps to an earlier-or-equal wave).

## Open questions / unverified assumptions

- Whether the orchestrator accepts findings 1–2 as dependency fixes vs. treating wave order as implicit sequencing — the plan's own rule ("steps may run in the same wave only when … `touches` do not overlap" and `depends_on` drives ordering) supports requiring explicit edges for input consumption.
- `ca-04`'s broad `touches: src/test/java/**` could in principle collide with `ca-05`'s `HttpClientsFallbackHandlerTest.java`, but they are serialized (`ca-05 depends_on ca-04`) — acceptable.
