# Review — step `rp-docs-sdk` (docs), round r1

- Initiative: `core-main-resync-2`
- Step stage: W2 (docs)
- Review round: r1
- Date: 2026-12-18
- Reviewer verdict: **APPROVED**

## Evidence inspected

### Diff scope

`git status --porcelain` + `git diff docs/` — 14 modified files, all under
`docs/**`; zero untracked files under `docs/`; `git diff --check` clean
(reviewer-run). Sibling-step files (`pom.xml`, `ci.yml`, `src/**`,
`expl/environment/vault-mtls.env.example`) untouched by this step.

### Code claims verified independently

- **7-step bootstrap:** `L1AppStarter.java` runs
  `progressRunner.processing("l1-bootstrap", 7, ...)`; exactly 7
  `progress.advanceStep()` calls (lines 62, 79, 85, 91, 106, 110, 113).
  Doc's renumbered 10-item sequence matches code order: core starter →
  progress controller check → started log → `CORE_AUTO_START` gate →
  `buildCoreConfigModules()` → `buildAdditionalModules()` →
  `L1CommandSetter` → adapter registration → env+remote secret loads →
  success log.
- **`buildCoreConfigModules`:** exists in
  `builders/L1ModuleBuilderController.java`; builds `SecurityModule` /
  `ProgressModule` / `ExecutionModule` via core's
  `SecurityModuleBuilder`/`ProgressModuleBuilder`/`ExecutionModuleBuilder`,
  upserts via `ModuleManager.getModuleRegistry().storeModule(...)`, verifies
  `ModuleManager.getModule(type) == module`, error strings
  `"Cannot proceed, failed to build/register X_MODULE."` — all match doc
  text. Invoked before `buildAdditionalModules()` in `L1AppStarter`.
- **Sender-per-request:** `InfraPlaneAdapter.java:140` constructs
  `new NetworkRequestSenderModule(client)` inside the fallback operation per
  send; `:146` propagates `responseResult.getLogStatus()`/`getMessage()`
  unchanged. Vault path likewise: core `VaultServerAdapterModule.java:83`
  news a sender per fetch — so the doc's "each send gets its own pool
  instance in practice" holds for both SDK send paths.
- **Body-reader knobs (core @ `d8510f2`, read-only):**
  `ClientsModule.java:29` `DEFAULT_HTTP_BODY_READER_QUEUE_CAPACITY = 256`;
  `ClientsModuleBuilder.java:172-178` parses `HTTP_BODY_READER_QUEUE_CAPACITY`
  (256), `HTTP_BODY_READER_WAIT_ENABLED` (false),
  `HTTP_BODY_READER_WAIT_MILLIS` (0); `bodyReaderExecutor`/
  `bodyReaderQueuePermits` are instance fields
  (`NetworkRequestSenderModule.java:111-116`); saturation rejection is
  `ProcessingResult.error` WARNING with `body-reader-queue-full` local cause
  (`:1482`) — never an exception. All doc statements accurate.
- **KB/MB/GB suffixes:** `ClientsModuleBuilder.java:152,154` parses both
  `HTTP_RESPONSE_MAX_BODY_BYTES` and `HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES`
  via `environment.parseBytes` → `Parse.toBytes`
  (`Parse.java:126-160`), decimal 1000-based KB/MB/GB; suffix-less = strict
  byte count. Doc "Type" additions accurate.
- **`HTTP_BODY_READER_POOL_SIZE` correction:** "shared thread pool" →
  per-`NetworkRequestSenderModule`-instance pool is correct (instance
  fields, fresh sender per SDK request). Default `4` claim consistent with
  `ClientsModule.java:24`.
- **"14 surfaced" count:** `variables/README.md` core-pointer table has
  exactly 14 rows (lines 60–73) matching 14 pointer pages + README in
  `variables/core/`; `configuration.md` "11→14" correction verified.
- **guarantees-registry:** new `buildCoreConfigModules` row names real
  proving tests — `L1ModuleBuilderControllerTest`
  `buildsCoreConfigModulesIntoModuleManager` (:72),
  `coreConfigModulesWiringIsIdempotent` (:100),
  `failsCoreConfigModulesOnInvalidEnvironmentValue` (:119), and
  `L1AppStarterTest.fullBootstrapWithoutTerminalSucceedsWithWarningSkip`
  (:382) — all exist; row text matches implementation. Suite count "96
  tests" confirmed by reviewer-run `mvn -B -ntp -f
  infra-plane-integration-sdk/pom.xml test` → **Tests run: 96, Failures: 0,
  Errors: 0, Skipped: 0**, BUILD SUCCESS.

### USER GATE check

`ls docs/reference/configuration/variables/core/` — only the 14 pre-existing
pointer pages + `README.md`; `git status` shows zero additions. No pointer
pages created for `SECURITY_TOKEN_*`, `TERMINAL_PROGRESS_*`, or
`EXECUTION_MODULE_*` internals; new groups appear only as prose names in
index-level "core-owned" lists (`variables/README.md:75-84`,
`core/README.md` policy section) plus one intro bullet describing the
explicitly-wired modules — exactly the permitted "brief index-level notes"
shape. `HTTP_BODY_READER_QUEUE_*`/`WAIT_*` likewise named in prose only.
Gate honored.

### Docs gates (reviewer-run)

- `bash tools/docs/check-docs.sh` → **exit 0** ("docs checks: OK";
  markdownlint 133 files / 0 issues, link check OK with 1 known frozen
  violation excluded, mermaid OK, freshness OK).
- `git diff --check` → clean.
- `**Last verified:**` footer = `2.0.0-beta-01-SNAPSHOT — 2026-12-18` on all
  14 touched pages (verified per-file).

### Plan conformance

PLAN.md W2 entry: "SDK-surface docs: backpressure rejection behavior,
env-var docs only where SDK-owned, guarantees-registry sync" — all three
delivered. ca-12 handoff (WARNING rejection semantics) landed in
`api/components/InfraPlaneAdapter.md` + `operations/known-issues.md`;
ca-13 wiring documented across `L1AppStarter.md`,
`L1ModuleBuilderController.md`, `components/README.md`, `interfaces.md`,
`getting-started.md`, `core/README.md`. The ca-12 suggestion to edit
`docs/2.0.0/usage/http-integration.md` was correctly NOT followed — frozen
tree per DOCUMENTATION_STANDARDS.md; implementer recorded this in evidence.
Justified deviation, not a defect.

## Findings

None blocking.

## Non-blocking observations

1. `HTTP_BODY_READER_QUEUE_CAPACITY` / `HTTP_BODY_READER_WAIT_*` affect SDK
   sends but received no pointer page — consistent with the user gate
   (index-level notes only) and the WARNING contract is documented at the
   SDK-surface level where it matters. No action required.
2. `L1AppStarter.md` step 6 still says only "registers
   `"infra-plane-response-parser"`" without mentioning the
   `"infrastructure-module"` additional module — pre-existing wording
   unchanged by this step; cosmetic only.
3. Implementer flagged (correctly, outside this step's touches) that
   `rp-expl-env`'s env example originally said "shared" pool; orchestrator
   reports the "per-sender-instance" fix already landed in
   `expl/environment/vault-mtls.env.example`. Noted for completeness.

## Further review required

No — all acceptance criteria verified against code and gates; evidence is
independently reproduced. Step may proceed to W3.
