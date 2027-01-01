# Review — step `docs-api-components` (round 1)

- Step id: `docs-api-components`
- Stage: docs
- Review round: r1
- Date: 2026-12-17
- Reviewer: independent reviewer subagent
- Verdict: **APPROVED**

## Scope reviewed

`plan/core-main-parity/sections/step-decomposition.md` entry for
`docs-api-components` (goal, touches `docs/api/**`, three acceptance
criteria), cross-checked against `sections/repo-parity.md` §3
(evergreen tree: `api/README.md`, `api/components/*`, `api/interfaces.md`
pointer page) and `sections/core-adoption.md` §2.5 (ClientsModule
precondition advisory + flag-honoring docs handoff, ca-05 outcome =
ADOPTED per `STATUS.md`).

## Evidence inspected

Artifacts (18 files under `docs/api/`, all new/untracked):

- `docs/api/README.md`, `docs/api/interfaces.md`
- `docs/api/components/README.md` + 15 pages: `L1AppStarter.md`,
  `L1ModuleBuilderController.md`, `InfrastructureModule.md`,
  `InfrastructureModuleBuilder.md`, `EndPointModule.md`,
  `L1DataLoadController.md`, `L1CommandSetter.md`, `Commands.md`,
  `SecretLoaders.md`, `HttpClientsFallbackHandler.md`,
  `InfraPlaneAdapter.md`, `RequestBuilders.md`,
  `RequestBodyValidator.md`, `ResponseHandler.md`, `DocumentsRecover.md`

Source verification (read in full or grepped):

- All 24 `src/main` classes inventoried via `find` + `public`/`abstract`
  declaration grep — every class is `public` (two `abstract`: 
  `BaseSecretsEnvLoader`, `BaseRequestsBuilder`).
- `HttpClientsFallbackHandler.java` read in full — `ARE_SET`-guarded flag
  resolution (`clientsModule != null && clientsModule.ARE_SET`, lines
  57-67), secure defaults `custom=true, default=true, trustEveryOne=false`
  (lines 59-61), pinned `workingClient` fast path (lines 35-49), dedup
  (lines 79, 85), `SECURITY` notice on trust-all success (line 111),
  error strings match the doc verbatim.
- `InfraPlaneAdapter.java` `checkBeforeProcessing` (lines 76-120) —
  doc's six-step gate list and per-step `LogStatus` assignments verified
  (`mainModule`/`secretManager`/`APP_*` = `SECURITY`,
  `infrastructureModule`/`IS_CONNECTED` = `ERROR`,
  `existClients`/`responseHandler` = `ERROR`).
- `sendRequest` (lines ~127-150) confirmed to use the 2-arg
  `NetworkRequestSenderModule(client).trySend(request, bodyHandler)`;
  core side verified at
  `core/.../tools/network/NetworkRequestSenderModule.java:297-299` —
  null `ClientsModule` → `ERROR` "CLIENTS_MODULE module is null". The
  doc's programmatic-use precondition claim is accurate.
- `L1AppStarter.java` read in full — `LxAppStarterInt`, two constructors,
  `CoreStarterModule` first, `TerminalProgressRunnerModule` `"l1-bootstrap"`
  with 6 steps, `CORE_AUTO_START` early-return, module keys
  `"infra-plane-adapter"` / `"infrastructure-module"` /
  `"infra-plane-response-parser"` registration sites all match the docs.
- `L1CommandSetter.java` — `replaceCommand("$ help")`,
  `replaceCommand("$ all-stats")`, `placeCommand("$ infra-stats")`,
  `placeCommand("$ ld-infr-sec")` confirmed; null-terminal WARNING skip
  confirmed.
- `L1HelpCommand.java` — `HelpCommand.fetchCommandText()` +
  `Output.formatSection("INFRA-PLANE-INTEGRATION-SDK commands", ...)`
  listing `$ all-stats`/`$ infra-stats`/`$ ld-infr-sec` confirmed.
- `L1AllCommandStatus.java` — delegates to `AllStatusCommand` then
  `InfrastructureStatusCommand`, confirmed.
- `InfrastructureModuleBuilder.java` — exactly the 11 documented env vars
  with the documented parse methods (`parseBoolean`/`parseString`/
  `parsePort`); no SDK-side defaults claim verified.
- `EndPointModule.java` — all 20 constants match the doc verbatim.
- `InfrastructureModule.java` — `public final` fields, computed
  `INFRASTRUCTURE_SERVER_ADDR`, no-arg `ARE_SET=false` / full-ctor
  `ARE_SET=true`, confirmed.
- `L1DataLoadController.java` — `loadEnvSecrets()` →
  `InfrastructureSecretsEnvLoader`; `loadRemoteSecrets()` →
  `VaultSecretsEnvLoader` then `InfrastructureSecretsLoader`, confirmed.
- Secret-loader group claims verified against sources: `VAULT_USE` gates
  (`InfrastructureSecretsEnvLoader.java:32`, `VaultSecretsEnvLoader.java:32`,
  `InfrastructureSecretsLoader.java:88`), `IS_CONNECTED_TO_INFRASTRUCTURE`
  gates, `INFR_VAULT_SECRET_*` staging + post-fetch `secretManager.remove`
  cleanup (`InfrastructureSecretsLoader.java:96,128-129`),
  `APP_AUTH_CLEAR_KEY` header / `APP_ACCESS_TOKEN` presence-only usage.
- `RequestBodyValidator.java` — WARNING results, container/text emptiness
  check, scalar pass-through, confirmed.
- `ResponseHandler.java`, `DocumentsRecover.java` — signatures and
  behavior notes consistent with sources.
- `interfaces.md` claims verified: `src/main` imports only
  `interfaces.{lifecycle,environment,progress,commands}` (grep of all
  `core.interfaces` imports); `interfaces.logging.LxLogSinkInt` appears
  only in tests (`HttpClientsFallbackHandlerTest`, `L1AppStarterTest`);
  the five linked core pages exist at
  `core/docs/api/interfaces/{lifecycle,environment,progress,commands,logging}.md`.
- Frozen seed links (`../../2.0.0/components/*.md`,
  `../../2.0.0/arguments/{secrets,infrastructure}/`) resolve — the frozen
  tree contains those paths.
- Planned-but-unwritten pages (`docs/operations/terminal.md`,
  `docs/reference/configuration/variables/*`) are named in backticks,
  never linked — consistent with the skeleton-step convention.

Commands run by reviewer:

- `bash tools/docs/check-docs.sh` → **exit 0** (markdownlint 81 files /
  0 issues; check-links OK, 81 files / 1 pre-existing frozen
  KNOWN-VIOLATION `docs/2.0.0/getting-started.md:108`; check-mermaid OK,
  1 block; check-freshness OK — 27 scanned / 36 exemptions / 0 warnings).
- `git status --short docs/2.0.0` and `git diff --stat HEAD -- docs/2.0.0`
  → both empty; frozen docs untouched.
- `find docs -name '*.md' -not -path 'docs/2.0.0/*'` → the only non-api
  evergreen files are the `docs-evergreen-skeleton` READMEs; this step's
  footprint is `docs/api/**` only.
- Footer check: every `docs/api/**` page ends with
  `**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17` as last
  non-empty line (also enforced by the passing freshness stage).

## Acceptance criteria

1. **Every public class covered** — PASS. 24/24 `src/main` public classes
   mapped: 12 per-class pages + 3 group pages (`Commands.md` ×4,
   `SecretLoaders.md` ×4, `RequestBuilders.md` ×4). Verified by
   independent inventory, not the implementer's claim.
2. **`ClientsModule` precondition + ca-05 flag behavior documented** —
   PASS. `InfraPlaneAdapter.md` §"`ClientsModule`-registered precondition"
   and `HttpClientsFallbackHandler.md` §"Fallback policy (core parity)" /
   §"`ClientsModule` precondition" accurately document: `ARE_SET`-guarded
   flag resolution, secure defaults (custom+default on, trust-all off),
   trust-all opt-in with `SECURITY` notice, pinned-client fast path, and
   the null-`ClientsModule` request failure for programmatic use. Matches
   the adopted D1 outcome recorded in `STATUS.md` (ca-05 IMPLEMENTED /
   APPROVED), so the flag-honoring branch of the acceptance applies and is
   satisfied.
3. **`bash tools/docs/check-docs.sh` exits 0** — PASS, independently
   rerun by reviewer (exit 0).

## Findings

No blocking findings.

### Non-blocking observations

1. **Report/STATUS wording vs actual page counts** — implementer report
   and the STATUS evidence-log entry say "14 component pages ... 17
   per-class + 3 group pages"; actual tree is 16 files in
   `docs/api/components/` (index `README.md` + 12 per-class pages + 3
   group pages) plus `docs/api/{README,interfaces}.md` = 18 files total.
   Coverage is complete and correct; only the summary numbers are off.
   Cosmetic; no action required for the step itself (STATUS wording may be
   corrected opportunistically, not required).
2. **`InfraPlaneAdapter.md` approve-access wording** — "a `false` body
   returns an `ERROR` result" is technically `ProcessingResult.error` with
   `LogStatus.SECURITY` (`InfraPlaneAdapter.java:599`); the sentence's
   leading "returns `SECURITY`-status results" makes the intended meaning
   recoverable, but a stricter phrasing ("an error result carrying
   `SECURITY` status") would be clearer. Non-blocking.
3. **`interfaces.md` core links point at `blob/main`** — consistent with
   core's public-repo docs layout and tree-identical to `dev` per ca-01
   verification; acceptable as-is.

## Another review pass required?

No. All three acceptance criteria are satisfied with reviewer-produced
evidence; findings are cosmetic only.
