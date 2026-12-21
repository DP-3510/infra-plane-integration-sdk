# Review — step `docs-guides` (round 1)

- Step id: `docs-guides`
- Stage: docs
- Review round: r1
- Date: 2026-12-17
- Reviewer: independent reviewer subagent

## Verdict: APPROVED

## Evidence inspected

### Files (deliverables — `touches: docs/guides/**`)

- `docs/guides/README.md` — index; skeleton "planned" table replaced with real page links; expl/ + frozen-seed pointers.
- `docs/guides/getting-started.md` — prerequisites, dependency XML, minimal `L1AppStarter` bootstrap, module-key table, `expl/consumer-maven` link, env templates, secrets pointer, terminal commands.
- `docs/guides/configuration.md` — 15-var ownership model (11 infra + 4 secrets + 11 core pointers), template-selection table, `VAULT_USE` matrix, `$ env-edit`/`$ ld-infr-sec` reload.
- `docs/guides/integration/README.md` — shared `checkBeforeProcessing` preconditions, adapter lookup, error model, runnable-examples table.
- `docs/guides/integration/remote-config.md`, `remote-report.md`, `access-policy.md`, `secrets-and-vault.md` — per-feature env vars, adapter calls, endpoints, headers, usage snippets, failure semantics.

### Technical accuracy — independently verified against source

- **Adapter surface** (`tools/infra_plane/main/InfraPlaneAdapter.java`): `fetchOwnedConfigById()`/`(String)` (:449,:467), `fetchOwnedReportById()`/`(String)` (:480,:498), `replaceOwnedReportContentById(JsonNode)`/`(String, JsonNode)` (:512,:536), `approveAccessToEndPoint(String,String,String) → ProcessingResult<Boolean>` (:563) — all signatures in the guides match exactly.
- **Endpoints** (`modules/EndPointModule.java`): `/infra-plane/configs/fetch-owned-by-id`, `/infra-plane/service-reports/{fetch-owned-by-id,replace-content-by-id}`, `/infra-plane/tokens/approve-access-to-end-point` — match guide claims.
- **Request builders**: `OwnedEntitesRequestsBuilder` gates every owned-document request on `HAS_REMOTE_CONFIG`/`HAS_REMOTE_SERVICE_REPORT` even for explicit-id overloads — the guides' "request builder also gates on it" wording is accurate. `AdditionlRequestsBuilder.approveAccessToEndPoint` sends GET with custom headers `Token-Owner`/`Id` (:52-60) — matches access-policy.md. `BaseRequestsBuilder` sends `Request-Maker-Id: mainModule.APP_NAME` and `Auth-Clear-Key` headers (:58-59); `APP_ACCESS_TOKEN` is presence-checked by `checkBeforeProcessing` (:113-116) but never sent as a header — access-policy.md's note is correct.
- **Preconditions** (`InfraPlaneAdapter.checkBeforeProcessing` :76-125): http client availability, `mainModule`/`infrastructureModule`/`secretManager` non-null, `IS_CONNECTED_TO_INFRASTRUCTURE=true`, `APP_AUTH_CLEAR_KEY`/`APP_ACCESS_TOKEN` present — integration/README's list matches (omits only the always-non-null `responseHandler` internal check).
- **Programmatic-use caveat**: core `NetworkRequestSenderModule.trySend(request, bodyHandler)` errors when `ModuleManager.getClientsModule()` is null (`core/.../NetworkRequestSenderModule.java:297-299`) — integration/README claim verified.
- **Module keys**: `"infrastructure-module"` + `"infra-plane-response-parser"` registered in `L1ModuleBuilderController` (:37,:40); `"infra-plane-adapter"` in `L1AppStarter` (:83-88); `l1-bootstrap` 6-step session and `MAIN_MODULE_CORE_AUTO_START` gate confirmed in `L1AppStarter.processingWithResult`.
- **Secrets matrix** (`L1DataLoadController`, `BaseSecretsEnvLoader`, `InfrastructureSecretsEnvLoader`, `VaultSecretsEnvLoader`, `InfrastructureSecretsLoader`): two-phase pipeline, `VAULT_USE`-selected INFO-success skips, `IS_CONNECTED_TO_INFRASTRUCTURE` SECURITY failures, `"Failed load INFR_VAULT_SECRETS."` (ERROR), missing `APP_*` env → SECURITY "Cannot proceed, secret [X] is missing.", Vault-response missing keys → SECURITY, `INFR_VAULT_SECRET_*` cleanup WARNING — every claim in secrets-and-vault.md and configuration.md verified verbatim.
- **`$ ld-infr-sec`** (`LoadInfrastructureSecretsCommand`): re-runs `loadEnvSecrets()` + `loadRemoteSecrets()`; failure message `"Cannot proceed, infrastructure secrets loading failed."` confirmed; `"Cannot proceed, failed to load vault secrets."` confirmed at `L1DataLoadController.java:43`.
- **`REMOTE_CONFIG_AUTO_LOAD`**: parsed and stored (`InfrastructureModuleBuilder.java:47-48,83`), displayed by `$ infra-stats` (`InfrastructureStatusCommand.java:49`), no consumer in `src/main` — remote-config.md's "no auto-loader" claim is accurate.
- **Prerequisites**: pom enforces Java `[21,22)` and Maven `[3.8,)` (`pom.xml:114-119`); Spring Boot `4.2.0` BOM and Jackson 3 `tools.jackson` confirmed — getting-started.md accurate.
- **Env-var names**: all 15 SDK-owned names used in guides (`IS_CONNECTED_TO_INFRASTRUCTURE`, `HAS_REMOTE_CONFIG`, `REMOTE_CONFIG_NAME`, `REMOTE_CONFIG_AUTO_LOAD`, `HAS_REMOTE_SERVICE_REPORT`, `REMOTE_SERVICE_REPORT_NAME`, `INFRASTRUCTURE_SERVER_{PROTOCOL,HOST,PORT}`, `APP_AUTH_CLEAR_KEY`, `APP_ACCESS_TOKEN`, `INFR_VAULT_SECRET_PATH`, `INFR_VAULT_SECRET_TOKEN`) match `docs/reference/configuration/variables/` page filenames; `VAULT_USE`/`MAIN_MODULE_*` correctly labeled core-owned.

### Links

- Every relative link target in all 7 files was checked to exist on disk (`expl/consumer-maven/`, `expl/environment/*.env.example`, `expl/downstream/*`, `expl/vault/*`, `expl/{remote-config,remote-report,access-policy}/README.md`, `docs/2.0.0/**` frozen seeds, `docs/reference/**`, `docs/api/components/*`, `docs/operations/terminal.md`).
- Reviewer-ran `bash tools/docs/check-docs.sh` → **exit 0**: markdownlint 130 files / 0 issues; check-links OK (130 files, 1 pre-existing frozen KNOWN-VIOLATION `docs/2.0.0/getting-started.md:108`); mermaid 1 block OK; freshness 76 scanned / 36 exemptions / 0 warnings — all 7 guide pages carry `**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17` as the last non-empty line.

### Scope / frozen docs

- `git status --short docs/2.0.0` → empty; frozen tree untouched.
- File mtimes cluster 01:39–01:40 for `docs/guides/**` only; neighboring docs trees carry earlier-step mtimes (docs/testing r2 fix ~01:37, docs/reference ~01:29, docs/README ~01:08). No evidence of out-of-scope edits attributable to this step.
- No commits/pushes made; only this review file and STATUS.md written.

## Findings

### Blocking

None.

### Non-blocking observations

1. `access-policy.md` links `MAIN_MODULE_APP_NAME` to `reference/configuration/variables/core/`, which contains no per-var page for it (the `variables/core/` tree covers only the 11 surfaced vars). The var is real and core-owned (core `docs/reference/configuration/variables/main/MAIN_MODULE_APP_NAME.md`); the pointer is generic but not wrong — `variables/core/README.md` explains the core-ownership policy. Cosmetic.
2. `remote-config.md`/`remote-report.md` describe the explicit-id overloads as fetching "any document id"; both still require `HAS_REMOTE_*`/`REMOTE_*_NAME` non-null gating in the request builder. The same page's variable table already states the builder gating, so the information is present — wording is just loose.
3. `integration/README.md`'s precondition list omits the `responseHandler` null check present in `checkBeforeProcessing`; it is an internal field always set in the constructor, so the omission is immaterial.

## STATUS.md update

Step review state set to `APPROVED`; verdict file path recorded; reviewer-produced evidence (docs-gate rerun, source verifications, link inventory) recorded in the verification evidence log.

## Another review pass required?

No — all acceptance criteria satisfied with independently produced evidence.
