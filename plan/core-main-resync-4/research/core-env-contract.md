# Core env-var contract — DP-3510/core

Source: `core/src/main/java/io/github/dp3510/core/builders/env/modules/*` (12 builders),
`core/src/main/java/io/github/dp3510/core/loaders/env/secrets/*` + `loaders/remote/secrets/*`,
`tools/EnvironmentModule.java`, `tools/Parse.java`, `core/CoreStarterModule.java`,
`builders/ModuleBuilderControllerModule.java`, `builders/clients/*`, `setters/SslSetterModule.java`,
`tools/network/NetworkRequestSenderModule.java`.

## Parse semantics (tools/Parse.java)

- `parseX(key)` (no default): REQUIRED — null or empty value → error (Parse.java:16-124, 216-239).
- `parseX(key, default)`: absent/empty → default; present-but-invalid → error (Parse.java:242-282).
- `parseBoolean`: only `true`/`false` case-insensitive accepted; anything else → error (Parse.java:227-230).
- `parsePort`: int in [1, 65535] (Parse.java:82-103).
- `parseBytes`: long, optional suffix `KB`/`MB`/`GB` (decimal 1000-based, fractional allowed, rounded HALF_UP); no-suffix must be a strict long; negative rejected (Parse.java:126-213).
- `parseCharArray`: required, returns `char[]` (Parse.java:37-57).
- A failed parse or failed validation makes the whole module builder return null → module build fails → bootstrap FAILS (module builders are all-or-nothing; every var in a module must parse).

## `*_IS_CUSTOM` flag mechanics (identical in all 12 builders)

Each builder starts with `environment.parseBoolean("<X>_IS_CUSTOM", true)`:

- **absent** → default `true` → module built from sibling env vars (with their defaults).
- **`true`** → same as above.
- **`false`** → builder recursively re-runs itself on `EnvironmentModule.of(Map.of())` — an EMPTY environment — so every sibling var falls back to its hardcoded default, ignoring real env vars for that module. (e.g. ClientsModuleBuilder.java:119-125)
- **invalid value** (not true/false) → parse error → builder returns null → module build fails → bootstrap fails.

Flags: `MAIN_MODULE_IS_CUSTOM`, `DEBUGGING_MODULE_IS_CUSTOM`, `FILE_LOGGING_IS_CUSTOM` (note: no `_MODULE` infix),
`PERFORMANCE_MODULE_IS_CUSTOM`, `PERF_MODULE_IS_CUSTOM` (PerformanceTuning), `EXECUTION_MODULE_IS_CUSTOM`,
`VAULT_MODULE_IS_CUSTOM`, `NETWORK_MODULE_IS_CUSTOM`, `CLIENTS_MODULE_IS_CUSTOM`,
`ROOT_PROTECTION_IS_CUSTOM`, `SECURITY_MODULE_IS_CUSTOM`, `TERMINAL_PROGRESS_IS_CUSTOM` (ProgressModule).

## MAIN_MODULE — MainModuleBuilder.java

| Var | Type | Default | Constraints |
|---|---|---|---|
| MAIN_MODULE_IS_CUSTOM | bool | true | IS_CUSTOM semantics |
| MAIN_MODULE_CORE_AUTO_START | bool | false | `false` ⇒ bootstrap stops after basic modules (CoreStarterModule.java:160-167): additional modules (vault/network/clients), secrets and HTTP clients are NEVER built. Full boot requires `true`. |
| MAIN_MODULE_APP_NAME | string | "not-set" | any non-empty |
| MAIN_MODULE_IS_APP_ACTIVE | bool | false | — |

Note: `MAIN_MODULE_APP_PORT` is parsed by the NETWORK module, not here.

## DEBUGGING_MODULE — DebuggingModuleBuilder.java

| Var | Type | Default | Constraints |
|---|---|---|---|
| DEBUGGING_MODULE_IS_CUSTOM | bool | true | IS_CUSTOM |
| DEBUGGING_MODULE_TOGGLE_TIME_HOURS | long | 0 | none (no range check) |
| DEBUGGING_MODULE_CORE_OUT_PUT | bool | true | — |
| DEBUGGING_MODULE_CORE_EVENT_OUT_PUT | bool | true | — |
| DEBUGGING_MODULE_INFO_OUT_PUT | bool | false | — |
| DEBUGGING_MODULE_MESSAGE_OUT_PUT | bool | true | — |
| DEBUGGING_MODULE_SECURITY_OUT_PUT | bool | true | — |
| DEBUGGING_MODULE_WARNING_OUT_PUT | bool | true | — |
| DEBUGGING_MODULE_ERROR_OUT_PUT | bool | true | — |
| DEBUGGING_MODULE_EXCEPTION_OUT_PUT | bool | true | — |

## FILE_LOGGING_MODULE — FileLoggingModuleBuilder.java

| Var | Type | Default | Constraints |
|---|---|---|---|
| FILE_LOGGING_IS_CUSTOM | bool | true | IS_CUSTOM |
| FILE_LOGGING_ENABLED | bool | false | if true → FILE_LOGGING_BASE_DIRECTORY must be set and ≠ "not-set"/empty (line 38-41) |
| FILE_LOGGING_BASE_DIRECTORY | string | "not-set" | required-when-enabled |
| FILE_LOGGING_MODE | string | ALL_IN_ONE | must be `ALL_IN_ONE`, `PER_TYPE` or `MIXED` (uppercased before check, line 43-49, 152) |
| FILE_LOGGING_ALL_IN_ONE_FILE_NAME | string | core.log | valid filename: non-empty, no `/` or `\`, not `.`/`..` (isValidFileName, line 89-102) |
| FILE_LOGGING_CORE_EVENT_FILE_NAME | string | core-events.log | valid filename AND must differ from ALL_IN_ONE and TERMINAL_SESSION names (line 61-79) |
| FILE_LOGGING_TERMINAL_CAPTURE | bool | true | — |
| FILE_LOGGING_TERMINAL_SESSION_FILE_NAME | string | terminal-session.log | valid filename AND distinct from the other two |
| FILE_LOGGING_TASKS_DIRECTORY_NAME | string | tasks | valid filename |
| FILE_LOGGING_TASK_LOGS_ENABLED | bool | true | — |
| FILE_LOGGING_{CORE,CORE_EVENT,INFO,MESSAGE,SECURITY,WARNING,ERROR,EXCEPTION}_OUT_PUT | bool | INFO=false, all others true | — |

## PERFORMANCE_MODULE (stats log) — PerformanceModuleBuilder.java

| Var | Type | Default | Constraints |
|---|---|---|---|
| PERFORMANCE_MODULE_IS_CUSTOM | bool | true | IS_CUSTOM |
| PERFORMANCE_MODULE_STATS_LOG_ENABLED | bool | true | if true → interval must be > 0 (line 32-35) |
| PERFORMANCE_MODULE_STATS_LOG_INTERVAL_MS | long | 60000 | >0 when enabled |

## PERFORMANCE_TUNING_MODULE — PerformanceTuningModuleBuilder.java (`PERF_MODULE_IS_CUSTOM`)

| Var | Type | Default | Constraints |
|---|---|---|---|
| PERF_MODULE_IS_CUSTOM | bool | true | IS_CUSTOM |
| PERF_MAX_REAL_CORES | int | 0 | none (0 = auto) |
| PERF_RESERVED_CORES | int | 0 | — |
| PERF_MAX_WORKER_THREADS | int | 0 | — |
| PERF_DEFAULT_WORKER_PRIORITY | int | 0 | — |
| PERF_HEAP_WARNING_PERCENT | int | 75 | MUST be < PERF_HEAP_CRITICAL_PERCENT (line 48-51) |
| PERF_HEAP_CRITICAL_PERCENT | int | 90 | — |
| PERF_NON_HEAP_WARNING_BYTES | bytes | 0 | — |
| PERF_DIRECT_MEMORY_WARNING_BYTES | bytes | 0 | — |
| PERF_MEMORY_PRESSURE_CHECK_INTERVAL_MS | long | 5000 | > 0 (line 58) |
| PERF_ALLOCATION_RATE_WARNING_BYTES_PER_SEC | bytes | 0 | — |
| PERF_CLEANUP_AFTER_BATCH | bool | false | — |
| PERF_CLEANUP_AFTER_TASK | bool | false | — |
| PERF_CLEANUP_AFTER_CYCLE | bool | false | — |
| PERF_CLEANUP_HEAP_PERCENT_THRESHOLD | int | 80 | — |
| PERF_EXPLICIT_GC_ENABLED | bool | false | — |
| PERF_TEMP_RESOURCE_SWEEP_ENABLED | bool | true | — |
| PERF_GC_MONITOR_ENABLED | bool | true | — |
| PERF_GC_NOTIFICATION_ENABLED | bool | true | — |
| PERF_GC_AUTO_REQUEST_ENABLED | bool | false | if true → PERF_GC_REQUEST_COOLDOWN_MS > 0 (line 78) |
| PERF_GC_AUTO_REQUEST_HEAP_PERCENT | int | 85 | — |
| PERF_GC_REQUEST_COOLDOWN_MS | long | 60000 | >0 when GC_AUTO_REQUEST_ENABLED |
| PERF_GC_REQUEST_MAX_PER_WINDOW | int | 3 | — |
| PERF_GC_PAUSE_WARNING_MS | long | 0 | — |
| PERF_ADAPTIVE_ENABLED | bool | false | if true → CHECK_INTERVAL>0 and COOLDOWN>0 (line 68-76) |
| PERF_ADAPTIVE_CHECK_INTERVAL_MS | long | 10000 | >0 when enabled |
| PERF_ADAPTIVE_HEAP_HIGH_PERCENT | int | 85 | MUST be > PERF_ADAPTIVE_HEAP_LOW_PERCENT (line 53-56) |
| PERF_ADAPTIVE_HEAP_LOW_PERCENT | int | 60 | — |
| PERF_ADAPTIVE_MAX_STEP_PERCENT | int | 25 | — |
| PERF_ADAPTIVE_COOLDOWN_MS | long | 30000 | >0 when enabled |
| PERF_ADAPTIVE_STABILIZATION_SAMPLES | int | 3 | — |
| PERF_MONITOR_INTERVAL_MS | long | 1000 | > 0 (line 63) |
| PERF_METRICS_HISTORY_WINDOW | int | 300 | — |
| PERF_WORKLOAD_METRICS_ENABLED | bool | true | — |
| PERF_WORKLOAD_METRICS_FILE_LOG_ENABLED | bool | false | if true → FILE_LOG_INTERVAL>0 (line 83) |
| PERF_WORKLOAD_METRICS_FILE_LOG_INTERVAL_MS | long | 60000 | — |

## EXECUTION_MODULE — ExecutionModuleBuilder.java

| Var | Type | Default | Constraints |
|---|---|---|---|
| EXECUTION_MODULE_IS_CUSTOM | bool | true | IS_CUSTOM |
| EXECUTION_MODULE_ENABLED | bool | true | — |
| EXECUTION_MODULE_MAX_CONCURRENCY | int | availableProcessors() | ≥ 1 (line 41) |
| EXECUTION_MODULE_MAX_WORKLOADS | int | 8 | ≥ 1 (line 46) |
| EXECUTION_MODULE_MAX_PARALLEL_TASKS_PER_WORKLOAD | int | 4 | no explicit check |
| EXECUTION_MODULE_MAX_CYCLES | long | -1 | no check (-1 = unlimited) |
| EXECUTION_MODULE_QUEUE_CAPACITY | int | 1024 | ≥ 1 (line 51) |
| EXECUTION_MODULE_SHUTDOWN_DRAIN_MS | long | 5000 | ≥ 0 (line 56) |
| EXECUTION_MODULE_FAILURE_POLICY | string | FAIL_FAST | enum ExecutionFailurePolicy: `FAIL_FAST`, `CONTINUE_INDEPENDENT`, `RETRY_ONCE` (case-insensitive; invalid → error, line 71-76, 91-103) |
| EXECUTION_MODULE_CANCELLATION_ENABLED | bool | true | — |
| EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS | long | 0 | ≥ 0 (line 61) |
| EXECUTION_MODULE_ACTIVITY_WATCH_INTERVAL_MS | long | 250 | ≥ 50 (line 66) |
| EXECUTION_MODULE_METRICS_ENABLED | bool | true | — |
| EXECUTION_MODULE_METRICS_LOG_INTERVAL_MS | long | 60000 | ≥ 0 (line 78) |
| EXECUTION_MODULE_PERMIT_WAIT_ENABLED | bool | false | — |
| EXECUTION_MODULE_PERMIT_WAIT_MILLIS | long | 30000 | ≥ 0 (line 83) |

## VAULT_MODULE — VaultModuleBuilder.java

| Var | Type | Default | Constraints |
|---|---|---|---|
| VAULT_MODULE_IS_CUSTOM | bool | true | IS_CUSTOM |
| VAULT_USE | bool | false | if true → VAULT_HOST required (non-empty) (line 63-75) |
| VAULT_PROTOCOL | string | https | `http` or `https`, case-insensitive; lowercased on store (line 32-36, 58-61) |
| VAULT_PORT | port | 8200 | 1-65535 |
| VAULT_HOST | string | REQUIRED when VAULT_USE=true | no format check |

When `VAULT_USE=false`, host is forced to "not-set" (line 63-70).

## NETWORK_MODULE — NetworkModuleBuilder.java

| Var | Type | Default | Constraints |
|---|---|---|---|
| NETWORK_MODULE_IS_CUSTOM | bool | true | IS_CUSTOM |
| MAIN_MODULE_APP_PORT | port | 8080 | 1-65535 |
| SSL_ENABLED | bool | false | gate for keystore/truststore vars |
| SSL_CONTEXT_NAME | string | TLS | e.g. `TLS`; passed to `SSLContext.getInstance` at client-build time |
| TLS_VERSION | string | TLSv1.3 | MUST be `TLSv1.2` or `TLSv1.3` (validated even when SSL disabled, line 89-92) |
| mTLS_ENABLED | bool | false | lower-case `m`; stored even when SSL disabled (effective only with SSL) |
| KEY_STORE_PATH | string | REQUIRED iff SSL_ENABLED=true | non-empty; also required WITHOUT mTLS (server cert) |
| KEY_STORE_TYPE | string | PKCS12 | parsed only when SSL_ENABLED |
| TRUST_STORE_PATH | string | REQUIRED iff SSL_ENABLED=true | non-empty |
| TRUST_STORE_TYPE | string | PKCS12 | parsed only when SSL_ENABLED |
| KEY_STORE_ALIAS | string | REQUIRED iff SSL_ENABLED=true | non-empty |

When SSL_ENABLED=false, the store vars are never parsed and the module is built with "not-set" placeholders (buildDisabledSslModule, line 39-61). mTLS=true while SSL=false is silently stored but inert.

## CLIENTS_MODULE — ClientsModuleBuilder.java

| Var | Type | Default | Constraints |
|---|---|---|---|
| CLIENTS_MODULE_IS_CUSTOM | bool | true | IS_CUSTOM |
| CUSTOM_HTTP_CLIENT_CONNECTION_TIME_OUT_MS | long | 5000 | > 0 (line 226) |
| CUSTOM_HTTP_CLIENT_TLS_VERSION | string | TLSv1.3 | `TLSv1.2`/`TLSv1.3` (line 258) |
| BUILD_CUSTOM_HTTP_CLIENT | bool | false | requires SSL_ENABLED + secrets at build time |
| CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED | bool | true | include in Vault fetch fallback chain |
| DEFAULT_HTTP_CLIENT_CONNECTION_TIME_OUT_MS | long | 5000 | > 0 |
| DEFAULT_HTTP_CLIENT_TLS_VERSION | string | TLSv1.3 | `TLSv1.2`/`TLSv1.3` |
| BUILD_DEFAULT_HTTP_CLIENT | bool | true | — |
| DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED | bool | true | — |
| TRUST_EVERY_ONE_HTTP_CLIENT_CONNECTION_TIME_OUT_MS | long | 5000 | > 0 |
| TRUST_EVERY_ONE_HTTP_CLIENT_TLS_VERSION | string | TLSv1.3 | `TLSv1.2`/`TLSv1.3` |
| BUILD_TRUST_EVERY_ONE_HTTP_CLIENT | bool | false | needs second opt-in below |
| TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED | bool | false | — |
| TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE | bool | false | SEC-001 double opt-in: build REFUSED unless BOTH BUILD_TRUST_EVERY_ONE_HTTP_CLIENT and this are true (TrustEveryOneHttpClientBuilder.java:29-35). Keep false in any secured preset. |
| HTTP_REQUESTS_TIME_OUT_MS | long | 30000 | > 0 |
| HTTP_RESPONSE_MAX_BODY_BYTES | bytes | 1073741824 (1 GiB) | > 0 |
| HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES | bytes | 1073741824 (1 GiB) | > 0 |
| HTTP_REQUESTS_RETRY_DELAY_MS | long | 0 | ≥ 0; fixed inter-attempt delay when no backoff base |
| HTTP_REQUESTS_RETRY_BACKOFF_BASE_MS | long | 0 | ≥ 0; >0 switches to exponential backoff base*2^(n-1), overrides fixed delay (NetworkRequestSenderModule.java:258-286) |
| HTTP_REQUESTS_RETRY_BACKOFF_MAX_MS | long | 0 | ≥ 0; cap on backoff (>0 to apply) |
| HTTP_REQUESTS_RETRY_JITTER_MS | long | 0 | ≥ 0; random jitter added at sleep time |
| HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES | string (csv) | "" | comma list of stage tags, case-insensitive, `_`→`-`; allowed tags from NetworkRequestStage: `validation`, `dns-resolve`, `connect`, `tls-handshake`, `request-write`, `response-headers`, `body-read`, `timeout`, `interrupted`, `unknown`. Unknown tag → build fails. Empty = every stage retryable (line 79-115) |
| HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS | bool | false | BUG-002 opt-in (see retry semantics) |
| HTTP_BODY_READER_POOL_SIZE | long | 4 | > 0; hard runtime ceiling MAX_BODY_READER_POOL_SIZE=64 (NetworkRequestSenderModule.java:102) |
| HTTP_BODY_READER_QUEUE_CAPACITY | long | 256 | > 0 AND ≤ Integer.MAX_VALUE (line 247-254) |
| HTTP_BODY_READER_WAIT_ENABLED | bool | false | backpressure opt-in |
| HTTP_BODY_READER_WAIT_MILLIS | long | 0 | ≥ 0 |

### Retry semantics (NetworkRequestSenderModule.java)

- `maxAttempts` is a CONSTRUCTOR field (default 5) — NOT env-configurable. Env knobs control delay/backoff/jitter/stage-allowlist only.
- Idempotent methods (GET, HEAD, OPTIONS, PUT, DELETE, TRACE — line 326-338): retry any allowlisted stage up to maxAttempts.
- Non-idempotent methods (POST, PATCH, etc.): collapsed to a SINGLE attempt unless `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS=true`; even then, retries permitted ONLY for provably pre-send stages `dns-resolve`, `connect`, `tls-handshake` (line 343-389).
- Client builders gated by flags: `BUILD_*=false` → client skipped as success (ModuleBuilderControllerModule.java:514-517); `BUILD_*=true` but prerequisites missing (SSL disabled, secrets absent, override missing) → bootstrap FAILS (CustomHttpClientBuilder returns WARNING-error; treated as failure at line 519-522).

## ROOT_PROTECTION_MODULE — RootProtectionModuleBuilder.java

| Var | Type | Default | Constraints |
|---|---|---|---|
| ROOT_PROTECTION_IS_CUSTOM | bool | true | IS_CUSTOM |
| ROOT_PROTECTION_MODE | string | STRICT_PROTECTION | enum RootProtectionMode: `STRICT_PROTECTION` or `DYNAMIC_ACCESS` (case-insensitive, line 30-59) |
| ROOT_PROTECTION_MAX_ACTIVE_TOKENS | int | 8 | ≥ 1 (line 39) |

## SECURITY_MODULE — SecurityModuleBuilder.java

| Var | Type | Default | Constraints |
|---|---|---|---|
| SECURITY_MODULE_IS_CUSTOM | bool | true | IS_CUSTOM |
| SECURITY_TOKEN_SECRET_LENGTH_CHARS | int | 32 | ≥ 16 (MIN_SECRET_LENGTH_CHARS, line 17, 37) |
| SECURITY_TOKEN_ID_GENERATION_ATTEMPTS | int | 16 | ≥ 1 (line 42) |

## PROGRESS_MODULE — ProgressModuleBuilder.java (`TERMINAL_PROGRESS_IS_CUSTOM`)

| Var | Type | Default | Constraints |
|---|---|---|---|
| TERMINAL_PROGRESS_IS_CUSTOM | bool | true | IS_CUSTOM |
| TERMINAL_PROGRESS_DEFAULT_WIDTH | int | 80 | ≥ 1 |
| TERMINAL_PROGRESS_MIN_WIDTH | int | 13 | ≥ 1 |
| TERMINAL_PROGRESS_MIN_LINE_WIDTH | int | 71 | ≥ MIN_LINE_LAYOUT_FLOOR = FIXED_COLUMNS_OVERHEAD + MIN_BAR_WIDTH + MIN_DESCRIPTION_WIDTH (TerminalProgressLineBuilderModule constants; error message prints actual floor) |
| TERMINAL_PROGRESS_MAX_LINE_WIDTH | int | 120 | ≥ TERMINAL_PROGRESS_MIN_LINE_WIDTH |
| TERMINAL_PROGRESS_NAME_MAX_LENGTH | int | 24 | ≥ 1 |
| TERMINAL_PROGRESS_DESCRIPTION_MAX_LENGTH | int | 48 | ≥ 1 |
| TERMINAL_PROGRESS_BLINK_PERIOD_MS | int | 500 | ≥ 1 |
| TERMINAL_PROGRESS_MAX_VISIBLE_ROWS | int | 8 | ≥ 1 |

## Secret env vars (char[] via parseCharArray — no defaults, always required-when-active)

| Var | Loader | Loaded when | Consumed by |
|---|---|---|---|
| KEY_STORE_PWD | NetworkSecretsEnvLoaderModule.java:48 (skipped if VAULT_USE=true) | SSL_ENABLED && !VAULT_USE | CustomHttpClientBuilder (required only when mTLS_ENABLED, line 49); SslSetterModule (always when SSL_ENABLED, line 39-44); remote: fetched from Vault key `KEY_STORE_PWD` |
| TRUST_STORE_PWD | NetworkSecretsEnvLoaderModule.java:57 | SSL_ENABLED && !VAULT_USE | CustomHttpClientBuilder (always when SSL+BUILD_CUSTOM, line 45); SslSetterModule (always when SSL_ENABLED) |
| NTW_VAULT_SECRET_PATH | VaultSecretsEnvLoaderModule.java:35 | VAULT_USE && SSL_ENABLED | VaultServerAdapterModule fetch path coordinate; removed from store after successful fetch (NetworkSecretsLoaderModule.java:191) |
| NTW_VAULT_SECRET_TOKEN | VaultSecretsEnvLoaderModule.java:36 | VAULT_USE && SSL_ENABLED | sent as `X-Vault-Token` header; removed after fetch |

Loader chain in CoreStarterModule.processing (lines 181-253):
1. `loadEnvSecrets` → NetworkSecretsEnvLoaderModule: skipped entirely when VAULT_USE=true; when SSL_ENABLED && !VAULT_USE, requires seeded `LxSecretStoreInt` and BOTH KEY_STORE_PWD + TRUST_STORE_PWD env vars (missing either → bootstrap FAIL).
2. DEFAULT + TRUST_EVERY_ONE clients built (trust-every-one refused without override → FAIL if BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true and override≠true).
3. CUSTOM client pre-built when BUILD_CUSTOM_HTTP_CLIENT && SSL_ENABLED && TRUST_STORE_PWD present && (!mTLS || KEY_STORE_PWD present).
4. `loadRemoteSecrets` → VaultSecretsEnvLoaderModule (needs VAULT_USE && SSL_ENABLED, else skip) then NetworkSecretsLoaderModule (fetches KEY_STORE_PWD/TRUST_STORE_PWD from Vault over the fallback chain: custom → default → trust-every-one per *_FALLBACK_ENABLED; needs ≥1 available client).
5. `buildHttpClientsWithResult` re-builds all three configured clients.

Secrets are stored as `char[]` in LxSecretStoreInt and wiped with `Arrays.fill` after client-build use (CustomHttpClientBuilder.java:112-117). SslSetterModule converts to `new String(...)` for the Spring `Ssl` API — a documented boundary exception.

## Valid preset combinations — hard constraints to actually boot

Boot order: basic modules (9) → basic tools → file logging start → [CORE_AUTO_START gate] → additional modules (vault, network, clients) → env secrets → http clients → remote secrets → perf assembly. ANY failure → CoreLifecycleState.FAILED.

### Always
- `MAIN_MODULE_CORE_AUTO_START=true` — otherwise a basic-only bootstrap; none of the network/vault/secrets processing runs.
- Every `*_IS_CUSTOM` either absent or `true` for modules you intend to configure; `false` silently discards ALL sibling vars for that module.
- All parseable values must be well-formed; one bad value fails the whole module and aborts bootstrap.

### Plain HTTP preset
- `SSL_ENABLED=false` (default). `mTLS_ENABLED` any (inert). No store vars/secrets needed.
- `BUILD_CUSTOM_HTTP_CLIENT` must be `false` (default) — building it with SSL disabled fails boot.
- `BUILD_DEFAULT_HTTP_CLIENT=true` recommended; at least one client required only if Vault remote fetch is used (it isn't here).
- `TRUST_EVERY_ONE_*` keep defaults (never in a secured preset).

### SSL (one-way TLS) preset — no Vault
- `SSL_ENABLED=true`, `TLS_VERSION` ∈ {TLSv1.2, TLSv1.3}, `MAIN_MODULE_APP_PORT` valid.
- `KEY_STORE_PATH`, `KEY_STORE_ALIAS` (required); `KEY_STORE_TYPE`/`TRUST_STORE_TYPE` default PKCS12; `TRUST_STORE_PATH` required.
- `VAULT_USE=false` → env secrets REQUIRED: `KEY_STORE_PWD`, `TRUST_STORE_PWD` must be set (missing → env-secrets step fails).
- Seeded `LxSecretStoreInt` must exist (infra-plane seeds it; core checks at CoreStarterModule:183-190).
- `BUILD_CUSTOM_HTTP_CLIENT=true` is legal then (TRUST_STORE_PWD exists; KEY_STORE_PWD only needed if mTLS).

### mTLS preset — no Vault
- All of SSL preset PLUS `mTLS_ENABLED=true`.
- KEY_STORE_PWD additionally required by CustomHttpClientBuilder and SslSetterModule sets `ClientAuth.NEED`.
- Server side: SslSetterModule always sets keyStore AND trustStore on Tomcat when SSL_ENABLED — truststore needed server-side too.

### Vault preset
- `VAULT_USE=true` requires `VAULT_HOST` (non-empty), `VAULT_PROTOCOL` ∈ {http, https}, `VAULT_PORT` 1-65535.
- Combined with SSL_ENABLED=true: `NTW_VAULT_SECRET_PATH` + `NTW_VAULT_SECRET_TOKEN` env vars REQUIRED (VaultSecretsEnvLoaderModule fails boot otherwise), and env KEY_STORE_PWD/TRUST_STORE_PWD are NOT required (env loader skipped; secrets fetched remotely — Vault response must contain keys `KEY_STORE_PWD` and `TRUST_STORE_PWD`).
- At least one fallback client must exist: `BUILD_DEFAULT_HTTP_CLIENT=true`+`DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED=true` suffices; `BUILD_CUSTOM_HTTP_CLIENT=true`+fallback requires the env keystore secrets anyway (chicken-and-egg — env secrets are skipped under Vault, so custom client can only be pre-built if the secret manager was seeded externally). TRUST_EVERY_ONE fallback needs its double opt-in — do not use.
- VAULT_USE=true with SSL_ENABLED=false: Vault secret-coordinate loading is skipped (VaultSecretsEnvLoaderModule:53) and remote fetch skipped — Vault effectively unusable.

### "Fully secured" preset checklist (no unsafe retries)
- SSL_ENABLED=true, mTLS_ENABLED=true, TLS_VERSION=TLSv1.3, KEY_STORE_PATH/TYPE/ALIAS + TRUST_STORE_PATH/TYPE set.
- Either: VAULT_USE=false + KEY_STORE_PWD/TRUST_STORE_PWD env — or VAULT_USE=true + VAULT_HOST + NTW_VAULT_SECRET_PATH/TOKEN.
- BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=false, TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=false, TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=false.
- HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS=false (default) — POST/PATCH stay single-attempt.
- Retry timing: leave HTTP_REQUESTS_RETRY_DELAY_MS/BACKOFF_BASE_MS/BACKOFF_MAX_MS/JITTER_MS at 0, and HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES empty for historical behavior, or restrict to `dns-resolve,connect,tls-handshake` for the strictest preset.
- CUSTOM_HTTP_CLIENT_TLS_VERSION / DEFAULT_HTTP_CLIENT_TLS_VERSION = TLSv1.3.
- DEBUGGING_MODULE_INFO_OUT_PUT stays false (info logs off); FILE_LOGGING_* may be enabled but requires FILE_LOGGING_BASE_DIRECTORY and distinct valid filenames.
- ROOT_PROTECTION_MODE=STRICT_PROTECTION (default); SECURITY_TOKEN_SECRET_LENGTH_CHARS ≥ 16.

### Things that silently break
- `BUILD_CUSTOM_HTTP_CLIENT=true` while `SSL_ENABLED=false` → bootstrap FAIL.
- `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true` without `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true` → bootstrap FAIL (intended).
- `FILE_LOGGING_ENABLED=true` without `FILE_LOGGING_BASE_DIRECTORY` → module build FAIL.
- `mTLS_ENABLED=true` without SSL → inert (no error, but no mTLS either).
- `VAULT_USE=true` + `SSL_ENABLED=false` → Vault loaders skip; also custom client can't build.
- An invalid `*_IS_CUSTOM` value (e.g. `1`, `yes`) fails the whole module → boot FAIL.
