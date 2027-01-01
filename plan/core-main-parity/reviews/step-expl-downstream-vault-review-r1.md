# Review — step expl-downstream-vault (round 1)

- Step id: `expl-downstream-vault`
- Stage: expl
- Review round: r1
- Date: 2026-12-17
- Reviewer: independent reviewer subagent

## Verdict: APPROVED

## Evidence inspected

### File inventory (independently listed)

`find expl/downstream expl/vault expl/docker -type f` returns exactly the six plan-required outputs:

- `expl/downstream/integration-expectations.md`
- `expl/downstream/maven-dependency.example.xml`
- `expl/downstream/l2-service-wiring.example.java` (correct canonical name; the reported external rename was corrected — file exists under the plan-specified name)
- `expl/vault/vault-expectations.md`
- `expl/vault/network-secret.example.json`
- `expl/docker/java-21-template-expectations.md`

`git status --short` shows these as untracked additions only; all tracked modifications in the tree belong to previously approved steps (ca-*, repo-root-parity, build-quality-profiles, ci-verify-parity). No concurrent modification of this step's files detected; content is internally coherent.

### Maven coordinates vs pom

`infra-plane-integration-sdk/pom.xml:7-9` declares `groupId io.github.dp-3510`, `artifactId infra-plane-integration-sdk`, `version 2.0.0-beta-01-SNAPSHOT`. `maven-dependency.example.xml` matches exactly (groupId/artifactId/version identical). The inline XML block in `integration-expectations.md:29-35` is identical.

### Java example API usage (verified against actual sources)

Every API call in `l2-service-wiring.example.java` was checked against real signatures:

- `new L1AppStarter().processingWithResult()` → `L1AppStarter.java:40` returns `ProcessingResult<Boolean>`; public. ✓
- `implements LxAppStarterInt` with `public void processing()` → core `interfaces/lifecycle/LxAppStarterInt.java:17,22`. ✓
- `ModuleManager.getAdditionalModules("infra-plane-adapter")` → core `ModuleManager.java:383` returns `Object`; example's `instanceof` + cast is correct. Module key verified: `L1AppStarter.java:83-88` registers `"infra-plane-adapter"`. ✓
- `infraPlaneAdapter.fetchOwnedConfigById()` → `InfraPlaneAdapter.java:467` no-arg overload exists; gated on `HAS_REMOTE_CONFIG` + `REMOTE_CONFIG_NAME`. ✓
- `infraPlaneAdapter.replaceOwnedReportContentById(JsonNode)` → `InfraPlaneAdapter.java:536` single-arg `JsonNode` overload exists; gated on `HAS_REMOTE_SERVICE_REPORT`. ✓
- `infraPlaneAdapter.existDocById(JsonNode, String, String)` → `InfraPlaneAdapter.java:187` signature matches exactly. ✓
- `ModuleManager.getObjectMapper().readTree(...)` → core `ModuleManager.java:472` returns `tools.jackson.databind.ObjectMapper` (Jackson 3); example imports `tools.jackson.databind.JsonNode` under the `// mvn` section, matching SDK source convention (`ResponseHandler.java:5-6`). ✓
- `ProcessingResult.error(LogStatus.*, msg, e)` and `ProcessingResult.error(LogStatus.ERROR, msg)` overloads exist and match house usage. ✓
- Module keys table in `integration-expectations.md` (`infrastructure-module`, `infra-plane-adapter`, `infra-plane-response-parser`) verified against `L1ModuleBuilderController.java:37,40` and `L1AppStarter.java:87`. ✓
- `L1AppStarter` bootstrap-order description verified against `L1AppStarter.java:40-123`: L0 `CoreStarterModule` → `l1-bootstrap` progress session → `L1ModuleBuilderController.buildAdditionalModules()` (InfrastructureModule) → `L1CommandSetter` → adapter registration → `loadEnvSecrets()` → `loadRemoteSecrets()`; `MAIN_MODULE_CORE_AUTO_START` gate verified (`MainModuleBuilder.java:28` parses that env var; `L1AppStarter.java:69` early-returns success). ✓
- `InfraPlaneAdapter` precondition list verified against `checkBeforeProcessing` (`InfraPlaneAdapter.java:76-125`): HTTP client presence via `HttpClientsFallbackHandler.existClients()` (`HttpClientsFallbackHandler.java:19-23` — custom/default/trust-all), `mainModule`, `infrastructureModule`, `IS_CONNECTED_TO_INFRASTRUCTURE`, `APP_AUTH_CLEAR_KEY`, `APP_ACCESS_TOKEN`. ✓
- Eleven `InfrastructureModuleBuilder` env vars counted: `InfrastructureModuleBuilder.java:28-55` parses exactly 11. ✓
- Jackson 3 (`tools.jackson`) claim verified: pom uses `jackson-bom 3.3.0` via Spring Boot 4.2.0 BOM; SDK sources import `tools.jackson.databind.*`. ✓

### Vault expectations vs loaders (verified against actual sources)

- `VAULT_USE=false` → `InfrastructureSecretsEnvLoader` reads `APP_AUTH_CLEAR_KEY`/`APP_ACCESS_TOKEN` from env (`InfrastructureSecretsEnvLoader.java:61-80`), skipped when `VAULT_USE=true` (`isLoadingSkippedByVault`, line 32). ✓
- `VAULT_USE=true` → `InfrastructureSecretsEnvLoader` skipped; `VaultSecretsEnvLoader` stores `INFR_VAULT_SECRET_PATH`/`INFR_VAULT_SECRET_TOKEN` via `environment.parseCharArray` into the secret manager (`VaultSecretsEnvLoader.java:58-69`), gated on `IS_CONNECTED_TO_INFRASTRUCTURE` (line 55). ✓
- `InfrastructureSecretsLoader` gates on `IS_CONNECTED_TO_INFRASTRUCTURE` + `VAULT_USE` + presence of both `INFR_VAULT_*` secrets (`InfrastructureSecretsLoader.java:85-97`), fetches via `VaultServerAdapterModule.fetchSecrets`, puts the two `APP_*` secrets, then removes the `INFR_VAULT_*` entries with warning-only cleanup failure (lines 128-133). ✓
- Core `VaultServerAdapterModule` verified (authorized read-only root): builds `<VAULT_ADDR>/v1/<INFR_VAULT_SECRET_PATH>` (line 75), sends `X-Vault-Token` header (line 81), reads JSON pointer `/data/data` (line 94). `VAULT_ADDR` assembled from `VAULT_PROTOCOL`/`VAULT_HOST`/`VAULT_PORT` in `VaultModule.java:11-28`. All doc claims accurate. ✓
- Fallback order claim (custom → default → trust-all, trust-all opt-in `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT`) verified in `HttpClientsFallbackHandler.java:50-100`. ✓
- `network-secret.example.json` shape (`data.data.{APP_AUTH_CLEAR_KEY,APP_ACCESS_TOKEN}`) matches the `/data/data` pointer contract; placeholder values only. Filename divergence from core's file is explicitly justified in `vault-expectations.md:44-47`. ✓

### Docker pointer

`expl/docker/java-21-template-expectations.md` is pointer-only: references the `docker-images` repository, duplicates no template, and `docker/README.md` already states the same boundary (verified `docker/README.md:5`). Matches plan §6 KEEP-THE-STUB decision. ✓

### Markdown lint / links (manual, gate not yet available)

`tools/docs/` does not exist yet (`docs-tooling` is a W4 step), so the real gate cannot run — expected per the cross-cutting convention. Manual checks on all three `.md` files:

- No trailing whitespace (`grep ' $'` empty), no tabs (`grep -P '\t'` empty).
- All fenced blocks have language tags (`bash`, `xml`, `java`); fence counts balanced (12 lines = 6 blocks in integration-expectations; none in the other two).
- Every relative link resolves: `maven-dependency.example.xml`, `l2-service-wiring.example.java`, `../environment/{sdk-bootstrap,vault-secrets,vault-mtls,remote-config-report}.env.example` (all exist from `expl-environment-templates`), `../vault/*`, `../downstream/*`, `../README.md` (expl/README.md exists), `../../docker/README.md` (exists), and the three `../../infra-plane-integration-sdk/src/main/java/...` loader paths (all exist).
- Single `#` H1 per file; first line is a heading (MD041-friendly).
- No freshness footer — correct, `expl/` is outside `docs/`.
- `expl/consumer-maven` references are prose/commands (forward reference to a later step), not broken links.

### STATUS.md accuracy

Row for `expl-downstream-vault` (line 56) accurately reports IMPLEMENTED state, artifact list, and pending review. Implementer's rename note is consistent with the on-disk state.

## Findings by severity

### Blocking

None.

### Non-blocking observations

1. `vault-expectations.md:39` says `/data/data` "must contain non-empty string values"; `InfrastructureSecretsLoader.requireText` (`InfrastructureSecretsLoader.java:35-46`) rejects missing/null but does not explicitly reject empty strings. Doc is slightly stronger than code — harmless guidance, not worth a change request.
2. `integration-expectations.md` precondition list omits the internal `responseHandler == null` check (`InfraPlaneAdapter.java:85-88`); it is a constructor-set field, not operator-actionable. Fine as written.
3. `l2-service-wiring.example.java:15-23` uses a `/** */` doc comment; the DP-3510 style rule discourages Javadoc, but this is explicitly a documentation example file under `expl/`, not production code. Acceptable.
4. Markdownlint gate could not be executed (`tools/docs` not yet ported); verification was manual per the cross-cutting convention, which assigns whole-tree re-verification to `docs-tooling`.

## Verification evidence produced by this reviewer

- `find expl/downstream expl/vault expl/docker -type f` — six files.
- `git status --short` — untracked expl dirs only for this step; tracked modifications all attributable to prior approved steps.
- Source-level signature/behavior checks listed above (pom, `L1AppStarter`, `L1ModuleBuilderController`, `InfraPlaneAdapter`, `HttpClientsFallbackHandler`, `VaultSecretsEnvLoader`, `InfrastructureSecretsEnvLoader`, `InfrastructureSecretsLoader`, `L1DataLoadController`, core `ModuleManager`/`VaultModule`/`VaultServerAdapterModule`/`LxAppStarterInt`/`MainModuleBuilder`).
- Manual markdown checks (whitespace, tabs, fences, link resolution) — all clean.

## Another review pass required?

No. All acceptance criteria are satisfied with independently produced evidence. `docs-tooling` will re-verify markdown repo-wide as designed.
