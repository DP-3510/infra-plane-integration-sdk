# SDK env-var contract — infra-plane-integration-sdk (dev)

Scope: env vars the SDK itself parses/consumes via `LxEnvironmentInt`
(`environment.parse*` calls) or reads indirectly. The SDK never calls
`System.getenv` directly (0 matches in the repo) — everything goes through
core's `LxEnvironmentInt` obtained from `ModuleManager.getEnvironment()` or
injected via constructors (`LxEnvironmentInt environment` on every
builder/loader/starter, null → `ModuleManager.getEnvironment()`).

Source root: `infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/`

---

## 1. Infrastructure module variables (InfrastructureModuleBuilder)

File: `builders/env/modules/InfrastructureModuleBuilder.java`, `tryToLoad()`,
lines 26–89. **All 11 are parsed unconditionally and all 11 must succeed** —
the single `if` at lines 57–71 ANDs every `getSuccess()`; any parse failure
returns null → `processing()` fails the whole module (and L1 bootstrap).
So `REMOTE_CONFIG_NAME` etc. are required *to parse* even when their feature
flag is false (templates set them to `not-set`).

Stored on `modules/InfrastructureModule.java` (registered as additional
module `"infrastructure-module"` in `L1ModuleBuilderController.java:43`).

| Env var | Line | Parse method → type | Notes |
|---|---|---|---|
| `IS_SERVICE` | 28 | `parseBoolean` → boolean | Stored only; status display + downstream role flag. No SDK code branches on it. |
| `IS_SERVER` | 29 | `parseBoolean` → boolean | Same — stored/displayed only. |
| `IS_CONNECTED_TO_INFRASTRUCTURE` | 31 | `parseBoolean` → boolean | Master gate: both secret env loaders reject (`LogStatus.SECURITY`) when false (`InfrastructureSecretsEnvLoader.java:58`, `VaultSecretsEnvLoader.java:55`, `InfrastructureSecretsLoader.java:85`); `InfraPlaneAdapter.checkBeforeProcessing` refuses all calls (`InfraPlaneAdapter.java:98`). |
| `INFRASTRUCTURE_SERVER_PROTOCOL` | 33–34 | `parseString` → String | No http/https whitelist in SDK; concatenated into `INFRASTRUCTURE_SERVER_ADDR` (`InfrastructureModule.java:35–38, 74–77`). |
| `INFRASTRUCTURE_SERVER_HOST` | 36–37 | `parseString` → String | Same. |
| `INFRASTRUCTURE_SERVER_PORT` | 39–40 | `parsePort` → int | Core-validated port range; `0`/`not-set` defaults only in the no-arg ctor. |
| `HAS_REMOTE_CONFIG` | 42 | `parseBoolean` → boolean | Gates `InfraPlaneAdapter.fetchOwnedConfigById()` no-arg overload (`InfraPlaneAdapter.java:471–472`); also checked in `OwnedEntitesRequestsBuilder` (`OwnedEntitesRequestsBuilder.java`). |
| `REMOTE_CONFIG_NAME` | 44–45 | `parseString` → String | Document id (not URL). Required to parse even when `HAS_REMOTE_CONFIG=false`; consumed at `InfraPlaneAdapter.java:476`. |
| `REMOTE_CONFIG_AUTO_LOAD` | 47–48 | `parseBoolean` → boolean | **Hint flag only — no SDK auto-loader consumes it** (confirmed: expl/remote-config/README.md:20; only stored and shown by `$ infra-stats`). Consumers fetch explicitly via the adapter. |
| `HAS_REMOTE_SERVICE_REPORT` | 51–52 | `parseBoolean` → boolean | Gates `fetchOwnedReportById()` (line 503) and `replaceOwnedReportContentById(JsonNode)` (line 549). |
| `REMOTE_SERVICE_REPORT_NAME` | 54–55 | `parseString` → String | Document id; used at lines 508 and 557. |

Interdependencies:
- `IS_CONNECTED_TO_INFRASTRUCTURE=false` ⇒ all secret loading refused and all
  adapter calls rejected — but the module build itself still succeeds.
- `HAS_REMOTE_CONFIG=true` semantically requires a real `REMOTE_CONFIG_NAME`;
  enforcement is only at request time (the name must merely parse).
- `HAS_REMOTE_SERVICE_REPORT=true` likewise for `REMOTE_SERVICE_REPORT_NAME`.
- `INFRASTRUCTURE_SERVER_ADDR` is derived, not an env var.

## 2. Secret env vars (loaders/env/secrets)

Loaded into core's `LxSecretStoreInt` (`ModuleManager.getSecretManager()`) as
`char[]` via `environment.parseCharArray`. Orchestrated by
`loaders/L1DataLoadController.java`: `loadEnvSecrets()` →
`InfrastructureSecretsEnvLoader`; `loadRemoteSecrets()` →
`VaultSecretsEnvLoader` then `InfrastructureSecretsLoader` (remote).

| Env var | File:line | Method | Required iff |
|---|---|---|---|
| `APP_AUTH_CLEAR_KEY` | `InfrastructureSecretsEnvLoader.java:62` | `parseCharArray` | `IS_CONNECTED_TO_INFRASTRUCTURE=true` AND `VaultModule.VAULT_USE=false` (loader skips entirely when `VAULT_USE=true`, `BaseSecretsEnvLoader`/`isLoadingSkippedByVault` lines 30–33). Post-check at lines 82–83: missing = hard SECURITY error. |
| `APP_ACCESS_TOKEN` | `InfrastructureSecretsEnvLoader.java:72` | `parseCharArray` | Same condition; post-check lines 85–86. |
| `INFR_VAULT_SECRET_PATH` | `VaultSecretsEnvLoader.java:58` | `parseCharArray` | `IS_CONNECTED_TO_INFRASTRUCTURE=true` AND `VAULT_USE=true` (skipped otherwise, lines 30–33). Both must parse or error (line 61). |
| `INFR_VAULT_SECRET_TOKEN` | `VaultSecretsEnvLoader.java:59` | `parseCharArray` | Same pair requirement. |

Notes:
- If a secret already exists in the store, the env var is **not re-parsed**
  for `APP_*` (lines 61, 71 `!secretsManager.exist(...)` guard) — env overrides
  only absent keys. `INFR_VAULT_*` are always parsed when the loader runs.
- With `VAULT_USE=true`, `APP_AUTH_CLEAR_KEY`/`APP_ACCESS_TOKEN` come from the
  Vault document at `/data/data` (`InfrastructureSecretsLoader.java:119–126`);
  after success it **removes** `INFR_VAULT_SECRET_PATH`/`INFR_VAULT_SECRET_TOKEN`
  from the store (lines 128–133, cleanup failure = WARNING only).
- Both secrets are consumed by `BaseRequestsBuilder.java:51` (`Auth-Clear-Key`
  header) and asserted present by `InfraPlaneAdapter.checkBeforeProcessing`
  (lines 108–117).

## 3. SDK-side consumption of core env vars (toggles/gates)

The SDK does not parse these, but its behavior depends on them:

- `SECURITY_MODULE_IS_CUSTOM`, `TERMINAL_PROGRESS_IS_CUSTOM`,
  `EXECUTION_MODULE_IS_CUSTOM` — parsed inside core's
  `SecurityModuleBuilder`/`ProgressModuleBuilder`/`ExecutionModuleBuilder`,
  which `L1ModuleBuilderController.buildCoreConfigModules()`
  (`L1ModuleBuilderController.java:67–113`) invokes explicitly at L1 bootstrap
  with the SDK environment. `false` → module built with empty environment
  (pure defaults, sibling vars ignored); invalid non-empty value → build fails
  → L1 bootstrap fails. Results upserted via
  `ModuleManager.getModuleRegistry().storeModule` (line 135).
- `*_HTTP_CLIENT_FALLBACK_ENABLED` trio — consumed by
  `tools/network/HttpClientsFallbackHandler.java:57–67` from core's
  `ClientsModule` (only when `clientsModule != null && ARE_SET`):
  - `CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED` (default true)
  - `DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED` (default true)
  - `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` (default **false**, opt-in;
    emits `LogStatus.SECURITY` notice when used, line 111).
  Missing/unconfigured `ClientsModule` → secure defaults custom=true,
  default=true, trustEveryOne=false. The trust-all client additionally needs
  core's build-time double opt-in `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true` +
  `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true`; the SDK handler never consults
  OVERRIDE.
- `VAULT_USE` (core `VaultModule`) — switches which secret path runs
  (Section 2). `MAIN_MODULE_CORE_AUTO_START=false` short-circuits L1
  bootstrap entirely (`L1AppStarter.java:69–70`).

## 4. Coverage in the 5 expl/environment templates

| Var | sdk-bootstrap | infrastructure-http | remote-config-report | vault-secrets | vault-mtls |
|---|---|---|---|---|---|
| `IS_SERVICE` | =true :63 | =true :55 | =true :50 | =true :51 | =true :112 |
| `IS_SERVER` | =false :64 | =false :56 | =false :51 | =false :52 | =false :113 |
| `IS_CONNECTED_TO_INFRASTRUCTURE` | =true :65 | =true :57 | =true :52 | =true :53 | =true :114 |
| `INFRASTRUCTURE_SERVER_PROTOCOL` | https :67 | **http** :61 | https :54 | https :55 | https :116 |
| `INFRASTRUCTURE_SERVER_HOST` | :68 | :62 | :55 | :56 | :117 |
| `INFRASTRUCTURE_SERVER_PORT` | 8443 :69 | **8080** :63 | 8443 :56 | 8443 :57 | 8443 :118 |
| `HAS_REMOTE_CONFIG` | false :71 | false :65 | **true** :62 | false :59 | false :120 |
| `REMOTE_CONFIG_NAME` | not-set :72 | not-set :66 | **example-app-config** :63 | not-set :60 | not-set :121 |
| `REMOTE_CONFIG_AUTO_LOAD` | false :73 | false :67 | **true** :64 | false :61 | false :122 |
| `HAS_REMOTE_SERVICE_REPORT` | false :75 | false :69 | **true** :66 | false :63 | false :124 |
| `REMOTE_SERVICE_REPORT_NAME` | not-set :76 | not-set :70 | **example-app-report** :67 | not-set :64 | not-set :125 |
| `APP_AUTH_CLEAR_KEY` | REPLACE_ME :82 | REPLACE_ME :74 | REPLACE_ME :71 | absent (commented: comes from Vault) | absent (same) |
| `APP_ACCESS_TOKEN` | REPLACE_ME :83 | REPLACE_ME :75 | REPLACE_ME :72 | absent | absent |
| `INFR_VAULT_SECRET_PATH` | absent | absent | absent | :73 | :132 |
| `INFR_VAULT_SECRET_TOKEN` | absent | absent | absent | REPLACE_ME :74 | REPLACE_ME :133 |
| `SECURITY/TERMINAL_PROGRESS/EXECUTION_MODULE_IS_CUSTOM` | true :56–58 | absent | absent | absent | absent |
| `*_HTTP_CLIENT_FALLBACK_ENABLED` | absent everywhere | absent | absent | absent | absent (comment :90 only) |
| `VAULT_USE` | false :46 | false :48 | false :43 | true :43 | true :63 |

(Line numbers refer to each template file.)

## 5. Env-file validation

**None exists.** The only scripts are `tools/docs/check-docs.sh` and
`list-md-files.sh` (docs gate). Tests (`InfrastructureModuleBuilderTest`,
`*SecretsEnvLoaderTest`, `L1ModuleBuilderControllerTest`, `L1AppStarterTest`,
`HttpClientsFallbackHandlerTest`, `expl/consumer-maven/.../L1ConsumerBootstrapTest`)
exercise parse logic with in-memory/mock `LxEnvironmentInt`, never read the
`.env.example` files. No test/script checks that templates stay in sync with
the parsed contract — drift would only be caught by docs review.

## Summary of conditional requirements

- All 11 `InfrastructureModuleBuilder` vars: required whenever
  `MAIN_MODULE_CORE_AUTO_START=true` (L1 bootstrap runs the builder).
- `APP_AUTH_CLEAR_KEY` + `APP_ACCESS_TOKEN` env-required iff
  `IS_CONNECTED_TO_INFRASTRUCTURE=true && VAULT_USE=false`.
- `INFR_VAULT_SECRET_PATH` + `INFR_VAULT_SECRET_TOKEN` env-required iff
  `IS_CONNECTED_TO_INFRASTRUCTURE=true && VAULT_USE=true`.
- `REMOTE_CONFIG_AUTO_LOAD` is advisory only — no code consumes it.
- `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` (core var, SDK-enforced):
  use-site opt-in; requires the client to exist via core's
  BUILD+OVERRIDE double gate; emits a SECURITY log when selected.
