# Review — step `rp-expl-env` (expl), round r1

- Date: 2026-12-18
- Reviewer: independent review subagent
- Verdict: **APPROVED**

## Scope reviewed

Env-example updates for SDK-relevant new core vars (PLAN.md W2:
"`rp-expl-env` (env examples for SDK-relevant vars)"). User gate: docs describe
the SDK only; no core-owned execution/security/progress var trees. Implementer
reported: `expl/environment/vault-mtls.env.example` gained
`HTTP_BODY_READER_QUEUE_CAPACITY=256`, `HTTP_BODY_READER_WAIT_ENABLED=false`,
`HTTP_BODY_READER_WAIT_MILLIS=0` + comment block; orchestrator corrected
"shared pool" → "per-sender-instance" wording (verified below).

## Evidence inspected (produced by this reviewer unless noted)

### Diff scope (`git status --short expl/`, `git diff expl/`)

- `git status --short expl/` → only `M expl/environment/vault-mtls.env.example`.
  The other 4 expl templates (`sdk-bootstrap`, `infrastructure-http`,
  `remote-config-report`, `vault-secrets`) untouched — consistent with the
  implementer's inventory claim that only `vault-mtls.env.example` documents
  core HTTP/client vars.
- `git diff expl/` = one hunk, +10 lines after `HTTP_REQUESTS_TIME_OUT_MS=30000`
  (now :96-107), before the `# --- SDK infrastructure module ---` section.
  Placement is inside the existing "Core HTTP clients" block — style-consistent
  with the file's `# comment` + `VAR=value` conventions. No leading-space or
  trailing issues.

### Values vs core @ `d8510f2` (read-only evidence root)

- `core/.../modules/ClientsModule.java:29`:
  `DEFAULT_HTTP_BODY_READER_QUEUE_CAPACITY = 256` → example `256` ✔
- `core/.../builders/env/modules/ClientsModuleBuilder.java:172-178`:
  `HTTP_BODY_READER_WAIT_ENABLED` parsed with default `false` → example
  `false` ✔; `HTTP_BODY_READER_WAIT_MILLIS` default `0` → example `0` ✔
- Var names match the parsed env names byte-for-byte ✔

### Comment accuracy (independently verified against core source)

- "the pool lives on each sender instance" — `bodyReaderExecutor` /
  `bodyReaderQueuePermits` are per-instance volatile fields
  (`NetworkRequestSenderModule.java:111-116`), lazily created inside the
  sender at :1408-1421. The corrected wording is accurate; the earlier
  "shared pool" phrasing would have been wrong.
- "the SDK creates one sender per request" —
  `InfraPlaneAdapter.java:140`: `new NetworkRequestSenderModule(client).trySend(...)`
  inside `sendRequest`. Verified.
- "while the queue is saturated a send is rejected with a WARNING
  ProcessingResult" — bounded executor `submit` → `RejectedExecutionException`
  → `bodyReaderQueueFullRejection` returns
  `ProcessingResult.errorWithoutOutput(LogStatus.WARNING, "...body-reader-queue-full...")`
  (~:1266-1272 and :1473-1484); also the wait-timeout path at :1238-1241.
  Never an exception. Accurate.
- "unless HTTP_BODY_READER_WAIT_ENABLED=true makes it wait up to
  HTTP_BODY_READER_WAIT_MILLIS for capacity first" —
  `queuePermits.tryAcquire(waitMillis, MILLISECONDS)` gated on `waitEnabled`
  (:1234-1239); on timeout the same WARNING rejection applies. Accurate.

### Scope check

- No `TERMINAL_PROGRESS_*`, `EXECUTION_MODULE_*`, or `SECURITY_TOKEN_*` vars
  added — correct per user gate (core-owned, not SDK-observable expl surface).
- `HTTP_RESPONSE_MAX_BODY_BYTES` / `HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES`
  correctly absent: `grep -rn` over `expl/` source files → zero hits (only
  hits were `expl/consumer-maven/target/surefire-reports/*.xml` build
  artifacts, not expl templates). Suffix-comment update correctly judged
  not applicable.

### Verification commands run by this reviewer

- `bash tools/docs/check-docs.sh` → **exit 0** ("docs checks: OK"; markdownlint
  133 files / 0 issues, link check OK with 1 known frozen violation, mermaid OK,
  freshness OK). Independently reproduced.
- `git diff --check` → exit 0, clean.
- `git status --short expl/` → single modified file, as above.

## Findings

None blocking.

## Non-blocking observations

1. The comment says the queue "bounds pending body reads" — precise enough;
   core's own comment notes the permit bounds QUEUED tasks while running
   readers don't consume it (:1228-1232). Cosmetic nuance, no action.
2. Implementer's note (carried in STATUS.md) that
   `docs/reference/configuration/variables/core/` lacks pointer pages for the
   three new vars is a `rp-docs-sdk`/`rp-docs-review` concern, outside this
   step's `expl/**` touches. Flagged, not a defect here.
3. Rejection is practically unreachable for SDK traffic (per-request sender →
   fresh queue of 256 per send), which the comment conveys implicitly via
   "each sender instance"; ca-12 audit area 1 concurs.

## Conclusion

All acceptance criteria satisfied: exactly one expl file changed; the three
vars and defaults match core `d8510f2` exactly; the comment accurately
describes per-sender-instance pooling, WARNING rejection semantics, and the
opt-in wait behavior; scope correctly excludes core-owned groups and the
absent `HTTP_RESPONSE_*_BODY_BYTES` vars; docs gate green; diff clean.
**APPROVED.** No further review pass required.
