# Review — step `expl-sdk-domain` (round 1)

- Step id: `expl-sdk-domain`
- Stage: expl
- Review round: r1
- Date: 2026-12-17
- Reviewer: independent subagent reviewer

## Verdict: APPROVED

## Evidence inspected

### File inventory (produced by this reviewer)

- `find expl/remote-config expl/remote-report expl/access-policy -type f` → exactly three files,
  one `README.md` per directory, matching the step `touches` (`expl/remote-config/**`,
  `expl/remote-report/**`, `expl/access-policy/**`) and the §5 target tree
  (`README.md (+ env/snippet)` doc style, no new Maven modules — compliant).
- `git status --short` → the three directories are the only new paths attributable to this step;
  `expl/README.md` is untouched (not listed as modified), consistent with the index being owned by
  `expl-consumer-maven`.

### Env-var claims vs `InfrastructureModuleBuilder` / secrets loaders (verified in source)

- `InfrastructureModuleBuilder.java:26-55` parses exactly 11 variables:
  `IS_SERVICE`, `IS_SERVER`, `IS_CONNECTED_TO_INFRASTRUCTURE`,
  `INFRASTRUCTURE_SERVER_PROTOCOL`, `INFRASTRUCTURE_SERVER_HOST`,
  `INFRASTRUCTURE_SERVER_PORT`, `HAS_REMOTE_CONFIG`, `REMOTE_CONFIG_NAME`,
  `REMOTE_CONFIG_AUTO_LOAD`, `HAS_REMOTE_SERVICE_REPORT`,
  `REMOTE_SERVICE_REPORT_NAME` — matches the "all eleven variables must parse" claim and the
  per-variable tables in all three READMEs.
- `REMOTE_CONFIG_AUTO_LOAD` grep across `src/main` → only the builder parse
  (`InfrastructureModuleBuilder.java:48`), the `InfrastructureModule` field
  (`InfrastructureModule.java:19,41,61,81`), and the `$ infra-stats` display row
  (`InfrastructureStatusCommand.java:49`). Confirms the README claim "the SDK has no auto-loader".
- `APP_AUTH_CLEAR_KEY`/`APP_ACCESS_TOKEN` presence is enforced by
  `InfraPlaneAdapter.checkBeforeProcessing` (`InfraPlaneAdapter.java:108-117`) and populated by
  `InfrastructureSecretsEnvLoader.java:71-86` (env) / `InfrastructureSecretsLoader.java:66,120`
  (Vault) — matches all three READMEs' prerequisites section.
- `MAIN_MODULE_APP_NAME` → `MainModule.APP_NAME` confirmed at core
  `MainModuleBuilder.java:29` / `MainModule.java:15,31,36`; sent as `Request-Maker-Id` header at
  `BaseRequestsBuilder.java:58`.

### Adapter method/endpoint claims vs `InfraPlaneAdapter` / request builders / `EndPointModule`

- remote-config README: `fetchOwnedConfigById()` / `fetchOwnedConfigById(String)` exist at
  `InfraPlaneAdapter.java:467,449`; no-arg checks `HAS_REMOTE_CONFIG` (`:471`); both builder
  overloads additionally gate on the flag (`OwnedEntitesRequestsBuilder.java:31,54`). Endpoint
  constants concatenate to `/infra-plane/configs/fetch-owned-by-id` (`EndPointModule.java:7-14`)
  with `?id=` + `encodeQueryParam` (`BaseRequestsBuilder.java:41-45,64`) — matches the documented
  `GET ...?id=<url-encoded id>`.
- remote-report README: four methods confirmed — `fetchOwnedReportById()`/`(String)` at
  `InfraPlaneAdapter.java:498,480`, `replaceOwnedReportContentById(JsonNode)`/`(String,JsonNode)`
  at `:536,512`. Flag gates at `:503,549` plus builder gates
  (`OwnedEntitesRequestsBuilder.java:75,98,121,145`). Endpoints
  `/infra-plane/service-reports/fetch-owned-by-id` and `.../replace-content-by-id`
  (`EndPointModule.java:22-28`) match; PUT + `Content-Type: application/json` confirmed at
  `BaseRequestsBuilder.java:85-86,135-148`.
- access-policy README: `approveAccessToEndPoint(String,String,String)` at
  `InfraPlaneAdapter.java:563-603`; builder `AdditionlRequestsBuilder.java:29-65` builds
  `GET /infra-plane/tokens/approve-access-to-end-point?endPoint=<encoded>` with custom headers
  `Token-Owner`/`Id` (`:52-60`); endpoint constants at `EndPointModule.java:16-19`. Boolean result
  + `LogStatus.SECURITY` diagnostics naming endpoint/tokenId/tokenOwner confirmed at
  `InfraPlaneAdapter.java:591-602`. No `HAS_*` flag gate exists for this method — the "always
  available once preconditions hold" claim is accurate.
- `APP_ACCESS_TOKEN` is presence-checked but never sent as a header (only
  `Request-Maker-Id`/`Auth-Clear-Key` at `BaseRequestsBuilder.java:58-59`) — README claim accurate.
- `checkBeforeProcessing` precondition list (`InfraPlaneAdapter.java:81-117`) matches the
  access-policy README description (HTTP client via `HttpClientsFallbackHandler`, non-null
  `responseHandler`/`mainModule`/`infrastructureModule`, `IS_CONNECTED_TO_INFRASTRUCTURE`, both
  secrets).
- Response parsing: `ResponseHandler.handle` returns `ProcessingResult<JsonNode>`
  (`tools/response_handlers/ResponseHandler.java:61`, `tools.jackson.databind.JsonNode` — Jackson 3,
  consistent with prior expl reviews). `ProcessingResult.error(LogStatus, String)` and
  `getLogStatus()`/`getMessage()` exist in core `ProcessingResult.java:135-137,199` — the usage
  sketches compile-conceptually.
- Module keys `"infrastructure-module"` (`L1ModuleBuilderController.java:37`) and
  `"infra-plane-adapter"` (`L1AppStarter.java:83-88`) confirmed.

### Template links resolve (verified by reviewer)

- `../environment/remote-config-report.env.example` exists and sets
  `HAS_REMOTE_CONFIG=true`/`REMOTE_CONFIG_NAME`/`REMOTE_CONFIG_AUTO_LOAD`/
  `HAS_REMOTE_SERVICE_REPORT=true`/`REMOTE_SERVICE_REPORT_NAME` plus the shared vars — matches the
  quoted snippets in remote-config/remote-report READMEs.
- `../environment/sdk-bootstrap.env.example`, `vault-secrets.env.example`,
  `vault-mtls.env.example` all exist; sdk-bootstrap has `HAS_REMOTE_CONFIG=false`,
  `HAS_REMOTE_SERVICE_REPORT=false`, `IS_CONNECTED_TO_INFRASTRUCTURE=true` — matches the
  access-policy README description.
- `docs/2.0.0/integration/README.md` exists; `not-used` placeholder convention confirmed at line 107.
- `expl/downstream/integration-expectations.md` exists (sibling step output, already approved).
- Internal link check in the docs gate confirms all relative links resolve.

### Docs gate (run by this reviewer)

- `bash tools/docs/check-docs.sh` → exit 0: markdownlint 53 files / 0 issues (includes all three
  new READMEs), link check OK (1 known frozen violation excluded), mermaid OK, freshness OK.
- `grep -nP ' $|\t'` on the three READMEs → no matches (no trailing whitespace, no tabs).

### Scope / conventions

- Only the three intended directories added; no `expl/README.md` edit (owned by
  `expl-consumer-maven`); no production/test code touched; markdownlint-clean proactively per the
  cross-cutting convention.
- §5 discretion honored: doc+env-snippet style, no new Maven modules. The access-policy directory
  links `sdk-bootstrap.env.example` + the two vault variants rather than a dedicated template —
  §5 lists only `README.md` for access-policy and the acceptance requires "links its
  expl/environment template" (singular template link satisfied; extra vault links are accurate and
  helpful). Acceptable judgment call.

## Findings by severity

### Blocking

None.

### Non-blocking observations

1. The backticked phrase `IS_CONNECTED_TO_INFRASTRUCTURE is false` (all three READMEs) is a
   paraphrase — the actual log message is
   `variable [infrastructureModule.IS_CONNECTED_TO_INFRASTRUCTURE] is false`
   (`InfraPlaneAdapter.java:99`). Semantically correct; cosmetic precision only.
2. remote-config README's `fetchOwnedConfigById(String id)` "fetches any config document id" is
   shorthand — the builder still requires `HAS_REMOTE_CONFIG=true` for the id overload too
   (`OwnedEntitesRequestsBuilder.java:54`). The README's own table already states the builder gates
   on the flag, so no reader is misled.
3. `approveAccessToEndPoint` failure-with-`false`-body returns `ProcessingResult.error(..., true)`
   with payload `true` (`InfraPlaneAdapter.java:599-602`) — quirky upstream behavior the README
   does not mention; not required by acceptance.

## Verification evidence produced by this reviewer

- `git status --short`, `find expl/{remote-config,remote-report,access-policy} -type f`
- Source reads: `InfrastructureModuleBuilder.java`, `InfraPlaneAdapter.java:70-189,440-604`,
  `OwnedEntitesRequestsBuilder.java`, `AdditionlRequestsBuilder.java`, `BaseRequestsBuilder.java`,
  `EndPointModule.java`, `InfrastructureModule.java`, `InfrastructureStatusCommand.java`,
  `L1ModuleBuilderController.java`, `L1AppStarter.java`, `ResponseHandler.java`,
  `InfrastructureSecretsEnvLoader.java`, `InfrastructureSecretsLoader.java`;
  core (read-only): `ProcessingResult.java`, `MainModuleBuilder.java`, `MainModule.java`.
- Greps: env-var inventory, `REMOTE_CONFIG_AUTO_LOAD` consumers, module keys, `MAIN_MODULE_APP_NAME`,
  `not-used` convention, whitespace check.
- `bash tools/docs/check-docs.sh` → exit 0 (self-produced).

## Another review pass required?

No. All acceptance criteria are satisfied with independently verified evidence; remaining items
are cosmetic and non-blocking.
