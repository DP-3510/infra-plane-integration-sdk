# core delta `fb9c09e..531e5ad` — commit ea8820f "Added filled env example variants for core modules."

## 1. What ea8820f added

`docker/java-21/core-env/` now contains **11 `*.filled.env.example` files**, one sibling per existing `*.env.example` template (directory listing confirms 11 pairs):

- `main.filled.env.example` (9 lines) — `MAIN_MODULE_IS_CUSTOM`, `MAIN_MODULE_CORE_AUTO_START`, `MAIN_MODULE_APP_NAME=quant-research-runner`, `MAIN_MODULE_IS_APP_ACTIVE`.
- `debugging.filled.env.example` (48 lines) — `DEBUGGING_MODULE_IS_CUSTOM` + `FILE_LOGGING_IS_CUSTOM`; all `DEBUGGING_MODULE_*_OUT_PUT` toggles + `TOGGLE_TIME_HOURS=24`; full `FILE_LOGGING_*` block (`ENABLED=true`, `BASE_DIRECTORY=/var/log/dp3510-app`, `MODE=PER_TYPE`, filenames, per-level output flags, `TASK_LOGS_*`, `TERMINAL_CAPTURE`). Closing comment points `PERFORMANCE_MODULE_*` knobs to performance file.
- `network.filled.env.example` (20 lines) — `NETWORK_MODULE_IS_CUSTOM`, `MAIN_MODULE_APP_PORT=9443`, `SSL_ENABLED`, `mTLS_ENABLED`, `TLS_VERSION`, `SSL_CONTEXT_NAME`, keystore/truststore paths+types, `KEY_STORE_ALIAS`.
- `clients.filled.env.example` (48 lines) — `CLIENTS_MODULE_IS_CUSTOM`; per-client blocks (`CUSTOM_`, `DEFAULT_`, `TRUST_EVERY_ONE_HTTP_CLIENT_*` incl. the double-opt-in `..._OVERRIDE`); `HTTP_REQUESTS_TIME_OUT_MS`, byte-size limits (`25MB`/`100MB` suffix syntax), full retry policy block, body-reader pool block.
- `vault.filled.env.example` (11 lines) — `VAULT_MODULE_IS_CUSTOM`, `VAULT_USE=true`, protocol/host/port.
- `execution.filled.env.example` (27 lines) — `EXECUTION_MODULE_IS_CUSTOM`, `EXECUTION_MODULE_ENABLED`, safety ceilings, behavior toggles.
- `performance.filled.env.example` (68 lines) — **both** `PERF_MODULE_IS_CUSTOM` (PerformanceTuningModuleBuilder) and `PERFORMANCE_MODULE_IS_CUSTOM` (PerformanceModuleBuilder stats logging); ~30 `PERF_*` knobs grouped by comment sections (CPU/worker, memory, cleanup, GC, adaptive, monitoring) plus the 2 `PERFORMANCE_MODULE_STATS_LOG_*` knobs; constraint reminders embedded in header.
- `progress.filled.env.example` (19 lines) — `TERMINAL_PROGRESS_IS_CUSTOM` + 8 `TERMINAL_PROGRESS_*` layout knobs, with builder constraint reminders (MIN_LINE_WIDTH >= 71 etc.).
- `root-protection.filled.env.example` (10 lines) — `ROOT_PROTECTION_IS_CUSTOM`, `MODE=DYNAMIC_ACCESS`, `MAX_ACTIVE_TOKENS=12`.
- `security.filled.env.example` (11 lines) — `SECURITY_MODULE_IS_CUSTOM`, `SECURITY_TOKEN_SECRET_LENGTH_CHARS=48`, `SECURITY_TOKEN_ID_GENERATION_ATTEMPTS=24`; notes lazy resolution by TokenManagerModule.
- `secrets.filled.env.example` (19 lines) — the only file **without** an `IS_CUSTOM` flag. Sections `# VAULT SECRETS` / `# BUILD IN ENV SECRETS` mirroring `secrets.env.example`: `NTW_VAULT_SECRET_PATH/TOKEN` (real-looking `hvs.<48-char>` dummy), `INFR_VAULT_SECRET_PATH/TOKEN` (same), `APP_AUTH_CLEAR_KEY=dp35-...`, `APP_ACCESS_TOKEN=eyJ...` (JWT-shaped dummy explicitly embedding the string `dummy-filled-example-token`), `KEY_STORE_PWD`/`TRUST_STORE_PWD` (`change-me-*-password-2026`).

**Value style:** real-looking, plausible non-default values (ports, paths, MB suffixes, enums) — not `<placeholder>` syntax. Secrets are clearly-fake dummies (JWT literal says "dummy", passwords say "change-me"); header says "replace with real deployment values before use". No actual secrets; dummy values are char-safe ASCII.

**Docs changes:**

- `docs/guides/integration/docker-java-21.md` — tree listing (lines 22–43) now pairs each template with a `*.filled.env.example` line annotated `# filled custom example; IS_CUSTOM=true` (secrets variant annotated `# filled custom example values`); new paragraph (lines 46–49): "Each `core-env/*.env.example` template has a `*.filled.env.example` sibling that sets every variable to a concrete custom value with `*_IS_CUSTOM=true`. Filled files are reference examples … `secrets.filled.env.example` in particular must never carry real secret values." `Last verified: 2.0.0-beta-01-SNAPSHOT — 2026-12-18` footer retained.
- `expl/docker/java-21-template-expectations.md` — "Template shape" section now states the repo tracks `.example` templates "plus one `*.filled.env.example` sibling per `core-env/*.env.example` template", notes the copy glob also matches filled files producing a "harmless `*.filled.env` copy", and the tree lists all 22 core-env files.

## 2. Non-filled examples — predate or touched?

`git show ea8820f --stat` confirmed: **11 new filled files + 2 docs files only** — the commit is purely additive; all non-filled templates predate it and were not modified.

## 3. Conventions worth mirroring

- Naming: `<module>.env.example` (template, `<placeholder>` values) → `<module>.filled.env.example` (concrete values). One filled sibling per template, alphabetically interleaved.
- Header convention: first line is always `# Filled example — all variables set to custom values; IS_CUSTOM=true.` (secrets file differs: "…consistent with the comments below; replace with real deployment values before use."). Followed by a 2–8 line explanation of the module switch semantics, defaults, and builder-enforced constraints.
- Every module file sets its `*_IS_CUSTOM=true` flag **first**, before the vars it gates; multi-module files (debugging → +FILE_LOGGING; performance → +PERFORMANCE_MODULE) set all flags up front.
- Var ordering matches the builder parse order, grouped by blank-line-separated comment sections (`# Safety ceilings.`, `# Behavior toggles.`, `# GC policy.`).
- Comment style: sentence-case `#` comments ending with periods, matching the repo's log-message convention; cross-file pointers where vars live elsewhere.
- Secrets dummies are domain-shaped (Vault `hvs.` tokens, JWT-shaped access token, `dp35-` auth key) but unmistakably fake — good pattern for secret-shaped example values.

## 4. Coverage vs. builders

Cross-checked all `environment.parse*` calls in `core/.../builders/env/modules/*Builder.java` and `core/.../loaders/env/secrets/*EnvLoaderModule.java` against the filled files: **every parsed env var is covered — the filled set is complete, no missing module.**

- All 12 builders' vars appear: Main(4), Debugging(10), FileLogging(17, in debugging file), Network(10), Clients(25), Vault(5), Execution(16), PerformanceTuning(~30 PERF_*), Performance(2 PERFORMANCE_MODULE_*), Progress(9), RootProtection(3), Security(3).
- Secret loaders covered: `NTW_VAULT_SECRET_PATH/TOKEN`, `KEY_STORE_PWD`, `TRUST_STORE_PWD`.
- **Downstream-only vars with no core parser** (`INFR_VAULT_SECRET_*`, `APP_AUTH_CLEAR_KEY`, `APP_ACCESS_TOKEN`) exist only in the secrets env files — they are placeholders consumed by infra-plane/SDK, carried over from the pre-existing template. If the SDK mirrors this convention, note these belong to the SDK's own env surface, not core's.
