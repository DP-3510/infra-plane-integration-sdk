# ProcessingResult status conventions

Canonical rule for pairing `ProcessingResult.getSuccess()` with `LogStatus`
in the SDK (`io.github.dp3510.infra_plane_integration_sdk`). Core's own
convention page is the deeper reference —
<https://github.com/DP-3510/core/blob/main/docs/reference/conventions/result-statuses.md>;
this page adapts it to the SDK's loaders, builders, and tools.

## The WARNING rule (SDK adaptation)

`LogStatus.WARNING` marks an expected-but-unusual outcome. Which fabric to
use is decided by what the operation did:

- **`ProcessingResult.error(LogStatus.WARNING, ...)`** — the requested
  operation was refused, failed, or its target does not exist.
- **`ProcessingResult.success(LogStatus.WARNING, ...)`** — the operation
  reached its end-state but the result is degraded.
- Real SDK example of `error(WARNING)`: `InfrastructureSecretsLoader`
  completes the Vault load and secret-store writes, then reports
  `error(WARNING, "Infrastructure secrets were loaded, but vault secret
  cleanup failed.")` when removing the transient `INFR_VAULT_SECRET_*`
  entries fails — the cleanup step failed even though the load succeeded, so
  the refusal fabric is correct and the caller sees `getSuccess() == false`
  for that sub-result while the overall load still returns success.

## Status usage in the SDK

| LogStatus | SDK usage |
|-----------|-----------|
| `INFO` | routine progress inside loaders/builders (`"Infrastructure secrets were loaded from environment."`) |
| `MESSAGE` | operator milestones (bootstrap steps, progress sessions) |
| `WARNING` | expected-but-unusual: degraded success (see above), non-fatal cleanup |
| `ERROR` | failed preconditions and steps (`"Failed to build INFRASTRUCTURE_MODULE."`, `"Failed load INFR_VAULT_SECRETS."`) |
| `SECURITY` | auth/permission denials and secret-handling guards: missing secret manager, `IS_CONNECTED_TO_INFRASTRUCTURE=false`, absent `APP_*` secrets, missing `ClientsModule`-gated client, access-policy refusals |
| `EXCEPTION` | caught exceptions — always pass the throwable as the last argument |

## Caller guidance (SDK)

- Almost every operational method returns `ProcessingResult<T>`; callers
  check `getSuccess()` and propagate
  `ProcessingResult.error(LogStatus.ERROR, "Cannot proceed, ...")` on failure.
- Validators return `boolean` but log their own concrete failure through
  `ProcessingResult.error(...)` immediately before returning `false`.
- `InfrastructureModuleBuilder.tryToLoad()` aggregates all eleven parse
  results and returns `null` on any failure — `processing()` then reports the
  single `"Failed to build INFRASTRUCTURE_MODULE."` error; individual parse
  errors are already logged by the environment layer.
- Secrets are never logged: secret values move only through
  `LxSecretStoreInt` as `char[]`.

## Related

- [../../api/components/SecretLoaders.md](../../api/components/SecretLoaders.md) —
  per-loader status behavior
- [../../api/components/InfrastructureModuleBuilder.md](../../api/components/InfrastructureModuleBuilder.md)
  — builder failure contract
- [../../api/components/HttpClientsFallbackHandler.md](../../api/components/HttpClientsFallbackHandler.md)
  — fallback result propagation
- Core canonical page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/conventions/result-statuses.md>

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
