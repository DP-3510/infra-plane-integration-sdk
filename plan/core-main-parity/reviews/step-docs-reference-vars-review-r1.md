# Review — step `docs-reference-vars` (round 1)

- Step id: `docs-reference-vars`
- Stage: docs
- Review round: r1
- Date: 2026-12-17
- Reviewer: independent reviewer subagent
- Verdict: **APPROVED**

## Evidence inspected

Plan inputs: `sections/step-decomposition.md` (step `docs-reference-vars`,
lines 325-338), `sections/repo-parity.md` §3 (evergreen tree + per-env-var
page format, lines 147-243), `research/core-main-changes.md` §2.6 (new core
env vars, lines 103-105), `STATUS.md` step row + verification evidence entry.

Artifacts inspected (all under `docs/reference/**`, 36 files — see findings):

- `docs/reference/README.md`, `configuration/README.md`,
  `configuration/variables/README.md`
- `variables/infrastructure/` — README + 11 per-var pages
- `variables/secrets/` — README + 4 per-var pages
- `variables/core/` — README + 11 pointer pages
- `conventions/` — README + `command-naming.md`, `result-statuses.md`,
  `coding-style-pointer.md`

Independent verification performed by this reviewer:

1. **SDK env-var inventory re-derived from source.** Grep of
   `environment.parse*("...")` across `infra-plane-integration-sdk/src/main`
   yields exactly 15 SDK-read variables: the 11 `InfrastructureModuleBuilder`
   vars (`IS_SERVICE`, `IS_SERVER`, `IS_CONNECTED_TO_INFRASTRUCTURE`,
   `INFRASTRUCTURE_SERVER_PROTOCOL/HOST/PORT`, `HAS_REMOTE_CONFIG`,
   `REMOTE_CONFIG_NAME`, `REMOTE_CONFIG_AUTO_LOAD`, `HAS_REMOTE_SERVICE_REPORT`,
   `REMOTE_SERVICE_REPORT_NAME`) plus `APP_ACCESS_TOKEN`,
   `APP_AUTH_CLEAR_KEY` (`InfrastructureSecretsEnvLoader.java:62,72`) and
   `INFR_VAULT_SECRET_PATH`, `INFR_VAULT_SECRET_TOKEN`
   (`VaultSecretsEnvLoader.java:58-59`). All 15 have dedicated pages; the
   `variables/README.md` index lists all 15 with correct types and links.
   `VAULT_USE` is correctly treated as core-owned (parsed by core
   `VaultModule`, consumed via `vaultModule.VAULT_USE` — pointer only).
2. **Core pointer var list vs §2.6 and core source.** Core
   `builders/env/modules/ClientsModuleBuilder.java` + `ExecutionModuleBuilder.java`
   confirm exactly the 11 documented vars: fallback trio (defaults
   `true`/`true`/`false` at lines 124/133/142), five `HTTP_REQUESTS_RETRY_*`
   (defaults `0`/`0`/`0`/`0`/`""` at lines 152-160), two
   `HTTP_RESPONSE_*_MAX_BODY_BYTES` (default `1073741824L`,
   `ClientsModule.java:13,19`), and
   `EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS` (default `0`,
   `ExecutionModuleBuilder.java:110`). Every `variables/core/*.md` page links
   to a real core docs page — verified all 11 targets exist under
   `core/docs/reference/configuration/variables/{clients,execution}/`.
   `EXECUTION_MODULE_CANCELLATION_ENABLED` exists in core but is outside
   §2.6's list and not SDK-surfaced — correctly omitted.
3. **Parsing-source citation accuracy (spot-checked).**
   `InfrastructureModuleBuilder.java` parse calls at lines 28-55 match the
   cited `:28-55` range and per-page line cites (`IS_CONNECTED...:31`,
   `REMOTE_CONFIG_AUTO_LOAD:47-48`, `HAS_REMOTE_SERVICE_REPORT:51-52`,
   `INFRASTRUCTURE_SERVER_PROTOCOL:33-34` — all accurate).
   `VaultSecretsEnvLoader.java:58-59`, `InfrastructureSecretsEnvLoader.java:62,72`,
   `InfrastructureSecretsLoader.java:96,109,120-121,128-133`,
   `HttpClientsFallbackHandler.java:57-67` (`ARE_SET`-guarded flag resolution,
   secure defaults `custom=true, default=true, trustEveryOne=false`) — all
   verified against source.
4. **Content accuracy spot-checks.** `InfrastructureSecretsLoader.java:128-133`
   confirms the `error(LogStatus.WARNING, "Infrastructure secrets were loaded,
   but vault secret cleanup failed.")` claim in `result-statuses.md`;
   `"Cannot proceed, secret [APP_ACCESS_TOKEN] is missing."` verified at
   `InfrastructureSecretsEnvLoader.java:86`; `"variable
   [infrastructureModule.HAS_REMOTE_SERVICE_REPORT] is false."` verified at
   `InfraPlaneAdapter.java:504,550`; `INFRASTRUCTURE_SERVER_ADDR` derivation
   verified at `InfrastructureModule.java:35,74` +
   `BaseRequestsBuilder.java:38`; `REMOTE_CONFIG_AUTO_LOAD` correctly
   documented as informational with no SDK auto-loader (consistent with
   expl-sdk-domain review); secrets load matrix (`VAULT_USE` skip semantics,
   `IS_CONNECTED_TO_INFRASTRUCTURE` SECURITY gates, Vault-response
   `APP_*` requirement, post-load `INFR_VAULT_*` removal) matches
   `L1DataLoadController.java`, both env loaders, and `InfrastructureSecretsLoader`.
5. **Command registry claim.** `command-naming.md`'s 4-command table matches
   `L1CommandSetter.java:56,72,77,93` exactly: `replaceCommand` `$ help` →
   `L1HelpCommand`, `replaceCommand` `$ all-stats` → `L1AllCommandStatus`,
   `placeCommand` `$ infra-stats`, `placeCommand` `$ ld-infr-sec`.
6. **Docs gate — independently rerun.** `bash tools/docs/check-docs.sh` →
   exit 0: markdownlint 119 files / 0 issues; check-links OK (119 files, 1
   pre-existing frozen KNOWN-VIOLATION `docs/2.0.0/getting-started.md:108`);
   mermaid 1 block OK; freshness 65 scanned / 36 exemptions / 0 warnings.
7. **Frozen docs untouched.** `git status --short docs/2.0.0/` empty;
   `docs/2.0.0` files are tracked (`git ls-files` confirms) with zero
   modifications. All 36 new files are untracked `?? docs/reference/` —
   consistent with pending publication.
8. **Footers/format.** All 36 files carry `**Last verified:**
   2.0.0-beta-01-SNAPSHOT — 2026-12-17`; freshness gate reports 0 warnings.
   Per-var page section shape (Name/Type/Category/Required when/Default/
   Purpose/Example/Used by/Stored in/Related) mirrors core's
   `docs/reference/configuration/variables/clients/CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md`
   format as the plan requires.

## Findings by severity

**Blocking:** none.

**Non-blocking:**

1. **File-count misstatement in implementer report and STATUS.** The report
   and both STATUS entries claim "33 markdown files"; the actual inventory is
   **36** files (26 per-var pages + `reference/README.md` +
   `configuration/README.md` + `variables/README.md` + 3 group READMEs
   (`infrastructure/`, `secrets/`, `core/`) + `conventions/README.md` + 3
   conventions content pages). The "33" figure appears to exclude the three
   non-README conventions pages. Cosmetic bookkeeping inaccuracy only — the
   artifact set itself is complete and correct; a correction note is appended
   to the STATUS evidence log by this reviewer.
2. **Deviation recorded in evidence log but not in Deviation log.** The
   justified deviation (secrets group = 4 pages, not the plan's implied 2;
   15 SDK-owned var pages total vs the plan's stated "13 total") is
   documented in the step-table note and the verification evidence entry,
   but `## Deviation log` has no entry for it. This reviewer appended the
   missing deviation-log line during STATUS bookkeeping. The deviation
   itself is correct and well-justified: `INFR_VAULT_SECRET_PATH` /
   `INFR_VAULT_SECRET_TOKEN` are genuinely SDK-parsed env vars
   (`VaultSecretsEnvLoader.java:58-59`), omitting them would violate the
   step goal "every SDK env var has an evergreen reference page", and the
   plan's "13" count predates recognition of these vars. Coverage exceeding
   the stated count is an improvement, not a violation.
3. **`HAS_REMOTE_SERVICE_REPORT` page quotes a message fragment.** The page
   cites `"variable [infrastructureModule.HAS_REMOTE_SERVICE_REPORT] is
   false."`; the actual log is `"Cannot build http request, variable
   [...] is false."` (`InfraPlaneAdapter.java:504,550`). The quoted fragment
   is verbatim-accurate and the page says "refuse with an error" — cosmetic
   only.

## Acceptance criteria check

- One page per SDK-owned var with parsing-source citations: **met** (15
  pages covering the real inventory of 15; plan's "13" was undercounted —
  deviation approved-in-substance and recorded).
- `variables/core/` documents the new core vars as core-owned pointers:
  **met** (all 11 §2.6 vars, real core doc links verified to exist).
- `bash tools/docs/check-docs.sh` exits 0: **met** (independently rerun,
  exit 0).
- Page format per core's per-var shape, freshness footers, resolving links,
  frozen `docs/2.0.0/**` untouched: **met**.

## Another review pass required?

No. All acceptance criteria are satisfied with independently produced
evidence; findings are cosmetic bookkeeping items already corrected or noted
in `STATUS.md`.
