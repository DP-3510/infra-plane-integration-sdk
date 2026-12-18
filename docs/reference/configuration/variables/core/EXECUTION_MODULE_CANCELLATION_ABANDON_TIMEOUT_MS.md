# EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS

## Name

`EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS`

## Type

**Long (milliseconds)**; core-owned, parsed by core's execution module
builder.

## Category

Core execution configuration — **pointer page** (canonical docs in core).

## Default

`0` — disabled.

## Purpose

Core-owned bound on how long the execution module waits for cancelled work to
finish before abandoning it.

## SDK relevance

The SDK runs on core's execution/runtime layer (`L1AppStarter` bootstrap,
terminal commands, async work); cancellation and shutdown semantics —
including OOM degraded mode — are inherited unchanged. The SDK does not parse
or override this variable.

## Canonical documentation

- Core page:
  <https://github.com/DP-3510/core/blob/main/docs/reference/configuration/variables/execution/EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS.md>
- Core parsing source: `core/builders/env/modules/ExecutionModuleBuilder.java`
  (`environment.parseLong("EXECUTION_MODULE_CANCELLATION_ABANDON_TIMEOUT_MS", 0)` in core's `ExecutionModuleBuilder`)

## Related variables

- Core execution group index:
  <https://github.com/DP-3510/core/tree/main/docs/reference/configuration/variables/execution>

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
