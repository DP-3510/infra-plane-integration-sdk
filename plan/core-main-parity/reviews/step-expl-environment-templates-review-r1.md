# Review — expl-environment-templates (round 1)

- Step id: `expl-environment-templates`
- Stage: `expl`
- Review round: r1
- Date: 2026-12-17
- Reviewer: independent subagent (task-to-impl pipeline)
- Verdict: **APPROVED**

## Evidence inspected

- Plan contracts: `plan/core-main-parity/sections/step-decomposition.md` (step entry, lines 188–202) and `sections/repo-parity.md` §5 (lines 300–364) + step entry (lines 581–603).
- Implementation output: `expl/environment/` — exactly 5 files, all new/untracked (`git status --short` shows `?? expl/environment/` only; `expl/README.md` is a pre-existing tracked stub untouched by this step):
  - `sdk-bootstrap.env.example` (2855 B)
  - `infrastructure-http.env.example` (2922 B)
  - `vault-secrets.env.example` (2913 B)
  - `vault-mtls.env.example` (4326 B)
  - `remote-config-report.env.example` (2816 B)
  - `file-logging.env.example` correctly absent (deferred per §5 rationale: `FILE_LOGGING_*` is core-runtime-owned).
- SDK env-parsing sources (target repo, read-only):
  - `infra-plane-integration-sdk/src/main/java/.../builders/env/modules/InfrastructureModuleBuilder.java:28-55` — parses exactly 11 vars: `IS_SERVICE`, `IS_SERVER`, `IS_CONNECTED_TO_INFRASTRUCTURE`, `INFRASTRUCTURE_SERVER_PROTOCOL`, `INFRASTRUCTURE_SERVER_HOST`, `INFRASTRUCTURE_SERVER_PORT`, `HAS_REMOTE_CONFIG`, `REMOTE_CONFIG_NAME`, `REMOTE_CONFIG_AUTO_LOAD`, `HAS_REMOTE_SERVICE_REPORT`, `REMOTE_SERVICE_REPORT_NAME`.
  - `loaders/env/secrets/InfrastructureSecretsEnvLoader.java:61-86` — `APP_AUTH_CLEAR_KEY`, `APP_ACCESS_TOKEN` (env path, skipped when `VAULT_USE=true`).
  - `loaders/env/secrets/VaultSecretsEnvLoader.java:58-59` — `INFR_VAULT_SECRET_PATH`, `INFR_VAULT_SECRET_TOKEN` (vault path).
  - Repo-wide grep of `parse*("..."` in `src/main` confirms this is the complete SDK env-var inventory — no other SDK-owned vars exist.
- Core sources (authorized read-only root `/home/main/Projects/Repositories/own/sdks/core`):
  - `core/builders/env/modules/VaultModuleBuilder.java:37-72` — `VAULT_HOST` parsed only when `VAULT_USE=true`; `VAULT_PROTOCOL`/`VAULT_PORT` have defaults.
  - `core/loaders/env/secrets/VaultSecretsEnvLoaderModule.java:50-56` and `loaders/env|remote/secrets/NetworkSecrets*Module.java` — `NTW_VAULT_*`/`KEY_STORE_PWD`/`TRUST_STORE_PWD` flows gated on `VAULT_USE && SSL_ENABLED`.
  - `core/builders/env/modules/ClientsModuleBuilder.java:120-145` and `NetworkModuleBuilder.java:63-69` — all HTTP-client/TLS vars have safe defaults when absent.
  - `core/expl/environment/{basic-bootstrap,plain-http,vault-mtls,file-logging}.env.example` — format and var names compared directly.
- L1 gating: `main/L1AppStarter.java:69-70` — `mainModule.CORE_AUTO_START` short-circuits before `L1ModuleBuilderController.buildAdditionalModules()` and `L1DataLoadController`, so the sdk-bootstrap comment ("With CORE_AUTO_START=false the L1 layer builds no infrastructure module and loads no secrets") is accurate.
- Seed docs: `docs/2.0.0/arguments/infrastructure/*` (11 files) + `arguments/secrets/{APP_ACCESS_TOKEN,APP_AUTH_CLEAR_KEY}.md` exist and match the vars used.
- Commands run by reviewer: `git status --short`, `find expl/environment -type f`, full file reads of all 5 templates, `grep -riE 'password|token|secret' expl/environment` (42 hits, all comments/placeholders/paths — no real values), trailing-whitespace and tab greps (clean), SDK/core env-var inventory greps.

## Acceptance criteria check

1. **Every SDK-owned env var in the appropriate template, placeholders only** — PASS. The three non-vault templates (`sdk-bootstrap`, `infrastructure-http`, `remote-config-report`) each contain all 11 infrastructure vars + `APP_AUTH_CLEAR_KEY` + `APP_ACCESS_TOKEN`. The two vault templates contain all 11 infrastructure vars + `INFR_VAULT_SECRET_PATH`/`INFR_VAULT_SECRET_TOKEN`; `APP_ACCESS_TOKEN`/`APP_AUTH_CLEAR_KEY` are correctly absent there (vault supplies them; templates document this explicitly). All secret values are `REPLACE_ME`; hosts are `*.example.invalid`; store paths are `<path-to-*.p12>` placeholders.
2. **Transport/vault variant correctness** — PASS. `infrastructure-http` sets `INFRASTRUCTURE_SERVER_PROTOCOL=http` / port 8080 with all TLS/mTLS vars intentionally absent (documented; "unset" satisfied — core defaults `SSL_ENABLED=false`, `mTLS_ENABLED=false`). `vault-mtls` combines `VAULT_USE=true` + `VAULT_HOST` + `NTW_VAULT_SECRET_PATH`/`NTW_VAULT_SECRET_TOKEN` + `SSL_ENABLED`/`mTLS_ENABLED`/`TLS_VERSION`/`SSL_CONTEXT_NAME`/`KEY_STORE_*`/`TRUST_STORE_*`/`KEY_STORE_ALIAS`/`MAIN_MODULE_APP_PORT`, byte-comparable to core's `vault-mtls.env.example` core block, plus SDK `INFR_VAULT_*` — exactly the §5/acceptance combination. `vault-secrets` correctly omits `NTW_VAULT_*` (verified: core network-secret loaders are gated on `SSL_ENABLED`, which defaults false here).
3. **`grep -riE 'password|token|secret' expl/environment` shows only placeholder text** — PASS. 42 matches; every hit is a comment, a `REPLACE_ME` placeholder, a Vault KV path (`secret/data/example-application/...`), or a var name. No real credentials.
4. **Template-adjacent markdown lint-clean, no freshness footer** — PASS (trivially). `expl/environment/` contains no `.md` files; the only adjacent markdown is the pre-existing `expl/README.md` stub (5 lines, clean, untouched — index rewrite is owned by `expl-consumer-maven` per plan). No trailing whitespace or tabs in any template.
5. **Scope/touches** — PASS. Only `expl/environment/**` created; `file-logging.env.example` deferred per recorded §5 rationale; no out-of-scope files.

## Findings by severity

- **Blocking:** none.
- **Non-blocking observations:**
  1. Non-vault templates omit core HTTP-client vars (`CUSTOM_HTTP_CLIENT_*`, `DEFAULT_HTTP_CLIENT_*`, `TRUST_EVERY_ONE_HTTP_CLIENT_*`, `HTTP_REQUESTS_TIME_OUT_MS`) and `MAIN_MODULE_APP_PORT`/`SSL_*` that core's `plain-http.env.example` spells out. Verified all have safe defaults in `ClientsModuleBuilder`/`NetworkModuleBuilder`, so boot is unaffected; §5 scopes SDK templates to SDK-relevant vars. Acceptable as-is.
  2. Implementer report wording "`expl/README.md` intentionally absent" is imprecise — a stub `expl/README.md` exists (tracked, predates this step, owned by `expl-consumer-maven`). No action required; noted for STATUS accuracy only.

## STATUS.md accuracy

Step row (`expl-environment-templates`, state IMPLEMENTED, review pending) is accurate: 5 templates exist under `expl/environment/`, file-logging deferred. No STATUS.md correction needed beyond this review's state update.

## Another review pass required?

No. All acceptance criteria verified independently against source; verdict APPROVED.
