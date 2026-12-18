# Core-owned variables surfaced by the SDK

The variables on these pages are **parsed and owned by core**, not by the SDK.
They are documented here — as pointers, never as copies — because SDK
behavior depends on them:

- `HttpClientsFallbackHandler` (used by `InfrastructureSecretsLoader` and
  `InfraPlaneAdapter`) resolves the three `*_HTTP_CLIENT_FALLBACK_ENABLED`
  flags from the registered `ClientsModule`.
- The trust-every-one client that handler may select can only be built when
  `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true` **and**
  `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true` (core build-time double
  opt-in).
- Core HTTP sends honor the `HTTP_REQUESTS_RETRY_*` and
  `HTTP_RESPONSE_*_MAX_BODY_BYTES` knobs; `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS`
  decides whether POST-built SDK calls may retry at all, and
  `HTTP_BODY_READER_POOL_SIZE` bounds streaming body reads. The body-reader
  queue/backpressure knobs (`HTTP_BODY_READER_QUEUE_CAPACITY`,
  `HTTP_BODY_READER_WAIT_ENABLED`, `HTTP_BODY_READER_WAIT_MILLIS`) can reject
  an SDK send with a `WARNING` `ProcessingResult` — see
  [../../../../api/components/InfraPlaneAdapter.md](../../../../api/components/InfraPlaneAdapter.md).
- `EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS` bounds core's execution
  cancellation, which the SDK's bootstrap and async work inherit.
- The L1 bootstrap explicitly builds and registers core's `SecurityModule`,
  `ProgressModule` and `ExecutionModule` (see
  [../../../../api/components/L1ModuleBuilderController.md](../../../../api/components/L1ModuleBuilderController.md)),
  so the `SECURITY_TOKEN_*`, `TERMINAL_PROGRESS_*` and `EXECUTION_MODULE_*`
  env surfaces tune SDK-observable bootstrap behavior — terminal progress
  rendering and execution admission — while remaining core-owned.

## Policy

- **Canonical owner:** the core repository. Each page links to the matching
  `DP-3510/core` documentation page and cites the core parsing source; the
  "Default" row repeats core's documented default only as a convenience —
  verify against core source before relying on it.
- **SDK-owned variables** live in the sibling groups
  [../infrastructure/](../infrastructure/) and [../secrets/](../secrets/).
- **All other core variables** (`MAIN_MODULE_*`, `ROOT_PROTECTION_*`,
  `DEBUGGING_MODULE_*` incl. `DEBUGGING_MODULE_CORE_*`, `VAULT_*`,
  `NTW_VAULT_*`, keystore/truststore, `FILE_LOGGING_*` incl.
  `FILE_LOGGING_CORE_*`, `SECURITY_TOKEN_*`, `TERMINAL_PROGRESS_*`,
  `EXECUTION_MODULE_*` beyond the surfaced cancellation timeout,
  `HTTP_BODY_READER_QUEUE_*` / `HTTP_BODY_READER_WAIT_*`, ...) are documented
  exclusively in core's
  `docs/reference/configuration/variables/` tree — do not duplicate them
  here. The `ROOT_PROTECTION_*`, `DEBUGGING_MODULE_CORE_*`, and
  `FILE_LOGGING_CORE_*` groups in particular have no SDK surface and are
  documented in core only.

## Variables

### HTTP client fallback (clients)

| Variable | Default (core) | File |
|----------|----------------|------|
| `CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED` | `true` | [CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md](CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md) |
| `DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED` | `true` | [DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED.md](DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED.md) |
| `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` | `false` (opt-in) | [TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md](TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md) |

### Trust-all build opt-in (clients)

| Variable | Default (core) | File |
|----------|----------------|------|
| `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` | `false` (build refused) | [TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md](TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md) |

### HTTP retry and body caps (clients)

| Variable | Default (core) | File |
|----------|----------------|------|
| `HTTP_REQUESTS_RETRY_DELAY_MS` | `0` | [HTTP_REQUESTS_RETRY_DELAY_MS.md](HTTP_REQUESTS_RETRY_DELAY_MS.md) |
| `HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS` | `0` (disabled) | [HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS.md](HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS.md) |
| `HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS` | `0` (uncapped) | [HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS.md](HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS.md) |
| `HTTP_REQUESTS_RETRY_JITTER_MS` | `0` (none) | [HTTP_REQUESTS_RETRY_JITTER_MS.md](HTTP_REQUESTS_RETRY_JITTER_MS.md) |
| `HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES` | empty (all stages) | [HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES.md](HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES.md) |
| `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS` | `false` (POST sent once) | [HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS.md](HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS.md) |
| `HTTP_BODY_READER_POOL_SIZE` | `4` (clamped `1`–`64`) | [HTTP_BODY_READER_POOL_SIZE.md](HTTP_BODY_READER_POOL_SIZE.md) |
| `HTTP_RESPONSE_MAX_BODY_BYTES` | `1073741824` (1 GiB) | [HTTP_RESPONSE_MAX_BODY_BYTES.md](HTTP_RESPONSE_MAX_BODY_BYTES.md) |
| `HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES` | `1073741824` (1 GiB) | [HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES.md](HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES.md) |

### Execution (execution)

| Variable | Default (core) | File |
|----------|----------------|------|
| `EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS` | `0` (disabled) | [EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS.md](EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS.md) |

## Related

- [../README.md](../README.md) — variables index
- [../../../../api/components/HttpClientsFallbackHandler.md](../../../../api/components/HttpClientsFallbackHandler.md)
  — how the SDK consumes the fallback flags
- Core documentation index:
  <https://github.com/DP-3510/core/tree/main/docs/reference/configuration/variables>

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
