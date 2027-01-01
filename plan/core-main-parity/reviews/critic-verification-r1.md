# Critic review — VERIFICATION AND PUBLICATION REALISM

- Initiative: `core-main-parity`
- Reviewed plan version: `PLAN.md` + `sections/{core-adoption,repo-parity,step-decomposition}.md` + `STATUS.md` as of 2026-12-16 (STATUS: IN_REVIEW)
- Lens: verification-command exactness/discovery, gate sufficiency, publication realism (split commits, `origin/dev` push, no `main` promotion)
- Verdict: **CHANGES**

## Findings (by severity)

### 1. BLOCKING — `vulnerability-scan` OWASP lane cannot resolve the core SNAPSHOT in CI

- **Plan locations:** `PLAN.md` §Proposed structure (CI bullet), §Ecosystem integration; `sections/repo-parity.md` §2 (`vulnerability-scan` job description); `sections/step-decomposition.md` step `ci-docs-vuln-jobs` (outputs/acceptance).
- **Evidence:** The SDK pom depends on `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` (`infra-plane-integration-sdk/pom.xml:72-75`). Neither pom declares `<repositories>` or `distributionManagement` (verified: `grep` on both poms), so this SNAPSHOT exists only in local `~/.m2` — it is not resolvable from any remote repository. The existing `verify` job solves this with the core checkout + `mvn -B -ntp -f core-repo/core/pom.xml clean install -DskipTests` prelude (`.github/workflows/ci.yml`, "Checkout core"/"Install core" steps), which the plan correctly preserves **only in the `verify` job**. The plan ports core's `vulnerability-scan` job verbatim: Trivy fs scan → NVD_API_KEY gate → OWASP `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml verify -Psecurity-scan -Dmaven.test.skip=true` on schedule/dispatch. Core's own job needs no Maven prelude (self-contained build); the SDK's does — `dependency-check-maven` resolves the project's dependency tree, which includes the core SNAPSHOT. On the weekly cron (`'0 5 * * 1'`) or manual dispatch with `NVD_API_KEY` set, the OWASP lane will fail dependency resolution and turn the scheduled CI run red. The plan's acceptance for `ci-docs-vuln-jobs` ("workflow YAML contains both jobs…") is inspection-only and would not catch this.
- **Required correction:** Extend `ci-docs-vuln-jobs` (and `sections/repo-parity.md` §2) to add the same core checkout + `mvn … clean install -DskipTests` prelude to the `vulnerability-scan` job, gated by the same condition as the OWASP steps (`steps.nvd-key.outputs.available == 'true' && (github.event_name == 'schedule' || github.event_name == 'workflow_dispatch')`) plus the `setup-java` step that already carries that `if:`. Add an acceptance line noting the prelude is required because the SNAPSHOT is not published. Trivy itself needs no Maven resolution and can stay ungated.

### 2. MODERATE — Commit split can produce non-compiling intermediate commits

- **Plan location:** `PLAN.md` §Publication plan, item 2: "`fix:`/implementation — `interfaces.*` import migration (main + tests may be one or two commits)."
- **Evidence:** `ca-02` (main imports) and `ca-03` (test imports) are mutually dependent: migrating only `src/main` leaves `src/test` with 14 flat imports that fail `test-compile`; migrating only `src/test` fails earlier at main `compile`. There is no ordering of the two halves that compiles. Because publication is a single push to `origin/dev` (decision D3), CI will not catch this, but "compiled at each commit" is violated for bisectability and for anyone checking out an intermediate commit.
- **Required correction:** Require the main+test import migration to land as ONE commit (or explicitly record in the publication plan that intermediate commits are not independently compilable and why that is accepted). The same check should be applied to the rest of the split: e.g., commit 4 bundles pom profiles + `tools/docs` + CI workflow — internally consistent only if the CI `docs` job and `tools/docs` land in the same commit (they do per the current grouping; state this explicitly). Commit 7 ("test:/tests — test-tier adoption and verification artifacts where separable") is vague and overlaps commits 3/4 content; tighten its scope or fold it into the commits that actually contain that work.

### 3. MODERATE — Markdown-lint blast radius is undocumented for non-`docs/` files

- **Plan locations:** `sections/repo-parity.md` §4 (`tools/docs` port), §5 (`expl/`); `sections/step-decomposition.md` steps `repo-root-parity`, `expl-downstream-vault`, `expl-consumer-maven`, `docs-root-polish`.
- **Evidence:** `tools/docs/list-md-files.sh` emits **every** committable `.md` repo-wide (`git ls-files '*.md'` + untracked non-ignored), and `check-docs.sh` runs markdownlint + internal-link check + mermaid on all of them. Freshness is scoped to `docs/**` only (`check-freshness.py:310`), but style/link lint is not. Consequences the plan does not state:
  - `expl-downstream-vault` and `expl-environment-templates` land in wave W3, **before** `docs-tooling` (W4) exists; their `.md` outputs are untracked-but-not-ignored, so the `docs-tooling` acceptance (`bash tools/docs/check-docs.sh` exits 0 on the current tree) will lint expl docs written without knowledge of the lint rules.
  - `expl-consumer-maven` (W6) rewrites `expl/README.md`; `repo-root-parity` (W3) creates `AGENTS.md` and rewrites `STYLE_GUIDE.md`; `docs-root-polish` edits root markdown — all become lint inputs from `docs-tooling` onward, yet no step's acceptance or inputs mention "markdown must be lint-clean" except the docs-area steps.
- **Required correction:** Add an explicit convention (PLAN.md §Conventions or `sections/repo-parity.md` §4) that every `.md` file added or edited by any step — including `expl/**`, root files, and `AGENTS.md` — must pass `bash tools/docs/check-docs.sh` once the gate exists; add a matching acceptance note to `expl-downstream-vault`, `expl-consumer-maven`, `repo-root-parity`, and `docs-root-polish` (the last already has it).

### 4. MODERATE — Frozen `docs/2.0.0/` lint-cleanliness against the ported config is assumed, not verified

- **Plan locations:** `sections/repo-parity.md` §3.1/§4; step `docs-tooling` acceptance.
- **Evidence:** Core's `.markdownlint-cli2.jsonc` carries per-file overrides for defects found in *core's* corpus (`docs/core/http-clients.md`, `docs/api/components/ProcessingResult.md`) in addition to the `docs/2.0.0/**` block relaxations. The plan correctly drops core-specific overrides but assumes SDK's frozen `docs/2.0.0/**` passes with only the block relaxations — unverified, since SDK's 2.0.0 content differs from core's. If it fails, `docs-tooling` acceptance (`check-docs.sh` exits 0 on the current tree) blocks W4 and everything downstream; the plan's only remedy mentioned is "add an SDK-scoped override with justification," which is fine but should be a stated fallback, not a surprise.
- **Required correction:** State explicitly in `docs-tooling` that pre-existing lint violations in `docs/2.0.0/**` (or any other pre-existing file) are resolved by justified SDK-scoped overrides recorded in `.markdownlint-cli2.jsonc` comments — matching how core handled its corpus — rather than by editing frozen content. Optionally recommend running `npm ci --prefix tools/docs && bash tools/docs/check-docs.sh` once during planning to size the override set.

### 5. MINOR — Stale ca-01 instructions remain in `sections/core-adoption.md`

- **Plan locations:** `sections/core-adoption.md` §4 step `ca-01` (temp-clone default), §5 verification block (clone commands), §6 open question 3; vs. consolidated `sections/step-decomposition.md` step `ca-01` and PLAN.md decision D8 (in-place build of `/home/main/Projects/Repositories/own/sdks/core/core/pom.xml`).
- **Evidence:** The consolidated step file says "Planner resolutions applied" and correctly overrides the section, but the section text still instructs a temp clone at `/tmp` and lists the snapshot-source question as unresolved. A fresh-context implementer reading the section could follow the stale path. (The in-place choice itself is sound: I verified `git diff 8aced6a origin/main` is empty — tree equality claim holds — and `git status` shows only untracked `orch/`/ignored artifacts; `core/japicmp-baseline.sh` exists and the baseline is generated during the build via `exec-maven-plugin` at `post-integration-test`, so `clean install -DskipTests` is self-contained.)
- **Required correction:** Orchestrator should annotate `sections/core-adoption.md` §4/§5/§6 as superseded by `step-decomposition.md` ca-01 / PLAN.md D8 (one-line note suffices; sections are planner artifacts, not immutable).

### 6. MINOR — Verification-plan completeness nits

- `final-gate` / PLAN.md run `git diff --check`, which does not cover untracked new files; whitespace defects in new files are only caught post-commit by CI's `git diff --check "$base_sha...HEAD"`. Acceptable (CI is the real gate), but the plan could add `git add -A --dry-run`-style intent or note the reliance on CI. Non-blocking.
- `repo-parity.md` §4 and `step-decomposition.md` `docs-tooling` inputs say "8 tracked files" but list 9 (`git ls-files tools/docs/` shows 9 including `README.md`). Cosmetic.
- `expl/consumer-maven` is verified only locally (`final-gate`); no aggregator pom means CI never builds it. Same shape as core presumably, but worth one line in the plan acknowledging CI does not exercise it.
- Verified correct and requiring no change: `-f infra-plane-integration-sdk/pom.xml` paths (no root aggregator — confirmed), core install command path `core/core/pom.xml`, Java 21/Maven ≥3.8 enforcer match, `npm ci --prefix tools/docs` + `bash tools/docs/check-docs.sh` exactness (matches `core/.github/workflows/ci.yml` docs job verbatim), Node 22 + python3 prerequisites noted, `package-lock.json` regeneration requirement present, `[main, dev]` triggers + `permissions: contents: read` + `fetch-depth: 0` whitespace gate match core, weekly cron `'0 5 * * 1'` matches, push-once-to-`origin/dev` with no `main` promotion is correct per repo rules, commit-message style (capitalized sentence + period) matches house style.

## Open questions / unverified assumptions

- Whether `NVD_API_KEY` repo secret is actually configured on the SDK repo — if it is not, the OWASP lane never runs and finding 1 is latent rather than active; the fix is still required before the secret is added or before the schedule fires.
- Local toolchain for docs gate (Node 22, python3, Chrome via puppeteer) is assumed present per plan notes; not verified in this review.
- `git diff --stat 8aced6a origin/main` empty was verified by me; the orchestrator's broader tree-equality claim is taken as stated.

## Round recommendation

Another critique round is **required** after planner revision: finding 1 changes the `ci-docs-vuln-jobs` step contract and workflow design, and findings 2–4 change publication-plan and cross-step conventions; a re-review should confirm the corrections.
