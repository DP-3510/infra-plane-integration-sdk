# Review — step `rp-docs-interfaces` (round 2, delta re-check)

- Step: `rp-docs-interfaces` — stage: docs — review round: r2 — date: 2026-12-17
- Verdict: **APPROVED**

## Scope of this re-check

Delta verification of the r1 findings only:

1. The inaccurate "root registry defaults are open" clause at
   `docs/api/interfaces.md` ~lines 34-38 replaced with accurate wording.
2. `security` added to the package-move note's `interfaces.*` enumeration.
3. `tools/docs/check-docs.sh` green; `git diff --check` clean; no other
   files touched by this step.

## Evidence inspected

- `docs/api/interfaces.md` full read + `git diff docs/api/interfaces.md`
  (working tree vs HEAD; other `M`/`RM` entries in `git status` belong to
  already-reviewed steps ca-03/ca-04/rp-*, not this step).
- New paragraph (lines 28-40) now reads: *"Protection is opt-in —
  policy-less objects default to `UNPROTECTED` and permit-all
  `OpenSecurityPolicyModule` semantics — and SDK functional registration
  never enters the protected `core-root` path, so SDK modules ship
  unprotected and the SDK never mints or validates tokens."*
- Cross-check vs core docs (read-only root
  `/home/main/Projects/Repositories/own/sdks/core`):
  - `docs/core/module-security.md:19-23` — "Protection is strictly
    opt-in: functional modules that never implement the contract (or
    report `UNPROTECTED`) are unaffected, and the default
    `OpenSecurityPolicyModule` permits everything."
  - `docs/core/module-security.md:286-289` — "Registries built without a
    policy argument keep the open `OpenSecurityPolicyModule` default;
    only the factory-built production root carries
    `RootRegistrySecurityPolicyModule`."
  - `docs/core/module-security.md:28` — `ROOT_PROTECTION_MODE` default
    `STRICT_PROTECTION`; fail-closed root confirmed.
  - `docs/core/universal-registry.md` — `LxSecurityPolicyInt` row:
    "`OpenSecurityPolicyModule` is the open default for policy-less
    registries"; root `RegistryBootstrapModule` latches
    `STRICT_PROTECTION` fail-safe.
  - New wording now matches ground truth: open/permit-all applies to
    policy-less/UNPROTECTED objects only; the `core-root` path is
    described as protected, never as open. Claim is accurate.
- Package-move note (`docs/api/interfaces.md:45-46`) now enumerates
  `..., registry, terminal, security)` — nit resolved.
- `bash tools/docs/check-docs.sh` re-run by reviewer → **EXIT=0**
  (markdownlint 130 files / 0 issues; links OK with 1 pre-existing
  known violation; mermaid OK; freshness OK).
- `git diff --check` → clean (no output).
- Non-usage claim unchanged and previously verified (r1: zero
  `interfaces.security`/security-contract hits in SDK `src/main`);
  "SDK never mints or validates tokens" follows from that.

## Findings

None — blocking and nit items from r1 both resolved; no new issues.

## Non-blocking observations

- None.

## Second pass required?

No — step approved.
