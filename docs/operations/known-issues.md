# Known issues and surprising behaviour

Current SDK line: `2.0.0-beta-01-SNAPSHOT`. Each entry states the observable
behaviour and the workaround. Entries are split into SDK-scoped issues and
core-runtime caveats the SDK inherits unchanged.

---

## SDK-scoped issues

### Jackson 3 is a downstream API break

The SDK uses Jackson 3 (`tools.jackson.core:jackson-databind`, managed by the
imported `jackson-bom` `3.3.1` / Spring Boot `4.2.0` BOM).
`JsonNode` and `ObjectMapper` in SDK public signatures — `InfraPlaneAdapter`,
the request builders, `RequestBodyValidator`, `DocumentsRecover` and
`ResponseHandler` — are `tools.jackson.databind.*` types. Consumers must migrate
their own `com.fasterxml.jackson` usage; there is no dual-Jackson bridge. Note
that Jackson 3 `JsonNode.values()` returns a `Collection`, not an `Iterator` —
use `.values().iterator()` where an iterator is required.

### Programmatic HTTP use requires a registered `ClientsModule`

Since core `adbb204`, the 2-arg `NetworkRequestSenderModule.trySend` used by
`InfraPlaneAdapter.sendRequest` and `InfrastructureSecretsLoader` hard-requires
a registered `ClientsModule`: programmatic adapter or secrets-loader use
**outside a full core bootstrap** fails every request. Applications that boot
through `L1AppStarter` get the module from core's bootstrap automatically; only
hand-wired consumers must install one via `ModuleManager.setClientsModule(...)`.
See [api/components/InfraPlaneAdapter.md](../api/components/InfraPlaneAdapter.md).

### Live infra-plane verification is out of scope

SDK tests prove response parsing, request-body validation and document recovery
against fixtures; a live infra-plane round-trip is not covered by the test
suite. Verify integrations against a real infra-plane instance before relying
on them in production.

---

## Core-runtime caveats the SDK inherits

The SDK embeds `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT`; the following
behaviours belong to core's runtime and apply to every application that boots
the SDK. Canonical detail lives in the core repository's
`docs/operations/known-issues.md` and `docs/operations/platform-support.md`.

### Out-of-memory degraded mode is a minimal cut, not a degraded mode

Core catches `OutOfMemoryError` on its execution/terminal hot paths, flips
`ModuleManager.isOutOfMemoryDetected()` on first detection (visible on
`$ rtm-stats` as `OUT_OF_MEMORY_DETECTED`), emits exactly one bounded emergency
report, and sheds observability work — task/workload emit bridge,
`PerfMetricsFacade.record*`, and **progress-session creation** — while the flag
is set.

Observable effect for SDK consumers: the L1 bootstrap progress session
(`l1-bootstrap` step progress in `L1AppStarter`) may produce error/skipped
results in a JVM that has already detected OOM, because progress sessions are
shed while degraded. Core cannot guarantee survival under true heap exhaustion:
the emergency report path is bounded but not allocation-free, engine work
continues after an OOM, and there is no memory reserve or admission freeze.
Operators who prefer fail-fast semantics should run the JVM with
`-XX:+ExitOnOutOfMemoryError`; for post-mortem analysis add
`-XX:+HeapDumpOnOutOfMemoryError` (optionally `-XX:HeapDumpPath=<path>`).

### Async file logging can lose the tail on a hard kill

When file logging is enabled, `FileLoggingControllerModule` installs core's
`AsyncFileLogSinkModule`: an ordered bounded queue (capacity 8192) drained by a
daemon writer thread, so the console/`OUTPUT_LOCK` path performs a bounded
enqueue instead of blocking file I/O. Consequences:

- a **hard JVM kill** (SIGKILL, power loss, `kill -9`) can lose the
  queued-but-unwritten tail of the log;
- orderly shutdown drains the queue before the run-directory rename, so
  graceful stops do not lose entries;
- a full queue applies backpressure — the blocking put parks the
  `OUTPUT_LOCK` holder until the writer drains.

The SDK ships no file-logging configuration of its own (the
`file-logging.env.example` template is deferred as a core-runtime concern); the
caveat applies when the consuming application enables core file logging.

### HTTP fallback policy is now flag-gated (parity-wave change)

`HttpClientsFallbackHandler` honors core's `ClientsModule`
`*_FALLBACK_ENABLED` flags (`CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED`,
`DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED`,
`TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED`) only when the installed
`ClientsModule` has `ARE_SET=true`; otherwise secure defaults apply
(custom + default enabled, trust-all disabled). Trust-all is therefore
**opt-in** through the full chain: the client itself exists only when core's
build-time double opt-in is satisfied (`BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true`
plus `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true`, enforced by core's
`TrustEveryOneHttpClientBuilder`), and the handler may select it only when the
matching `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true` fallback flag is
set. Serving a request through it emits a `LogStatus.SECURITY` notice. See
[api/components/HttpClientsFallbackHandler.md](../api/components/HttpClientsFallbackHandler.md).

### HTTP body-reader queue saturation is a `WARNING` failure, not an exception

Core's `NetworkRequestSenderModule` bounds the queue of streaming
response-body read tasks per sender instance; a saturated queue fails the
send with `ProcessingResult.error(LogStatus.WARNING, "...body-reader-queue-full...")`.
`InfraPlaneAdapter.sendRequest` constructs a new sender per request, so each
SDK send gets a fresh queue and the rejection is practically unreachable for
SDK traffic today — but if core ever shares sender instances, callers observe
a `WARNING`-status failed `ProcessingResult`, never a thrown exception. The
core-owned knobs are `HTTP_BODY_READER_QUEUE_CAPACITY` (default `256`),
`HTTP_BODY_READER_WAIT_ENABLED` (`false`) and `HTTP_BODY_READER_WAIT_MILLIS`
(`0`); see [api/components/InfraPlaneAdapter.md](../api/components/InfraPlaneAdapter.md)
for the SDK-side contract and core's clients variable docs for canonical
detail.

### Terminal command interruption is cooperative

`$ interrupt` interrupts the active command thread, but Java interruption is
cooperative. `$ ld-infr-sec` (`L1CommandInt`) performs long-running Vault /
infra-plane network work; commands that ignore interruption cannot be stopped
safely — core intentionally does not use `Thread.stop()`.

---

## Fixed in 1.4.5

The following issues existed in `1.4.0` and were fixed in `1.4.5` (historical
context kept from the frozen
[docs/2.0.0/known-issues.md](../2.0.0/known-issues.md) record):

- **`HAS_REMOTE_SERVICE_REPORT` mirrored `HAS_REMOTE_CONFIG`** —
  `InfrastructureModuleBuilder` passed `hasRemoteConfigResult.getData()` into
  the `HAS_REMOTE_SERVICE_REPORT` constructor parameter. The correct parse
  result is now used.
- **`AdditionlRequestsBuilder` and `OwnedEntitesRequestsBuilder` ignored their
  constructor arguments** — both builders now honour the passed `MainModule`,
  `InfrastructureModule` and the `LxSecretStoreInt` secret store instead of
  re-reading them from `ModuleManager`.
- **`L1DataLoadController.loadEnvSecrets()` ran the remote loader** — it now
  invokes `InfrastructureSecretsEnvLoader`, so with Vault disabled
  `APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN` load from the environment during
  bootstrap.
- **`replaceManyById` sent POST instead of PUT** — the server's universal
  replace-many endpoint is `@PutMapping`; the builder now uses PUT, so the call
  no longer fails with 405.
- **`approveAccessToEndPoint` sent swapped token headers** — `Token-Owner` now
  carries the token owner and `Id` the clear token id, matching the server
  contract.
- **The secure default HTTP client was skipped** — `InfraPlaneAdapter` and
  `InfrastructureSecretsLoader` now fall back custom -> default -> trust-all,
  so properly validating TLS is used before the insecure client.

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
