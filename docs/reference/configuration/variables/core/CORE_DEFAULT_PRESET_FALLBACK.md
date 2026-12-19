# CORE_DEFAULT_PRESET_FALLBACK

## Name

`CORE_DEFAULT_PRESET_FALLBACK`

## Type

**Boolean** — `true` or `false` (case-insensitive); core-owned, parsed once
per module-group build by `ModuleBuilderControllerModule`.

## Category

Core module-build configuration — **pointer page** (canonical docs in
core).

## Default

`false` — an absent or empty variable behaves exactly like `false`.

## Purpose

When `true`, a failed module build inside the core module groups
(`ModuleBuilderControllerModule.buildBasicModules` /
`buildAdditionalModules`) does not fail the group: the controller asks the
same builder for its factory-default preset via
`LxBuildableInt.buildDefaultPreset()`, places that module, keeps the
original `ERROR` logs, and logs a `WARNING` naming the module. No
exclusions — every module in both core groups can fall back. Accepted
risks include security-posture downgrades (`vault-module` →
`VAULT_USE=false`, `network-module` → TLS/mTLS off) and a `MAIN_MODULE`
fallback yielding `CORE_AUTO_START=false`.

## SDK relevance

**This flag does NOT apply to the SDK's direct builder calls.**
`L1ModuleBuilderController.buildCoreConfigModules()` calls
`builder.build()` directly on `SecurityModuleBuilder` /
`ProgressModuleBuilder` / `ExecutionModuleBuilder` — `.build()` never
consults the flag, so a failed Security/Progress/Execution build still
fails L1 bootstrap with no fallback (pinned by the
`coreDefaultPresetFallbackDoesNotRescueDirectBuilds` test). The flag only
reaches core's own L0 group builds. An SDK-visible indirect effect remains:
if a `MAIN_MODULE` L0 build fails while the flag is on, core falls back to
the default `MainModule` (`CORE_AUTO_START=false`), and `L1AppStarter`
then reports a **successful** bootstrap that builds no L1 modules — a
degraded bootstrap reported as success; watch for the fallback WARNING.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/modules/CORE_DEFAULT_PRESET_FALLBACK.md>
- Core parsing source: `core/builders/ModuleBuilderControllerModule.java`
  (`parseDefaultPresetFallbackEnabled` / `tryPlaceDefaultPreset`)
- SDK consumer:
  [../../../../api/components/L1ModuleBuilderController.md](../../../../api/components/L1ModuleBuilderController.md)

## Related variables

- [MAIN_MODULE_FAILSAFE_MODE.md](MAIN_MODULE_FAILSAFE_MODE.md)
- [MAIN_MODULE_NEVER_TERMINATE_MODE.md](MAIN_MODULE_NEVER_TERMINATE_MODE.md)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-19
