# Review — step `rp-changelog-3` (CHANGELOG entries for the resync)

- Step id: `rp-changelog-3`
- Stage: W2 docs/changelog wave
- Review round: r1
- Date: 2026-12-18
- Reviewer verdict: **APPROVED**

## Evidence inspected (independently produced)

1. **Actual diff — CONFIRMED.** `git diff CHANGELOG.md` run by reviewer: exactly
   three new bullets appended at the end of the `### Changed` group of
   `[2.0.0-beta-01-SNAPSHOT] - Unreleased` (immediately before the
   `## [1.5.1-beta-01-SNAPSHOT]` boundary). No other file touched by this step
   (`git status` shows the sibling `rp-docs-sdk-3` changes separately — 3 new
   pointer pages + 2 index READMEs + env example, all uncommitted in-tree).
2. **Facts — CONFIRMED against source.**
   - `git -C core rev-parse origin/main` = `fb9c09e7617464c6710623741b91477da3eb4d73`
     → changelog's `fb9c09e` is correct.
   - Flag semantics: changelog says each of twelve builders parses
     `<MODULE>_IS_CUSTOM` (default `true`); `false` → rebuild against empty
     environment (pure defaults, sibling vars ignored); invalid non-empty value
     fails the module build; `SECURITY_MODULE_IS_CUSTOM` /
     `TERMINAL_PROGRESS_IS_CUSTOM` / `EXECUTION_MODULE_IS_CUSTOM` gate the three
     L1-wired modules and an invalid value fails L1 bootstrap. Matches the
     ca-16 r1 audit verdict (`reviews/step-ca-16-r1.md`), which the reviewer
     independently re-verified in core source. Spot re-check by this reviewer:
     `SecurityModuleBuilder.java:52`, `ProgressModuleBuilder.java:95`,
     `ExecutionModuleBuilder.java:106` all contain
     `environment.parseBoolean("<NAME>_IS_CUSTOM", true)` — flag names verbatim,
     default `true` literal.
   - "No SDK code change was required" — accurate per ca-16 audit
     (`L1ModuleBuilderController` reuses the same core builders;
     `build()` → `tryToBuild()` where the flag check runs first).
   - "the other nine flags are core-only" — consistent with the 12-builder
     delta and ca-16 disposition.
3. **Docs-scope claim — CONFIRMED against landed files.** The third bullet
   claims "pointer pages under `docs/reference/configuration/variables/core/`
   plus the configuration index and `expl/environment/sdk-bootstrap.env.example`
   updates". Reviewer verified these exist in the working tree:
   `SECURITY_MODULE_IS_CUSTOM.md`, `TERMINAL_PROGRESS_IS_CUSTOM.md`,
   `EXECUTION_MODULE_IS_CUSTOM.md` (all under `variables/core/`), modified
   `variables/core/README.md` + `variables/README.md`, and a commented
   `*_IS_CUSTOM=true` block in `sdk-bootstrap.env.example`. No scope mismatch
   with `rp-docs-sdk-3`'s landed output (the changelog was written before that
   step landed; the predicted scope matched exactly).
4. **Style — CONFIRMED.** Entries use capitalized sentence starts, end with
   periods, wrap consistently with the file's existing bullet style
   (continuation lines indented two spaces, backticked identifiers). Grouping:
   correctly placed in `Changed` (a resync + inherited behavior + docs update —
   no new API surface, so `Changed` not `Added`; consistent with prior resync
   entries in this file).
5. **Verification commands — REPRODUCED BY REVIEWER.**
   - `bash tools/docs/check-docs.sh` → exit 0, "docs checks: OK" (136 files
     scanned, 0 issues, 1 known link violation excluded — unchanged baseline).
     Note: implementer reported 133 files at write time; the count is now 136
     because the 3 new IS_CUSTOM pointer pages landed after — internally
     consistent, not a discrepancy.
   - `git diff --check` → clean (exit 0).

## Findings

None blocking.

## Non-blocking observations

- The three bullets are prose-heavy relative to some older entries but fully
  within the file's established multi-sentence bullet style; accurate and
  appropriately detailed for a SNAPSHOT resync with user-visible env semantics.
- Working-tree state: all W2 outputs (changelog + docs pages) are uncommitted;
  publication remains gated on `ca-17` final gate per PLAN — no action needed
  from this review.

## Follow-up

No further review pass required for `rp-changelog-3`. Remaining W2/W3 work per
STATUS: `ca-17` final gate → publish.
