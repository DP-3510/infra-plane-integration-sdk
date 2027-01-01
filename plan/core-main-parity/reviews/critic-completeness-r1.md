# Critique — critic-completeness-r1

- Lens: **COMPLETENESS AGAINST THE TASK**
- Reviewed plan: `plan/core-main-parity/` (PLAN.md + `sections/{core-adoption,repo-parity,step-decomposition}.md` + `research/*`), dated 2026-12-16/17, STATUS `IN_REVIEW`.
- User task under review: "read latest changes of core on main branch, update sdk code impl to use all core latest features, organize entire sdk repo as same as core in sense of tests/docs/etc, changes on dev via split commits and push."

## Verdict: CHANGES

The plan is substantially complete — every user-requested area is mapped to steps — but a small set of correctness/completeness defects must be fixed before approval. None require redesign; all are planner edits.

## Coverage audit (what was verified as covered)

- **Core `main` delta**: `research/core-main-changes.md` §2.2 catalogs all 30+ post-baseline commits; compile-breaking import split → `ca-02`/`ca-03`; `resetForTests()` → `ca-04`; fallback flags → `ca-05` (approval-gated D1); command surface → `ca-06`; inherited behaviors (retry knobs, body caps, secret-store hardening, OOM) → §2.4–2.6 with docs handoffs into `docs-reference-testing-development`.
- **Deferred core features** all carry rationale: log interceptors, registry stores, execution/perf framework (`core-adoption.md` §2.7), JMH/jcstress/PIT/fault-injection/japicmp (`repo-parity.md` §7, D4).
- **Repo parity**: all 12 gaps from `research/sdk-current-state.md` §2.5 / `core-repo-template.md` §2.6 map to steps — dependabot fix, CI `dev` triggers + whitespace gate + docs/vuln jobs, `.gitignore`, `AGENTS.md`, `STYLE_GUIDE.md`, `tools/docs` + markdownlint, evergreen docs tree, `expl/` full tree incl. SDK-domain remote-config/report/access-policy, test-tier profiles, release/SBOM/central-publishing/security-scan, README/RELEASING/CHANGELOG polish. Docker stub decision documented (`repo-parity.md` §6).
- **Publication**: `PLAN.md` §Publication + D2/D3 — split logical commits on `dev`, single push to `origin/dev` after `final-gate`, explicit no-`main`/no-PR non-goal. Consistent with the dev-first repo rule.
- **Step machine**: 24 steps, wave map internally consistent; `touches` domains disjoint within waves; dependency chain sound (`ca-01→…→ca-07`, tooling→docs skeleton→content→polish→final-gate).

## Findings (by severity)

### 1. Medium — Core dev-wave changes without an explicit adopt/defer/inherit disposition

**Location**: `sections/core-adoption.md` §2 (decisions) and §2.7 (deferrals); `PLAN.md` §Confirmed scope ("every core `main` change relevant to SDK consumption is catalogued … document deferrals for irrelevant ones").

**Evidence**: `research/core-main-changes.md` §2.2 lists commits the plan never mentions again:

- `28e5b42` **Async file logging with bounded queue (`AsyncFileLogSinkModule`)** and `5617723` "Restored perf typed modules after file logging rebuild tests" — appear only in research; grep for `async|file.?log` across `sections/` + `PLAN.md` returns zero hits. Not adopted, not deferred, not recorded as inherited.
- The execution/lifecycle/registry hardening cluster (`12ef508`, `1de1c8c`, `366973c`, `3378d64`, `bce099b`, `4f6d387`, `29024b0`, `0f5e592`, `5cfce1b`, `dfb5b79`, `d079cc7` universal-registry rebuild) is partially covered only where SDK-visible (§2.3–2.7); there is no catch-all statement that these are core-internal and inherited with no SDK surface.

The user's ask is "use **all** core latest features"; the plan's own scope promise is that every relevant change is catalogued *and* dispositioned. A reader cannot tell whether async file logging was considered and rejected or simply missed.

**Required correction**: add to `core-adoption.md` §2 (or §2.7) an explicit disposition for `AsyncFileLogSinkModule`/async file logging (almost certainly "inherited from core, no SDK surface — SDK does not configure file sinks"), plus a one-line catch-all covering the remaining core-internal hardening commits as inherited-with-no-SDK-surface, mirroring the §2.6 OOM treatment. Update `PLAN.md` §Current-state/decisions only if the disposition changes scope.

### 2. Low — Dangling step id `build-security-scan` in `repo-parity.md` §8

**Location**: `sections/repo-parity.md:418` and `:445`.

**Evidence**: `ci-docs-vuln-jobs` declares `depends_on: [ci-verify-parity, docs-tooling, build-security-scan]`, but no step with id `build-security-scan` exists; the actual step is `build-quality-profiles` (which owns the `-Psecurity-scan` pom profile). The consolidated `sections/step-decomposition.md:249` already uses the correct id `[ci-verify-parity, docs-tooling, build-quality-profiles]`, so the machine is right and only the source section is stale.

**Required correction**: fix the two references in `repo-parity.md` §8 to `build-quality-profiles` (or add a note that §8 ids were superseded by the consolidation) so the section file is not internally inconsistent with the step machine.

### 3. Low — `expl/environment/` template coverage thinner than core's scenario set

**Location**: `sections/repo-parity.md` §5 (`expl/environment/` lists `sdk-bootstrap`, `vault-secrets`, `remote-config-report` templates) vs `research/core-repo-template.md` §2.3 (core ships `basic-bootstrap`, `plain-http`, `file-logging`, `vault-mtls`).

**Evidence**: core's templates encode transport/security scenarios (`plain-http`, `vault-mtls`). The SDK's `INFRASTRUCTURE_SERVER_PROTOCOL`/vault gating makes plain-vs-TLS and vault-mTLS variants plausibly relevant; the plan covers vault but has no plain-http/mtls scenario template. `file-logging` is core-runtime and reasonably out of scope.

**Required correction**: either add a plain-http (or protocol-variant) `.env.example` to `expl-environment-templates` outputs, or record an explicit deferral rationale (e.g., "protocol choice is a consumer/deployment concern covered by `sdk-bootstrap.env.example`") in `repo-parity.md` §5/§10. This is a judgment call, not a defect — but "organize as same as core" argues for a recorded decision either way.

### 4. Info — `ca-01` builds inside the authorized read-only research root

**Location**: `sections/step-decomposition.md` Step `ca-01` (touches `target/` inside `/home/main/Projects/Repositories/own/sdks/core/core/`); supersedes `core-adoption.md` §ca-01's temp-clone default via PLAN.md D8.

**Assessment**: the orchestrator verified local core `dev` tree == `origin/main` `1121ceb`, and acceptance re-confirms HEAD plus clean `git status`. This is probably acceptable, but it writes build artifacts into a root designated read-only and rests on an equality claim the step itself does not re-verify (it checks HEAD commit, not tree diff). Not blocking for the completeness lens; flagged so the ecosystem/verification critics and orchestrator can decide whether to restore the temp-clone default or add a `git diff` tree-equality check to acceptance.

## Open questions / unverified assumptions

- Whether the orchestrator's "tree-verified equal" claim for local core `dev` vs `origin/main` `1121ceb` still holds at execution time — `ca-01` acceptance partially covers this (see finding 4).
- D1 (HTTP fallback flag-gating) remains the only behavior-changing decision awaiting approval; correctly gated, not a completeness defect.
- Deferred items (japicmp D4, test package mirroring D9, npm dependabot D5, JMH/jcstress/PIT/fault-injection) all have recorded rationale — consistent with the intake-confirmed "adopt compatible, defer irrelevant" scope.

## Recommendation to orchestrator

Planner revision round: apply findings 1–3 (all small documentation/plan edits; no step restructuring needed). After revision, a focused re-critique of the completeness lens is sufficient — no full re-review required unless the dispositions in finding 1 expand scope.
