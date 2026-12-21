# Review — rp-changelog-2 (round 1)

- Step: `rp-changelog-2` — CHANGELOG entries for the resync-2 wave
- Stage: W3
- Review round: r1
- Date: 2026-12-18
- Verdict: **APPROVED**

## Evidence inspected

- `git diff CHANGELOG.md` — pure additions (+32/-0) inside
  `[2.0.0-beta-01-SNAPSHOT] - Unreleased`: 1 Added bullet (explicit L1 bootstrap
  wiring of core `SecurityModule`/`ProgressModule`/`ExecutionModule` via core env
  builders + `ModuleManager.getModuleRegistry().storeModule`; 7-step
  `l1-bootstrap`; 96 tests) and 5 Changed bullets (core SNAPSHOT resync to
  `origin/main` `d8510f2`; body-reader backpressure WARNING rejection +
  `HTTP_BODY_READER_*`; abstract `LxEnvironmentInt.parseBytes` consumer warning +
  `KB`/`MB`/`GB` suffixes; pom/CI alignment; docs sweep).
- Factual verification (all independently re-checked by reviewer):
  - Core SHA: `git -C core rev-parse origin/main` →
    `d8510f228f5594f5e71d7a0b6c4bab5471467b90` ✔ matches entry.
  - `infra-plane-integration-sdk/pom.xml` diff: jackson-bom 3.3.0→3.3.1,
    surefire 3.6.1→3.7.0, dependency-check-maven 13.0.0→13.1.0 ✔.
  - `.github/workflows/ci.yml` diff: all `uses:` re-pins carry comment tags
    checkout `# v7.0.1`, setup-java `# v6.3.0`, setup-node `# v7.2.0`,
    upload-artifact `# v7.0.2` ✔ (byte-identical SHAs already approved in
    `step-rp-ci-sha-pin-2-r1.md`).
  - 7-step bootstrap: `L1AppStarter.java:55`
    `progressRunner.processing("l1-bootstrap", 7, ...)` ✔.
  - 96 tests: reviewer read `target/surefire-reports/*.txt` (17 files) —
    Tests run total = 96, Failures 0, Errors 0, Skipped 0 ✔ (fresh run by
    sibling-step verify).
  - HTTP_BODY_READER defaults: core `ClientsModule.java:29`
    `DEFAULT_HTTP_BODY_READER_QUEUE_CAPACITY = 256`;
    `ClientsModule.java:117-119` no-arg defaults WAIT_ENABLED=false,
    WAIT_MILLIS=0, QUEUE_CAPACITY=0-fallback ✔; WARNING-not-blocking rejection
    confirmed at `NetworkRequestSenderModule.java:1317`
    (`errorWithoutOutput(LogStatus.WARNING, ...)` bounded body-reader queue
    rejection, comment "reject with a bounded WARNING, never EXCEPTION").
  - `parseBytes` abstract claim: core `LxEnvironmentInt.java:144-157` declares
    `parseBytes(String)` and `parseBytes(String,long)` with no `default`
    keyword → genuinely abstract, two methods ✔; SDK implements nothing of
    that interface (`grep -rn "implements LxEnvironmentInt"` SDK src = 0 hits,
    re-confirmed) ✔; `KB`/`MB`/`GB` suffixes documented in the interface
    javadoc and used by `ClientsModuleBuilder.java:152,154` for both
    `HTTP_RESPONSE_*_BODY_BYTES` vars ✔.
  - Module-wiring entry: `L1ModuleBuilderController.buildCoreConfigModules`
    builds Security/Progress/Execution via core env builders and upserts via
    `storeModule` (`:67-137`), called from `L1AppStarter.java:78` ✔.
- Reviewer re-ran: `bash tools/docs/check-docs.sh` → exit 0 (133 files,
  0 issues, 1 known violation excluded); `git diff --check` → exit 0 clean.
- Style: entries are capitalized sentences/phrases ending with periods,
  consistent with existing `[2.0.0-beta-01-SNAPSHOT]` entries; Added/Changed
  placement matches file convention.

## Findings

None blocking.

## Non-blocking observations

1. Implementer evidence log claims `CHANGELOG.md` "+38/-13 lines"; actual
   `git diff --stat` shows +32/-0 (pure additions). Cosmetic inaccuracy in
   STATUS.md evidence only — the CHANGELOG content itself is correct.
2. The "practically unreachable for SDK traffic" backpressure caveat is
   accurate per ca-12/rp-expl-env reviews (per-request sender instance,
   `InfraPlaneAdapter.java:140`); wording is appropriately hedged.

## Follow-up

No further review pass required.
