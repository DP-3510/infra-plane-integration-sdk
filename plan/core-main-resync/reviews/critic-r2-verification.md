# Critic verdict (round 2) — verification & publication realism

- Lens: verification and publication realism (re-verify after round-1 revision).
- Reviewed: `plan/core-main-resync/PLAN.md` (verification plan, publication plan, step
  acceptances, cross-track conflict resolutions) + `sections/core-adoption.md`,
  `sections/repo-parity.md`. Plan STATUS: IN_REVIEW, last-updated 2026-12-17
  (critic round-1 revision). Prior verdict: `reviews/critic-verification.md` (CHANGES).
- Repo evidence: `/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk`
  (`dev` @ `f66a1a4`, clean tree) — live greps, `tools/docs/check-docs.sh`,
  `tools/docs/list-md-files.sh`, `tools/docs/check-freshness.py`, `.gitignore`,
  `git log` re-verified this session.

## Verdict: CHANGES

Round-1 findings are resolved (npm-ci prelude, double `clean verify`, bare-sentence commit
messages, widened FQN gate all landed correctly), but the revision introduced/left two
blocking dependency defects in the same class as round-1 sizing F2: `ca-04`'s acceptance gate
still demands a clean `expl/` tree at W3 even though every expl FQN fix is owned by
`rp-expl-fqn` at W6, and `rp-docs-fqn`'s repo-wide gate lacks a `depends_on` edge on
`rp-expl-fqn`.

## Round-1 findings — resolution check

- **F1 (STYLE_GUIDE.md unowned) — RESOLVED.** `STYLE_GUIDE.md` is in `rp-docs-fqn` touches
  (PLAN.md:520) with an explicit acceptance line (PLAN.md:525); `docs/MIGRATION_MAP.md` gets
  the package-rename note; `RELEASING.md`/`docs/development/**` are verify-only — verified
  zero live FQN hits today (`grep -rn "tools\.clients\|tools\.infra_plane" RELEASING.md
  docs/development/` → empty).
- **F2 (commit-message prefixes) — RESOLVED.** Publication plan commits 1–9 are all bare
  capitalized sentences ending with periods (PLAN.md:647–669); `git log --format=%s -8`
  confirms the repo convention.
- **F3 (ca-09 missing npm-ci prelude) — RESOLVED.** `npm ci --prefix tools/docs` is now an
  explicit ca-09 acceptance prelude (PLAN.md:419) and in the verification plan
  (PLAN.md:610). Verified necessary: `check-docs.sh:20` execs
  `tools/docs/node_modules/.bin/markdownlint-cli2`, and `node_modules/` is gitignored
  (`.gitignore:40`).
- **F4/F5 (observations)** — unchanged, still non-blocking; `ca-09` now also runs
  `clean verify` twice consecutively for the OQ-6 TOKEN_STORE×`resetForTests` flake smoke
  (PLAN.md:419, 603).

## Re-verification results (assigned questions)

1. **ca-09 prelude + double verify — SUFFICIENT.** `check-docs.sh` runs four stages
   (markdownlint, check-links, mermaid, freshness — `check-docs.sh:19-29`); `npm ci` covers
   the node_modules requirement; `check-freshness.py` scope is `docs/` only (header
   docstring), so `STYLE_GUIDE.md`/`CHANGELOG.md`/`expl/**` need no footer — matching the
   plan's claims. `list-md-files.sh` uses `git ls-files` + untracked-non-ignored, so every
   committable `.md` repo-wide (root, `expl/**`, `docs/**`) is linted — plan accurate.
2. **Repo-wide FQN gate exclusions — CORRECT.** Live run of the exact gate command
   (`grep -rn "tools\.clients\|tools\.infra_plane" . --include='*.md' --include='*.java' |
   grep -v -e "docs/2.0.0/" -e "plan/" -e "target/" -e "CHANGELOG.md"`) returns 36 files;
   every hit maps to a step's touches: 15 `docs/**` → `rp-docs-fqn` (minus
   `HttpClientsFallbackHandler.md` → `rp-docs-trust-all`), 7 `expl/**` → `rp-expl-fqn`,
   13 `src/main` → `ca-03`, 5 `src/test` → `ca-04` (the `src/test` hits shown are the 4
   root-package test files + moved-package tests — all inside `src/test`), `STYLE_GUIDE.md`
   → `rp-docs-fqn`. `tools/docs/node_modules` produces zero hits (traversed, no match).
   `plan/` and `target/` are gitignored (`.gitignore:3,29,36-37`) but excluded anyway for
   safety. Exemption set is correct and complete.
3. **Commit split — SELF-CONSISTENT.** 9 commits, bare-sentence messages. Commit 3
   (`ca-03`+`ca-04` + expl `.java` fixes) contains ALL importers of moved packages: verified
   the only `.java` files outside `src/` with old FQNs are `expl/consumer-maven/.../Main.java`,
   `L1ConsumerBootstrapTest.java`, `expl/downstream/l2-service-wiring.example.java` — all
   assigned to commit 3. Docs FQN commit (8) lands after the moves (3) and behavior/docs
   commits; `rp-changelog` last (9). Ordering provides APIs before dependents; no commit
   leaves compilable code referencing nonexistent packages.
4. **ca-09 coverage — COMPLETE for its scope.** SDK `clean verify` ×2, `check-docs.sh`,
   SDK `clean install -DskipTests` prelude + `expl/consumer-maven clean verify`,
   `git diff --check`. The repo-wide FQN grep is not re-run at ca-09, but it is
   `rp-docs-fqn`'s own acceptance and the only later step (`rp-changelog`) touches an
   exempt file — acceptable (see observation below).

## Findings (ordered by severity)

### 1. BLOCKING — `ca-04` acceptance gate demands a clean `expl/` tree at W3, but all expl FQN fixes are owned by `rp-expl-fqn` at W6

- **Plan location**: `PLAN.md` `ca-04` acceptance, line 347:
  `grep -rn "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src expl`
  "prints nothing (covers `src/test` + `expl/`)".
- **Evidence**: `ca-04` is wave W3; `rp-expl-fqn` is wave W6 and its touches
  (PLAN.md:537) own ALL seven expl files currently carrying old FQNs (verified live:
  `expl/{access-policy,remote-config,remote-report}/README.md`,
  `expl/downstream/{integration-expectations.md,l2-service-wiring.example.java}`,
  `expl/consumer-maven/.../{Main.java,L1ConsumerBootstrapTest.java}`). The grep has **no
  `--include` filter**, so it scans expl `.md`, `.env.example`, and `.java` alike — even if
  the two consumer-maven `.java` imports were fixed early, the five expl `.md` files stay
  dirty until `rp-expl-fqn`. `ca-04` therefore cannot pass its own acceptance as written.
  This contradicts the plan's own ownership assignment (PLAN.md:104-109, 577-582) and the
  ca-04 "enumerate-and-handoff" note that correctly scopes only `docs/**`.
- **Correction required**: rescope the ca-04 gate path from
  `infra-plane-integration-sdk/src expl` to `infra-plane-integration-sdk/src` (or add
  `--include` scoping plus an explicit expl handoff note mirroring the docs one), recording
  that `expl/` stale FQNs are owned by `rp-expl-fqn`.

### 2. BLOCKING — `rp-docs-fqn`'s repo-wide FQN gate lacks `depends_on: rp-expl-fqn`; intra-W6 ordering can fail the gate

- **Plan location**: `PLAN.md` `rp-docs-fqn` `depends_on` (line 519:
  `[ca-03, ca-04, ca-05, ca-08, rp-docs-trust-all]`) vs its acceptance gate (line 524), which
  greps `.` repo-wide minus only `docs/2.0.0/`, `plan/`, `target/`, `CHANGELOG.md` — i.e.
  **`expl/` is in scope**.
- **Evidence**: `rp-expl-fqn` (same wave W6) is the sole owner of the seven expl FQN files.
  There is no dependency path between the two steps: `rp-expl-fqn depends_on [ca-03,
  rp-expl-trust-all]` and nothing in `rp-docs-fqn`'s chain reaches it. Under the plan's
  sequential-wave semantics, if `rp-docs-fqn` executes before `rp-expl-fqn`, its gate sees
  the live expl hits and fails. This is exactly the round-1 sizing-F2 defect class that was
  correctly fixed for `rp-docs-trust-all` (same-wave sibling sharing
  `HttpClientsFallbackHandler.md`) — the expl sibling sharing the repo-wide gate was missed.
  (`rp-expl-fqn`'s own acceptance is expl-scoped — line 541 — and its `check-docs.sh` run is
  FQN-agnostic, so only this one edge is needed.)
- **Correction required**: add `rp-expl-fqn` to `rp-docs-fqn.depends_on` (i.e. expl sweep
  must land before the repo-wide gate runs), or narrow `rp-docs-fqn`'s gate to exclude
  `expl/` — the former is preferred since the repo-wide gate is the point of the step.

### 3. OBSERVATION (non-blocking) — ca-09 does not re-run the repo-wide FQN gate

After `rp-docs-fqn` passes, the only remaining file-touching step is `rp-changelog`
(`CHANGELOG.md`, explicitly exempt). No later step can introduce old-package references, so
omitting the gate from ca-09 is sound. Recorded so the acceptance boundary is a conscious
decision.

## What remains sound (approval rationale for the rest of the lens)

- **ca-09 is now a real final gate**: `npm ci` prelude + double `clean verify` +
  `check-docs.sh` + SDK-install-prelude `expl/consumer-maven clean verify` +
  `git diff --check`, depending on `rp-changelog` so it verifies the fully landed tree.
- **FQN inventory is complete**: the live gate output was diffed file-by-file against step
  touches — zero unowned hits; `docs/api/components/HttpClientsFallbackHandler.md` is the
  single deliberate exception, correctly excluded from `rp-docs-fqn` and covered by the
  `rp-docs-trust-all` dependency.
- **Shared-file conflicts all have edges**: `HttpClientsFallbackHandler.md` (trust-all owns,
  fqn depends on it), `integration-expectations.md` (`rp-expl-fqn` depends on
  `rp-expl-trust-all`), guarantees-registry synced with `ca-05`/`ca-08` reality.
- **Publication realism**: single push to `origin/dev`, no `main`/PR, plan/ gitignored,
  consumer-maven modeled as `~/.m2` SNAPSHOT resolution requiring the install prelude —
  all verified against `expl/consumer-maven/pom.xml` and CI prelude commands.

## Open questions / unverified assumptions

- Whether the implementer might "rescue" ca-04 by doing expl `.java` edits early is moot:
  the unfiltered grep still catches expl `.md` files, so the acceptance text must change
  regardless.
- `L1ConsumerBootstrapTest` runtime behavior under the new packages is proven only at
  ca-09 (carried from round 1; unchanged).
