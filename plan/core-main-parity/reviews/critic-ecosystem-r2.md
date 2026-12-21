# Critique — core-main-parity — lens: ECOSYSTEM CORRECTNESS (round 2)

- Lens: ecosystem correctness — core `origin/main` (`1121ceb`) API surface vs. SDK integration contracts; CI/core-checkout implications; plan-vs-core semantic consistency after round-1 revision.
- Reviewed: `PLAN.md`, `sections/{core-adoption,repo-parity,step-decomposition}.md`, `research/{core-main-changes,sdk-current-state,core-repo-template}.md`, `STATUS.md`, and all five r1 reviews, as of 2026-12-17 (plan `STATUS: IN_REVIEW`).
- Verified against: live git state of `/home/main/Projects/Repositories/own/sdks/core`, core sources (`ModuleManager.java`, `ModuleManagerModule.java`, `ClientsModule.java`, `ClientsModuleBuilder` consumers, `NetworkSecretsLoaderModule.java`, `NetworkRequestSenderModule.java`), and SDK test sources (`InfrastructureSecretsLoaderTest.java`, `HttpClientsFallbackHandlerTest.java`).

## Verdict: APPROVE

All three round-1 ecosystem findings are resolved, and every load-bearing ecosystem claim in the revised plan re-verifies against the actual core `main` tree and SDK sources. No new ecosystem contradictions were introduced by the revision. Two low-severity stale-text notes remain in section files; neither affects the consolidated step machine or any implementer path, so they do not block approval.

## Round-1 finding resolution check

### 1. ca-01/D8 contradiction — RESOLVED

- `PLAN.md` lines 24, 34, 114-115, 168-173, 173 (D8) now uniformly prescribe the in-place build `mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests`, with temp clone only as fallback.
- `sections/step-decomposition.md` ca-01 (lines 37-50) matches: in-place build, `git rev-parse HEAD` → `8aced6a` gate, `git status --short` clean-tree gate, `touches` limited to `target/` artifacts.
- `sections/core-adoption.md` ca-01 (lines 211-226), its §5 verification block (lines 323-330), §6 risk (line 367), and open question 3 (line 378, marked RESOLVED) were all rewritten to the same in-place procedure; grep for `/tmp`/clone instructions across `PLAN.md` + `sections/` returns only fallback mentions.
- Independent re-verification this round: `git -C core rev-parse origin/main` = `1121ceb18ce…`, `HEAD`/`dev` = `8aced6a7696…`, `git diff --stat 8aced6a..origin/main` empty (tree-identical claim CONFIRMED again), `git status --short` shows only `?? orch/`. The plan's premise is still true at review time.

### 2. `ARE_SET` guard — RESOLVED

- `sections/core-adoption.md` §2.2 (line 108) now mirrors core verbatim: honor the three `*_FALLBACK_ENABLED` flags only when `clientsModule != null && clientsModule.ARE_SET`, else secure defaults `custom=true, default=true, trustEveryOne=false`.
- Verified against `core/.../loaders/remote/secrets/NetworkSecretsLoaderModule.java` (~lines 28-37): identical guard and identical secure defaults.
- `ClientsModule` semantics confirmed: no-arg constructor sets `ARE_SET=false` with exactly the secure defaults (`ClientsModule.java:49-75`); every full constructor sets `ARE_SET=true` (`:255`). So a non-`ARE_SET` module cannot carry non-default flags today — the plan's "behavior-equivalent but literal parity" framing is accurate.
- ca-05 title, inputs, and acceptance (step-decomposition lines 96-110) all carry the `ARE_SET` guard and add the "non-`ARE_SET` `ClientsModule` → secure defaults" test case, which is implementable via `new ClientsModule()`.

### 3. `ModuleManager.setClientsModule` test seam — RESOLVED

- §2.2 (line 112), §3.3 (line 193), §6 risks (line 370), ca-05 acceptance (lines 107-108), and `PLAN.md` open question 3 (line 180, marked RESOLVED) all cite the verified seam.
- Re-verified: `ModuleManager.getClientsModule()`/`setClientsModule()` are public (`ModuleManager.java` ~241-244, ~284-285); `InfrastructureSecretsLoaderTest.java:60-75` does save `previousClientsModule` and install `new ClientsModule(...)` exactly as cited; the three named tests exist at `HttpClientsFallbackHandlerTest.java:58,76,152`.
- `seedDefaults()` non-reseeding of `ClientsModule` (so post-reset `getClientsModule()` is null → secure defaults) is correctly stated and consistent with the fixed-root/registry clearing semantics verified in `ModuleManagerModule.resetForTests()` (~547-570).

### 4. `ClientsModule`/`trySend` contract notes — RESOLVED

- `sections/core-adoption.md` §2.5 advisory (line 140) records that the 2-arg `NetworkRequestSenderModule.trySend` hard-requires a registered `ClientsModule`; verified at `NetworkRequestSenderModule.java` ~293-299 (returns `ProcessingResult.error` when `getClientsModule()` is null).
- The precondition propagates correctly into `PLAN.md` §Data contracts (line 84) and into step `docs-api-components` inputs/acceptance (`step-decomposition.md` lines 297-304), which require the infra-plane-adapter page to document it. No orphaned handoff.

## Regression / new-contradiction scan

- Wave map (W0-W9) re-checked against every `depends_on` edge: `ca-01→ca-02→ca-03→ca-04→{ca-05,ca-06}→ca-07`, `repo-root-parity→docs-tooling→docs-evergreen-skeleton→docs content→docs-root-polish`, `ci-verify-parity+docs-tooling+build-quality-profiles→ci-docs-vuln-jobs`, `build-quality-profiles→build-release-engineering`, expl chain into `expl-consumer-maven→docs-guides→final-gate` — all edges map to earlier-or-equal waves; no same-wave `touches` overlap introduced.
- The r1 verification-lens blocking finding (OWASP lane missing the core SNAPSHOT prelude) is resolved consistently across `PLAN.md` line 66, `repo-parity.md` §2 (lines 131-140), and `ci-docs-vuln-jobs` (lines 264-277): unpublished `2.0.0-beta-01-SNAPSHOT` (no `<repositories>`/`distributionManagement` in either pom) makes the prelude genuinely required — ecosystem-correct.
- Commit-split wording (PLAN.md lines 150-158) now correctly mandates the main+test import migration as ONE commit — no non-compiling intermediate.
- `ca-05` descope path is consistently recorded in `ca-05`, `ca-07` (`depends_on` note, line 131), and PLAN.md D1.

## Findings (non-blocking)

1. **LOW — stale `depends_on` in section-local ca-06.** `sections/core-adoption.md` §4 ca-06 (line 292) still declares `depends_on: [ca-03]`; the consolidated `sections/step-decomposition.md` ca-06 (line 117) declares `[ca-04]`. Effective ordering is identical (ca-04 depends on ca-03, and the section's own wave-map note at line 315 already serializes ca-04→ca-06 because both may touch `L1AppStarterTest.java`), so no implementer can mis-order — but the section file disagrees with the canonical machine. Suggested tidy: align the section's `depends_on` to `[ca-04]` or add a "superseded by step-decomposition.md" header note. Not blocking.
2. **LOW — resolved open question retained in `repo-parity.md` §10.** Lines 784-790 still present "pin `ref:` in the core checkout?" as an OPEN QUESTION for the orchestrator; PLAN.md D3 (line 168) resolved it (no pin; single-push publication means the final tree contains the import migration before CI first runs on `dev`). The substance is correct — core `main` = `1121ceb` is the intended CI target and `[main, dev]` triggers are required — only the "unresolved" framing is stale. Non-blocking; the consolidated step `ci-verify-parity` does not carry the question.
3. **INFO — ca-01 anchors equality via HEAD, not a tree diff.** Acceptance checks `rev-parse HEAD` == `8aced6a` plus clean `git status`, which pins the orchestrator-verified tree-equal commit; adequate for this wave. If `origin/main` advances before execution the plan needs re-baselining regardless of which check runs. No change required.

## Open questions / unverified assumptions

- None blocking for this lens. `NVD_API_KEY` secret presence on the SDK repo remains unverified (PLAN.md open question 5) — correctly recorded as latent-CI risk, not an ecosystem-correctness defect.
- Core contracts cited by line number may drift a few lines on future core commits; all were verified at `1121ceb`/`8aced6a` as the plan pins.

## Recommendation

Approve for the ecosystem-correctness lens. The two LOW items are cosmetic staleness in section files superseded by the consolidated step machine and PLAN.md decisions; they can be folded into any final planner polish without another critique round. If the orchestrator prefers zero stale text, a single annotation pass over `core-adoption.md` §4/§6 and `repo-parity.md` §10 suffices — no re-review of substance needed.
