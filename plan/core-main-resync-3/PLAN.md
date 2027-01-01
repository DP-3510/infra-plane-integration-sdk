# PLAN — core-main-resync-3 (micro-resync)

## Goal
Sync SDK to core `origin/main` @ `fb9c09e` (delta `d8510f2..fb9c09e`: per-module
`*_IS_CUSTOM` env-builder flags + docs). Same pipeline as resync/resync-2.

## Core delta (researched 202612-18)
- 12 env builders each parse `<MODULE>_IS_CUSTOM` (default true); `false` rebuilds the
  module with an EMPTY environment → pure defaults (env-customization escape hatch).
- +524-line ModulesIsCustomFlagTest; docs/env-example updates (b25777f).
- No module/interface/API changes. Local core dev ≡ origin/main (verified empty diff).

## SDK impact (pre-analysis)
- ca-13's buildCoreConfigModules uses the same env builders → IS_CUSTOM inherited
  automatically for SECURITY_MODULE_IS_CUSTOM / TERMINAL_PROGRESS_IS_CUSTOM /
  EXECUTION_MODULE_IS_CUSTOM. L0-built modules get it too.
- Docs: SDK-only scope → document IS_CUSTOM for the 3 SDK-wired modules only if
  warranted (they're now SDK-visible via ca-13); index-level note otherwise.

## Steps
- W0: `ca-15` — rebuild+install core SNAPSHOT @ fb9c09e; SDK clean verify.
- W1: `ca-16` — adoption audit (IS_CUSTOM semantics vs ca-13 wiring, any other delta).
- W2: `rp-docs-sdk-3` (IS_CUSTOM docs where SDK-visible) + `rp-changelog-3`.
- W3: `ca-17` final gate → publish (split commits → dev → CI → merge main).
