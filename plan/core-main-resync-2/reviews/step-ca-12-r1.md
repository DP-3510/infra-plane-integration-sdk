# Review — step ca-12 (audit), round r1

- Step: `ca-12` — adoption/hardening audit of core delta `e9de3c8..d8510f2`
- Stage: W1 (audit-only; touches = STATUS.md, no src changes)
- Review round: r1 — 2026-12-18
- Verdict: **APPROVED**

## Evidence inspected (independently produced unless noted)

1. **Backpressure (area 1) — VERIFIED.**
   - SDK send path: `infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/tools/adapters/infra_plane/InfraPlaneAdapter.java:139-140` — `new NetworkRequestSenderModule(client).trySend(requestBuildResult.getData(), bodyHandler)` inside `HttpClientsFallbackHandler.executeWithFallback`; failed `ProcessingResult` propagated at lines 145-146 (`!responseResult.getSuccess()` → error return). Matches audit claim.
   - Core rejection path: `core/core/src/main/java/io/github/dp3510/core/tools/network/NetworkRequestSenderModule.java:1473-1484` — `bodyReaderQueueFullRejection` returns `AttemptOutcome` wrapping `ProcessingResult.errorWithoutOutput(LogStatus.WARNING, "...body-reader-queue-full...")` — an error result, not an exception. Matches audit claim.

2. **parseBytes abstract (areas 2, 7) — VERIFIED.**
   - `core/core/src/main/java/io/github/dp3510/core/interfaces/environment/LxEnvironmentInt.java:144-157` — both `parseBytes(String)` and `parseBytes(String,long)` declared as interface methods with no body (abstract). Javadoc confirms decimal KB/MB/GB suffix semantics as audited.
   - `grep -rn "implements LxEnvironmentInt" infra-plane-integration-sdk/src` (main + test) → **0 hits**. Compile-safe; confirmed by green build below.

3. **SecretScrubber (area 3) — VERIFIED.**
   - `core/.../tools/debugging/ExceptionDiagnostics.java:6,104` — imports `SecretScrubber`, line 104 routes message through `SecretScrubber.scrub(message)` before newline flattening. Automatic for all SDK `ProcessingResult.error(..., e)` paths.

4. **Registry/token/secret authz (area 4) — VERIFIED.**
   - SDK grep for registry/token-store usage: only `ModuleManager.getSecretManager()` (InfraPlaneAdapter:57, VaultSecretsEnvLoader:48, InfrastructureSecretsEnvLoader:48, InfrastructureSecretsLoader:56,91) and `getModuleRegistry().storeModule` in `L1ModuleBuilderController.java:135` (ca-13 wiring, typed upsert — expected). No SDK calls into RegistryModule/TokenManagerModule/SecretManagerModule internals; `LxSecretStoreInt` surface unchanged. Consistent with prior ca-07 disposition.

5. **Terminal progress (area 8) — VERIFIED.**
   - `git -C core diff e9de3c8..d8510f2 -- core/src/main/java/io/github/dp3510/core/tools/progress/` — 7 files, +163/-23; grep of added/removed lines for `public` shows only one added comment line, **zero public signature changes**. `TerminalProgressRunnerModule` not in the delta file list. SDK usage (`L1AppStarter`, `ModuleManager.get/setTerminalProgressController`) unaffected.

6. **ModuleManager lifecycle (area 5) — VERIFIED.**
   - `git diff e9de3c8..d8510f2 -- core/src/main/java/io/github/dp3510/core/core/ModuleManager.java` (+130): added lines are internals (`CORE_LIFECYCLE_LOCK`, `isCoreLifecycleTransitionPermitted`, `lifecycleProgressRank`) plus two additive test hooks (`resetOutOfMemoryDetectedForTests`, `setCoreLifecycleStatusForTests`) and comments. **Zero removed or changed public signatures** — all SDK call sites remain valid (also proven by green build).

7. **BaseRequestsBuilder char[]→String observation — VERIFIED real and pre-existing.**
   - `request_builders/BaseRequestsBuilder.java:59` — `.header("Auth-Clear-Key", new String(authClearKeyResult.getData()))` converts `char[]` secret to `String` for the header. `git log` on the file: last substantive change `cea6763` (package reorganization), far predating this delta; the delta `e9de3c8..d8510f2` touched zero SDK files. Correctly classified as a non-blocking observation, not a delta finding. Audit flagged it for orchestrator awareness only — appropriate.

8. **Docs handoffs — SUFFICIENT.**
   - rp-docs-sdk handoff recorded: WARNING rejection semantics for `docs/2.0.0/usage/http-integration.md` (STATUS.md ca-12 audit §1).
   - rp-changelog-2 handoff recorded: third-party `LxEnvironmentInt` implementers break on new abstract `parseBytes` (§2 observations). Both carry enough specificity for downstream steps.

9. **Acceptance schema (PLAN.md ca-12) — SATISFIED.**
   - Required coverage: backpressure rejections ✓, parseBytes ✓, SecretScrubber messages ✓, lifecycle ✓ — all dispositioned with file:line evidence; NEEDS-CODE section explicitly states NONE with justification.

10. **Verification evidence — REPRODUCED.**
    - Reviewer re-ran `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean test` → **BUILD SUCCESS, Tests run: 96, Failures: 0, Errors: 0, Skipped: 0** (5.8 s). Matches implementer's claim; compile-proof for all NO-IMPACT dispositions.

## Findings

None blocking.

## Non-blocking observations

- `BaseRequestsBuilder.java:59` `char[]`→`String` conversion for `Auth-Clear-Key` header leaves secret material as a non-wipeable `String` in the request header — pre-existing pattern, out of scope for this delta; orchestrator may route to a future hardening step. Audit handled it correctly.
- Audit §1 notes the body-reader executor is per-sender-instance and SDK news a sender per request, so the 256-task bound is per-send — accurate reading of `NetworkRequestSenderModule.java:111`; worth keeping in rp-docs-sdk wording.
- Core repo HEAD is now merge commit `9a6d653` ("Merge origin/main into dev") with tree identical to `origin/main` = `d8510f2` — all audit evidence remains valid against the pinned baseline.

## Re-review required?

No. Audit-only step; all dispositions independently verified; no code changes to re-check.
