# Review — step `rp-docs-sdk-3` (round r1)

- Step: `rp-docs-sdk-3` — IS_CUSTOM pointer pages + index/env-example updates
- Stage: W2 (docs) of initiative `core-main-resync-3`
- Review round: r1 — 2026-12-18
- Verdict: **APPROVED**

## Evidence inspected

### New pointer pages (3, exactly as gated)

- `docs/reference/configuration/variables/core/SECURITY_MODULE_IS_CUSTOM.md`
- `docs/reference/configuration/variables/core/TERMINAL_PROGRESS_IS_CUSTOM.md`
- `docs/reference/configuration/variables/core/EXECUTION_MODULE_IS_CUSTOM.md`

Format matches the sibling pointer page
`core/EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS.md` exactly: same
section skeleton (Name / Type / Category / Default / Purpose / SDK relevance /
Canonical documentation / Related variables), `**pointer page**` marker, core
GitHub links + parsing-source citation, `---` + `**Last verified:**
2.0.0-beta-01-SNAPSHOT — 2026-12-18` as the last non-empty line of each page.

### Semantics verified against core source (read-only)

`core/core/src/main/java/io/github/dp3510/core/builders/env/modules/`:

- `SecurityModuleBuilder.java:52-58` —
  `environment.parseBoolean("SECURITY_MODULE_IS_CUSTOM", true)`; `!success` →
  `null` (build fails); `false` →
  `new SecurityModuleBuilder(EnvironmentModule.of(Map.of())).tryToBuild()`.
- `ExecutionModuleBuilder.java:106-112` — identical pattern for
  `EXECUTION_MODULE_IS_CUSTOM`.
- `ProgressModuleBuilder.java:95` — identical pattern for
  `TERMINAL_PROGRESS_IS_CUSTOM`.
- `core/tools/Parse.java:277-282` — `toBoolean(name, value, default)` returns
  the default on null/empty (absent/empty ⇒ `true`); `:216-235` rejects
  non-`true`/`false` values with an error result ⇒ module build fails ⇒
  `build()` returns `ProcessingResult.error` ⇒ L1 bootstrap fails via
  `L1ModuleBuilderController.buildCoreConfigModules()`. The empty-env rebuild
  re-parses with all vars absent ⇒ defaults ⇒ recursion terminates; ALL
  sibling module vars are ignored. Doc claims (default `true`, empty-env pure
  defaults, invalid ⇒ build/bootstrap failure) are all accurate.
- 12 `*_IS_CUSTOM` flags exist in core; the other 9
  (`CLIENTS_MODULE_IS_CUSTOM`, `DEBUGGING_MODULE_IS_CUSTOM`,
  `FILE_LOGGING_IS_CUSTOM`, `MAIN_MODULE_IS_CUSTOM`, `NETWORK_MODULE_IS_CUSTOM`,
  `PERF_MODULE_IS_CUSTOM`, `PERFORMANCE_MODULE_IS_CUSTOM`,
  `ROOT_PROTECTION_IS_CUSTOM`, `VAULT_MODULE_IS_CUSTOM`) have **no pages** —
  `find docs -name "*IS_CUSTOM*"` returns exactly the 3 approved pages.
  USER GATE satisfied.

### Index READMEs

- `docs/reference/configuration/variables/README.md`: pointer table grew from
  14 → 17 rows (rows :74-76 added); "All other core variables" carve-out
  (:78-88) updated to exclude "the three surfaced `*_IS_CUSTOM` flags" —
  remaining core vars including the other 9 flags stay core-owned via the
  catch-all "..." clause.
- `docs/reference/configuration/variables/core/README.md`: intro bullet
  (:30-35) documents the 3 flags; Policy carve-out (:45-56) updated; new
  "Module customization flags (IS_CUSTOM)" section (:94-105) with a 3-row
  table, defaults `true`. Counts consistent with the parent index.

### `expl/environment/sdk-bootstrap.env.example`

New block (:50-58) sits inside the existing "Core bootstrap (L0)" section,
matching file style: explanatory comment block + uncommented assignments with
safe documented defaults (`=true`). The file already surfaces core-owned
groups (`DEBUGGING_MODULE_*`, `FILE_LOGGING_*`, `VAULT_*`) the same way, so
scope and style are consistent. (Note: the assignment described "commented
vars", but the file's established convention is uncommented safe-default
assignments — the implementation correctly followed the file, not the loose
assignment wording.)

### Canonical links

Spot-checked against the core repo — all three target pages exist:
`core/docs/reference/configuration/variables/security/SECURITY_MODULE_IS_CUSTOM.md`,
`.../progress/TERMINAL_PROGRESS_IS_CUSTOM.md`,
`.../execution/EXECUTION_MODULE_IS_CUSTOM.md`. Relative link
`../../../../api/components/L1ModuleBuilderController.md` resolves to
`docs/api/components/L1ModuleBuilderController.md` (exists).

### Verification commands (run by reviewer)

- `bash tools/docs/check-docs.sh` → exit 0 ("docs checks: OK", 136 files,
  markdownlint 0 issues, link check OK, freshness OK).
- `git diff --check` → clean.
- `git status --porcelain` for this step's touch domain: 3 new pages +
  `variables/README.md` + `core/README.md` + `sdk-bootstrap.env.example`.
  `CHANGELOG.md` is also modified in-tree but belongs to parallel step
  `rp-changelog-3` — not part of this step's diff.

## Findings

None blocking.

## Non-blocking observations

1. `core/README.md:34` phrasing "all sibling `*_IS_CUSTOM`-gated variables
   ignored" is slightly ambiguous — the ignored variables are the module's
   sibling env vars gated *by* the flag, not "`*_IS_CUSTOM`-gated variables".
   Semantics are still recoverable from context; a future docs touch-up could
   reword to "all sibling module variables". Does not affect correctness.
2. The other 9 IS_CUSTOM flags are covered only implicitly by the carve-out's
   prefix list + "..." — consistent with the ca-16 recommendation
   ("index-level only, NO-IMPACT"), so this is expected, not a gap.

## Follow-up

No further review pass required for this step.
