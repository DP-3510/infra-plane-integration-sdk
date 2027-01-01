# Critic verdict — round 2.5 delta re-check

- Lens: delta verification of round-2 findings only (no re-litigation of approved content).
- Reviewed: `plan/core-main-resync/` as of 2026-12-17 (PLAN.md + `sections/core-adoption.md` + `sections/repo-parity.md` + STATUS.md), evidence spot-check against `/home/main/Projects/Repositories/own/sdks/core`.

## Verdict: CHANGES

All five mandated checks pass except check 5, which has one residual factual miscount.

## Check results

1. **ca-04 FQN gate scoping — PASS.** `PLAN.md:349` (ca-04 acceptance) gates
   `grep -rn "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src` (src-scoped)
   and explicitly records `docs/`+`expl/` hits as enumerate-and-handoff items owned by
   `rp-docs-fqn`/`rp-expl-fqn`. Verification plan `PLAN.md:619` carries the same src-scoped
   gate with the expl-handoff comment; `:621` keeps the repo-wide gate only for post-W6
   (`rp-docs-fqn`/`rp-expl-fqn`). No residual `src expl` gate anywhere in PLAN.md or sections
   (only historical mentions in `reviews/`/`STATUS.md`). `sections/core-adoption.md:309`
   (§4.1 note `:164`, §5 `:228`) is aligned.

2. **rp-docs-fqn dependency edge + W6 order + acyclicity + ca-09 coverage — PASS.**
   `PLAN.md:521` and `sections/repo-parity.md:426` both list
   `depends_on: [ca-03, ca-04, ca-05, ca-08, rp-docs-trust-all, rp-expl-fqn]`. W6 order is
   documented (`PLAN.md:286-288`; full four-step chain incl. `rp-expl-trust-all` at
   `repo-parity.md:429` — `rp-expl-trust-all` itself sits in W5, which is earlier and still
   ordered via `rp-expl-fqn depends_on rp-expl-trust-all`). Graph re-verified acyclic;
   `ca-09` (`depends_on [ca-07, ca-08, rp-changelog]`, `PLAN.md:416`) transitively covers all
   18 steps via `rp-changelog` → every `rp-*` + `ca-05`/`ca-06`/`ca-08` → `ca-*` chain.

3. **core-adoption §6/§7 — PASS.** §7 ca-09 schema (`core-adoption.md:371-387`) has the
   `npm ci --prefix tools/docs` prelude (`:382`), SDK `clean install -DskipTests` prelude
   (`:384`), and `clean verify` run twice consecutively (`:381`). §6 commit labels
   (`:239-241`) are bare capitalized sentences with an explicit no-prefix note; PLAN.md
   publication plan (`:648-673`) matches. ca-04 gate src-scoped (`:309`).

4. **repo-parity header + rp-docs-fqn + "Related variables" exemption — PASS.**
   `repo-parity.md:4-7` resolves `origin/main` at execution time ("currently `d868a9b`" as
   an observation, not a pin); zero `817ba0a` occurrences in the file. Pointer-page
   "Related variables" exemption recorded at `repo-parity.md:175-178` (§1.4) and as an
   explicit acceptance bullet at `:376-380` (rp-docs-core-vars).

5. **Residual "POST/PUT" / "15-arg" sweep — FAIL (one residual).**

## Findings

### F1 — LOW: stale "15-arg" miscount survives in `research/core-delta.md`

- **Location:** `plan/core-main-resync/research/core-delta.md:322` — "the SDK's existing
  `new ClientsModule(15-arg)` call still compiles".
- **Evidence:** the ctor at `core/core/src/main/java/io/github/dp3510/core/modules/
  ClientsModule.java:176-224` has exactly **14** parameters (verified by direct read);
  every operative plan spec correctly says 14-arg (`PLAN.md:178,363`; `core-adoption.md:74`).
  This is the same miscount critic-contracts F3 / critic-ecosystem F4 flagged in round 1 —
  the plan text was fixed but this research citation was not.
- **Risk:** low — `research/core-delta.md` §2.5 is listed as an input to ca-05, so an
  implementer reading it sees a wrong arity; the step's exact argument vector overrides it,
  but the file is evidence the plan tells implementers to trust.
- **Required correction:** change "15-arg" → "14-arg" at `research/core-delta.md:322`.
  No other "15-arg"/"POST/PUT"-collapse residuals exist (remaining `POST/PUT` strings are
  meta-references recording the correction itself, e.g. `PLAN.md:226,553`,
  `repo-parity.md:149` factual "SDK sends POST/PUT writes … PUT keeps retries").

## Open questions / unverified assumptions

None beyond those already recorded as OQ-1…OQ-7 / A-int-1…4 in PLAN.md.
