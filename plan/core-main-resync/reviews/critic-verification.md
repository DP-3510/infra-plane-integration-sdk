# Critic verdict — verification & publication realism

- Lens: verification and publication realism.
- Reviewed: `plan/core-main-resync/PLAN.md` (verification plan §"Verification plan", publication
  plan §"Publication plan", step acceptances for `ca-*`/`rp-*`) + `sections/core-adoption.md`,
  `sections/repo-parity.md`. Plan STATUS: DRAFT, last-updated 2026-12-17.
- Repo evidence root: `/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk`
  (branch `dev` @ `f66a1a4`, clean tree) and read-only `/home/main/Projects/Repositories/own/sdks/core`.

## Verdict: CHANGES

The verification commands are real and match CI, and the publication split is largely coherent,
but two defects must be corrected: a live doc FQN is owned by no step and escapes the grep gate,
and the planned commit messages use conventional-commit prefixes that contradict this repo's
commit-message convention.

## Findings (ordered by severity)

### 1. MAJOR — `STYLE_GUIDE.md:237` keeps a stale `tools.clients` FQN; no step owns it and the grep gate cannot see it

- **Plan location**: `PLAN.md` §"Proposed structure"/`rp-docs-fqn` touches (PLAN.md:491),
  verification-plan static gate (PLAN.md:574), `sections/core-adoption.md` §5 handoff list.
- **Evidence**: `grep -rln "tools\.infra_plane\|tools\.clients" --include='*.md' .` over the repo
  returns `STYLE_GUIDE.md` and `CHANGELOG.md` in addition to the `docs/**`/`expl/**` files the
  plan enumerates. `STYLE_GUIDE.md:237` contains a live import example
  `import io.github.dp3510.infra_plane_integration_sdk.tools.clients.HttpClientsFallbackHandler;`
  — a class that moves to `tools.network` in `ca-03`. It appears in **no** step's `touches`
  (`rp-docs-fqn` covers only `docs/**`; `rp-expl-fqn` covers only `expl/**`), and the acceptance
  grep `grep -rn "tools\.clients\|tools\.infra_plane" docs/ expl/ ...` (PLAN.md:574) cannot
  detect it because it never scans root-level `*.md`. `CHANGELOG.md:96` is a historical entry
  and may legitimately keep the old FQN, but that exemption is not recorded anywhere.
- **Correction required**: add `STYLE_GUIDE.md` to `rp-docs-fqn`'s touches (it is a live style
  doc, not frozen) or record an explicit exemption in the step/`STATUS.md`; extend the static
  FQN gate to cover all committable `*.md`/`*.java` repo-wide minus `docs/2.0.0/**`, `plan/`,
  and explicitly exempted historical lines (e.g. `CHANGELOG.md` history), so the acceptance
  criterion actually proves "no live reference to the old packages".

### 2. MODERATE — Planned commit messages use `refactor:`/`feat:`/`test:`/`docs:` prefixes that violate repo commit convention

- **Plan location**: `PLAN.md` §"Publication plan" commits 3–8 (PLAN.md:602–618).
- **Evidence**: `git log --format=%s -50` in this repo shows **zero** conventional-commit
  prefixes; every message is a bare capitalized English sentence ending with a period
  ("Relicensed under Apache License 2.0.", "Added expl examples and environment templates.",
  "Adopted core test isolation and flag-gated HTTP fallback."). The DP-3510 style rule states
  commit messages are "short capitalized English sentence ending with a period". The plan's own
  commits 1–2 follow this; commits 3–8 do not.
- **Correction required**: rewrite commit messages 3–8 as plain capitalized sentences
  (e.g. "Reorganized tools packages to core taxonomy and mirrored the test tree.",
  "Required the trust-all HTTP client override flag at the SDK fallback use site.",
  "Added colocated tests for uncovered public classes.", "Documented the trust-all double
  opt-in across SECURITY and docs.", "Added core-owned variable pointer pages.",
  "Updated package references across docs and expl.", "Recorded the resync in the
  changelog.") — or record explicit user approval for conventional prefixes as a deviation.

### 3. MINOR — `ca-09` acceptance omits the `npm ci --prefix tools/docs` prelude its own gate requires

- **Plan location**: `PLAN.md` `ca-09` acceptance (PLAN.md:389–393) vs verification plan
  (PLAN.md:569).
- **Evidence**: `tools/docs/check-docs.sh:19-26` invokes
  `tools/docs/node_modules/.bin/markdownlint-cli2` and `check-mermaid.mjs` (which needs the
  mermaid-cli/puppeteer install). The verification plan correctly lists
  `npm ci --prefix tools/docs` first, but `ca-09`'s acceptance criteria jump straight to
  `bash tools/docs/check-docs.sh`. `node_modules/` is gitignored, so a fresh checkout or cleaned
  tree fails the gate for an environment reason, not a docs reason.
- **Correction required**: add `npm ci --prefix tools/docs` as an explicit prelude line in
  `ca-09`'s acceptance (or note it is covered by the verification-plan command block).

### 4. OBSERVATION (non-blocking) — `expl/consumer-maven` compile is only proven at the final gate

`ca-03` knowingly breaks `expl/consumer-maven` (`Main.java:13`,
`L1ConsumerBootstrapTest.java:17` import `tools.infra_plane.main.InfraPlaneAdapter`) and the fix
lands in `rp-expl-fqn` (W6), but the only compile proof is `ca-09`'s
`mvn -f expl/consumer-maven/pom.xml clean verify` (PLAN.md:392). This is acceptable under the
plan's sequential-wave semantics — consumer-maven is outside the SDK reactor so no intermediate
`clean verify` would catch it anyway — but a mistake in `rp-expl-fqn` is discovered only at the
end. Optional hardening: have `rp-expl-fqn`'s own acceptance run
`mvn -f infra-plane-integration-sdk/pom.xml clean install -DskipTests && mvn -f
expl/consumer-maven/pom.xml clean verify` instead of grep-only, since the SDK install prelude is
already mandated. No change required if the orchestrator accepts end-of-line discovery.

### 5. OBSERVATION (non-blocking) — Trust-all OVERRIDE is verified at handler unit level only

`ca-05`'s flag-matrix tests (`HttpClientsFallbackHandlerTest`, no `@Tag`, so
`-Dtest=HttpClientsFallbackHandlerTest` will select it under the pom's
`excludedGroups=slow,concurrency,integration` at pom.xml:152-154) are the right boundary; no
consumer-level end-to-end exercise of the three-flag chain exists, and `L1ConsumerBootstrapTest`
does not set trust-all env vars. This matches the SDK's testing conventions; recorded here so
the gap is a conscious acceptance, not an oversight.

## What was verified as sound (approval rationale for the rest of the lens)

- **Core rebuild command is exact**: `mvn -B -ntp -f .../core/core/pom.xml clean install
  -DskipTests` is byte-identical to the CI prelude (`.github/workflows/ci.yml:62,170`), the pom
  path `core/core/pom.xml` exists, and `-DskipTests` matches CI. Tree-equality re-verification
  (`rev-parse origin/main` → `817ba0a`, `diff --stat origin/main dev` empty) precedes the build
  as required by the read-only-evidence-root rule; `git status --short` afterwards proves no
  tracked writes.
- **SDK gate matches CI**: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify`
  (ci.yml:65) is the real CI command; the nested-pom `-f` form is mandatory (no aggregator —
  verified: only `infra-plane-integration-sdk/pom.xml` and `expl/consumer-maven/pom.xml` exist).
- **Consumer-maven resolution is correctly modeled**: `expl/consumer-maven/pom.xml:26-28`
  depends on `io.github.dp-3510:infra-plane-integration-sdk:2.0.0-beta-01-SNAPSHOT` at compile
  scope with no repository block, so it resolves the locally `mvn install`ed SNAPSHOT from
  `~/.m2` (transitively needing the ca-01 core install). The plan's mandatory
  `clean install -DskipTests` prelude before `clean verify` (PLAN.md:565-566, assumption
  A-int-2) is correct and necessary — without it the example compiles against the stale
  pre-move jar.
- **Docs gate is real and complete**: `tools/docs/check-docs.sh` exists and runs four stages —
  markdownlint-cli2, `check-links.py`, `check-mermaid.mjs`, `check-freshness.py` (freshness
  footers on evergreen `docs/` pages, frozen `docs/2.0.0/**` exempt) — matching the plan's
  claims about `**Last verified:**` footers and frozen-tree exemptions. `npm ci --prefix
  tools/docs` matches ci.yml:93; Node 22 is CI's version.
- **Static gates verified**: `uses:` count is exactly 10 (ci.yml lines 26,49,55,68,82,85,110,
  118,151,163) matching the plan's A-int-1 correction; enforcer `[21,22)` confirmed at
  `infra-plane-integration-sdk/pom.xml:115` vs core's `[21,)` at `core/core/pom.xml:169`;
  `git diff --check` plus CI's `git diff --check "$base_sha...HEAD"` (ci.yml:30-45) confirm the
  plan's note that untracked-file whitespace is only caught post-commit.
- **Gate placement is correct**: pre-change baseline (`ca-02` `clean verify` on the new
  SNAPSHOT before any edit), cheap per-step acceptances, audits as `mvn test` gates, and `ca-09`
  correctly promoted to the initiative final gate covering docs + consumer-maven +
  `git diff --check`.
- **Publication split is coherent**: 9 ordered commits on `dev`, single push to `origin/dev`,
  no `main`/PR — consistent with repo rules and carried-over decisions. Ordering provides APIs
  before dependents (moves → behavior → docs → changelog last). Commit 3 correctly bundles
  `ca-03`+`ca-04`+all Java FQN fallout — I verified the only `.java` files outside `src/`
  referencing old packages are `expl/consumer-maven/.../Main.java`,
  `L1ConsumerBootstrapTest.java`, and `expl/downstream/l2-service-wiring.example.java`, all
  covered — so no committed state references nonexistent packages in compilable code.
  `plan/` is gitignored (`.gitignore:36-37`), so plan artifacts stay local as claimed.
- **`rp-changelog` correctly lands last** with deps extended to `ca-05`/`ca-08`, so entries
  describe landed reality.

## Open questions / unverified assumptions

- `L1ConsumerBootstrapTest` is assumed self-contained (env-map bootstrap, `VAULT_USE=false`,
  `SSL_ENABLED=false`); it was added in `06fb5ab` and presumably passed then, and the package
  move does not change its runtime behavior — but it has not been executed in this session.
- Whether `STYLE_GUIDE.md`/`CHANGELOG.md` are covered by `check-freshness.py`'s footer rules was
  not fully traced; irrelevant to finding 1, which stands on the FQN sweep alone.
