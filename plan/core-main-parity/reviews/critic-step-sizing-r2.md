# Critic review — step sizing and dependency correctness (round 2)

- Initiative: `core-main-parity`
- Lens: STEP SIZING AND DEPENDENCY CORRECTNESS
- Reviewed: `PLAN.md` (STATUS: IN_REVIEW, last-updated 2026-12-17 critic round-1 reconciliation) + `sections/step-decomposition.md` (25 steps, W0–W9) + `sections/core-adoption.md` §4 + `sections/repo-parity.md` §8, cross-checked against `STATUS.md` and `reviews/critic-step-sizing-r1.md`
- Verdict: **CHANGES**

## R1 finding resolution check

| R1 finding | Status |
| --- | --- |
| 1. `expl-consumer-maven` missing sibling-expl edges | **Resolved in canonical machine** — `step-decomposition.md:358` now has `depends_on: [ca-07, expl-environment-templates, expl-downstream-vault, expl-sdk-domain]`; wave map puts it in W6 after all of them. **But see Finding 1: the same step in `repo-parity.md` §8 was not updated.** |
| 2. `docs-guides` missing `expl-consumer-maven` edge | **Resolved** — `step-decomposition.md:375` and `repo-parity.md:661` both carry `depends_on: [docs-evergreen-skeleton, expl-consumer-maven, expl-sdk-domain]`; `docs-guides` moved to W7. |
| 3. Oversized docs steps | **Resolved in canonical machine** — split into `docs-api-components`, `docs-operations`, `docs-reference-vars`, `docs-testing-development` (W6), with `docs-root-polish.depends_on` (`step-decomposition.md:390`) and `final-gate` updated. **But see Finding 1: `repo-parity.md` §8 still defines the old unsplit steps.** |
| 4. ca-01/core non-goal contradiction | **Resolved** — `PLAN.md:24` non-goal now carries the explicit D8 exception for `target/` build artifacts. |
| 5. `ca-07` edge on approval-gated `ca-05` | **Resolved** — `step-decomposition.md:131` annotates that a recorded D1 descope satisfies the edge trivially. |

Canonical-machine checks that pass: step count arithmetic (25 = 8 impl + 5 tests + 5 expl + 7 docs), every `depends_on` edge maps to an earlier wave (verified all 25), no same-wave `touches` overlap at file granularity, DAG is acyclic, `final-gate` is transitively complete, publication correctly excluded, stage enum values valid, `ca-01 → ca-02 → ca-03` still precedes every `mvn verify/test` acceptance.

## Findings (ordered by severity)

### 1. MEDIUM — Source sections still carry pre-revision step definitions; stale ids and edges contradict the canonical machine

- Location: `sections/repo-parity.md` §8 and `sections/core-adoption.md` §4.
- Evidence:
  - `repo-parity.md:674-718` still defines steps `docs-api-operations` and `docs-reference-testing-development` — the exact oversized steps r1 finding 3 required splitting. `repo-parity.md:725-726` (`docs-root-polish.depends_on`) still references both dangling ids. An implementer reading the section file (which `step-decomposition.md:3` declares a merge source and which steps cite as `inputs`) sees unsplit steps that no longer exist in the machine.
  - `repo-parity.md:560` `expl-consumer-maven.depends_on` is `[expl-environment-templates, expl-downstream-vault, expl-sdk-domain]` — missing `ca-07`, which the canonical machine (`step-decomposition.md:358`) requires because the example must build against the verified migrated SDK.
  - `core-adoption.md:292` `ca-06.depends_on` is `[ca-03]` — the canonical machine (`step-decomposition.md:117`) correctly uses `[ca-04]` because ca-06 touches `L1AppStarterTest.java`, which ca-04 owns; `core-adoption.md:315` even acknowledges the serialize-after-ca-04 requirement in prose while the field disagrees.
- Correction: propagate the revision into both section files — replace the two unsplit docs step blocks with the four split steps (or reduce §8 to pointers at `step-decomposition.md`), fix `docs-root-polish.depends_on` to the new ids, add `ca-07` to repo-parity `expl-consumer-maven`, and change `core-adoption.md` ca-06 to `depends_on: [ca-04]`. Alternatively, add an explicit "§8 step blocks are superseded by `step-decomposition.md`; ids/edges there are canonical" banner — but the dangling ids should still be removed since r1 already established that stale ids in sections cause real confusion (the `build-security-scan` precedent, fixed for that id but not for these).

### 2. MEDIUM — Same-wave steps share repo-wide verification gates whose inputs include siblings' in-flight files

- Location: wave map W3 and W6 (`step-decomposition.md:25,28`) vs. acceptance criteria.
- Evidence: the plan-format rule permits same-wave steps only when `touches` are disjoint — file-level touches are disjoint, but two acceptance gates are repo-scoped:
  - W3: `build-quality-profiles` acceptance runs `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` (`step-decomposition.md:167`) while `ca-04` concurrently edits `src/test/java/**` (`step-decomposition.md:87`). A mid-edit broken test tree fails the verify acceptance for reasons outside `build-quality-profiles`' touches.
  - W6: four docs steps (`docs-api-components`, `docs-operations`, `docs-reference-vars`, `docs-testing-development`) each require `bash tools/docs/check-docs.sh` exits 0 (`step-decomposition.md:305,320,335,350`), but `check-docs.sh` lints every committable `.md` repo-wide (`step-decomposition.md:16,230`) — including files owned by the other three in-flight sibling steps.
- If waves execute sequentially in one working tree this is moot, but the plan never states that; "parallel" in the wave map implies concurrency is permitted, and under concurrency these acceptances are non-independent and can produce false failures or pressure an implementer to fix siblings' files (scope creep).
- Correction (planner's choice, record the decision): (a) state explicitly that same-wave steps execute sequentially against the shared working tree and "parallel" denotes only earliest-start ordering — then no acceptance change is needed; or (b) rescope the gates — e.g. W3 `build-quality-profiles` acceptance becomes pom inspection + deferring the full `clean verify` to `ca-07`/`final-gate`, and W6 docs steps run the gate but treat failures in sibling-owned areas as out-of-scope with repo-wide green re-verified by `docs-root-polish`/`final-gate`. Option (a) is the smaller edit.

### 3. LOW — `docs-api-components` acceptance assumes the D1-approved ca-05 outcome unconditionally

- Location: `step-decomposition.md:300,304` (inputs hedge correctly: "post-ca-05 it also honors the module's `*_FALLBACK_ENABLED` flags"; acceptance does not hedge).
- Evidence: acceptance requires the adapter components page to record "the flag-honoring behavior". If D1 is rejected, ca-05 is descoped ("no production change"), the SDK does NOT honor the flags, and this acceptance criterion becomes false — yet `depends_on` does not include `ca-05`, so nothing forces the docs implementer to check the recorded descope in `STATUS.md`.
- Correction: make the acceptance conditional — "records the `ClientsModule`-registered precondition; documents flag-honoring only if ca-05 was not descoped (check `STATUS.md`)" — or add `ca-05` to `depends_on` (it is already earlier in wall-clock order at W4 vs W6, so the edge is free).

## What checks out (justification basis for the parts that pass)

- **R1 sizing fixes are real in the canonical machine**: the four-way docs split gives each step one area tree (`docs/api/**`, `docs/operations/**`, `docs/reference/**`, `docs/testing+development/**`) — each is a plausible one-session docs concern; the split points match the r1 suggestion exactly.
- **Dependency edges added correctly**: `expl-consumer-maven` now depends on all three sibling expl steps plus `ca-07`; `docs-guides` depends on `expl-consumer-maven` + `expl-sdk-domain`; `docs-root-polish` enumerates all four split docs steps explicitly rather than relying on transitivity.
- **Wave numbering consistent**: every `depends_on` target sits in an equal-or-earlier wave; W0→W9 ordering is monotone; no forward edges.
- **File-level disjointness within waves verified**: W3 (`src/test/**` vs root files vs pom vs ci.yml vs `expl/environment` vs `expl/{downstream,vault,docker}`), W4 (named test files vs `tools/docs` vs pom vs `expl/remote-*`), W5 (empty touches vs `docs/` skeleton vs ci.yml), W6 (five disjoint trees). ca-05/ca-06's narrow `touches` vs ca-04's broad `src/test/**` are serialized by `depends_on`.
- **No stale ids inside `step-decomposition.md`**: `build-security-scan` appears only in the reconciliation note explaining its absence; old docs ids appear only in the note documenting the split.
- **Acyclicity and gate ordering**: compile fixes precede all verify/test acceptances; `docs-tooling → docs-evergreen-skeleton → content steps → docs-root-polish → final-gate` chain intact; `ci-docs-vuln-jobs` correctly waits on `docs-tooling` + `build-quality-profiles` + `ci-verify-parity`.

## Open questions / unverified assumptions

- Whether the orchestrator intends wave-parallel execution in a shared working tree or sequential-within-wave — Finding 2 needs that decision recorded either way.
- `ca-01`'s `stage: expl` is unusual but consistent with r1 acceptance; not re-litigated.
