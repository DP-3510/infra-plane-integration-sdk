# core-main-resync-4 — resync SDK to core `main` @ 531e5ad + env presets

## Goal

Two parts:

1. **Resync bookkeeping** — core `main` advanced `fb9c09e` → `531e5ad` via
   `ea8820f` ("Added filled env example variants for core modules."), a
   docs/examples-only delta: 11 `*.filled.env.example` files in core's docker
   template + 2 doc updates. No code/POM/CI changes; the installed
   `2.0.0-beta-01-SNAPSHOT` remains valid. The SDK answer to this convention is
   NOT per-template filled copies — per user direction it is **deployable env
   presets** (below), which subsume the filled-example role.

2. **Env presets** — ship ready-to-deploy `.env` presets under
   `docker/env-presets/`, one per deployment need, each a **complete valid
   configuration verified var-by-var against the actual core builders and SDK
   loaders** (contracts in `research/core-env-contract.md` +
   `research/sdk-env-contract.md`), plus a `README.md` describing each preset
   so an operator can pick one and deploy quickly.

## User decisions (locked)

- Preset catalog (5): `bootstrap-minimal`, `fully-secured`, `fully-debugging`,
  `vault-mtls`, `remote-config-report`.
- Location: `docker/env-presets/` (repo-root `docker/`, which currently only
  holds a README saying the SDK ships no container assets — that README gets
  updated; presets are env config, not images, so no ownership conflict).
- Each preset gets a description aimed at fast deployment.

## Preset definitions (draft — implementer verifies every var against contracts)

All presets share the L0+L1 boot baseline: `MAIN_MODULE_CORE_AUTO_START=true`,
valid `MAIN_MODULE_APP_NAME`, the 11 SDK `IS_*`/`INFRASTRUCTURE_*`/`HAS_*`/
`REMOTE_*` vars (all 11 required to parse even when features are off — names
must be `not-set` or real, never empty), and secret vars per the
VAULT_USE/SSL matrix. `*_IS_CUSTOM` flags: set `true` explicitly only for the
modules the preset configures (matching `sdk-bootstrap.env.example`'s use of
the three L1-wired flags); absent elsewhere = defaults.

| Preset | Posture | Key contract-checked decisions |
|---|---|---|
| `bootstrap-minimal.env` | Plain HTTP, no Vault, env secrets | `SSL_ENABLED=false`, `VAULT_USE=false`, `BUILD_CUSTOM_HTTP_CLIENT=false`, `BUILD_DEFAULT_HTTP_CLIENT=true`, trust-every-one all default-false, `IS_CONNECTED_TO_INFRASTRUCTURE=true` + dummy `APP_AUTH_CLEAR_KEY`/`APP_ACCESS_TOKEN`, remote flags false + `not-set` names, minimal debugging (INFO off), file logging off |
| `fully-secured.env` | mTLS + strictest knobs | `SSL_ENABLED=true`, `mTLS_ENABLED=true`, `TLS_VERSION=TLSv1.3`, all `*_TLS_VERSION=TLSv1.3`, keystore/truststore path/type/alias set, `VAULT_USE=false` + dummy `KEY_STORE_PWD`/`TRUST_STORE_PWD`, `BUILD_CUSTOM_HTTP_CLIENT=true`, ALL trust-every-one vars false incl. OVERRIDE, `HTTP_REQUESTS_RETRY_NON_IDEMPOTENT_METHODS=false`, `HTTP_REQUESTS_RETRYABLE_FAILURE_STAGES=dns-resolve,connect,tls-handshake`, `ROOT_PROTECTION_MODE=STRICT_PROTECTION`, `SECURITY_TOKEN_SECRET_LENGTH_CHARS=48`, `DEBUGGING_MODULE_INFO_OUT_PUT=false` |
| `fully-debugging.env` | Max observability | `DEBUGGING_MODULE_INFO_OUT_PUT=true` + all output toggles true, `FILE_LOGGING_ENABLED=true` + `BASE_DIRECTORY=/var/log/dp3510-app` + `MODE=PER_TYPE` + distinct valid filenames, `TOGGLE_TIME_HOURS=24`, `PERFORMANCE_MODULE_STATS_LOG_ENABLED=true` + interval, `EXECUTION_MODULE_METRICS_ENABLED=true`, progress custom widths (valid: MIN_LINE_WIDTH≥71, MAX≥MIN), plain HTTP + env secrets, `PERF_ADAPTIVE_ENABLED` left false (documented optional) |
| `vault-mtls.env` | Vault secrets + mTLS | `VAULT_USE=true` + `VAULT_HOST`/`PROTOCOL`/`PORT`, `SSL_ENABLED=true` + `mTLS_ENABLED=true`, `NTW_VAULT_SECRET_PATH`/`TOKEN` + `INFR_VAULT_SECRET_PATH`/`TOKEN` dummies, NO `APP_*`/`KEY_STORE_*`/`TRUST_STORE_*` env secrets (fetched remotely), `BUILD_CUSTOM_HTTP_CLIENT=false` (chicken-and-egg: env secrets skipped under Vault — documented), `BUILD_DEFAULT_HTTP_CLIENT=true` + fallback true as Vault fetch transport |
| `remote-config-report.env` | Remote config + report | `HAS_REMOTE_CONFIG=true` + real `REMOTE_CONFIG_NAME` + `AUTO_LOAD=true`, `HAS_REMOTE_SERVICE_REPORT=true` + real name, https infra-plane endpoint, `VAULT_USE=false` + `APP_*` dummies, `SSL_ENABLED=false` (app listener), otherwise bootstrap defaults |

Secret values in presets are obviously-fake dummies (`change-me-*`,
`hvs.`-shaped, JWT-shaped) — parseable (`parseCharArray` needs non-empty) but
never real; README marks every secret line "REPLACE BEFORE DEPLOY".

## Steps

| # | Step | Wave | Type |
|---|------|------|------|
| 1 | `rp-env-presets` — create `docker/env-presets/` with the 5 `.env` files + `README.md` (per-preset: purpose, what it turns on, secrets to replace, deploy notes, contract rationale) + `.gitignore` negation `!docker/env-presets/*.env` (`*.env` is currently ignored). Every var cross-checked against `research/*-env-contract.md`; a `SETTINGS`-style comment header per file | W1 | expl/config |
| 2 | `rp-preset-validation` — add `docker/env-presets/validate.sh` (or `tools/`): lint every preset — `KEY=VALUE` syntax, no empty values, booleans ∈ {true,false}, ports 1-65535, TLS versions ∈ {TLSv1.2,TLSv1.3}, enum fields valid, `FILE_LOGGING` filename rules, per-preset required/forbidden var matrix encoded from the contracts (e.g. secured ⇒ trust-every-one all false; vault-mtls ⇒ no `APP_*`/`KEY_STORE_PWD`/`TRUST_STORE_PWD`; `VAULT_USE=true` ⇒ `VAULT_HOST`+`NTW_VAULT_*`; `SSL_ENABLED=true` ⇒ store vars; `mTLS` ⇒ SSL). Script exits non-zero on violation | W1 | tooling |
| 3 | `rp-docs-presets` — update `docker/README.md` (no longer "ships no env templates"), link presets from `docs/guides/configuration.md`, `docs/guides/getting-started.md`, `expl/README.md`, `expl/docker/java-21-template-expectations.md` where env templates are discussed; `Last verified` footers on touched `docs/` pages; `check-docs.sh` green | W2 | docs |
| 4 | `rp-changelog-4` — CHANGELOG entries | W3 | docs |
| 5 | `ca-18` final gate — `mvn clean verify` (96 tests), `check-docs.sh`, consumer-maven verify, `bash docker/env-presets/validate.sh` green, `git check-ignore` returns nothing for presets, `git diff --check` | W4 | gate |

## Decisions

- **D1:** Presets replace the earlier "filled sibling per template" idea —
  they are the SDK's answer to core's filled-example convention, organized by
  deployment need instead of 1:1 module copies.
- **D2:** Presets are real `.env` files (deployable), requiring a `.gitignore`
  negation; secrets are parseable dummies, never real.
- **D3:** `docker/` host is the SDK repo root `docker/` (user-specified), not
  `expl/`; `docker/README.md` ownership statement updated to carve out env
  presets (images still live in `docker-images`).
- **D4:** No core SNAPSHOT rebuild — delta is docs-only; verify re-run is the
  regression gate.
- **D5:** Validation is a lint script encoding the contract matrix, not a Java
  harness — sufficient for env files; full boot validation remains the
  consumer-maven test's job for the default path.

## Publication

Split commits on `dev` → push → green CI → merge `main` (standing instruction).
Commit split: (1) presets + validate.sh + .gitignore, (2) docs, (3) changelog.

## Status

See `STATUS.md`.
