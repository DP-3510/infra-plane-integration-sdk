# STATUS — core-main-resync-2

- Slug: `core-main-resync-2`
- STATUS: PUBLISHED — Stage 4 complete 2026-12-18
- Current stage: COMPLETE — all steps APPROVED; ca-14 final gate green (96 tests ×2, docs gate, consumer-maven 2/2); 6 split commits pushed `6ca4734..baec546` to `origin/dev` (CI green); dev→main merged as `c45c79f` "Merged core main resync wave two." (main CI green)
- Core baseline: `origin/main` `d8510f2` (local core `dev` content-identical, verified)
- Step `ca-11`: APPROVED r1 (core SNAPSHOT @ d8510f2 rebuilt+installed to `~/.m2`; SDK `clean verify` BUILD SUCCESS — 93 tests, 0 failures; review: `reviews/step-ca-11-r1.md`)
- Step `ca-13`: APPROVED r1 (explicit SDK wiring of Security/Progress/Execution config modules via core env builders + `ModuleManager.getModuleRegistry().storeModule` upsert — verified sound vs core contract; `clean verify` BUILD SUCCESS — 96 tests, 0 failures; review: `reviews/step-ca-13-r1.md`)
- Step `ca-12`: APPROVED r1 (adoption/hardening audit for core delta `e9de3c8..d8510f2` — all 9 areas AUTOMATIC/NO-IMPACT, zero NEEDS-CODE; review: `reviews/step-ca-12-r1.md`; see "ca-12 audit" section)
- Step `rp-changelog-2`: APPROVED r1 (CHANGELOG `[2.0.0-beta-01-SNAPSHOT] - Unreleased` entries verified vs code/core @ d8510f2; docs gate green; review: `reviews/step-rp-changelog-2-r1.md`)
- Step `rp-docs-review`: APPROVED r1 (full docs gap scan vs landed code — 12 fixes verified vs code/core @ d8510f2; reviewer re-ran `check-docs.sh` exit 0, `git diff --check` clean, independent stale-number/version/package/planned/link sweep found no remaining gaps; review: `reviews/step-rp-docs-review-r1.md`)
- Last updated: 2026-12-18

## Steps

| Step | Stage | State | Notes |
|------|-------|-------|-------|
| ca-12 | W1 | APPROVED | Reviewed r1 → `reviews/step-ca-12-r1.md`. All load-bearing claims independently verified (send path, WARNING rejection, abstract parseBytes, zero `implements LxEnvironmentInt`, SecretScrubber:104, zero public-signature changes in TerminalProgress/ModuleManager deltas, char[]→String pre-existing). Reviewer re-ran `clean test` → BUILD SUCCESS, 96 tests / 0 failures. No further review pass required. |
| ca-13 | W1 | APPROVED | Reviewed r1 → `reviews/step-ca-13-r1.md`. `storeModule` verified as unconditional typed upsert (`LxModuleRegistryInt.java:201`, `ModuleManagerModule.java:691-726`), same path as L0 `placeModuleByType` (`ModuleBuilderControllerModule.java:479`); `addModule` putIfAbsent / `replaceModule` update-only rejections confirmed; ExecutionModule seed at `ModuleManagerModule.java:796`; none of the 3 types is fixed-root; consumers resolve lazily via `ModuleManager.getModule` at call time. Reviewer re-ran `clean verify` → BUILD SUCCESS, 96 tests / 0 failures; `git diff --check` clean; touches respected (4 src files only). No further review pass required. |
| rp-ci-sha-pin-2 | W1 | APPROVED | Reviewed r1 → `reviews/step-rp-ci-sha-pin-2-r1.md`. All 9 `uses:` pins byte-identical (SHA + `# vX` comment) to core's `ci.yml` at `origin/main` `d8510f2`: checkout→`3d3c42e5…` #v7.0.1 (5 sites), setup-java→`d1374f8a…` #v6.3.0 (2), setup-node→`8fccf151…` #v7.2.0 (1), upload-artifact→`cf430e03…` #v7.0.2 (1); trivy already matched. `git diff` touches only `uses:` lines, `git diff --check` clean, YAML parses. No further review pass required. |
| rp-pom-sync-2 | W1 | APPROVED | Reviewed r1 → `reviews/step-rp-pom-sync-2-r1.md`. `git diff` = exactly 3 version changes (jackson-bom 3.3.0→3.3.1, surefire 3.6.1→3.7.0, dependency-check-maven 13.0.0→13.1.0); all 14 shared plugin/dependency versions independently verified identical to core pom; pitest/build-helper/japicmp/jmh/jcstress correctly absent (0 grep hits). Reviewer re-ran `clean verify` → BUILD SUCCESS (93 tests, 0 failures); `git diff --check` clean. No further review pass required. |
| rp-docs-sdk | W2 | APPROVED | Reviewed r1 → `reviews/step-rp-docs-sdk-r1.md`. All doc claims independently verified vs code (7-step bootstrap, `buildCoreConfigModules` storeModule upsert, per-request sender, core defaults 256/false/0, KB/MB/GB parseBytes, 14-pointer count). User gate honored — zero new pointer pages, index-level prose only. Reviewer ran `check-docs.sh` (exit 0), `git diff --check` (clean), `mvn test` (96/0). No further review pass required. |
| rp-expl-env | W2 | APPROVED | Reviewed r1 → `reviews/step-rp-expl-env-r1.md`. Single-file diff verified; defaults 256/false/0 match core @ d8510f2 (`ClientsModule.java:29`, `ClientsModuleBuilder.java:172-178`); per-sender-instance pool + WARNING rejection + opt-in wait wording verified vs `NetworkRequestSenderModule.java:111-116,1234-1241,1266-1272` and `InfraPlaneAdapter.java:140`; scope exclusions correct; reviewer re-ran `check-docs.sh` → exit 0, `git diff --check` clean. No further review pass required. |
| rp-docs-review | W3 | APPROVED | Reviewed r1 → `reviews/step-rp-docs-review-r1.md`. All 12 fixes spot-verified vs code (7-step `l1-bootstrap` `L1AppStarter.java:55`, discarded WARNING cleanup result `InfrastructureSecretsLoader.java:131-135`, EXECUTION_MODULE parse at core `ExecutionModuleBuilder.java:116`, per-instance body-reader pool, MIGRATION_MAP landed targets all exist). Reviewer ran `check-docs.sh` → exit 0, `git diff --check` → clean, `git status docs/2.0.0` → 0 mods; independent greps found no remaining stale six-step/93-test/jackson-3.3.0/surefire-3.6.1/packages/"(planned)" gaps. No further review pass required. |

## Evidence log

- `git diff --check` — clean (no whitespace errors).
- `git diff -- .github/workflows/ci.yml` — 9 line substitutions on `uses:` pins only; no structural YAML changes.
- `rp-ci-sha-pin-2` review r1 (2026-12-18): `git show origin/main:.github/workflows/ci.yml` in core @ `d8510f228f…` — all 8 core pins extracted; SDK `grep -n "uses:"` shows 10 pins; every SDK SHA+`# vX` comment byte-identical to core's per-action pin, consistent across all sites. `git diff` = 9 `uses:`-line substitutions only; `git diff --check` exit 0; `yaml.safe_load` OK. Verdict: APPROVED → `reviews/step-rp-ci-sha-pin-2-r1.md`.
- `ca-12` review r1 (2026-12-18, reviewer): independently verified — `InfraPlaneAdapter.java:139-140` sends via `new NetworkRequestSenderModule(client).trySend(...)` with failed-`ProcessingResult` propagation at :145-146; core `NetworkRequestSenderModule.java:1473-1484` `bodyReaderQueueFullRejection` returns `ProcessingResult.error` WARNING (not exception); `LxEnvironmentInt.java:144-157` `parseBytes` ×2 abstract; `grep -rn "implements LxEnvironmentInt"` SDK src+test = 0 hits; `ExceptionDiagnostics.java:104` routes through `SecretScrubber.scrub`; `git diff e9de3c8..d8510f2` on `tools/progress/` = zero public-signature changes, `TerminalProgressRunnerModule` absent; `ModuleManager.java` delta = internals + 2 additive test hooks only; `BaseRequestsBuilder.java:59` `new String(char[])` confirmed real, pre-existing (last touched `cea6763`, untouched by delta); SDK registry/token surface = `getSecretManager()` + ca-13 `storeModule` only. Reviewer re-ran `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean test` → BUILD SUCCESS, 96 tests / 0 failures. Verdict: APPROVED → `reviews/step-ca-12-r1.md`.
- `rp-pom-sync-2`: IMPLEMENTED (implementer agent)
- `rp-pom-sync-2` review r1 (2026-12-18): `git diff infra-plane-integration-sdk/pom.xml` = 3 version lines only; artifact/version grep vs `core/core/pom.xml` confirms all 14 shared artifacts identical (jackson-bom 3.3.1, spring-boot 4.2.0 via `${spring-boot.version}`, enforcer 3.7.0, resources 3.5.0, compiler 3.16.0, surefire 3.7.0, jar 3.5.1, jacoco 0.8.16, central-publishing 0.12.0, cyclonedx 2.9.3, source 3.4.0, javadoc 3.12.0, gpg 3.2.8, dependency-check 13.1.0); `grep -cE 'pitest|build-helper|japicmp|jmh|jcstress'` SDK pom = 0; reviewer re-ran `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` → BUILD SUCCESS, 93 tests/0 failures; `git diff --check` exit 0. Verdict: APPROVED → `reviews/step-rp-pom-sync-2-r1.md`.
- `ca-13` review r1 (2026-12-18, reviewer): core contract verified at `d8510f2` — `storeModule` unconditional upsert (`LxModuleRegistryInt.java:201`, `ModuleManagerModule.java:691-726`); L0 uses identical path (`ModuleBuilderControllerModule.java:479`, builders at :348/:353/:354); `addModule` putIfAbsent (`ModuleManagerModule.java:293-310`); ExecutionModule seed `ModuleManagerModule.java:796`; none of the 3 types in `FIXED_ROOT_PAIRS` (:100-105); lazy consumer resolution spot-checked (`ExecutionWorkerPoolModule.java:627`, `TokenSecretModule.java:152`, `TokenManagerModule.java:1506`, `TerminalProgressLineBuilderModule.java:39`); env builders default unset vars and always set `ARE_SET=true` — same env object flows L0 (`L1AppStarter.java:42`) and L1 (`:72`) so upsert is value-identical. Reviewer re-ran `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` → BUILD SUCCESS, 96 tests/0 failures (6.499 s); `git diff --check` exit 0; `git status` confirms touches = 4 src files only (pom/ci belong to approved siblings). Verdict: APPROVED → `reviews/step-ca-13-r1.md`.
- `rp-expl-env` review r1 (2026-12-18, reviewer): `git diff expl/` = single hunk in `vault-mtls.env.example` only (+10 lines, vars at :105-107 after `HTTP_REQUESTS_TIME_OUT_MS`); defaults verified vs core @ `d8510f2` — `ClientsModule.java:29` `DEFAULT_HTTP_BODY_READER_QUEUE_CAPACITY=256`, `ClientsModuleBuilder.java:172-178` wait=false/millis=0; comment accuracy verified — `bodyReaderExecutor`/`bodyReaderQueuePermits` are per-instance fields (`NetworkRequestSenderModule.java:111-116`, lazy :1408-1421), SDK news a sender per request (`InfraPlaneAdapter.java:140`), saturation → WARNING `ProcessingResult` via `bodyReaderQueueFullRejection` (:1238-1241, :1266-1272, :1473-1484), opt-in `tryAcquire(waitMillis)` at :1234-1239; no execution/security/progress vars added; `HTTP_RESPONSE_*_BODY_BYTES` absent from expl sources (only surefire-reports target artifacts); reviewer re-ran `bash tools/docs/check-docs.sh` → exit 0 and `git diff --check` → clean. Verdict: APPROVED → `reviews/step-rp-expl-env-r1.md`.
- `rp-docs-review` review r1 (2026-12-18, reviewer): `git diff` on all 12 fixes inspected — README seven-step verified vs `L1AppStarter.java:55` (`processing("l1-bootstrap", 7, ...)`, 7 `advanceStep()`); result-statuses cleanup example verified vs `InfrastructureSecretsLoader.java:131-135` (WARNING result constructed+discarded, success returned); EXECUTION_MODULE stale line cite removed (parse now at core `ExecutionModuleBuilder.java:116` @ d8510f2); HTTP_BODY_READER_POOL_SIZE per-instance pool + queue-bound wording matches core defaults 256/false/0; MIGRATION_MAP `landed` statuses all resolve to existing pages; integration-expectations step order matches `L1AppStarter.java:78-113`. Reviewer ran `bash tools/docs/check-docs.sh` → exit 0 (markdownlint 133 files/0 issues, links OK, freshness OK), `git diff --check` → clean, `git status --short docs/2.0.0` → 0 modifications. Independent sweep: zero remaining `six-step`/`93 tests`/`jackson 3.3.0`/`surefire 3.6.1`/`tools.clients`/`tools.infra_plane` hits in scope (only the accurate 1.5.1-historical "six-step" and consumer-example pom pin remain); remaining "planned" hits are honest unwritten architecture pages; test counts re-verified (18 files, 17 `*Test`+1 helper, 96 `@Test`, 12 `resetForTests` classes). Verdict: APPROVED → `reviews/step-rp-docs-review-r1.md`.
- `rp-docs-sdk` review r1 (2026-12-18, reviewer): `git diff docs/` = 14 files, docs/** only; `git diff --check` clean. Code claims verified — `L1AppStarter.java` `processing("l1-bootstrap", 7, ...)` + exactly 7 `advanceStep()` calls (:62,:79,:85,:91,:106,:110,:113); `L1ModuleBuilderController.buildCoreConfigModules` builds Security/Progress/Execution via core env builders + `storeModule` upsert + `getModule(type)==module` verify, error strings match docs; `InfraPlaneAdapter.java:140` fresh `NetworkRequestSenderModule` per send, `:146` propagates logStatus/message; core @ `d8510f2` — `ClientsModule.java:29` QUEUE_CAPACITY=256, `ClientsModuleBuilder.java:172-178` WAIT_ENABLED=false/WAIT_MILLIS=0, `bodyReaderExecutor`/`bodyReaderQueuePermits` instance fields (`NetworkRequestSenderModule.java:111-116`), WARNING `body-reader-queue-full` rejection (:1482); `parseBytes`→`Parse.toBytes` decimal KB/MB/GB (`Parse.java:148-156`) for both `HTTP_RESPONSE_*_BODY_BYTES`; Vault path also per-request sender (`VaultServerAdapterModule.java:83`); `variables/README.md` core-pointer table = exactly 14 rows. USER GATE: `ls docs/reference/configuration/variables/core/` = 14 pre-existing pages + README, zero additions — no SECURITY_TOKEN_*/TERMINAL_PROGRESS_*/EXECUTION_MODULE_* pointer pages; groups named in index prose only. Reviewer ran `bash tools/docs/check-docs.sh` → exit 0; all 14 touched pages carry `Last verified: 2026-12-18`; guarantees-registry test names exist (`L1ModuleBuilderControllerTest:72,100,119`, `L1AppStarterTest:382`); reviewer re-ran `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` → BUILD SUCCESS, 96 tests / 0 failures. Verdict: APPROVED → `reviews/step-rp-docs-sdk-r1.md`.

## rp-pom-sync-2 evidence (2026-12-18)

### Versions changed in `infra-plane-integration-sdk/pom.xml`
- `tools.jackson:jackson-bom`: 3.3.0 → 3.3.1 (dependencyManagement import, pom.xml:60)
- `maven-surefire-plugin`: 3.6.1 → 3.7.0 (plugins, pom.xml:151)
- `dependency-check-maven` (profile `security-scan`): 13.0.0 → 13.1.0 (pom.xml:339)

### build-helper / pitest decision
SDK pom has neither `build-helper-maven-plugin` nor `pitest-maven` → NOT added (core-only
tooling; SDK has no extra test-source roots or mutation-testing profile). Recorded per step spec.

### Systematic version comparison vs core pom (`core/core/pom.xml` @ d8510f2)
Shared artifacts, SDK vs core after this step — ALL MATCH:

| artifact | SDK | core |
|---|---|---|
| jackson-bom | 3.3.1 | 3.3.1 |
| spring-boot-dependencies (BOM, `${spring-boot.version}` = 4.2.0) | 4.2.0 | 4.2.0 |
| maven-enforcer-plugin | 3.7.0 | 3.7.0 |
| maven-resources-plugin | 3.5.0 | 3.5.0 |
| maven-compiler-plugin | 3.16.0 | 3.16.0 |
| maven-surefire-plugin | 3.7.0 | 3.7.0 |
| maven-jar-plugin | 3.5.1 | 3.5.1 |
| jacoco-maven-plugin | 0.8.16 | 0.8.16 |
| central-publishing-maven-plugin | 0.12.0 | 0.12.0 |
| cyclonedx-maven-plugin | 2.9.3 | 2.9.3 |
| maven-source-plugin | 3.4.0 | 3.4.0 |
| maven-javadoc-plugin | 3.12.0 | 3.12.0 |
| maven-gpg-plugin | 3.2.8 | 3.2.8 |
| dependency-check-maven | 13.1.0 | 13.1.0 |

Core-only (no SDK counterpart, correctly absent): build-helper-maven-plugin 3.9.0,
pitest-maven 1.31.0, pitest-junit5-plugin 1.2.3, exec-maven-plugin 3.8.0,
japicmp-maven-plugin 0.28.0, jmh/jcstress deps. SDK-only: `io.github.dp-3510:core`
2.0.0-beta-01-SNAPSHOT dependency (version parity is ca-11/core-snapshot concern).
`test.excluded.groups` property text is identical in both poms (verified by diff of
properties block).

### Verification
- `git diff --check` → clean (exit 0). Note: pre-existing uncommitted `.github/workflows/ci.yml`
  changes belong to `rp-ci-sha-pin-2` (parallel step), untouched by this step.
- `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` → **BUILD SUCCESS**,
  Tests run: 93, Failures: 0, Errors: 0, Skipped: 0 (Total time 7.788 s).
  No stale-SNAPSHOT/API failures observed — verify passed against whatever core SNAPSHOT
  is currently installed.

## Step table

| Step | State | Notes |
|------|-------|-------|
| ca-11 | APPROVED (r1) | core `dev` ≡ `origin/main` `d8510f2` re-verified; `mvn clean install -DskipTests` BUILD SUCCESS → `core-2.0.0-beta-01-SNAPSHOT` in `~/.m2`; SDK `mvn clean verify` BUILD SUCCESS (93 tests, 0 failures). Review: `reviews/step-ca-11-r1.md`. |
| rp-pom-sync-2 | APPROVED | pom version sync verified r1 → `reviews/step-rp-pom-sync-2-r1.md`; 14/14 shared versions match core, `clean verify` green. |
| ca-12 | APPROVED | Adoption audit verified r1 → `reviews/step-ca-12-r1.md`; 9/9 areas AUTOMATIC/NO-IMPACT confirmed, zero NEEDS-CODE, `clean test` green (96/0). |
| rp-expl-env | APPROVED | Reviewed r1 → `reviews/step-rp-expl-env-r1.md`; env vars/defaults/comment verified vs core @ d8510f2; `check-docs.sh` exit 0; `git diff --check` clean. |
| rp-docs-sdk | APPROVED | Reviewed r1 → `reviews/step-rp-docs-sdk-r1.md`; 14 docs files verified vs code (7-step bootstrap, buildCoreConfigModules, per-request sender, 256/false/0 defaults, KB/MB/GB parseBytes, 14-pointer count); user gate honored (no new pointer pages); reviewer ran `check-docs.sh` exit 0, `git diff --check` clean, `mvn test` 96/0. |
| rp-changelog-2 | APPROVED | Reviewed r1 → `reviews/step-rp-changelog-2-r1.md`; all entry facts independently verified (core SHA `d8510f2`, jackson-bom 3.3.1 / surefire 3.7.0 / dep-check 13.1.0, 4 action pins, 7-step bootstrap `L1AppStarter.java:55`, 96 tests via surefire-reports, HTTP_BODY_READER defaults 256/false/0, WARNING rejection `NetworkRequestSenderModule.java:1317`, abstract `parseBytes` ×2 `LxEnvironmentInt.java:144-157`, zero `implements LxEnvironmentInt` in SDK); reviewer ran `check-docs.sh` exit 0, `git diff --check` clean. No further review pass required. |
|| rp-docs-review | APPROVED | Reviewed r1 → `reviews/step-rp-docs-review-r1.md`; 12 doc/expl fixes verified vs code + core @ d8510f2; reviewer ran `check-docs.sh` exit 0, `git diff --check` clean, independent stale-content sweep clean; frozen `docs/2.0.0/` untouched; user gate honored. |
| ca-14 | APPROVED | Reviewed r1 → `reviews/step-ca-14-r1.md`. Reviewer independently re-ran all load-bearing gates: `clean verify` BUILD SUCCESS (96 tests / 0 failures), `check-docs.sh` exit 0, consumer-maven `clean verify` BUILD SUCCESS (2 tests), `git diff --check` clean, `git status --short` = 33 modified entries all mapped to approved steps (0 untracked). No further review pass required. |

## Verification evidence log

### rp-changelog-2 (implementer, 2026-12-18)

- Files changed: `CHANGELOG.md` (+38/-13 lines in `[2.0.0-beta-01-SNAPSHOT] - Unreleased`), `plan/core-main-resync-2/STATUS.md` (status rows + evidence). No other files; no commits.
- Entries added — Added: explicit L1 bootstrap wiring of core `SecurityModule`/`ProgressModule`/`ExecutionModule` via core env builders + `storeModule`, 7-step `l1-bootstrap`, 96 tests total. Changed: core SNAPSHOT resync to `origin/main` `d8510f2`; body-reader backpressure WARNING rejection + `HTTP_BODY_READER_*` vars (per-send queue, practically unreachable); abstract `LxEnvironmentInt.parseBytes` consumer-breaking warning + `KB`/`MB`/`GB` suffixes for `HTTP_RESPONSE_*_BODY_BYTES`; pom alignment (jackson-bom 3.3.1, surefire 3.7.0, dependency-check 13.1.0) + CI re-pins (checkout v7.0.1, setup-java v6.3.0, setup-node v7.2.0, upload-artifact v7.0.2); docs sweep.
- Verification: `bash tools/docs/check-docs.sh` → exit 0; `git diff --check` → clean.
- `rp-changelog-2` review r1 (2026-12-18, reviewer): `git diff CHANGELOG.md` = +32/-0 pure additions in `[2.0.0-beta-01-SNAPSHOT] - Unreleased` (1 Added + 5 Changed). Facts verified — core `origin/main` = `d8510f228f…`; pom diff = jackson-bom 3.3.1 / surefire 3.7.0 / dep-check 13.1.0 only; ci.yml pins carry `# v7.0.1`/`# v6.3.0`/`# v7.2.0`/`# v7.0.2` comments; `L1AppStarter.java:55` `processing("l1-bootstrap", 7, ...)`; surefire-reports total = 96 tests / 0 failures; core `ClientsModule.java:29,117-119` → 256/false/0 defaults; `NetworkRequestSenderModule.java:1317` WARNING `errorWithoutOutput` rejection; `LxEnvironmentInt.java:144-157` two abstract `parseBytes` (no `default`); SDK `implements LxEnvironmentInt` = 0 hits. Reviewer ran `bash tools/docs/check-docs.sh` → exit 0 and `git diff --check` → clean. Non-blocking: implementer evidence log says "+38/-13" but actual diff is +32/-0. Verdict: APPROVED → `reviews/step-rp-changelog-2-r1.md`.

### ca-11

- Core repo `/home/main/Projects/Repositories/own/sdks/core`, branch `dev`:
  - `git rev-parse origin/main` → `d8510f228f5594f5e71d7a0b6c4bab5471467b90` ✔ matches expected `d8510f2`.
  - `git diff --stat origin/main dev` → empty (no output); `git diff --quiet origin/main dev` exit 0 → `dev` content-identical to `origin/main`.
  - `git status --porcelain` → clean worktree.
  - `mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests` → **BUILD SUCCESS** (exit 0, Total time 20.465 s). Installed `core-2.0.0-beta-01-SNAPSHOT.jar` + cyclonedx bom to `/home/main/.m2/repository/io/github/dp-3510/core/2.0.0-beta-01-SNAPSHOT/`. japicmp compat report generated (no failure). Core writes confined to `core/target/` outputs.
  - SDK repo `/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk`, branch `dev` (worktree dirty: `infra-plane-integration-sdk/pom.xml` + `.github/workflows/ci.yml` modified by sibling steps `rp-pom-sync-2`/`rp-ci-sha-pin-2` — NOT touched by ca-11):
    - `mvn -B -ntp clean verify` run from `infra-plane-integration-sdk/infra-plane-integration-sdk` (the Maven module subdir — repo root has no pom.xml) → **BUILD SUCCESS** (exit 0, Total time 6.619 s). Tests run: 93, Failures: 0, Errors: 0, Skipped: 0. Artifact `infra-plane-integration-sdk-2.0.0-beta-01-SNAPSHOT.jar` built. No compile breaks vs new core SNAPSHOT — additive core changes confirmed compatible.
    - Note: an earlier `mvn clean verify` attempt from the repo root failed with `MissingProjectException` (no pom.xml at root) — corrected by running in the module subdir; no source impact.
  - Files changed by ca-11: `plan/core-main-resync-2/STATUS.md` only (plus Maven `target/` outputs and `~/.m2` installs, per `touches`). No source edits, no commits.

### ca-11 review r1 (reviewer, 2026-12-18) — APPROVED

- `git rev-parse origin/main` → `d8510f228f5594f5e71d7a0b6c4bab5471467b90`; `git diff --quiet origin/main dev` exit 0 (dev tree-identical); core worktree clean.
- `~/.m2` core SNAPSHOT jar: 1,003,946 B, mtime today 19:10 (fresh vs 975,022 B e9de3c8-era).
- Reviewer re-ran `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` → BUILD SUCCESS, 93 tests / 0 failures (7.237 s).
- SDK worktree dirt limited to sibling-step files (`pom.xml`, `ci.yml`); no ca-11 source edits.
- Verdict file: `plan/core-main-resync-2/reviews/step-ca-11-r1.md`.

## ca-12 audit — adoption audit for core delta `e9de3c8..d8510f2` (2026-12-18)

Audit-only step; no src changes (touches = STATUS.md). Evidence gathered against core @
`d8510f2` and installed SNAPSHOT `core-2.0.0-beta-01-SNAPSHOT.jar` (`~/.m2`, built
2026-12-18 19:10 by ca-11; `unzip -l` confirms `SecretScrubber`, `SecurityModule`,
`ProgressModule`, `ExecutionModule`, `Parse.toBytes` present).

### Per-area dispositions

1. **HTTP body-reader backpressure — AUTOMATIC (no SDK code needed).**
   SDK sends all infra-plane HTTP via `new NetworkRequestSenderModule(client).trySend(...)`
   at `InfraPlaneAdapter.java:140`, wrapped by `HttpClientsFallbackHandler.executeWithFallback`.
   Core rejects a saturated bounded reader queue with
   `ProcessingResult.error(LogStatus.WARNING, "...body-reader-queue-full...")`
   (`NetworkRequestSenderModule.java:1473-1484`) — never an exception; SDK propagates it as a
   failed `ProcessingResult` at `InfraPlaneAdapter.java:145-146`. Note: the body-reader
   executor/queue is per-sender-instance (`NetworkRequestSenderModule.java:111`) and SDK
   news a sender per request, so the 256-task bound is per-send — rejection is practically
   unreachable for SDK traffic but the WARNING contract holds if core later shares executors.
   New env vars `HTTP_BODY_READER_QUEUE_CAPACITY` (default 256), `HTTP_BODY_READER_WAIT_ENABLED`,
   `HTTP_BODY_READER_WAIT_MILLIS` are core-owned; SDK inherits behavior via `ClientsModule`.
   Docs handoff: rp-docs-sdk should note WARNING rejection semantics in
   `docs/2.0.0/usage/http-integration.md`.

2. **Parse.parseBytes / LxEnvironmentInt.parseBytes — NO-IMPACT for SDK surface.**
   `parseBytes(String)`/`parseBytes(String,long)` added as ABSTRACT methods on
   `LxEnvironmentInt` (core diff `LxEnvironmentInt.java` +136..157), implemented by core's
   `EnvironmentModule` (`EnvironmentModule.java` +146..160 via `Parse.toBytes`,
   `Parse.java` +126..213; decimal KB/MB/GB suffixes). SDK implements `LxEnvironmentInt`
   NOWHERE (repo-wide grep: zero `implements LxEnvironmentInt`), so no compile break —
   proven by green build. All SDK-owned env vars are non-byte-sized: booleans/strings/port
   in `InfrastructureModuleBuilder.java:28-55` and char[] secrets in
   `InfrastructureSecretsEnvLoader.java:62,72` (APP_AUTH_CLEAR_KEY, APP_ACCESS_TOKEN) and
   `VaultSecretsEnvLoader.java:58-59` (INFR_VAULT_SECRET_PATH, INFR_VAULT_SECRET_TOKEN).
   WARNING for downstream consumers: any third-party `LxEnvironmentInt` implementation
   outside this repo WILL fail to compile until it adds `parseBytes` — belongs in
   changelog/migration docs (rp-changelog-2).

3. **SecretScrubber / ExceptionDiagnostics — AUTOMATIC.**
   Sanitization lives inside core: `ExceptionDiagnostics.java:104` routes messages through
   `SecretScrubber.scrub(...)` before newline flattening; every SDK
   `ProcessingResult.error(..., e)` path benefits with zero code change. SDK never logs
   secret material: secrets stay `char[]` end-to-end (`parseCharArray` →
   `LxSecretStoreInt.put` → `get().getData()`), appear only as HTTP header values
   (`BaseRequestsBuilder.java:59`) and Vault tokens via core sender (`X-Vault-Token`
   handled inside core sender). No SDK logging bypass found (no System.out/printStackTrace
   of exceptions in src/main).

4. **Registry/token/secret authz hardening — NO-IMPACT (re-verified ca-07 style).**
   `RegistryModule` +419, `RegistryManagerModule`, `TokenManagerModule` +256,
   `SecretManagerModule` +52 are internal hardening (foreign-SPI locking, scope snapshots,
   token generation bounds). SDK surface untouched: `LxSecretStoreInt` not in the delta;
   `LxRegistryInt`/`LxRegistryManagerInt` diffs are javadoc + new `ROOT_REGISTRY_ID`
   constant only — zero method signature changes. SDK call sites
   (`ModuleManager.getSecretManager()`, `exist/get/put`, test-only
   `getModuleRegistry().storeModule` at `InfrastructureSecretsLoaderTest.java:152`) all
   compile — proven by green build.

5. **ModuleManager lifecycle/OOM latch, execution admission/shutdown, perf lifecycle —
   NO-IMPACT.** `ModuleManager.java` delta adds only internals + test hooks
   (`resetOutOfMemoryDetectedForTests`, `setCoreLifecycleStatusForTests`,
   `CORE_LIFECYCLE_LOCK`, mark-only `setOutOfMemoryDetected`). No public signature removed
   or changed; every SDK `ModuleManager.*` call site (full inventory grepped:
   getMainModule, get/add/replace/existsAdditionalModules, getSecretManager,
   setEnvironment, get/setTerminalProgressController, set/getCustomHttpClient,
   set/getDefaultHttpClient, set/getTrustEveryOneHttpClient, set/getVaultModule,
   set/getObjectMapper, set/getClientsModule, getModule, existModule, removeModule,
   getModuleRegistry, getTerminal, initTerminal, resetForTests, getEnvironment) still
   exists. SDK never calls `setOutOfMemoryDetected` and imports nothing from `execution`/
   `perf` packages. `CoreStarterModule` and `LxAppStarterInt` unchanged.

6. **New config modules Security/Progress/Execution — AUTOMATIC via core L0; SDK wiring
   owned by ca-13 (now IMPLEMENTED).** New env vars (core-owned; SDK docs = index-level
   notes only per user gate): `SECURITY_TOKEN_ID_GENERATION_ATTEMPTS`,
   `SECURITY_TOKEN_SECRET_LENGTH_CHARS`; `TERMINAL_PROGRESS_*` ×8 (BLINK_PERIOD_MS,
   DEFAULT_WIDTH, DESCRIPTION_MAX_LENGTH, MAX_LINE_WIDTH, MAX_VISIBLE_ROWS, MIN_LINE_WIDTH,
   MIN_WIDTH, NAME_MAX_LENGTH); `EXECUTION_MODULE_*` ~15 incl.
   `EXECUTION_MODULE_PERMIT_WAIT_ENABLED/MILLIS`. SDK-observable effects for docs:
   TERMINAL_PROGRESS_* tunes the bootstrap progress bars rendered via
   `L1AppStarter`/`TerminalProgressRunnerModule`; `HTTP_RESPONSE_MAX_BODY_BYTES` /
   `HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES` now accept KB/MB/GB suffixes (affects SDK HTTP
   responses through the core sender). No SDK-owned var added or changed.

7. **Interface additions — NO-IMPACT (verified).** `LxEnvironmentInt.parseBytes` is
   abstract but SDK implements the interface nowhere (area 2). `LxExecutionManagerInt`
   gains only a `default fetchWorkloadStateMap()` — source-compatible.
   `LxRegistryInt`/`LxRegistryManagerInt` javadoc+constant only. Compile proof: green
   `clean test` below, re-run AFTER ca-13 landed (96 tests).

8. **Terminal progress changes — NO-IMPACT.** Delta touches only internals of
   `TerminalProgressModule`/`TerminalProgressDisplayControllerModule` (new private
   `resolveBlinkPeriodMillis`/`resolveMaxVisibleRows`) and line-builder/renderer
   internals; zero public signature changes. `TerminalProgressRunnerModule` not in
   delta. SDK usage (`L1AppStarter`, `ModuleManager.get/setTerminalProgressController`)
   unaffected; new `TERMINAL_PROGRESS_*` vars are read by core's `ProgressModuleBuilder`.

9. **dependabot/core pom — noted; already handled by sibling rp-pom-sync-2 (APPROVED).**
   Core pom bumps: jackson-bom 3.3.0→3.3.1, surefire 3.6.1→3.7.0, build-helper
   3.6.1→3.9.0, pitest 1.30.2→1.31.0, dependency-check 13.0.0→13.1.0. SDK pom received
   jackson-bom 3.3.1 / surefire 3.7.0 / dependency-check 13.1.0; build-helper and pitest
   correctly absent from SDK pom (no test-source roots, no mutation profile). CI action
   SHA re-pins handled by rp-ci-sha-pin-2 (APPROVED). No action needed from ca-12.

### NEEDS-CODE findings

NONE. Every audited area is AUTOMATIC or NO-IMPACT. No ca-13-or-later code work derives
from this audit; ca-13 scope (module wiring) was already delivered independently.

### Observations (not delta findings, no action assigned)

- `BaseRequestsBuilder.java:59` converts the `APP_AUTH_CLEAR_KEY` `char[]` to `String`
  for the `Auth-Clear-Key` header — pre-existing pattern, unchanged by this delta;
  flagged for orchestrator awareness only.
- Third-party (non-SDK, non-core) implementers of `LxEnvironmentInt` will break on the
  new abstract `parseBytes` — belongs in changelog/migration docs (rp-changelog-2).

### Verification commands run

- `git -C core diff e9de3c8..d8510f2` — per-file inspection of all 43 changed
  main-source files plus interface/pom diffs.
- `unzip -l ~/.m2/repository/io/github/dp-3510/core/2.0.0-beta-01-SNAPSHOT/core-2.0.0-beta-01-SNAPSHOT.jar`
  — new classes present (jar mtime 2026-12-18 19:10, ca-11 install of d8510f2).
- `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean test` → **BUILD SUCCESS,
  Tests run: 96, Failures: 0, Errors: 0, Skipped: 0** (4.8 s; re-run after ca-13 landed —
  an earlier run mid-step showed 93/0).
- repo-wide greps: `implements LxEnvironmentInt` (0 hits), `Parse.` usage,
  `ModuleManager.*` call-site inventory, full core-import inventory of SDK src/main.

## rp-docs-sdk evidence (2026-12-18)

### Claims verified against code before writing

- **Body-reader backpressure:** SDK `InfraPlaneAdapter.sendRequest`
  (`tools/adapters/infra_plane/InfraPlaneAdapter.java`, `sendRequest` ~:130-150)
  builds `new NetworkRequestSenderModule(client).trySend(...)` inside the
  `HttpClientsFallbackHandler.executeWithFallback` operation — a fresh sender
  per request. Core `NetworkRequestSenderModule` keeps `bodyReaderExecutor` /
  `bodyReaderQueuePermits` as **instance** fields (core
  `tools/network/NetworkRequestSenderModule.java:111-116`, lazy creation
  ~:1408-1421), so each SDK send owns a fresh queue — ca-12's "practically
  unreachable" claim confirmed. Saturation rejection is
  `ProcessingResult.error(LogStatus.WARNING, "...body-reader-queue-full...")`
  (`bodyReaderQueueFullRejection`, ~:1473-1484) — a failed result, not an
  exception; SDK propagates `responseResult.getLogStatus()`/message. Knobs
  verified in `ClientsModuleBuilder.java:173-181` +
  `ClientsModule.java:24-29`: `HTTP_BODY_READER_POOL_SIZE` (default 4),
  `HTTP_BODY_READER_QUEUE_CAPACITY` (default 256),
  `HTTP_BODY_READER_WAIT_ENABLED` (default false),
  `HTTP_BODY_READER_WAIT_MILLIS` (default 0).
- **KB/MB/GB suffixes:** `ClientsModuleBuilder.java:152,154` parses
  `HTTP_RESPONSE_MAX_BODY_BYTES` / `HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES`
  via `environment.parseBytes` → `Parse.toBytes`
  (`tools/Parse.java:126-160`): decimal 1000-based KB/MB/GB, suffix-less value
  stays a strict `Long` byte count.
- **ca-13 wiring:** `L1AppStarter.java:55` runs
  `progressRunner.processing("l1-bootstrap", 7, ...)`;
  `L1ModuleBuilderController.buildCoreConfigModules()` builds
  `SecurityModule`/`ProgressModule`/`ExecutionModule` via core env builders and
  upserts via `ModuleManager.getModuleRegistry().storeModule`, verified by
  `ModuleManager.getModule(type) == module`. Env surfaces verified in core
  builders: `SECURITY_TOKEN_*` ×2, `TERMINAL_PROGRESS_*` ×8,
  `EXECUTION_MODULE_*` ×15.
- **Test count:** `mvn clean test`/`verify` evidence in ca-12/ca-13 reviews =
  96 tests; new proving tests are `L1ModuleBuilderControllerTest`
  (`buildsCoreConfigModulesIntoModuleManager`,
  `coreConfigModulesWiringIsIdempotent`,
  `failsCoreConfigModulesOnInvalidEnvironmentValue`) and the
  `L1AppStarterTest.fullBootstrapWithoutTerminalSucceedsWithWarningSkip`
  typed-module assertions.
- Frozen `docs/2.0.0/` tree intentionally NOT touched (frozen snapshot per
  DOCUMENTATION_STANDARDS.md).

### Files changed (docs/** + STATUS.md only)

- `docs/api/components/L1AppStarter.md` — six-step → seven-step; new bootstrap
  step 5 `buildCoreConfigModules()`; typed-registry retrieval note; footer.
- `docs/api/components/L1ModuleBuilderController.md` — contract + behavior
  notes for `buildCoreConfigModules()` (storeModule upsert, idempotent,
  env-override, exact error messages); footer.
- `docs/api/components/README.md` — component table role, diagram
  (seven-step + core config modules line); footer.
- `docs/api/components/InfraPlaneAdapter.md` — new "Body-reader queue
  saturation (core-owned)" subsection (WARNING failed-result contract,
  per-request sender → practically unreachable, core knob names); footer.
- `docs/api/interfaces.md` — six-step → seven-step; footer.
- `docs/guides/getting-started.md` — bootstrap step list includes core config
  modules; typed-registry retrieval note after the additional-module keys
  table; footer.
- `docs/guides/configuration.md` — stale "11 surfaced" core-pointer count
  corrected to 14 (verified: 14 pointer pages + 14 rows in
  `variables/README.md`); footer.
- `docs/operations/known-issues.md` — new core-runtime caveat entry for the
  `WARNING` `body-reader-queue-full` rejection; footer.
- `docs/reference/configuration/variables/core/README.md` — intro bullets for
  body-reader queue knobs and the explicitly wired Security/Progress/Execution
  modules; "all other core variables" list extended with `SECURITY_TOKEN_*`,
  `TERMINAL_PROGRESS_*`, `EXECUTION_MODULE_*` (beyond surfaced), and
  `HTTP_BODY_READER_QUEUE_*`/`WAIT_*` — names only, no pointer pages per user
  gate; footer.
- `docs/reference/configuration/variables/README.md` — same core-only group
  list extension; footer.
- `docs/reference/configuration/variables/core/HTTP_RESPONSE_MAX_BODY_BYTES.md`
  and `..._AGGREGATE_MAX_BODY_BYTES.md` — Type section documents decimal
  KB/MB/GB suffix support; footers.
- `docs/reference/configuration/variables/core/HTTP_BODY_READER_POOL_SIZE.md` —
  corrected "shared thread pool" → per-`NetworkRequestSenderModule`-instance
  pool (executor is an instance field; SDK sends via a per-request sender);
  footer.
- `docs/testing/guarantees-registry.md` — new covered guarantee row for
  `buildCoreConfigModules` wiring (enforcing code + 4 proving tests); suite
  count 93 → 96; core-owned HTTP knobs row extended with `HTTP_BODY_READER_*`;
  footer.

### Verification

- `bash tools/docs/check-docs.sh` → **exit 0** ("docs checks: OK"; markdownlint
  0 issues, link check OK, mermaid OK, freshness OK).
- `git diff --check` → clean (exit 0).
- `git status` confirms touches = `docs/**` + `plan/.../STATUS.md` (plan/ is
  gitignored) only; sibling-step files (`pom.xml`, `ci.yml`, `src/**`,
  `expl/environment/vault-mtls.env.example`) untouched.

### Notes for orchestrator

- `parseBytes`/`LxEnvironmentInt` break for third-party implementers is
  intentionally NOT in SDK docs (SDK implements nothing) — deferred to
  rp-changelog-2 per ca-12 disposition.
- Sibling step `rp-expl-env`'s uncommitted
  `expl/environment/vault-mtls.env.example` addition describes the
  body-reader pool as "shared"; the executor is actually per sender instance
  (and per-request for SDK sends). Outside this step's touches — flagged for
  that step's owner/reviewer.

## rp-expl-env evidence (2026-12-18)

### Inventory
- `expl/environment/` holds 5 templates. Only `vault-mtls.env.example` documents core
  HTTP/client vars (`CUSTOM_HTTP_CLIENT_*`, `DEFAULT_HTTP_CLIENT_*`,
  `TRUST_EVERY_ONE_HTTP_CLIENT_*`, `HTTP_REQUESTS_TIME_OUT_MS` at :77-96). The other four
  (`sdk-bootstrap`, `infrastructure-http`, `remote-config-report`, `vault-secrets`) carry
  no HTTP/client section, so no edits were made there — consistent with the last wave
  (`rp-expl-trust-all` touched only `vault-mtls.env.example`).
- `grep -rn "HTTP_RESPONSE_MAX_BODY_BYTES\|HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES"
  expl/` → zero hits: no expl file documents those vars, so the KB/MB/GB suffix comment
  update is not applicable (suffix support verified in core `ClientsModuleBuilder.java:152,154`
  via `environment.parseBytes` @ d8510f2; `Parse.toBytes` accepts decimal KB/MB/GB).

### Change
- `expl/environment/vault-mtls.env.example` — inserted after `HTTP_REQUESTS_TIME_OUT_MS=30000`
  (now :96-106): comment block + `HTTP_BODY_READER_QUEUE_CAPACITY=256`,
  `HTTP_BODY_READER_WAIT_ENABLED=false`, `HTTP_BODY_READER_WAIT_MILLIS=0`.
- Defaults verified against core @ d8510f2 (read-only):
  `core/.../modules/ClientsModule.java:29` `DEFAULT_HTTP_BODY_READER_QUEUE_CAPACITY = 256`;
  `core/.../builders/env/modules/ClientsModuleBuilder.java:172-178` parses
  `HTTP_BODY_READER_QUEUE_CAPACITY` (default `ClientsModule.DEFAULT_...`),
  `HTTP_BODY_READER_WAIT_ENABLED` (false), `HTTP_BODY_READER_WAIT_MILLIS` (0).
- Rejection semantics in the comment verified against
  `core/.../tools/network/NetworkRequestSenderModule.java:1360-1395` (bounded wait opt-in)
  and `:1473-1484` (`bodyReaderQueueFullRejection` → `ProcessingResult.error` WARNING,
  never an exception); ca-12 audit area 1 confirms SDK propagates it as failed
  `ProcessingResult` at `InfraPlaneAdapter.java:145-146`.
- Scope kept tight: no `TERMINAL_PROGRESS_*`, `EXECUTION_MODULE_*`, or
  `SECURITY_TOKEN_*` vars added — none are covered by any expl file domain and they are
  core-owned (user gate: docs = SDK-only; expl = SDK-relevant vars only).

### Verification commands run
- `git diff --check` → clean (exit 0).
- `bash tools/docs/check-docs.sh` → **exit 0**: markdownlint 133 files / 0 issues,
  link check OK (1 known frozen violation excluded), mermaid OK (1 block), freshness OK.
  (`.env.example` files are not linted; expl README/env references unchanged and still
  accurate — no new files added, descriptions still correct.)
- `git status --short expl/` → only `expl/environment/vault-mtls.env.example` modified.

### Note for downstream steps (not a defect of this step)
- `docs/reference/configuration/variables/core/` already documents core vars used by the
  SDK (`HTTP_BODY_READER_POOL_SIZE.md`, `HTTP_RESPONSE_*_BODY_BYTES.md`, retry vars) but has
  no pages yet for the three new `HTTP_BODY_READER_QUEUE_CAPACITY`/`WAIT_*` vars. Docs
  pages are outside this step's `touches` (`expl/**` + `STATUS.md`); flag for `rp-docs-sdk`.

## rp-docs-review evidence (2026-12-18)

Full documentation gap scan vs landed code (ca-11..ca-13, rp-pom-sync-2,
rp-ci-sha-pin-2, rp-docs-sdk, rp-expl-env). Scope: `docs/**`, `expl/**`
docs-only, `STATUS.md`. No src/pom/ci/CHANGELOG edits; no commits.

### Scan coverage

- **API surface:** all 24 `src/main` classes mapped to component/group pages
  (`docs/api/components/README.md` inventory verified 1:1 against the
  `find src/main -name '*.java'` list); `InfraPlaneAdapter` 17 public
  methods cross-checked against `InfraPlaneAdapter.md` contract block;
  request-builder signatures cross-checked against `RequestBuilders.md`;
  `L1AppStarter` 7-step `l1-bootstrap` + `buildCoreConfigModules` verified
  against `L1AppStarter.java` (`processing("l1-bootstrap", 7, ...)`, 7
  `advanceStep()` calls) and `L1ModuleBuilderController.java`.
- **Bootstrap flow:** `L1AppStarter.md`, `interfaces.md`,
  `getting-started.md`, `api/components/README.md` diagram — all consistent
  (7-step, core config modules before additional modules).
- **Configuration:** 11 infrastructure + 4 secrets var pages verified
  against `InfrastructureModuleBuilder.java` (exact 11 `parse*` calls) and
  the three secrets loaders (`parseCharArray`, `VAULT_USE` gates,
  `IS_CONNECTED_TO_INFRASTRUCTURE` gates, `INFR_VAULT_*` cleanup);
  `variables/README.md` + `core/README.md` = exactly 14 pointer rows/pages;
  core defaults spot-verified against core @ `d8510f2`
  (`ClientsModule.java`, `ClientsModuleBuilder.java:124-181`).
- **Operations:** `known-issues.md` body-reader WARNING entry,
  `terminal.md` command registry (all 4 SDK commands + core command list
  verified against core `placeCommand`/`replaceCommand` grep),
  `platform-support.md`.
- **Testing:** `guarantees-registry.md` — 96 `@Test` annotations counted in
  `src/test`, 12 `resetForTests` classes, all cited test names exist
  (`L1ModuleBuilderControllerTest:72,100,119`, `L1AppStarterTest:382`);
  `testing/README.md` "seventeen `*Test` classes + one helper = eighteen
  files" verified against the 18 test-tree files.
- **Guides/integration:** remote-config/remote-report/access-policy/
  secrets-and-vault verified against `EndPointModule.java` constants,
  `OwnedEntitesRequestsBuilder`/`AdditionlRequestsBuilder` HTTP methods,
  and adapter preconditions.
- **Root docs:** README, AGENTS, STYLE_GUIDE, SECURITY, RELEASING,
  CONTRIBUTING, MIGRATION_MAP, CHANGELOG (already current for resync-2).
- **expl/:** README index vs actual tree (exact match), per-example
  READMEs, `integration-expectations.md`, `vault-expectations.md`,
  `java-21-template-expectations.md`, env templates.
- **Frozen `docs/2.0.0/`:** `git status` confirms zero modifications —
  intentionally untouched, no action.
- **Cross-checks:** grepped stale numbers/names — found and fixed the items
  below; `tools.clients`/`tools.infra_plane` hits are all inside
  `MIGRATION_MAP.md`'s intentional old→new table; `com.fasterxml.jackson`
  hits are correct dual-Jackson notes.

### Gaps found and fixed (docs/** + expl docs only)

1. `README.md` — stale "six-step `l1-bootstrap` session" → seven-step
   (current-line paragraph); added a "What is new in 2.0.0" bullet for the
   explicit Security/Progress/Execution config-module wiring. (The
   "six-step" inside the 1.5.1 historical note kept — accurate for that
   release.)
2. `docs/operations/known-issues.md` — jackson-bom `3.3.0` → `3.3.1`
   (pom bumped by rp-pom-sync-2).
3. `docs/operations/platform-support.md` — "see the reference configuration
   area once populated" → populated; now links
   `reference/configuration/variables/`.
4. `docs/api/components/SecretLoaders.md` — "Per-variable pages are planned"
   → pages exist; now links `reference/configuration/variables/`.
5. `docs/api/components/InfrastructureModuleBuilder.md` — same stale
   "planned" wording → links `variables/infrastructure/`.
6. `docs/api/components/Commands.md` — "`docs/operations/terminal.md`
   (planned)" → real link to `operations/terminal.md`.
7. `docs/api/components/L1CommandSetter.md` — "Operations page (planned)" →
   real link to `operations/terminal.md`.
8. `docs/reference/configuration/variables/core/EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS.md`
   — dropped stale "at line 110" citation (parse call moved; verified at
   `ExecutionModuleBuilder.java:116` in core @ d8510f2).
9. `docs/reference/conventions/result-statuses.md` — corrected the
   `InfrastructureSecretsLoader` cleanup-failure example: the
   `error(WARNING)` result is constructed for its log entry and discarded
   (no caller sees `getSuccess()==false`); overall load still succeeds.
10. `docs/MIGRATION_MAP.md` — Status column reconciled: all 7 directory-map
    rows `pending` → `landed`, "new areas" table gained a Status column
    (`landed` ×5); added `security` to the core interfaces-split subpackage
    list (matches `api/interfaces.md`).
11. `docs/reference/configuration/variables/core/HTTP_BODY_READER_POOL_SIZE.md`
    — Purpose updated for the post-delta bounded queue: pending
    body-reader tasks are capped by `HTTP_BODY_READER_QUEUE_CAPACITY`
    (256) with `WARNING` rejection unless `HTTP_BODY_READER_WAIT_ENABLED`;
    added the three knobs to Related variables.
12. `expl/downstream/integration-expectations.md` — L1 bootstrap sequence
    now includes the `buildCoreConfigModules()` step (was omitted).

### Dispositions (checked, no action)

- `docs/architecture/README.md` "planned" page table — pages genuinely not
  yet written; status column is honest.
- `docs/README.md` architecture "skeleton" status — same.
- `README.md` "six-step" inside the 1.5.1 historical notes — historically
  accurate (7th step added in 2.0.0-beta-01 by ca-13).
- `docs/MIGRATION_MAP.md` old package names — intentional old→new
  migration table.
- `docs/2.0.0/**` — frozen snapshot, zero edits.
- `expl/environment/*.env.example` — only `vault-mtls.env.example` carries
  the HTTP/client section (rp-expl-env scope); other templates have no
  HTTP vars to document; `.env` files outside this step's touches anyway.
- `SECURITY_TOKEN_*`/`TERMINAL_PROGRESS_*`/`EXECUTION_MODULE_*` pointer
  pages — intentionally absent per user gate (index-level prose only).

### Files changed by this step

`README.md`, `docs/MIGRATION_MAP.md`,
`docs/api/components/{Commands,InfrastructureModuleBuilder,L1CommandSetter,SecretLoaders}.md`,
`docs/operations/{known-issues,platform-support}.md`,
`docs/reference/conventions/result-statuses.md`,
`docs/reference/configuration/variables/core/{EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS,HTTP_BODY_READER_POOL_SIZE}.md`,
`expl/downstream/integration-expectations.md`,
`plan/core-main-resync-2/STATUS.md`. All touched evergreen pages carry
`Last verified: 2.0.0-beta-01-SNAPSHOT — 2026-12-18`.

### Verification

- `bash tools/docs/check-docs.sh` → **exit 0** (markdownlint 133 files / 0
  issues, link check OK, mermaid OK, freshness OK).
- `git diff --check` → clean (exit 0).
- `git status --short docs/2.0.0` → 0 modifications (frozen tree intact).
- No `src/`, `pom.xml`, `.github/`, or `CHANGELOG.md` edits by this step.

## ca-14 final gate evidence (2026-12-18)

Verification-only step; no source/doc edits; no commits. Repo: infra-plane-integration-sdk, branch `dev`.

1. `npm ci --prefix tools/docs` → exit 0 (276 packages added, 4 low severity vulns reported by audit — informational only).
2. `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` ×2 → both **BUILD SUCCESS**, exit 0; run 1: Tests run 96 / Failures 0 / Errors 0 / Skipped 0 (6.619 s); run 2: BUILD SUCCESS (5.963 s); a third identical run used to capture the aggregate line also showed `Tests run: 96, Failures: 0, Errors: 0, Skipped: 0`.
3. `bash tools/docs/check-docs.sh` → exit 0 ("docs checks: OK"; markdownlint 133 files / 0 issues, links OK with 1 known frozen violation excluded, mermaid OK, freshness OK).
4. `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean install -DskipTests` → BUILD SUCCESS; then `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify` → BUILD SUCCESS, Tests run: 2, Failures: 0 (2.799 s) — consumer example green against freshly installed SNAPSHOT incl. orchestrator surefire 3.6.1→3.7.0 bump in `expl/consumer-maven/pom.xml`.
5. `git diff --check` → clean (exit 0).
6. `git status --short` inventory — 31 modified entries, all mapped to approved steps: `.github/workflows/ci.yml` (rp-ci-sha-pin-2); `infra-plane-integration-sdk/pom.xml` (rp-pom-sync-2); `src/main` ×2 + `src/test` ×2 (ca-13); `docs/**` ×19 + `README.md` + `expl/downstream/integration-expectations.md` (rp-docs-sdk, rp-docs-review); `expl/environment/vault-mtls.env.example` (rp-expl-env); `expl/consumer-maven/pom.xml` (orchestrator surefire bump, flagged in assignment); `CHANGELOG.md` (rp-changelog-2). Zero untracked files; `plan/` correctly gitignored. No unexpected files.

### ca-14 review r1 (reviewer, 2026-12-18) — APPROVED

- Reviewer independently re-ran all load-bearing gates: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` → BUILD SUCCESS, `Tests run: 96, Failures: 0, Errors: 0, Skipped: 0` (5.962 s); `bash tools/docs/check-docs.sh` → exit 0 (markdownlint 133 files / 0 issues, links OK w/ 1 known frozen violation, mermaid OK, freshness OK); `mvn clean install -DskipTests` + `mvn -f expl/consumer-maven/pom.xml clean verify` → BUILD SUCCESS, `Tests run: 2, Failures: 0` (2.735 s); `git diff --check` → clean.
- `git status --short` → **33** modified entries, 0 untracked — every file maps to an approved step (ci.yml→rp-ci-sha-pin-2; sdk pom→rp-pom-sync-2; src main/test ×4→ca-13; docs/** ×21 + README.md + integration-expectations→rp-docs-sdk/rp-docs-review; vault-mtls.env.example→rp-expl-env; consumer-maven/pom.xml→orchestrator surefire bump; CHANGELOG.md→rp-changelog-2). Non-blocking: implementer evidence says "31 entries"; actual count is 33 — count-only discrepancy, all files in-scope.
- Spot-checks: ca-13 proving tests present (`L1ModuleBuilderControllerTest.java:72,100,119`; `L1AppStarterTest.java:382`); CHANGELOG `[2.0.0-beta-01-SNAPSHOT] - Unreleased` resync-2 entries present (verified in rp-changelog-2 r1). PLAN.md ca-14 acceptance = W4 line (verify ×2, docs gate, consumer-maven, diff --check) — all pass.
- Verdict: APPROVED → `reviews/step-ca-14-r1.md`. Execution stage COMPLETE; initiative ready for approved publish stage.
