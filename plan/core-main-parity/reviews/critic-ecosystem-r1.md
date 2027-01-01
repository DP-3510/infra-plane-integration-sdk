# Critique — core-main-parity — lens: ECOSYSTEM CORRECTNESS

- Lens: ecosystem correctness (core `origin/main` `1121ceb` API surface vs. SDK integration; CI/core-checkout implications; plan-vs-core semantic contradictions).
- Reviewed: `PLAN.md`, `sections/{core-adoption,repo-parity,step-decomposition}.md`, `research/{core-main-changes,sdk-current-state,core-repo-template}.md`, `STATUS.md` as of 2026-12-16 (plan `STATUS: IN_REVIEW`).
- Verified against: local core repo (`origin/main` = `1121ceb`, `dev`/`HEAD` = `8aced6a`), `git diff 8aced6a..origin/main` (empty — tree-identical claim CONFIRMED), core `core/src/main/java/**`, SDK `infra-plane-integration-sdk/src/**`, `.github/workflows/ci.yml`, `.github/dependabot.yml`, both `pom.xml`s.

## Verdict: CHANGES

The ecosystem claims are almost entirely accurate — I verified every load-bearing one against source — but the plan contains a direct internal contradiction about the core SNAPSHOT build procedure that a fresh implementer will hit in step `ca-01`, plus two low-severity precision gaps.

## Findings (by severity)

### 1. MODERATE — Contradictory core-snapshot build instructions between PLAN.md/D8 and `sections/core-adoption.md` ca-01/§5

- Locations: `PLAN.md` "Current-state constraints" bullet 4 and open decision **D8** and "Verification plan" (in-place `mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests`); vs. `sections/core-adoption.md` **ca-01** (temp clone at `/tmp`, `checkout 1121ceb`, "default is the temp clone", in-place "only with explicit approval") and its **§5** verification block (clone + `-f /tmp/core-main-parity/core/pom.xml`).
- Evidence: `git diff 8aced6a..origin/main` is empty, so both procedures yield a tree-identical artifact — no correctness risk to the artifact itself. But the section's default directly contradicts the master's "intended local path", and ca-01's stated rationale ("building it in place would write `target/` into" the read-only research root) is exactly the tension the orchestrator's D8 decision resolved the other way. A fresh-context implementer following `ca-01` literally will do unnecessary clone work; one following PLAN.md §Verification will write `target/` into the authorized read-only core root without the section's recorded approval path.
- Required correction: reconcile `ca-01` and `core-adoption.md` §5 with D8 — make the in-place `core/core/pom.xml clean install -DskipTests` the step's primary acceptance path (or explicitly record temp-clone as the approved fallback and update PLAN.md's "intended" wording). Whichever is chosen, the step's `touches`/`inputs`/`acceptance` and the §5 command block must match PLAN.md.

### 2. LOW — §2.2 flag-gating omits core's `ARE_SET` guard (behavior-equivalent today, but not literal core parity)

- Location: `sections/core-adoption.md` §2.2 bullet 1 ("when non-null honor its three `*_FALLBACK_ENABLED` flags; when null … apply core defaults").
- Evidence: core `NetworkSecretsLoaderModule` (`core/src/main/java/io/github/dp3510/core/loaders/remote/secrets/NetworkSecretsLoaderModule.java:~28-37`) gates on `clientsModule != null && clientsModule.ARE_SET`. In `ClientsModule` only the no-arg constructor leaves `ARE_SET=false` (`ClientsModule.java:75`), and that constructor sets `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=false` with custom/default `true` (`ClientsModule.java:49-63`) — identical to the secure defaults, so today's behavior is equivalent. The divergence would only appear if a future core change lets an `ARE_SET=false` module carry non-default flags.
- Required correction: none blocking — optionally note in §2.2 that core additionally requires `ARE_SET`, and that honoring flags on a non-`ARE_SET` module is currently equivalent; or mirror the `ARE_SET` check verbatim for exact parity. Implementer's choice; record whichever in the step.

### 3. LOW — ca-05 "test seam" open question is already answered by existing SDK precedent

- Location: `PLAN.md` open question 3 and `sections/core-adoption.md` §6/§3.3 ("if core exposes no test-friendly install path, implementer escalates").
- Evidence: `ModuleManager.setClientsModule` is public (`core/.../core/ModuleManager.java:284-285`) and the SDK test suite already uses exactly this seam: `InfrastructureSecretsLoaderTest.java:75` does `ModuleManager.setClientsModule(new ClientsModule(...))` with save/restore at lines 60/135. ca-05 tests can reuse this pattern (and `resetForTests()` from ca-04 simplifies the restore).
- Required correction: update the open question/§3.3 note to cite `ModuleManager.setClientsModule` + the `InfrastructureSecretsLoaderTest` precedent as the sanctioned seam; escalation now only needed if `new ClientsModule(...)` full constructors prove unwieldy for flag combinations (they accept the three booleans — `ClientsModule.java:167-169,217-219`).

## Verified-as-accurate claims (evidence)

- **Tree equality**: `git rev-parse origin/main` = `1121ceb18ce…`; `git diff 8aced6a..origin/main` empty; `origin/HEAD -> origin/main`; `ls-remote --symref origin HEAD` → `refs/heads/main` = `1121ceb`. Core `dev`/`HEAD` = `8aced6a`. Claim CONFIRMED.
- **Interface subpackage mapping** (§1.2): all 11 flat interfaces the SDK imports map to verified files — `lifecycle/{LxAppStarterInt,LxAppActivityInt,LxStoppableInt}`, `environment/{LxEnvironmentInt,LxSecretStoreInt}`, `progress/{LxProgressControllerInt,LxProgressSessionInt,LxProgressTaskInt}`, `commands/{LxCommandInt,LxNonInteractiveCommandInt}`, `logging/LxLogSinkInt}`. No flat `interfaces/*.java` files remain; no forwarding stubs. Import inventory independently recounted: 17 main files / 23 imports, 10 test files / 14 imports = 27 files / 37 imports — matches §1.3 exactly.
- **All other core imports resolve unchanged**: verified on disk — `core/core/{CoreStarterModule,ModuleManager}`, `modules/{ClientsModule,MainModule,VaultModule}`, `secrets/SecretManagerModule`, `terminal/{TerminalModule,available_commands/main/HelpCommand,available_commands/status/AllStatusCommand}`, `tools/{EnvironmentModule,Output,adapters/VaultServerAdapterModule,debugging/{LogOutputModule,ProcessingResult},network/NetworkRequestSenderModule,progress/{TerminalProgressMode,TerminalProgressRunnerModule,TerminalProgressState,TerminalProgressStatus}}` all exist at the imported packages.
- **`ModuleManager.resetForTests()`**: exists at `ModuleManager.java:139-144`, resets registry + `APP_VERSION` + `OUT_OF_MEMORY_DETECTED`; marked test-scoped in code comments. `isOutOfMemoryDetected`/`setOutOfMemoryDetected` present (~lines 146-164; plan's 151-163 is within a few lines — immaterial).
- **ClientsModule flags**: `CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED`/`DEFAULT_…` default `true`, `TRUST_EVERY_ONE_…` default `false` (`ClientsModule.java:24-63`); env parsing in `ClientsModuleBuilder.java:124,133,142` exactly as cited; consumed in `NetworkSecretsLoaderModule` with secure defaults when module absent — matches §2.2/§2.5 claims.
- **SDK fallback divergence**: `HttpClientsFallbackHandler.java:50-74` unconditionally appends `TRUST_EVERY_ONE_HTTP_CLIENT`; SECURITY notice at line 96 — §2.2 description accurate.
- **Command surface**: core `HelpCommand` now emits `=== CORE commands ===` with `$ gc`, `$ prf-stats`, `$ exe-stats`, `$ exe-status`, `$ log-sessions`, `$ log-audit`, `$ rtm-stats`, `$ env`, `$ env-var`, `$ env-edit` — all present as claimed. `AllStatusCommand` aggregates `PerfStatsCommand`/`ExecutionStatsCommand`/`ExecutionStatusCommand` (lines 18-21). `$ allsec-stats` removal confirmed: core tests assert `fetchCommand("$ allsec-stats")` is null; SDK `L1CommandSetter` registers only `$ help`/`$ all-stats` replaces plus `$ infra-stats`/`$ ld-infr-sec` — no `allsec` reference anywhere in SDK src.
- **CI implications (D3)**: SDK `ci.yml` checks out `DP-3510/core` with no `ref:` → resolves to core default branch `main` = `1121ceb` = intended target. Current triggers are `push/pull_request: [main]` only — plan's `[main, dev]` fix is correct and required by the dev-first repo rule. Core checkout + `clean install -DskipTests` prelude matches actual CI lines.
- **dependabot defect**: `.github/dependabot.yml` has `directory: /core` for maven — no such directory at repo root (project is `infra-plane-integration-sdk/`); defect claim CONFIRMED.
- **Version alignment**: SDK `2.0.0-beta-01-SNAPSHOT` depends on `io.github.dp3510:core:2.0.0-beta-01-SNAPSHOT` (`pom.xml:9,73-74`); core pom version matches (`core/pom.xml:10`). Local in-place install produces the consumed coordinates.
- **No semantic contradictions found**: proposed SDK flag-gating mirrors core's secure-default posture; `L1HelpCommand` embeds `HelpCommand.fetchCommandText()` so new core commands surface automatically; `L1AllCommandStatus` delegates to `AllStatusCommand` which already includes the new stats sections; `LogStatus.MESSAGE` banner usage already correct.

## Open questions / unverified assumptions

- Whether `AllStatusCommand`'s new sections (`PerfStatsCommand`, `ExecutionStatsCommand`, `ExecutionStatusCommand`) tolerate absent perf/execution modules in the SDK's L1 context — deferred to step `ca-06` verification, which is the right place; not a plan defect.
- `git diff --name-only 02cb6de..7b8207a` = 0 (PLAN.md line 33) was not independently re-verified; the load-bearing equality (`8aced6a..1121ceb` tree-identical) was confirmed directly.

## Recommendation

After the planner reconciles finding 1 (and optionally folds in findings 2-3 as precision edits), no further ecosystem-correctness critique round should be needed — all other claims in this lens verified clean against source.
