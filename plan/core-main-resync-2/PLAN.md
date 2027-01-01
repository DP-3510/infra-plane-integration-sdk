# PLAN — core-main-resync-2

## Goal
Sync SDK to core `origin/main` @ `d8510f2` (delta `e9de3c8..d8510f2`: security/reliability
hardening wave + dependabot bumps), adopt per user decisions, full docs review, publish.

## User gate decisions (2026-12-18)
- **Docs scope: SDK docs describe the SDK only.** No mirrored core-var page trees. Document
  only SDK-observable effects (e.g. body-reader queue backpressure can reject SDK HTTP sends;
  parseBytes suffixes if SDK env surface uses them). Core-owned groups get at most brief
  index-level notes where SDK behavior is affected — no per-var pointer pages for
  execution/security/progress internals.
- **Publish: same flow** — split commits → `origin/dev` → green CI → merge `main`.
- **New core config modules: WIRE IN SDK** — explicitly build/register SecurityModule,
  ProgressModule, ExecutionModule in SDK bootstrap (ca-13), not just rely on core L0
  auto-build. Implementer must first resolve double-registration semantics
  (`ModuleManager.addModule(type,…)` on an already-L0-built type) and choose the safe
  faithful wiring; reviewer validates no duplicate/conflict.

## Core delta (researched)
Code: registry/token/secret authz hardening, ModuleManager lifecycle/OOM latch, execution
admission/shutdown races, perf lifecycle, HTTP body-reader bounded queue + opt-in
backpressure, SecretScrubber credential sanitization, Parse.parseBytes, new auto-built
Security/Progress/Execution config modules. Interfaces: additive/default only.
Env: HTTP_BODY_READER_QUEUE_CAPACITY/WAIT_ENABLED/WAIT_MILLIS; TERMINAL_PROGRESS_* ×8;
EXECUTION_MODULE_* ~15; SECURITY_TOKEN_* ×2; HTTP_RESPONSE_*_BODY_BYTES accept KB/MB/GB.
Build: jackson-bom 3.3.1, surefire 3.7.0, dependency-check 13.1.0; actions checkout v7.0.1,
setup-java v6.3.0, setup-node v7.2.0, upload-artifact v7.0.2, trivy v0.36.0.

## Steps / waves
- W0: `ca-11` — rebuild+install core SNAPSHOT @ d8510f2 (local dev ≡ origin/main, verified);
  SDK `clean verify` baseline.
- W1 (parallel, disjoint touches): `rp-pom-sync-2` (jackson-bom 3.3.1, surefire 3.7.0,
  dependency-check 13.1.0 in SDK pom), `rp-ci-sha-pin-2` (re-pin uses: to core's new SHAs),
  `ca-12` (adoption/hardening audit: SDK-facing deltas — backpressure rejections, parseBytes,
  SecretScrubber messages, lifecycle; record dispositions), `ca-13` (wire the 3 config
  modules in SDK bootstrap — after ca-11).
- W2: `rp-docs-sdk` (SDK-surface docs: backpressure rejection behavior, env-var docs only
  where SDK-owned, guarantees-registry sync), `rp-expl-env` (env examples for SDK-relevant vars).
- W3: `rp-changelog-2`, `rp-docs-review` (FULL docs audit vs landed code — user-requested).
- W4: `ca-14` final gate (verify ×2, docs gate, consumer-maven, diff --check).
- Publish: ordered split commits → `origin/dev` → CI → merge `main` on green.
