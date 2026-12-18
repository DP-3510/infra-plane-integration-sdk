# SECURITY_MODULE_IS_CUSTOM

## Name

`SECURITY_MODULE_IS_CUSTOM`

## Type

**Boolean**; core-owned, parsed by core's security module builder.

## Category

Core security configuration — **pointer page** (canonical docs in core).

## Default

`true` — an absent or empty variable behaves exactly like `true`.

## Purpose

Controls whether core's `SecurityModuleBuilder` parses the module's custom
environment variables (`SECURITY_TOKEN_*`). When set to `false`, every sibling
`SECURITY_TOKEN_*` variable is ignored and the module is rebuilt with an empty
environment — pure defaults — exactly as if none of them were set. An invalid
non-empty value fails the module build.

## SDK relevance

The SDK's L1 bootstrap explicitly builds and registers core's
`SecurityModule` via `L1ModuleBuilderController.buildCoreConfigModules()` (see
[../../../../api/components/L1ModuleBuilderController.md](../../../../api/components/L1ModuleBuilderController.md)),
so this flag gates whether the `SECURITY_TOKEN_*` surface actually applies to
an SDK application or pure defaults are forced. Setting it to `false`
silently ignores **all** sibling `SECURITY_TOKEN_*` variables; an invalid
value fails the module build and therefore fails L1 bootstrap.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/security/SECURITY_MODULE_IS_CUSTOM.md>
- Core parsing source: `core/builders/env/modules/SecurityModuleBuilder.java`
  (`environment.parseBoolean("SECURITY_MODULE_IS_CUSTOM", true)` in core's
  `SecurityModuleBuilder`)

## Related variables

- `SECURITY_TOKEN_*` group index:
  <https://github.com/DP-3510/core/tree/main/docs/reference/configuration/variables/security>

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
