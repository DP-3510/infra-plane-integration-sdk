# Critic review — step sizing and dependency correctness (round 3, focused re-check)

- Initiative: `core-main-parity`
- Lens: STEP SIZING AND DEPENDENCY CORRECTNESS (focused re-check only)
- Reviewed: `PLAN.md` (STATUS: IN_REVIEW, last-updated 2026-12-17 critic round-2 reconciliation), `sections/step-decomposition.md` (25 steps, W0–W9), `sections/core-adoption.md` §4, `sections/repo-parity.md` §8, cross-checked against `reviews/critic-step-sizing-r2.md`
- Verdict: **APPROVE**

## R2 finding resolution check

| R2 finding | Status |
| --- | --- |
| 1. Section files carry pre-revision step definitions (stale docs ids, missing `ca-07`/`ca-04` edges) | **Resolved** — see verification detail below. |
| 2. Same-wave steps share repo-wide gates; wave-parallel semantics unstated | **Resolved** — sequential-within-wave decision recorded and propagated (option a). |
| 3. `docs-api-components` acceptance assumes D1-approved ca-05 outcome unconditionally | **Resolved** — canonical machine now carries the `ca-05` edge AND a conditional acceptance; repo-parity mirror hedges the acceptance. |

## Verification detail

### 1. Section files now match canonical split docs ids and dependencies

- `sections/core-adoption.md:294` — `ca-06.depends_on: [ca-04]` with an explicit rationale (shared `L1AppStarterTest.java` ownership); matches canonical `step-decomposition.md:119`. The prose wave note at `core-adoption.md:317` is consistent (serialize ca-04 → ca-06). `ca-05.depends_on: [ca-04]` at `core-adoption.md:279` also matches canonical.
- `sections/repo-parity.md` §8 — `expl-consumer-maven.depends_on: [ca-07, expl-environment-templates, expl-downstream-vault, expl-sdk-domain]` at line 563, matching `step-decomposition.md:360`. The four split docs steps exist as real step blocks (`repo-parity.md:680-764`); `docs-root-polish.depends_on` at `repo-parity.md:771-772` enumerates all four new ids plus `expl-consumer-maven` and `build-release-engineering`. The pre-split ids `docs-api-operations` / `docs-reference-testing-development` survive only inside the parenthetical "superseded" note (`repo-parity.md:773-774`) and the canonical-pointer banner (`repo-parity.md:433-436`) — no dangling step definitions remain.
- §8 now carries an explicit canonical-wins declaration (`repo-parity.md:432-436`): "step ids and `depends_on` edges there win on any divergence; this section's blocks mirror it". This is exactly the pointer-style mitigation r2 offered as an alternative, and it is backed by the mirrored blocks being substantially accurate.

### 2. Wave execution semantics explicit and consistent; `docs-api-components` hedged

- `PLAN.md:100` records the decision: "steps within a wave execute sequentially against the shared working tree — 'parallel' denotes only earliest-start ordering freedom, never concurrent execution", with the repo-wide-gate rationale. `step-decomposition.md:22` carries the same decision verbatim-in-substance including the intra-wave failure-handling rule ("never by editing files outside the step's `touches`") and re-verification by `docs-root-polish`/`final-gate`. `PLAN.md:186` cost scale repeats "same-wave steps sequential in the shared working tree". Consistent across all three locations.
- `docs-api-components` D1 hedge: canonical `step-decomposition.md:300` adds `ca-05` to `depends_on` (free edge — W4 precedes W6) with the stated purpose of forcing a `STATUS.md` descope check; acceptance at `step-decomposition.md:306` is explicitly conditional ("documents flag-honoring behavior **only if ca-05 was implemented** — if ca-05 was descoped per D1, the page instead documents the retained unconditional trust-all fallback"). The repo-parity mirror (`repo-parity.md:686,697-698`) hedges the acceptance identically ("conditionally ... check STATUS.md") though it omits the `ca-05` edge — covered by the canonical-wins declaration; see Observation 1.

### 3. Canonical `step-decomposition.md` remains acyclic, disjoint, gate-complete

- **Acyclicity / wave monotonicity**: all 25 `depends_on` edges map to equal-or-earlier waves; no forward edges; `ca-01 → ca-02 → ca-03 → ca-04 → {ca-05, ca-06} → ca-07` chain intact.
- **Same-wave `touches` disjointness** (file granularity, sequential execution now guaranteed): W3 (`src/test/**` vs root files vs `pom.xml` vs `ci.yml` vs `expl/environment` vs `expl/{downstream,vault,docker}`), W4 (two named `src` files vs `tools/docs` + `.markdownlint-cli2.jsonc` vs `pom.xml` vs `expl/remote-*`), W5 (empty vs `docs/` skeleton vs `ci.yml`), W6 (`expl/consumer-maven` + `expl/README.md` vs four disjoint `docs/{api,operations,reference,testing+development}` trees). No overlaps.
- **final-gate transitive coverage**: `final-gate` (`step-decomposition.md:409`) depends on `ca-07`, `build-release-engineering`, `ci-docs-vuln-jobs`, `docs-root-polish`, `expl-consumer-maven`; tracing backwards covers all 25 steps — the ca-chain via `ca-07`, the docs chain via `docs-root-polish`, the build chain via both `build-release-engineering` and `ci-docs-vuln-jobs`, and all five expl steps via `expl-consumer-maven` (which itself depends on `ca-07` + all sibling expl steps).
- **Step sizing**: unchanged from r2's pass — 25 steps, largest are `docs-reference-vars` (13+ env-var pages, one docs area), `docs-api-components` (one docs area), `ca-02`/`ca-03` (mechanical single-mapping migrations). Each is a plausible one-session concern with explicit inputs/outputs/acceptance. No step requires large design invention.
- No new sizing or dependency problem was introduced by the round-2 reconciliation edits; the added `ca-05 → docs-api-components` edge and the sequential-execution decision are both internally consistent.

## Findings (ordered by severity)

No blocking findings. One non-blocking observation:

### Observation 1 (LOW, informational — no change required)

- Location: `sections/repo-parity.md:686` vs `sections/step-decomposition.md:300`.
- `repo-parity.md` §8 `docs-api-components.depends_on` is `[docs-evergreen-skeleton]` — it omits the `ca-05` edge the canonical machine added. The §8 preamble (`repo-parity.md:432-436`) explicitly declares `step-decomposition.md` canonical on any divergence, and the acceptance hedge (the substance of r2 finding 3) is present in both files, so an implementer cannot be misled into the unhedged behavior. For strict mirror fidelity the edge could be added, but the declared canonical-wins rule makes this cosmetic; leaving as-is is acceptable.

## Open questions / unverified assumptions

- None for this lens. Wave-parallelism is now definitively resolved as sequential-within-wave; r2's open question on execution semantics is closed.
