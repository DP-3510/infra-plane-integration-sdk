# Review — step `docs-operations` (round 1)

- Step: `docs-operations` (stage: docs, wave W6)
- Review round: r1
- Date: 2026-12-17
- Verdict: **CHANGES_REQUESTED**

## Evidence inspected

- Plan inputs: `plan/core-main-parity/sections/step-decomposition.md` §`docs-operations`
  (lines 310–323), `sections/repo-parity.md` §8 `docs-operations` (lines 702–719),
  `research/core-main-changes.md` §2.5–2.6 (lines 88–105).
- Artifacts: `docs/operations/{README.md,terminal.md,known-issues.md,platform-support.md}`
  (all four created; `docs/operations/` contains exactly these files).
- Reviewer-produced verification:
  - `bash tools/docs/check-docs.sh` rerun by reviewer → `docs checks: OK`
    (markdownlint 84 files / 0 issues; links OK with 1 pre-existing frozen
    KNOWN-VIOLATION `docs/2.0.0/getting-started.md:108`; mermaid 1 block OK;
    freshness 30 scanned / 36 exemptions / 0 warnings). Exit 0.
  - `L1CommandSetter.java` read in full — three registration groups,
    `replaceCommand("$ help")`, `replaceCommand("$ all-stats")`,
    `placeCommand("$ infra-stats")`, `placeCommand("$ ld-infr-sec")`,
    null-terminal `WARNING` skip, per-group `ERROR` abort: all match
    `terminal.md` lines 20–26.
  - `L1HelpCommand.java`, `L1AllCommandStatus.java`,
    `InfrastructureStatusCommand.java`, `LoadInfrastructureSecretsCommand.java`
    read in full.
  - `L1DataLoadController.java`, `BaseSecretsEnvLoader.java`,
    `InfrastructureSecretsEnvLoader.java`, `VaultSecretsEnvLoader.java` read in
    full (see Finding 1).
  - Core sources (read-only root): `HelpCommand.java`, `AllStatusCommand.java`,
    `RuntimeStatusCommand.java`, `AsyncFileLogSinkModule.java`,
    `FileLoggingControllerModule.java`, `NetworkRequestSenderModule.java`,
    `Output.java`, `ModuleManager.java`.
  - Core git archaeology: `git ls-tree` of `available_commands/` at `4e251a3`
    (core `1.5.1-beta-01-SNAPSHOT`, the SDK's previous core dependency per SDK
    pom history) to check which terminal commands predate the 2.0.0-beta-01
    line; `git log` for command-class first commits; `adbb204` confirmed as
    "Added configurable HTTP client fallbacks and retry knobs".
  - SDK `pom.xml`: `maven.compiler.release=21`, enforcer `[21,22)` / `[3.8,)`,
    `jackson-bom 3.3.0`, `spring-boot-dependencies 4.2.0`, no `module-info.java`
    — all match `platform-support.md` / `known-issues.md` claims.
  - `L1AppStarter.java:55` confirms `"l1-bootstrap"` step-progress name.
  - Frozen-docs check: `docs/2.0.0/terminal/README.md` and
    `docs/2.0.0/known-issues.md` mtimes (21:53) predate `docs/operations/`
    (01:23 next window); `docs/2.0.0/**` untouched by this step. Step `touches`
    (`docs/operations/**`) respected — no out-of-scope writes detected.
  - Footer/link compliance: all four pages end with
    `**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17`; relative links
    verified by the gate.

## Acceptance criteria check

| Criterion | Result |
|-----------|--------|
| `terminal.md` documents `$ infra-stats`, `$ ld-infr-sec`, `$ help`/`$ all-stats` replacement, new core commands | Present, but `$ ld-infr-sec` behavior section contains a sequencing/semantics error (Finding 1) |
| `known-issues.md` covers OOM degraded mode + async-file-logging tail-loss caveat | Covered and verified against core sources (`ModuleManager.isOutOfMemoryDetected`, `OUT_OF_MEMORY_DETECTED` on `$ rtm-stats`, `AsyncFileLogSinkModule` `QUEUE_CAPACITY = 8192`, blocking `queue.put` backpressure, `FileLoggingControllerModule` sink install) |
| `bash tools/docs/check-docs.sh` exits 0 | Reviewer-rerun exit 0 |

## Findings

### Blocking

1. **`terminal.md` §"`$ ld-infr-sec` — secret loading" misdescribes the loader
   sequence and skip semantics** (terminal.md lines 94–103). Actual
   `L1DataLoadController` behavior:
   - `loadEnvSecrets()` runs **only** `InfrastructureSecretsEnvLoader`
     (L1DataLoadController.java:27–35). `VaultSecretsEnvLoader` is **not** an
     environment-phase loader.
   - `loadRemoteSecrets()` runs `VaultSecretsEnvLoader` **first**, then
     `InfrastructureSecretsLoader`, and returns `ERROR` if the vault env load
     fails (lines 37–47). The doc's step 2 names only `InfrastructureSecretsLoader`
     and omits `VaultSecretsEnvLoader` entirely.
   - "each skips itself with a `SECURITY` warning when its preconditions are not
     met" is wrong on two counts: the `VAULT_USE` gate skip is a
     `LogStatus.INFO` **success** result (`BaseSecretsEnvLoader.processing()`,
     lines 30–31), and the `SECURITY` results inside `tryToLoad()` (null secret
     manager, not connected to infrastructure, missing `APP_AUTH_CLEAR_KEY` /
     `APP_ACCESS_TOKEN`) are **hard failures** that make `$ ld-infr-sec` log
     `"Cannot proceed, infrastructure secrets loading failed."` — they do not
     skip.
   - Requested fix: rewrite the two-step list to match the controller —
     env phase = `InfrastructureSecretsEnvLoader` (skipped with INFO when
     `VAULT_USE=true`); remote phase = `VaultSecretsEnvLoader` (skipped with
     INFO when `VAULT_USE=false`, failure aborts) then
     `InfrastructureSecretsLoader`; state that `SECURITY` precondition failures
     fail the command rather than skip. Note the frozen seed
     (`docs/2.0.0/terminal/README.md`) listed all three loaders "in sequence"
     without phase attribution — the evergreen page introduced the phase error.

### Non-blocking (fix while editing; not independently verdict-driving)

2. **`terminal.md` line 81–82 over-generalizes marker rendering.** "Boolean
   flags render as `Output.OutputStatus` markers" is true only for the
   *Module integration* group. *Application role*, *Remote config*, and
   *Remote service report* groups put raw `boolean`/`String` values
   (`InfrastructureStatusCommand.java:37–54`), which `Output.formatScalar`
   renders as `true`/`false`/text, not `ACTIVE`/`DISABLED` markers. Suggest
   scoping the sentence to the module-integration rows.

3. **`terminal.md` lines 113–134 "added in the `2.0.0-beta-01` core line"
   over-attributes.** Reviewer git check at core `4e251a3` (the `1.5.1-beta`
   core the SDK previously consumed) shows `$ rtm-stats`, `$ mod-stats`,
   `$ ld-ntw-sec`, `$ rm-sec`, `$ rb-tools`, and `$ env-edit` already existed.
   Genuinely new/surfaced commands for SDK consumers are `$ gc`,
   `$ prf-stats`, `$ exe-stats`, `$ exe-status`, `$ log-sessions`,
   `$ log-audit`, `$ env`, `$ env-var`, and the `$ rb-config` → `$ rb-modules`
   rename. Suggest rewording to "commands core now provides" or splitting new
   vs. carried-over.

4. **`terminal.md` line 55–57 section list omits the runtime-status section.**
   Core `AllStatusCommand` also runs `RuntimeStatusCommand` between main and
   debugging. Minor; add "runtime" to the parenthetical.

## Non-blocking observations

- `docs/README.md` still marks `operations/` (and `api/`, already populated
  and approved) as "skeleton — content pages planned" (lines 22–23, 41–43).
  This predates/is outside this step's `touches` and matches the
  implementer's flag; ensure `docs-root-polish` or a late docs step refreshes
  the index statuses — currently no step's `touches` explicitly owns
  `docs/README.md` row updates, an initiative-level gap worth noting to the
  orchestrator.
- All four pages carry the correct freshness footer; gate is green; frozen
  `docs/2.0.0/**` untouched; `touches` respected.

## Verification evidence produced by this review

- `bash tools/docs/check-docs.sh` → exit 0 (rerun, not reused).
- Source reads and core git checks listed above.

## Required next action

Implementer fixes Finding 1 (loader sequence/skip semantics) in
`docs/operations/terminal.md`; Findings 2–4 recommended in the same edit.
Re-review required after the fix (round 2) — the change is small and
single-file, so a focused re-check of `terminal.md` suffices.
