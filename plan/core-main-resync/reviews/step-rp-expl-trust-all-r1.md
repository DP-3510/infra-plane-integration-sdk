# Review — rp-expl-trust-all r1

- step: `rp-expl-trust-all` (stage: expl; wave W5)
- review round: r1
- date: 2026-12-17
- verdict: **APPROVED**

## Evidence inspected

- `git diff expl/` — full read; exactly 3 modified files:
  `expl/environment/vault-mtls.env.example`, `expl/vault/vault-expectations.md`,
  `expl/downstream/integration-expectations.md`. `expl/README.md` confirmed unchanged.
- `expl/environment/vault-mtls.env.example:85-96` — comment block + `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=false`
  at line 94, directly after `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=false` at line 93.
- `expl/vault/vault-expectations.md:60-65` — trust-all paragraph now names the double build-time
  opt-in + `HttpClientsFallbackHandler` `*_FALLBACK_ENABLED` selection; production warning retained.
- `expl/downstream/integration-expectations.md:141-146` — precondition 1 now states the OVERRIDE
  build-time opt-in and the FALLBACK_ENABLED selection flag.
- `expl/README.md:25-26` — safety item 6 still reads "insecure and opt-in only" (unchanged;
  parity with core `expl/README.md:27` per `sections/repo-parity.md` §1.6).
- Cross-checks against core (read-only evidence root
  `/home/main/Projects/Repositories/own/sdks/core`):
  - `core/.../builders/clients/TrustEveryOneHttpClientBuilder.java:25-35` — build refused unless
    BOTH `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` and `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` are true;
    `LogStatus.SECURITY` refusal message confirms "core builder refuses otherwise" wording.
  - `core/.../builders/env/modules/ClientsModuleBuilder.java:140-147` — all three env vars parsed
    (`BUILD_TRUST_EVERY_ONE_HTTP_CLIENT`, `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED`,
    `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`), names verbatim-correct.
  - `core/.../modules/ClientsModule.java:38-45` — all three fields exist as `public final boolean`.
  - `core/.../loaders/remote/secrets/NetworkSecretsLoaderModule.java:37` — core use-site consults
    only `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED`.
- SDK-side mirror check (post-ca-05 state):
  `infra-plane-integration-sdk/.../tools/network/HttpClientsFallbackHandler.java:55-89` — reads only
  the three `*_FALLBACK_ENABLED` flags under the `clientsModule != null && ARE_SET` guard with secure
  defaults (`trustEveryOneFallbackEnabled = false`); zero `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`
  references in SDK `src/main` (grep empty). Docs wording matches landed behavior exactly.
- Commands run by reviewer (own evidence, not reused):
  - `git diff expl/` — reviewed in full (above).
  - `git diff --check` — clean (exit 0).
  - `bash tools/docs/check-docs.sh` — **exit 0**: markdownlint 130 files / 0 issues,
    link check OK (1 known frozen violation excluded), mermaid OK, freshness OK.
  - `grep -rn "TRUST_EVERY_ONE|trust-all|trust all" expl/` — hits only in the 3 touched files,
    `expl/README.md`, and gitignored `expl/consumer-maven/target/` surefire reports; no other
    expl source/doc carries stale trust-all wording within this step's scope.
  - `grep -n "insecure and opt-in only" expl/README.md` → line 25 (acceptance wording confirmed).

## Acceptance criteria check (PLAN.md `rp-expl-trust-all` schema)

- `grep -n "TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE" expl/environment/vault-mtls.env.example` hits —
  YES (comment line 88 + assignment line 94).
- Both expectations docs mention the double opt-in — YES:
  `vault-expectations.md` names "double build-time opt-in" with both flag names;
  `integration-expectations.md` states the OVERRIDE build-time opt-in and the FALLBACK_ENABLED
  selection flag alongside the BUILD flag list.
- `expl/README.md` safety item 6 still reads "insecure and opt-in only" — YES (unchanged,
  `expl/README.md:25`).
- `bash tools/docs/check-docs.sh` exits 0 — YES (verified independently).

## Semantics verification (OQ-2 mirror-core amendment)

The three-flag chain is described correctly everywhere:

- `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` + `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` = build-time gate,
  enforced by core's `TrustEveryOneHttpClientBuilder` ("the core builder refuses otherwise" —
  accurate, core returns `ProcessingResult.error(LogStatus.SECURITY, ...)`).
- `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` = use-site selection flag consulted by the SDK
  fallback handler only (handler reads `clientsModule.TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED`
  under the ARE_SET guard; no OVERRIDE consult — verified in source).
- No wording anywhere implies the SDK consults OVERRIDE at use-site. The env.example comment's
  "The SDK's fallback handler can select it only when TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED
  =true" correctly attributes selection solely to the FALLBACK_ENABLED flag.

"Do not use in production" warning preserved in all touched files (env.example comment lines
91-92, vault-expectations.md trailing sentence, integration-expectations.md "insecure and
opt-in only", expl/README.md item 6).

## Findings

None blocking.

### Non-blocking observations

1. `expl/environment/vault-mtls.env.example:90-91` — the comment wraps mid-flag:
   `...only when TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` / `# =true.` The flag name and its
   value are split across two comment lines, rendering as `..._ENABLED\n=true`. Semantically
   readable and harmless; a future cosmetic pass could reflow to keep the flag name whole on one
   line. Not worth holding the step.
2. `integration-expectations.md` describes the chain as "the additional build-time opt-in
   `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true`" appended to the existing BUILD-flag list — the
   double-opt-in requirement is conveyed but the word "double" does not appear in that file
   (it does in `vault-expectations.md`). Acceptance only requires "mention the double opt-in";
   the substance (both flags required before core can build) is fully stated. Acceptable.
3. `expl/consumer-maven` untouched — correct per step boundary (`rp-expl-fqn` owns it at W6).

## Second pass required?

No. All acceptance criteria met; semantics match the OQ-2 amendment and the landed ca-05 code.
