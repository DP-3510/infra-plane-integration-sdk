# Critic verdict — step sizing and dependency correctness

- Lens: step sizing and dependency correctness (fresh-context one-session implementability; wave independence; `depends_on` completeness/acyclicity; ordering soundness).
- Plan reviewed: `plan/core-main-resync/PLAN.md` (STATUS: DRAFT, 2026-12-17), step decomposition §11 plus `sections/core-adoption.md` §7 and `sections/repo-parity.md` §3.
- Evidence root checked: `/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk` @ `f66a1a4` (clean tree).

## Verdict: CHANGES

The decomposition is largely sound — ordering (moves → behavior → audits → docs → changelog → final gate) is correct, the dependency graph is acyclic, and `ca-09` transitively covers all 18 steps. Two dependency/acceptance defects must be fixed before approval, plus three smaller completeness/sizing items.

## Findings (by severity)

### F1 — BLOCKING: `ca-03` acceptance grep cannot pass within its declared touches

- Location: `PLAN.md` Step `ca-03` acceptance (line ~304) and `sections/core-adoption.md` §4.1 post-move grep gate (`grep -rn "tools\.clients\|tools\.infra_plane" src/` → empty).
- Evidence: `ca-03` touches only `src/main/java/**`. The test tree still imports the old FQNs until `ca-04`: verified `grep -rln "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src/test` returns 4 files today (`DocumentsRecoverTest.java`, `RequestsBuilderContractTest.java`, `HttpClientsFallbackHandlerTest.java`, `RequestBodyValidatorTest.java`), e.g. `HttpClientsFallbackHandlerTest` imports `...tools.clients.HttpClientsFallbackHandler`. After `ca-03` moves main classes, those imports dangle and the `src`-wide grep prints hits — the acceptance criterion is unachievable without either editing `src/test` (outside `touches`) or weakening the gate.
- Required correction: scope the `ca-03` grep to `infra-plane-integration-sdk/src/main` (or `src/main/java`), and add the repo-wide `src` grep to `ca-04`'s acceptance (its current gates — `mvn test` + file count — would catch breakage via compilation, but the explicit grep matches the plan's own gate style). Update the same grep in `sections/core-adoption.md` §4.1 for consistency.

### F2 — REQUIRED: `rp-docs-fqn` missing `depends_on: rp-docs-trust-all`

- Location: `PLAN.md` Step `rp-docs-fqn` (`depends_on: [ca-03, ca-05]`).
- Evidence: `rp-docs-fqn` acceptance greps **all** of `docs/` for old FQNs: `grep -rn "tools\.clients\|tools\.infra_plane" docs/ --include='*.md' | grep -v "docs/2.0.0/"` prints nothing. Verified `docs/api/components/HttpClientsFallbackHandler.md:3` still contains `...tools.clients` — that file is deliberately excluded from `rp-docs-fqn` touches and owned entirely by same-wave sibling `rp-docs-trust-all` (cross-track resolution #2). Same-wave steps run sequentially but in unspecified order; if `rp-docs-fqn` executes before `rp-docs-trust-all`, its acceptance fails through no fault of its own. `rp-docs-trust-all`'s own acceptance only greps for `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`, so nothing else backstops the FQN fix in that file except this missing edge.
- Required correction: add `rp-docs-trust-all` to `rp-docs-fqn.depends_on` (keeps W6 membership; just orders the two). Optionally also state in `rp-docs-trust-all` acceptance that the handler page's FQN is updated (its outputs already claim "new-package FQN" but no grep verifies it).

### F3 — REQUIRED (completeness): `rp-docs-fqn` should also depend on `ca-08`; `rp-docs-core-vars` on `ca-06`

- Location: `PLAN.md` Steps `rp-docs-fqn`, `rp-docs-core-vars`.
- Evidence: `rp-docs-fqn` acceptance requires `guarantees-registry.md` rows to reflect "ca-05/ca-08 test reality" (OQ-int-1/OQ-4) but `depends_on` lists only `[ca-03, ca-05]`. `ca-08` (W5) is not reachable transitively — `ca-05` does not depend on `ca-08`. Wave order (W6 after W5) currently saves it, but `depends_on` is supposed to be the complete ordering contract. Similarly `rp-docs-core-vars` documents the non-idempotent retry gate "confirmed by `ca-06`'s recorded decision" yet depends only on `ca-05`; `ca-06` depends *on* `ca-05`, so there is no transitive path — again only wave order saves it.
- Required correction: add `ca-08` to `rp-docs-fqn.depends_on` and `ca-06` to `rp-docs-core-vars.depends_on` (or record an explicit note that wave ordering is the intended mechanism and `depends_on` is intentionally partial — the format contract prefers complete `depends_on`).

### F4 — MINOR: `rp-pom-enforcer` soft-depends on `ca-01` output

- Location: `PLAN.md` Step `rp-pom-enforcer`, wave W0 alongside `ca-01`.
- Evidence: its acceptance runs `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify`, which resolves `core:2.0.0-beta-01-SNAPSHOT` from `~/.m2`. W0 intra-wave order is unspecified; if it runs before `ca-01` finishes, it verifies against the stale SNAPSHOT. Harmless in practice (version unchanged, enforcer change orthogonal, `ca-09` re-verifies everything), but the acceptance as written doesn't prove what it intends at that moment.
- Required correction: either add `depends_on: [ca-01]` (moves it to W1, still parallel-free) or annotate the acceptance that the verify is provisional and `ca-09` is the authoritative gate. Planner's choice; low risk either way.

### F5 — SIZING RISK (planner decision needed): `ca-08` may exceed one focused session

- Location: `PLAN.md` Step `ca-08`, `sections/core-adoption.md` §4.4.
- Evidence: the step audits 24 main classes and must produce colocated `*Test`s for every public class with "real testable behavior", with exemptions only for pure config modules/thin command shells. §4.4 lists ~10 uncovered candidates including the large `InfraPlaneAdapter`; the number and size of new tests is not bounded by the plan — the implementer must both audit and author. Acceptance ("coverage list recorded; no public class silently untested") is verifiable but the workload is data-dependent.
- Required correction (pick one): (a) split into `ca-08a` audit producing the class→test/exemption list (artifact in `STATUS.md`) and `ca-08b` implementing the agreed test set; (b) pre-enumerate in §4.4 the expected new tests and cap the step to that list, everything else exempted by default; (c) explicitly accept the risk with a session-size note. Option (b) is cheapest. Not blocking if the planner judges the candidate set small enough — flagging honestly per the sizing lens.

## What checked out (no action needed)

- **Acyclicity & coverage:** `depends_on` graph is acyclic; `ca-09` (`[ca-07, ca-08, rp-changelog]`) transitively reaches all 18 steps via `rp-changelog`'s extended deps and the `ca-*` chain. Verified by hand-tracing.
- **Wave independence:** W5 (`ca-06`, `ca-08`, `rp-docs-interfaces`, `rp-expl-trust-all`) and W6 (`ca-07`, `rp-docs-trust-all`, `rp-docs-core-vars`, `rp-docs-fqn`, `rp-expl-fqn`) touches are file-disjoint — verified against the actual grep-hit list of old FQNs: `rp-docs-core-vars` (3 new pages + 2 READMEs) shares no file with `rp-docs-fqn` (`variables/infrastructure/README.md`, `variables/core/CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md` are different files from `variables/core/README.md`/`variables/README.md`); `rp-docs-trust-all` vs `rp-docs-fqn` overlap on `HttpClientsFallbackHandler.md` is resolved by explicit ownership. `rp-expl-trust-all` vs `rp-expl-fqn` shared-file conflict on `integration-expectations.md` is correctly serialized.
- **Ordering:** moves (`ca-03`/`ca-04`) before behavior (`ca-05`), audits after, docs after code, `rp-changelog` last, `ca-09` final gate — sound. Commit-boundary rule (moves as one commit before `ca-05`) is consistent with step order.
- **Step sizing otherwise OK:** `ca-03` (8 moves + 3 import edits, exact mapping table in §4.1) and `ca-04` (14 files, per-file destination table in §4.2, helper-import sites enumerated) are large but purely mechanical — acceptable for one session. `ca-04` is the biggest mechanical step; the `-Werror` lint constraint is noted in §4.2. `ca-05` is fully specified (code sketch + 4-case flag matrix). `rp-docs-fqn`/`rp-expl-fqn` are bounded sweeps with explicit file lists. `ca-06`/`ca-07` are read-only audits with exact grep gates.
- **Acceptance criteria:** all steps have observable criteria and exact commands; `ca-09` correctly includes the SDK `clean install` prelude before `expl/consumer-maven` verify (verified necessary — consumer resolves the SDK SNAPSHOT from `~/.m2`). `rp-expl-fqn`'s deferral of compile proof to `ca-09` is explicitly documented and acceptable.

## Open questions / unverified assumptions

- Whether the planner intends `depends_on` to be the complete ordering contract or whether wave position is an accepted implicit dependency (F2/F3 hinge on this; the format contract reads as "complete").
- `ca-08`'s true workload is unknowable until the audit runs — F5 is a risk flag, not a confirmed oversize.
