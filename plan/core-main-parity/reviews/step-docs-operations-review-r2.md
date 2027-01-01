# Review — step `docs-operations` (round 2, focused re-check)

- Step: `docs-operations` (stage: docs, wave W6)
- Review round: r2
- Date: 2026-12-17
- Verdict: **APPROVED**

## Scope of this round

Focused re-check of `docs/operations/terminal.md` against the r1 findings.
Prior review: `reviews/step-docs-operations-review-r1.md` (CHANGES_REQUESTED,
one blocking + three non-blocking findings). Only `terminal.md` was edited
(mtime 01:26; `README.md`/`known-issues.md`/`platform-support.md` unchanged at
01:23) — confirmed via `ls -la --time-style`.

## Evidence inspected

- `docs/operations/terminal.md` re-read in full (164 lines).
- Re-verified against unchanged sources: `L1DataLoadController.java:27-51`,
  `BaseSecretsEnvLoader.java:26-38`, `InfrastructureSecretsEnvLoader.java:29-33`,
  `VaultSecretsEnvLoader.java:29-33`, `InfrastructureSecretsLoader.java:78-135`
  (skip/failure lines 86-89, SECURITY/ERROR results throughout),
  `InfrastructureStatusCommand.java:28-63`, core `AllStatusCommand.java:10-25`,
  core `HelpCommand.java:22-63`.
- Reviewer reran `bash tools/docs/check-docs.sh` → `docs checks: OK`, exit 0
  (markdownlint 84 files / 0 issues; links OK / 1 pre-existing frozen
  KNOWN-VIOLATION `docs/2.0.0/getting-started.md:108`; mermaid OK; freshness
  30 scanned / 36 exemptions / 0 warnings).
- `git status --short docs/` shows only the untracked evergreen tree; no
  `docs/2.0.0/**` modifications; step footprint remains `docs/operations/**`.

## r1 finding disposition

1. **BLOCKING — `$ ld-infr-sec` loader pipeline (RESOLVED).** terminal.md
   lines 96–117 now state exactly:
   - `loadEnvSecrets()` runs **only** `InfrastructureSecretsEnvLoader`
     (`L1DataLoadController.java:30`); `VAULT_USE=true` → `INFO` **success**
     skip (`InfrastructureSecretsEnvLoader.isLoadingSkippedByVault` =
     `vaultModule != null && vaultModule.VAULT_USE`, `BaseSecretsEnvLoader:30-31`).
   - `loadRemoteSecrets()` runs `VaultSecretsEnvLoader` **first**, then
     `InfrastructureSecretsLoader` (`L1DataLoadController.java:40-46`); vault
     env failure returns `"Cannot proceed, failed to load vault secrets."`
     and aborts before the remote loader — quoted verbatim, matches source.
   - `VaultSecretsEnvLoader` skip condition (`vaultModule == null ||
     !VAULT_USE`) matches `VaultSecretsEnvLoader.java:32`.
   - `InfrastructureSecretsLoader` skip (`vaultModule == null || !VAULT_USE` →
     INFO success, `InfrastructureSecretsLoader.java:88-89`) and connected-to-
     infrastructure precondition (`:86`) match the doc's wording.
   - SECURITY-vs-skip semantics now correct: precondition failures are hard
     `SECURITY` errors; `VAULT_USE` gating is an INFO-success skip.
2. **OutputStatus-marker scoping (RESOLVED).** Lines 81–84 now scope markers
   to the Module integration group and state other groups print raw
   `boolean`/`String` values — matches `InfrastructureStatusCommand.java:28-61`
   and `Output.formatScalar`.
3. **Command attribution (RESOLVED).** Table now lists only the 9 genuinely
   new/renamed commands (`$ gc`, `$ prf-stats`, `$ exe-stats`, `$ exe-status`,
   `$ log-sessions`, `$ log-audit`, `$ env`, `$ env-var`, `$ rb-modules` with
   rb-config rename noted); a separate paragraph correctly attributes
   `$ rtm-stats`, `$ mod-stats`, `$ ld-ntw-sec`, `$ rm-sec`, `$ rb-tools`,
   `$ env-edit` to the previous `1.5.1` line — consistent with the r1
   `git ls-tree 4e251a3` evidence.
4. **`AllStatusCommand` section list (RESOLVED).** Line 55 now includes
   "runtime" — matches `AllStatusCommand.java:12-24` (Main, Runtime,
   Debugging, Network, Vault, Clients, Secrets, AdditionalModules, Perf,
   Execution stats/status).

## Remaining observations (non-blocking, carried from r1)

- `docs/README.md` still marks `operations/` (and `api/`) as "planned" —
  outside this step's `touches`; flagged for `docs-root-polish`. No step's
  `touches` explicitly owns `docs/README.md` row updates; initiative-level
  note for the orchestrator stands.
- Freshness footer intact on all four pages; relative links resolve per gate.

## Verdict

**APPROVED** — all acceptance criteria met, all r1 findings resolved, gate
green, no out-of-scope edits. No further review pass required.
