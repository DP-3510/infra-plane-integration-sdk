# Review — step `rp-docs-interfaces` (round 1)

- Step: `rp-docs-interfaces` — stage: docs — review round: r1 — date: 2026-12-17
- Verdict: **CHANGES_REQUESTED**

## Evidence inspected

- `git diff docs/api/interfaces.md` (full diff read): adds `security` to the
  unused-groups enumeration and a new "The `interfaces.security` group"
  paragraph; footer `**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17`
  present as last non-empty line (`docs/api/interfaces.md:57`).
- Core contract ground truth (read-only evidence root
  `/home/main/Projects/Repositories/own/sdks/core`):
  - `core/core/src/main/java/io/github/dp3510/core/interfaces/security/` —
    exactly 7 interfaces (`LxModuleSecInt`, `LxSecurityPolicyInt`,
    `LxTokenInt`, `LxTokenManagerInt`, `LxTokenScopeInt`, `LxTokenSecretInt`,
    `LxTokenTypeInt`) + 3 enums (`ModuleProtectionState`,
    `SecurityOperationKind`, `SecurityTokenState`). All names in the doc match
    exactly.
  - `docs/api/interfaces/security.md` — confirms "three enums carry the state
    machines; seven interfaces split the contract"; `UNPROTECTED` is the
    default, "protection is strictly opt-in".
  - `docs/core/module-security.md` +
    `docs/reference/configuration/variables/root-protection/ROOT_PROTECTION_MODE.md`
    — the production `core-root` registry runs fail-closed
    `RootRegistrySecurityPolicyModule`; `ROOT_PROTECTION_MODE` defaults to
    `STRICT_PROTECTION`; `OpenSecurityPolicyModule` is the open default **for
    policy-less registries**, not for the root registry
    (`docs/core/universal-registry.md:43`).
- Non-usage verification (independently run):
  `grep -rn "interfaces\.security\|LxModuleSecInt\|LxSecurityPolicyInt\|
  LxTokenManagerInt\|LxTokenInt\|LxTokenScopeInt\|LxTokenSecretInt\|
  LxTokenTypeInt\|ModuleProtectionState\|SecurityOperationKind\|
  SecurityTokenState" infra-plane-integration-sdk/src/main` → **NO HITS**.
  Non-usage claim verified.
- Docs gate (independently run): `bash tools/docs/check-docs.sh` →
  **EXIT=0** (markdownlint 130 files / 0 issues; links OK; freshness OK).
- Step schema (`PLAN.md` ~line 488, `sections/repo-parity.md` §3): touches
  limited to `docs/api/interfaces.md` — `git status` shows only that file
  modified under `docs/api/`; no scope creep. Acceptance bullets met
  formally (group mentioned, non-usage stated, gate green).

## Findings

### Blocking

1. **`docs/api/interfaces.md:34-36` — inaccurate security-posture claim.**
   The added paragraph states: *"protection is strictly opt-in and core's
   root registry defaults are open for L1 consumers."* The first clause is
   accurate (core `security.md`: `UNPROTECTED` default, strictly opt-in). The
   second is not: core's `core-root` registry defaults to
   `ROOT_PROTECTION_MODE=STRICT_PROTECTION` with the fail-closed
   `RootRegistrySecurityPolicyModule` — it is explicitly **not** open.
   `OpenSecurityPolicyModule` (permit-all) is the default only for
   policy-less, consumer-owned registries (`universal-registry.md:43`,
   `module-security.md:288`). The plan's own rationale
   (`sections/core-adoption.md` §2.4) is "Defaults are open
   (`OpenSecurityPolicyModule` = permit-all)" for the objects the SDK
   registers — the doc misattributes that open default to the **root**
   registry. In a security-subsystem pointer page this inverts the actual
   posture and could mislead consumers about core's root-protection default.
   Required fix (implementer's wording choice): state that SDK modules are
   unprotected by default because protection is opt-in
   (`UNPROTECTED`/`OpenSecurityPolicyModule` permit-all for policy-less
   objects) and that SDK functional registration never enters the protected
   `core-root` path — without claiming the root registry defaults are open.

### Non-blocking observations

- `docs/api/interfaces.md:42-44` (pre-existing "Package-move note") enumerates
  the `interfaces.*` role subpackages and omits `security` — now conspicuous
  on a page that documents the security group. Cheap to add `security` to the
  parenthesized list in the same edit; not required by this step's schema.
- External GitHub links (`.../blob/main/docs/api/interfaces/security.md`) are
  consistent with the page's existing link style; `docs/core/module-security.md`
  referenced as a sibling core doc exists (`core/docs/core/module-security.md`).

## Verification evidence produced by this reviewer

- `git diff docs/api/interfaces.md` — full read.
- `ls`/`find` on core `interfaces/security/` — 7 interfaces + 3 enums confirmed.
- `grep -rn` non-usage sweep over SDK `src/main` — empty.
- `bash tools/docs/check-docs.sh` — exit 0 (re-run by reviewer).
- Reads of `core/docs/api/interfaces/security.md`,
  `core/docs/core/module-security.md`,
  `core/docs/reference/configuration/variables/root-protection/ROOT_PROTECTION_MODE.md`,
  `core/docs/core/universal-registry.md` (lines ~43, ~164),
  `sections/core-adoption.md` §2.4.

## Second pass required?

Yes — one precise reword of the rationale clause; re-review should be a quick
delta check of the paragraph plus a `check-docs.sh` re-run.
