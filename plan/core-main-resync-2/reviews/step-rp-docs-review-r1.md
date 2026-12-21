# Review — step `rp-docs-review` (round 1)

- Step: `rp-docs-review` (W3, docs — user-requested FULL gap scan)
- Stage: REVIEW
- Review round: r1
- Date: 2026-12-18
- Reviewer: independent reviewer agent
- Verdict: **APPROVED**

## Evidence inspected

### Diff inspection (all 12 claimed fixes verified in `git diff`)

1. `README.md` — "six-step" → "seven-step `l1-bootstrap`" in the current-state
   paragraph; new "What is new in 2.0.0" bullet for
   `L1ModuleBuilderController.buildCoreConfigModules()` wiring Security/Progress/
   Execution modules. Verified vs `main/L1AppStarter.java:55` —
   `progressRunner.processing("l1-bootstrap", 7, ...)` with exactly 7
   `advanceStep()` calls (:62,:79,:85,:91,:106,:110,:113) and
   `buildCoreConfigModules()` invoked at :78 before `buildAdditionalModules()`
   at :84. The remaining "six-step" at README.md:97 sits inside
   "## Historical notes: what was new in 1.5.1" (:87) — historically accurate,
   correctly retained per the recorded disposition.
2. `docs/operations/known-issues.md` — jackson-bom `3.3.0` → `3.3.1`; matches
   SDK pom (`pom.xml:60`, bumped by approved rp-pom-sync-2). New
   body-reader-queue WARNING section verified against prior ca-12/rp-docs-sdk
   evidence (`NetworkRequestSenderModule.java:1473-1484` WARNING
   `ProcessingResult`, per-instance executor :111-116, per-request sender at
   `InfraPlaneAdapter.java:140`).
3. `docs/operations/platform-support.md` — stale "once populated" replaced by a
   real link to `../reference/configuration/variables/` (directory exists;
   internal-link check green).
4. `docs/api/components/SecretLoaders.md` — "planned" → live link to
   `reference/configuration/variables/` with `secrets/`/`infrastructure/`
   subpackage wording; both directories exist with per-var pages.
5. `docs/api/components/InfrastructureModuleBuilder.md` — same fix, links
   `variables/infrastructure/`; "eleven" var count independently re-verified:
   exactly 11 `environment.parse*` calls in `InfrastructureModuleBuilder.java`.
6. `docs/api/components/Commands.md` — "(planned)" → real relative link
   `../../operations/terminal.md` (file exists).
7. `docs/api/components/L1CommandSetter.md` — same real link fix.
8. `docs/reference/configuration/variables/core/EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS.md`
   — stale "at line 110" citation removed; verified the parse call now lives at
   core `ExecutionModuleBuilder.java:116` @ d8510f2 (read-only check).
9. `docs/reference/conventions/result-statuses.md` — cleanup-failure example
   corrected. Independently verified vs
   `loaders/remote/secrets/InfrastructureSecretsLoader.java:131-135`: the
   `ProcessingResult.error(LogStatus.WARNING, "...vault secret cleanup failed.")`
   is constructed and discarded; the method returns
   `ProcessingResult.success(..., true)` at :135. New wording is exact.
10. `docs/MIGRATION_MAP.md` — all 7 directory-map rows `pending` → `landed`;
    "new areas" table gained a Status column (5 × `landed`); `security` added
    to the core interfaces-split subpackage list. All claimed targets exist
    (`api/interfaces.md`, `variables/core/`, `reference/conventions/`,
    `testing/guarantees-registry.md`, `development/`); `security` subpackage
    claim consistent with `api/interfaces.md`.
11. `docs/reference/configuration/variables/core/HTTP_BODY_READER_POOL_SIZE.md`
    — "shared thread pool" corrected to per-`NetworkRequestSenderModule`-
    instance executor; queue bound `HTTP_BODY_READER_QUEUE_CAPACITY` (256),
    opt-in wait `WAIT_ENABLED`/`WAIT_MILLIS`, WARNING rejection — all match
    core @ d8510f2 defaults (256/false/0) verified in prior reviews; three
    knobs added to Related variables with an explicit "no SDK pointer page"
    note honoring the user gate.
12. `expl/downstream/integration-expectations.md` — L1 bootstrap sequence now
    includes `buildCoreConfigModules()`; ordering claim (core config modules →
    InfrastructureModule build → command registration → adapter registration →
    env secrets → remote secrets) verified against `L1AppStarter.java:78-113`
    and `L1ModuleBuilderController.buildAdditionalModules()` →
    `InfrastructureModuleBuilder` (:37-43, module key `"infrastructure-module"`).

### Independent gap hunt (reviewer-run, not reused)

- `grep -rn "three-step|six-step|five-step|93 test|six steps" docs/ expl/
  README.md` (excl. frozen `docs/2.0.0/`): only README.md:97 "six-step" —
  inside the 1.5.1 historical section, accurate.
- `grep -rn "3\.3\.0|3\.6\.1|13\.0\.0|4\.2\.0" docs/ expl/ README.md`: doc hits
  are the corrected `3.3.1` and correct `4.2.0` BOM references; remaining
  `3.3.0`/`3.6.1` hits are `expl/consumer-maven/target/` build artifacts
  (surefire-reports, maven-status) and `expl/consumer-maven/pom.xml:49`
  surefire `3.6.1` — a consumer-example toolchain pin with no doc claim of
  parity to the SDK pom; not a docs gap.
- `grep -rniE "planned|once populated|TODO|FIXME|TBD"`: remaining "planned"
  hits are `docs/architecture/README.md`'s Planned-pages table and
  `docs/README.md`/`development/maintenance.md` status annotations — pages
  genuinely absent (`docs/architecture/` contains only README.md), honest
  status, matching the recorded no-action disposition.
- `grep -rn "tools\.clients|tools\.infra_plane" docs/ expl/` excl. MIGRATION_MAP
  and frozen tree: zero hits — all stale-package references confined to the
  intentional old→new migration table.
- Test-count claims: `find src/test -name '*.java'` = 18 files, 17 `*Test` +
  1 helper; `grep -c "@Test"` = 96; `resetForTests` appears in exactly 12 test
  classes — all match `docs/testing/README.md` ("seventeen … eighteen files")
  and `guarantees-registry.md` ("96 tests", "12 mutating SDK test classes").
- `expl/README.md` index vs actual `expl/**/*.md` tree: exact match (7 files).
- Footers: all 12 touched pages carry `Last verified: 2.0.0-beta-01-SNAPSHOT —
  2026-12-18`; untouched evergreen pages retain `2026-12-17`, which the
  freshness gate accepts.

### Commands run by reviewer

- `bash tools/docs/check-docs.sh` → **exit 0** (markdownlint 133 files / 0
  issues; link check OK with 1 known frozen violation excluded; mermaid OK;
  freshness OK).
- `git diff --check` → clean (exit 0).
- `git status --short docs/2.0.0` → 0 modifications (frozen tree intact).
- `git status --short docs/ expl/ README.md` → only the 12-fix file set plus
  earlier approved-step files; no `src/`, `pom.xml`, `.github/`, or
  `CHANGELOG.md` edits attributable to this step.

### Dispositions spot-checked

- Frozen `docs/2.0.0/` untouched — confirmed via git status.
- No `SECURITY_TOKEN_*`/`TERMINAL_PROGRESS_*`/`EXECUTION_MODULE_*` pointer
  pages added — `ls docs/reference/configuration/variables/core/` still shows
  the pre-existing 14 pointer pages + README; group names appear only in
  index-level prose, honoring the user gate.
- `docs/architecture/` "planned" pages genuinely unwritten — honest status.

## Findings

No blocking findings. All 12 fixes verified accurate against code and core
@ `d8510f2`; the independent gap hunt found no remaining stale numbers,
versions, packages, or dishonest "planned" annotations in scope.

## Non-blocking observations

1. `STATUS.md` summary lines (top status + step table) say "9 doc fixes + 1
   expl fix" while the evidence section correctly enumerates 12 items
   (11 docs-side + 1 expl). Cosmetic bookkeeping inconsistency only.
2. `expl/consumer-maven/pom.xml:49` pins surefire `3.6.1` vs SDK pom `3.7.0`.
   It is a standalone consumer example with its own toolchain and no doc
   claims version parity; flagging for awareness only.
3. Untouched evergreen pages keep `Last verified: 2026-12-17` footers even
   though this audit re-verified them; the freshness gate passes and the
   convention appears to track content edits, so this is acceptable — noted
   for consistency awareness.

## Further review required?

No. Verdict: **APPROVED**.
