# SDK env-example surface — research for core-main-resync-4

Research date: against `dev` branch. Sibling core repo inspected at
`/home/main/Projects/Repositories/own/sdks/core` (docker template at
`core/docker/java-21/` with new `core-env/*.filled.env.example` files).

## 1. SDK `*.env.example` inventory

All five live in `expl/environment/` (no other `*.env.example` files exist in
the repo):

| File | Scenario | Core env groups covered | SDK env groups covered |
|------|----------|-------------------------|------------------------|
| `sdk-bootstrap.env.example` (83 lines) | Minimal full L0+L1 boot, `VAULT_USE=false`, env secrets | main (`MAIN_MODULE_CORE_AUTO_START`, `APP_NAME`, `IS_APP_ACTIVE`), debugging (8 vars), file-logging (disabled but kept valid), vault (`VAULT_USE/PROTOCOL/PORT`, `VAULT_HOST` deliberately absent), custom flags `SECURITY_MODULE_IS_CUSTOM`, `TERMINAL_PROGRESS_IS_CUSTOM`, `EXECUTION_MODULE_IS_CUSTOM` | 11 infrastructure vars + `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` |
| `infrastructure-http.env.example` (75 lines) | Plain-HTTP infra-plane transport; TLS/mTLS vars deliberately absent | same as bootstrap minus the `*_IS_CUSTOM` flags | same 11 + 2 secrets |
| `remote-config-report.env.example` (72 lines) | `HAS_REMOTE_CONFIG=true`, `HAS_REMOTE_SERVICE_REPORT=true`, remote doc names | same core subset as infrastructure-http | 11 infra vars (remote names set) + 2 secrets |
| `vault-secrets.env.example` (74 lines) | `VAULT_USE=true`; `APP_*` come from Vault KV-v2 response | core subset + `VAULT_HOST` | 11 infra vars + `INFR_VAULT_SECRET_PATH` / `INFR_VAULT_SECRET_TOKEN` |
| `vault-mtls.env.example` (133 lines) | Vault + mTLS | adds network group (`MAIN_MODULE_APP_PORT`, `SSL_ENABLED`, `mTLS_ENABLED`, `TLS_VERSION`, `SSL_CONTEXT_NAME`, `KEY_STORE_*`, `TRUST_STORE_*`), `NTW_VAULT_SECRET_PATH/TOKEN`, and clients group (`CUSTOM_/DEFAULT_/TRUST_EVERY_ONE_HTTP_CLIENT_*`, `BUILD_*`, `HTTP_REQUESTS_TIME_OUT_MS`, `HTTP_BODY_READER_QUEUE_CAPACITY/WAIT_*`) | 11 infra vars + `INFR_VAULT_*` |

Core env-var groups the SDK files document: **main, debugging, file-logging
(disabled), vault, network (TLS/mTLS, vault-mtls file only), clients
(vault-mtls file only), and the three `*_IS_CUSTOM` flags** for
security/progress/execution (sdk-bootstrap only).

## 2. `expl/docker/` presence

- No `docker/java-21/` template and no `*.env.example` under docker —
  deliberate ownership boundary.
- `docker/README.md` (repo root) and `expl/docker/java-21-template-expectations.md`
  state container images/env templates are owned by the `DP-3510/docker-images`
  repo; the SDK ships only a library JAR.

Full `expl/` contents:
```
expl/README.md
expl/access-policy/README.md
expl/consumer-maven/pom.xml
expl/consumer-maven/src/main/java/consumer_example/Main.java
expl/consumer-maven/src/test/java/consumer_example/L1ConsumerBootstrapTest.java
expl/docker/java-21-template-expectations.md
expl/downstream/L2ServiceWiringExample.java
expl/downstream/integration-expectations.md
expl/downstream/maven-dependency.example.xml
expl/environment/{infrastructure-http,remote-config-report,sdk-bootstrap,vault-mtls,vault-secrets}.env.example
expl/remote-config/README.md
expl/remote-report/README.md
expl/vault/network-secret.example.json
expl/vault/vault-expectations.md
```

## 3. Docs pages discussing env vars / docker / bootstrap

- `docs/guides/configuration.md` — env-template table (lines 51–57), ownership
  model ("SDK parses 15 variables of its own; everything else is core-owned").
- `docs/guides/getting-started.md` (lines 113–120) — lists the five env templates.
- `docs/guides/integration/secrets-and-vault.md` (lines 56–58) — template table.
- `docs/guides/integration/remote-config.md` (line 31), `remote-report.md` (line 30).
- `docs/reference/configuration/README.md` (lines 48–50), `docs/reference/README.md`
  (line 46) — link `expl/environment/`.
- `docs/reference/configuration/variables/{core,infrastructure,secrets}/` —
  per-variable pages; `secrets/README.md` (60–62) and two variable pages link
  the env examples.
- `docs/operations/platform-support.md` (17, 67–68) and
  `docs/operations/known-issues.md` (82) — docker/template references.
- `docs/api/components/InfrastructureModuleBuilder.md` (51).
- `expl/README.md` (18, 41–46, 91–143) — canonical template index.
- `expl/downstream/integration-expectations.md`, `expl/vault/vault-expectations.md`,
  `expl/remote-config/README.md`, `expl/remote-report/README.md`,
  `expl/access-policy/README.md` — link the env examples.
- `CHANGELOG.md` (16, 128, 144) — historical mentions.
- Frozen `docs/2.0.0/` snapshot — should NOT be updated.

If filled examples are added, the table-driven pages needing updates are:
`docs/guides/configuration.md`, `docs/guides/getting-started.md`,
`docs/guides/integration/secrets-and-vault.md`, `expl/README.md` (tree +
"Environment templates" section), and possibly
`expl/docker/java-21-template-expectations.md` (the "What the SDK consumer
must still provide" list).

## 4. Core env-var groups the SDK consumes vs core-only

L1 wires exactly three core config modules explicitly in
`infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/builders/L1ModuleBuilderController.java`
`buildCoreConfigModules()` (lines 55–113): `SecurityModuleBuilder`,
`ProgressModuleBuilder`, `ExecutionModuleBuilder` — the `SECURITY_*`,
`TERMINAL_PROGRESS_*`, `EXECUTION_MODULE_*` surfaces. L0 still auto-registers
all 12 modules, so the full env surface is technically parsed, but the SDK's
documented/owned surface is:

- **SDK-consumed core groups**: main, debugging, vault, network (TLS + NTW_VAULT_*),
  clients (HTTP client builds + body-reader), security, progress, execution —
  all appear in at least one existing SDK env file.
- **Core-only groups not surfaced in any SDK env file**: performance
  (`PERF_*`, ~30 vars in core's `performance.filled.env.example`), root-protection
  (`ROOT_PROTECTION_*`), and the file-logging block is included only to keep
  parses valid while `FILE_LOGGING_ENABLED=false`.

Implication for filled examples: the three `*_IS_CUSTOM` flags already set in
`sdk-bootstrap.env.example` (security/progress/execution) are the natural
candidates for SDK-side filled variants, since those are the modules the SDK
builds explicitly at L1. Mirroring core-only groups (performance,
root-protection) would contradict the SDK's "core-owned, not duplicated"
documentation stance (`docs/guides/configuration.md` lines 24–29) and the
docker template ownership boundary.

## 5. `sdk-bootstrap.env.example` summary + natural home for filled variants

`sdk-bootstrap.env.example` is the canonical minimal template: core bootstrap
(main/debugging/file-logging-disabled/vault-disabled), the three
`*_IS_CUSTOM=true` flags, all 11 infrastructure vars, and the two `APP_*`
secret placeholders (`REPLACE_ME`). Header contract: "Copy this file ... Every
value here is a safe documented default or a non-secret example value. Replace
every REPLACE_ME ... never commit real tokens or keys."

Natural placement for filled variants: alongside the templates in
`expl/environment/` as `*.filled.env.example` siblings (mirroring core's
`core-env/*.filled.env.example` convention), e.g.
`sdk-bootstrap.filled.env.example`. Filled values must stay non-secret dummy
values — note that core's `secrets.filled.env.example` itself uses obviously
fake tokens/passwords (`hvs.9Kd2...`, `change-me-keystore-password-2026`), so
the SDK filled variant can do the same with `APP_AUTH_CLEAR_KEY` /
`APP_ACCESS_TOKEN` while keeping the "never commit real secrets" header.
