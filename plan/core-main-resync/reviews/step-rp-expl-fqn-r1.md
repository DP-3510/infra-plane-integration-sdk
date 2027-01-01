# Review — step rp-expl-fqn (round 1)

- Step: `rp-expl-fqn` (stage: expl)
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED** (with recorded external-fallout caveat on the `check-docs.sh` acceptance — see Findings)

## Evidence inspected

### Diff review (`git status --short expl/` + `git diff expl/`)

`git status --short -- expl/` shows:

- `M` expl/README.md, expl/access-policy/README.md, expl/remote-config/README.md,
  expl/remote-report/README.md, expl/downstream/integration-expectations.md,
  expl/consumer-maven/src/main/java/consumer_example/Main.java,
  expl/consumer-maven/src/test/java/consumer_example/L1ConsumerBootstrapTest.java
- `D expl/downstream/l2-service-wiring.example.java` + `?? expl/downstream/L2ServiceWiringExample.java`
  (the external rename — see anomaly disposition below)
- `M expl/environment/vault-mtls.env.example`, `M expl/vault/vault-expectations.md` — these
  belong to already-APPROVED sibling `rp-expl-trust-all` (shared working tree, expected).

All FQN edits are correct: every `tools.infra_plane.main.InfraPlaneAdapter` reference became
`tools.adapters.infra_plane.InfraPlaneAdapter`, matching the actual post-ca-03 package
(`tools/adapters/infra_plane/InfraPlaneAdapter.java`). No expl reference to `tools.clients.*`
or `tools.network.*` FQN was needed (expl docs mention `HttpClientsFallbackHandler` by simple
name only — verified by grep). Filename-link fallout from the rename was consistently updated
in `expl/README.md` (tree listing :49 + link :126) and
`expl/downstream/integration-expectations.md:91`.

### Independent verification (evidence produced by reviewer, not reused)

- `grep -rn "tools\.clients\|tools\.infra_plane" expl/` → **empty** (exit 1). Also grepped
  `infra_plane\.main` → empty.
- `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify` → **BUILD SUCCESS** (5.517 s,
  finished 2026-12-17T22:19:58+01:00), **Tests run: 2, Failures: 0, Errors: 0, Skipped: 0**
  (`consumer_example.L1ConsumerBootstrapTest`) — proves the moved-package import resolves
  against the installed `2.0.0-beta-01-SNAPSHOT`.
- `git diff --check -- expl/` → clean (exit 0).
- `bash tools/docs/check-docs.sh` → **exit 1**, but the ONLY failure is
  `docs/guides/getting-started.md:144` → `../../expl/downstream/l2-service-wiring.example.java`
  (target not found). markdownlint: 0 issues in 133 files; internal link check otherwise clean
  (one pre-existing KNOWN-VIOLATION in frozen `docs/2.0.0/`).
- Rename integrity: `git show HEAD:expl/downstream/l2-service-wiring.example.java` diffed
  against `expl/downstream/L2ServiceWiringExample.java` → **identical except line 12**, the
  FQN import (old → new). `public class L2ServiceWiringExample` (:24) matches the new
  filename. `expl/downstream/` has no pom — the file is non-compiled documentation
  (integration-expectations.md:91-92 states this explicitly); `expl/consumer-maven` is a
  separate module that does not include it.
- Repo-wide old-filename sweep: `grep -rn "l2-service-wiring"` → remaining hits only in
  `docs/guides/getting-started.md:144` and `docs/architecture/README.md:25` (both `docs/`,
  outside this step's touches).

## Acceptance criteria assessment (PLAN.md rp-expl-fqn)

1. `grep -rn "tools\.clients\|tools\.infra_plane" expl/ --include='*.java' --include='*.md'`
   prints nothing → **PASS** (verified; in fact zero hits across all expl file types).
2. consumer-maven compile proven by `clean verify` → **PASS** (independently re-run, green).
3. `bash tools/docs/check-docs.sh` exits 0 → **literal FAIL, judged PASS under the
   external-fallout caveat**: the sole broken link is `docs/guides/getting-started.md:144`,
   caused by an external actor's mid-run rename outside this step's touches. Every expl-side
   reference was fixed by this step; zero defects attributable to the step's own edits.
   See non-blocking observation O1 — the residual must be closed before the initiative's
   `ca-09` final gate.

## Findings

No blocking findings.

## Non-blocking observations

- **O1 — residual docs/ fallout is tracked but its owner needs a touches amendment.**
  `docs/guides/getting-started.md:144` (broken link, fails check-docs.sh) and
  `docs/architecture/README.md:25` (stale code-span mention) are recorded in the STATUS.md
  deviation log and are nominally `rp-docs-fqn` fallout. However, `rp-docs-fqn`'s declared
  `touches` in PLAN.md:523 do NOT list either file — its `check-docs.sh exits 0` acceptance
  cannot pass without editing `getting-started.md:144`. Orchestrator should amend
  `rp-docs-fqn` touches (or issue a sanctioned micro-fix) before that step runs.
- **O2 — anomaly disposition: KEEP the rename.** The external rename
  `l2-service-wiring.example.java` → `L2ServiceWiringExample.java` is acceptable and should
  not be reverted: the declared class name matches the new filename, the file is
  non-compiled documentation, all expl-side references were updated consistently, and the
  only remaining fallout is the two `docs/` references already assigned to `rp-docs-fqn`.
  Reverting would re-break the (now consistent) expl/README + integration-expectations
  links and discard a legitimate improvement.
- **O3 — scope note.** `expl/environment/vault-mtls.env.example`, `expl/vault/vault-expectations.md`,
  and the trust-all paragraph of `expl/downstream/integration-expectations.md` in the same
  diff belong to APPROVED `rp-expl-trust-all` (shared working tree); this step's own edits
  to that file are the FQN import string + the :91 link only, per its "FQN strings only"
  touches split. No overlap violation.

## Second pass required?

No — unless the orchestrator rules the `check-docs.sh` acceptance unsatisfiable in the
shared-tree state, in which case only O1's touches amendment is needed (no rework of this
step's output).
