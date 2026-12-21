# Critic review — CONTRACT IMPLEMENTABILITY (round 2)

- Initiative: `core-main-parity`
- Lens: CONTRACT IMPLEMENTABILITY — whether the revised plan's code/test/docs/build changes are implementable against actual core (`/home/main/Projects/Repositories/own/sdks/core`, HEAD `8aced6a` on `dev`) and SDK contracts without inventing missing APIs.
- Reviewed plan version: `PLAN.md` + `sections/{core-adoption,repo-parity,step-decomposition}.md` dated 2026-12-17 (STATUS: IN_REVIEW, post–critic-round-1 reconciliation).
- Verdict: **APPROVE** (all r1 contract findings resolved; two non-blocking advisories).

## Round-1 finding resolution check

### R1-F1 (ca-05 trust-all test updates) — RESOLVED

`sections/core-adoption.md` §3.3 now names the three affected tests with exact line references — `fallsBackThroughClientsUntilOneSucceeds` (`HttpClientsFallbackHandlerTest.java:57-73`), `reusesEstablishedClientWithoutReprobing` (`:76-92`), `pinnedClientFailureClearsPinAndFallsBack` (`:152-178`) — verified present in the SDK tree. The prescribed fix installs an enabled `ClientsModule` via `ModuleManager.setClientsModule(new ClientsModule(..., true, true, true))` with original assertions preserved; ca-05 acceptance (`sections/step-decomposition.md:105-109`, `core-adoption.md` §4 ca-05) repeats "assertion weakening is a review failure" and defines the D1-rejection descope. Verified the seam end-to-end:

- `ModuleManager.setClientsModule`/`getClientsModule` are public (`core/.../core/ModuleManager.java:241-243, 284-287`); `storeModule` accepts null as a remove (`ModuleManagerModule.java:506-512`), so save/restore with a null previous is safe.
- `ClientsModule` is NOT a fixed-root type (`FIXED_ROOT_PAIRS`, `ModuleManagerModule.java:67-72`), so the typed store write is not silently rejected.
- The 14-arg flag constructor exists (`ClientsModule.java:151-199`) and delegates to the full constructor which sets `ARE_SET = true` (`:255`); the no-arg constructor alone yields `ARE_SET = false` with secure defaults (`:49-76`). The plan's ARE_SET-guard semantics (`core-adoption.md` §2.2) mirror `NetworkSecretsLoaderModule.java:28-38` verbatim — same null/`ARE_SET` check, same `true/true/false` secure defaults.
- SDK precedent confirmed: `InfrastructureSecretsLoaderTest.java:60-86` already saves `previousClientsModule` and installs `new ClientsModule(...)` via the same seam (it uses the 10-arg overload; ca-05's flag cases need the 14-arg overload, which exists).
- Post-reset state claim verified: `seedDefaults()` (`ModuleManagerModule.java:582-602`) does not seed `ClientsModule`, so after `resetForTests()` `getClientsModule()` is null → secure defaults; flag-enabled tests must install their own module, exactly as the plan states.

### R1-F2 (`ClientsModule` precondition documentation) — RESOLVED

PLAN.md "Data contracts" (line ~84) records the verified advisory: the 2-arg `NetworkRequestSenderModule.trySend` used by `InfraPlaneAdapter.sendRequest` (`InfraPlaneAdapter.java:140`) returns an error when `ModuleManager.getClientsModule()` is null (`NetworkRequestSenderModule.java:297-299`). It is handed off to `docs-api-components` (`step-decomposition.md:300,304` acceptance) and `docs-guides`. No code change — correct.

### R1-F3 (`resetForTests()` post-reset ordering) — RESOLVED

Ordering is now explicit in three places: `core-adoption.md` §2.1 fixed-root caveat and §3.2, `step-decomposition.md` cross-cutting conventions (line ~18), and ca-04 acceptance (`step-decomposition.md:93`). Verified against core: `ModuleManagerModule.resetForTests()` (`:557-570`) clears `MODULE_STORE` — typed, keyed, AND fixed-root entries (comment `:547-556`) — plus builder/factory registries, then re-seeds only the `seedDefaults()` batch (`:582-602`), which excludes `ClientsModule` and `LxProgressControllerInt`. So every `ModuleManager`-installed fake must indeed be reinstalled post-reset inside `@BeforeEach`; the plan's prescription is contract-correct.

## Independent re-verification of revised-plan contract claims

- **Import migration**: unchanged from r1 (verified complete/correct then); no new claims added.
- **`HttpClientsFallbackHandler` seam**: current `executeWithFallback` (`tools/clients/HttpClientsFallbackHandler.java:50-100`) builds `clients[]`/`clientNames[]` exactly where flag checks insert; `ModuleManager.get{Custom,Default,TrustEveryOne}HttpClient` getters/setters exist (`ModuleManager.java:479-538`). The plan's "dedup by reference inequality" description matches `:64,70`.
- **Command surface (ca-06)**: `L1HelpCommand.fetchCommandText()` exists (`L1HelpCommand.java:45`) and delegates to core `HelpCommand.fetchCommandText()` (`HelpCommand.java:77`); `L1AllCommandStatus` delegates to `AllStatusCommand` (`L1AllCommandStatus.java:15`). Optional assertion test is implementable.
- **Docs tooling**: all 9 tracked `core/tools/docs/` files exist (`git ls-files` verified); `check-freshness.py` guarantees-registry Status-enum scope matches the plan's `docs/testing/guarantees-registry.md` path.
- **Build/CI**: every copied pom block exists in `core/core/pom.xml` — `test.excluded.groups` (`:53`), `excludedGroups` (`:227`), four tier profiles (`:445-468`), jacoco (`:245`), `central-publishing-maven-plugin` (`:356`), cyclonedx (`:368`), release profile source/javadoc/gpg (`:391-424`), `security-scan`/dependency-check (`:669-682`). Core `ci.yml` supplies the whitespace gate (`fetch-depth: 0`, `PR_BASE_SHA`/`PUSH_BEFORE_SHA`), `trivy-action@v0.36.0`, NVD gate (`steps.nvd-key.outputs.available`), schedule cron `'0 5 * * 1'`, and `if: github.event_name != 'schedule'` guards — all referenced correctly. Neither pom declares `<repositories>`/`distributionManagement`, so the unpublished-SNAPSHOT rationale for the OWASP core-prelude is sound.
- **No invented APIs introduced by the revision**: every new contract reference added in r2 (`setClientsModule`, 14-arg `ClientsModule`, `ARE_SET`, `ModuleManagerModule.resetForTests` fixed-root semantics, `NetworkRequestSenderModule` null-`ClientsModule` error) resolves to verified core source.

## Findings

### F1 — Low (non-blocking): `ca-06` `depends_on` contradicts between the section file and the consolidated machine

- **Location:** `sections/core-adoption.md` §4 ca-06 (`depends_on: [ca-03]`, line ~292) vs `sections/step-decomposition.md` ca-06 (`depends_on: [ca-04]`, line 117) and PLAN.md ordering invariant (`{ca-05, ca-06}` after `ca-04`).
- **Evidence:** ca-06 touches `L1AppStarterTest.java`, which ca-04 also touches; the wave map places ca-06 in W4 (after ca-04's W3), consistent with the consolidated file. The section-file schema is stale.
- **Required correction (trivial, may be batched with any other revision):** change `core-adoption.md` §4 ca-06 `depends_on` to `[ca-04]` (or add a note that `step-decomposition.md` is canonical). Not blocking because the consolidated machine and PLAN.md already agree.

### F2 — Advisory: `HttpClientsFallbackHandlerTest` relies on ca-04 adopting `resetForTests()` for `ClientsModule` cleanup

- **Location:** `core-adoption.md` §3.3 / ca-05; `HttpClientsFallbackHandlerTest.java:34-39` (`tearDown` nulls only the three HTTP clients, not `ClientsModule`).
- **Evidence:** if ca-04's per-class audit excludes this test class from reset adoption, a `ClientsModule` installed by ca-05's `setUp` would leak to later test classes in the same surefire fork (until `InfrastructureSecretsLoaderTest`-style save/restore or JVM end). ca-04's scope ("any other test class that mutates `ModuleManager` shared state") does cover this class — it calls `ModuleManager.set{Custom,Default,TrustEveryOne}HttpClient` — so this is a clarification, not a gap.
- **Suggested correction (optional):** one sentence in ca-05 noting the installed `ClientsModule` is cleared either by ca-04's `resetForTests()` or by an explicit save/restore/null in `tearDown` (`setClientsModule(null)` is a safe remove, verified at `ModuleManagerModule.java:506-512`).

## Open questions / unverified assumptions

- None blocking. The 14-arg `ClientsModule` constructor's unwieldiness caveat (escalate only if a needed flag combination is impossible) is moot — all three flags are independently settable via the 14-arg overload (`ClientsModule.java:167-169`).
- `NVD_API_KEY` repo-secret presence remains unverified (carried from r1 open question; the core-prelude fix is required regardless and is correctly planned).

## Verdict rationale

Every load-bearing contract touched by the revised plan was re-verified against the actual core `main`-equivalent tree (`8aced6a`) and SDK sources: the `ClientsModule` flag seam is public and non-fixed-root, the 14-arg constructor produces `ARE_SET=true` modules, `resetForTests()` semantics (typed+keyed+fixed-root clear, no `ClientsModule`/progress-controller re-seed) exactly match the plan's post-reset reinstall ordering, the `trySend` `ClientsModule` precondition is real and correctly documented-only, and all copied build/CI/docs blocks exist in core. All three r1 contract findings are resolved without weakened assertions or invented APIs. The only residual is a trivial stale `depends_on` in the section file (F1) plus one advisory cleanup note (F2) — neither justifies another critique round.
