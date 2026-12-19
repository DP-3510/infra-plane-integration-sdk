# Environment variables index

Every environment variable the SDK reads, grouped by the code that parses it.
Each variable has its own page with type, requirement, purpose, and source
citation.

> There is **no default for SDK-owned variables**: the builders and loaders
> require non-empty values and fail fast when parsing fails. Core-owned
> variables follow core's optional-with-default policy — see
> [core/README.md](core/README.md).

## Infrastructure configuration (11 variables)

Parsed by `builders.env.modules.InfrastructureModuleBuilder` into
`InfrastructureModule` during L1 bootstrap. All are required and non-empty when
`MAIN_MODULE_CORE_AUTO_START=true`.

| Variable | Type | File |
|----------|------|------|
| `IS_SERVICE` | Boolean | [infrastructure/IS_SERVICE.md](infrastructure/IS_SERVICE.md) |
| `IS_SERVER` | Boolean | [infrastructure/IS_SERVER.md](infrastructure/IS_SERVER.md) |
| `IS_CONNECTED_TO_INFRASTRUCTURE` | Boolean | [infrastructure/IS_CONNECTED_TO_INFRASTRUCTURE.md](infrastructure/IS_CONNECTED_TO_INFRASTRUCTURE.md) |
| `INFRASTRUCTURE_SERVER_PROTOCOL` | String (`http`/`https`) | [infrastructure/INFRASTRUCTURE_SERVER_PROTOCOL.md](infrastructure/INFRASTRUCTURE_SERVER_PROTOCOL.md) |
| `INFRASTRUCTURE_SERVER_HOST` | String (host/IP) | [infrastructure/INFRASTRUCTURE_SERVER_HOST.md](infrastructure/INFRASTRUCTURE_SERVER_HOST.md) |
| `INFRASTRUCTURE_SERVER_PORT` | Port (integer) | [infrastructure/INFRASTRUCTURE_SERVER_PORT.md](infrastructure/INFRASTRUCTURE_SERVER_PORT.md) |
| `HAS_REMOTE_CONFIG` | Boolean | [infrastructure/HAS_REMOTE_CONFIG.md](infrastructure/HAS_REMOTE_CONFIG.md) |
| `REMOTE_CONFIG_NAME` | String (document id) | [infrastructure/REMOTE_CONFIG_NAME.md](infrastructure/REMOTE_CONFIG_NAME.md) |
| `REMOTE_CONFIG_AUTO_LOAD` | Boolean | [infrastructure/REMOTE_CONFIG_AUTO_LOAD.md](infrastructure/REMOTE_CONFIG_AUTO_LOAD.md) |
| `HAS_REMOTE_SERVICE_REPORT` | Boolean | [infrastructure/HAS_REMOTE_SERVICE_REPORT.md](infrastructure/HAS_REMOTE_SERVICE_REPORT.md) |
| `REMOTE_SERVICE_REPORT_NAME` | String (document id) | [infrastructure/REMOTE_SERVICE_REPORT_NAME.md](infrastructure/REMOTE_SERVICE_REPORT_NAME.md) |

**Loaded in:** L1 bootstrap, stored as the additional module
`"infrastructure-module"`.

## Secrets (4 variables)

Parsed by `loaders/env/secrets/InfrastructureSecretsEnvLoader` and
`loaders/env/secrets/VaultSecretsEnvLoader` into the `LxSecretStoreInt`
secret store, or fetched from Vault by
`loaders/remote/secrets/InfrastructureSecretsLoader`. Required only when the
corresponding secret-loading path runs — see
[secrets/README.md](secrets/README.md) for the `VAULT_USE` /
`IS_CONNECTED_TO_INFRASTRUCTURE` matrix.

| Variable | Type | File |
|----------|------|------|
| `APP_AUTH_CLEAR_KEY` | Secret (`char[]`) | [secrets/APP_AUTH_CLEAR_KEY.md](secrets/APP_AUTH_CLEAR_KEY.md) |
| `APP_ACCESS_TOKEN` | Secret (`char[]`) | [secrets/APP_ACCESS_TOKEN.md](secrets/APP_ACCESS_TOKEN.md) |
| `INFR_VAULT_SECRET_PATH` | Secret (`char[]`) | [secrets/INFR_VAULT_SECRET_PATH.md](secrets/INFR_VAULT_SECRET_PATH.md) |
| `INFR_VAULT_SECRET_TOKEN` | Secret (`char[]`) | [secrets/INFR_VAULT_SECRET_TOKEN.md](secrets/INFR_VAULT_SECRET_TOKEN.md) |

## Core-owned variables the SDK surfaces (pointers)

Parsed by core builders/loaders, not by SDK code. Documented here because SDK
behavior depends on them — each page is a pointer to the canonical core
documentation.

| Variable | Core area | Why the SDK cares | File |
|----------|-----------|-------------------|------|
| `CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED` | clients | gates the custom client in `HttpClientsFallbackHandler` | [core/CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md](core/CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md) |
| `DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED` | clients | gates the default client in `HttpClientsFallbackHandler` | [core/DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED.md](core/DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED.md) |
| `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` | clients | opt-in gate for the insecure client in `HttpClientsFallbackHandler` | [core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md](core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md) |
| `HTTP_REQUESTS_RETRY_DELAY_MS` | clients | fixed retry delay honored by core HTTP sends | [core/HTTP_REQUESTS_RETRY_DELAY_MS.md](core/HTTP_REQUESTS_RETRY_DELAY_MS.md) |
| `HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS` | clients | exponential-backoff base for core HTTP sends | [core/HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS.md](core/HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS.md) |
| `HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS` | clients | exponential-backoff cap for core HTTP sends | [core/HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS.md](core/HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS.md) |
| `HTTP_REQUESTS_RETRY_JITTER_MS` | clients | retry jitter for core HTTP sends | [core/HTTP_REQUESTS_RETRY_JITTER_MS.md](core/HTTP_REQUESTS_RETRY_JITTER_MS.md) |
| `HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES` | clients | stage filter for core HTTP retries | [core/HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES.md](core/HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES.md) |
| `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS` | clients | opt-in retry for POST-built SDK calls (PUT/GET/DELETE keep full retry) | [core/HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS.md](core/HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS.md) |
| `HTTP_BODY_READER_POOL_SIZE` | clients | bounds core's streaming body-reader pool on SDK sends | [core/HTTP_BODY_READER_POOL_SIZE.md](core/HTTP_BODY_READER_POOL_SIZE.md) |
| `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` | clients | build-time second opt-in gating the insecure client the SDK fallback may select | [core/TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md](core/TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md) |
| `HTTP_RESPONSE_MAX_BODY_BYTES` | clients | per-response body cap on core HTTP sends | [core/HTTP_RESPONSE_MAX_BODY_BYTES.md](core/HTTP_RESPONSE_MAX_BODY_BYTES.md) |
| `HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES` | clients | aggregate body cap on core HTTP sends | [core/HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES.md](core/HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES.md) |
| `EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS` | execution | core execution cancellation bound | [core/EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS.md](core/EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS.md) |
| `SECURITY_MODULE_IS_CUSTOM` | security | `false` forces pure defaults for the SDK-wired `SecurityModule` (all `SECURITY_TOKEN_*` ignored) | [core/SECURITY_MODULE_IS_CUSTOM.md](core/SECURITY_MODULE_IS_CUSTOM.md) |
| `TERMINAL_PROGRESS_IS_CUSTOM` | progress | `false` forces pure defaults for the SDK-wired `ProgressModule` (all `TERMINAL_PROGRESS_*` ignored) | [core/TERMINAL_PROGRESS_IS_CUSTOM.md](core/TERMINAL_PROGRESS_IS_CUSTOM.md) |
| `EXECUTION_MODULE_IS_CUSTOM` | execution | `false` forces pure defaults for the SDK-wired `ExecutionModule` (all `EXECUTION_MODULE_*` ignored) | [core/EXECUTION_MODULE_IS_CUSTOM.md](core/EXECUTION_MODULE_IS_CUSTOM.md) |
| `MAIN_MODULE_FAILSAFE_MODE` | main | `true` keeps a non-daemon terminal alive on any `L1AppStarter` bootstrap failure and suppresses `status != 0` shutdowns while the bootstrap window is open | [core/MAIN_MODULE_FAILSAFE_MODE.md](core/MAIN_MODULE_FAILSAFE_MODE.md) |
| `MAIN_MODULE_NEVER_TERMINATE_MODE` | main | `true` suppresses every `status != 0` `ShutdownControllerModule.shutdown` for the app lifetime (never `System.exit`) | [core/MAIN_MODULE_NEVER_TERMINATE_MODE.md](core/MAIN_MODULE_NEVER_TERMINATE_MODE.md) |
| `CORE_DEFAULT_PRESET_FALLBACK` | modules | L0 group builds only — never reaches the SDK's direct Security/Progress/Execution builds; can yield a degraded `CORE_AUTO_START=false` bootstrap reported as success | [core/CORE_DEFAULT_PRESET_FALLBACK.md](core/CORE_DEFAULT_PRESET_FALLBACK.md) |
| `DEBUGGING_MODULE_CORE_EVENT_OUT_PUT` | debugging | gates CORE-category audit events on console, ANDed with the per-status `*_OUT_PUT` toggles | [core/DEBUGGING_MODULE_CORE_EVENT_OUT_PUT.md](core/DEBUGGING_MODULE_CORE_EVENT_OUT_PUT.md) |
| `FILE_LOGGING_CORE_EVENT_OUT_PUT` | file-logging | gates CORE-category audit events into the dedicated `core-events.log` channel | [core/FILE_LOGGING_CORE_EVENT_OUT_PUT.md](core/FILE_LOGGING_CORE_EVENT_OUT_PUT.md) |

All other core variables (`MAIN_MODULE_*` beyond the surfaced
failsafe/never-terminate pair, `ROOT_PROTECTION_*`,
`DEBUGGING_MODULE_*` beyond the surfaced `*_CORE_EVENT_OUT_PUT` toggle,
`VAULT_*`,
`NTW_VAULT_*`, keystore/truststore, `FILE_LOGGING_*` beyond the surfaced
`FILE_LOGGING_CORE_EVENT_OUT_PUT` toggle, `SECURITY_TOKEN_*`,
`TERMINAL_PROGRESS_*`,
`EXECUTION_MODULE_*` beyond the surfaced cancellation timeout and the three
surfaced `*_IS_CUSTOM` flags,
`HTTP_BODY_READER_QUEUE_*` / `HTTP_BODY_READER_WAIT_*`, ...) are owned and
documented by core — see
[core/README.md](core/README.md) for the policy. The `ROOT_PROTECTION_*`,
`DEBUGGING_MODULE_CORE_*`, and `FILE_LOGGING_CORE_*` groups have no SDK
surface and are documented in core only.

## Frozen seed

The frozen 2.0.0 snapshot keeps the earlier per-variable pages under
[docs/2.0.0/arguments/](../../../2.0.0/arguments/); the pages here supersede them
and are re-verified against current source (see
[MIGRATION_MAP.md](../../../MIGRATION_MAP.md)).

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-19
