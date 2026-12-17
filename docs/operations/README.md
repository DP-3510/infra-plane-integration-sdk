# Operations

Operator-facing pages for running and supporting an application that embeds
`io.github.dp-3510:infra-plane-integration-sdk`: the L1 terminal commands,
known design constraints and limitations, and platform support boundaries.

The SDK adds commands on top of core's terminal; core-provided commands
(`$ help`, `$ all-stats`, `$ gc`, `$ exe-stats`, `$ env*`, ...) are documented
in the core repository's operations docs, not duplicated here.

## Pages

| Page | Purpose |
|------|---------|
| [terminal.md](terminal.md) | L1 command surface: `$ infra-stats`, `$ ld-infr-sec`, `$ help` / `$ all-stats` replacement behavior, core-provided commands visible through the shared terminal |
| [known-issues.md](known-issues.md) | Evergreen known issues for the `2.0.x` line: SDK-scoped issues plus inherited core-runtime caveats (OOM degraded mode, async file-logging tail loss) |
| [platform-support.md](platform-support.md) | Verified platform boundaries: Java 21 / Maven build, inherited core terminal and logging constraints, infra-plane/Vault connectivity requirements |

## Frozen seeds

The `docs/2.0.0/` snapshot carries the earlier versions of these pages:
[docs/2.0.0/terminal/README.md](../2.0.0/terminal/README.md) and
[docs/2.0.0/known-issues.md](../2.0.0/known-issues.md). They remain the frozen
record; evergreen pages are derived from them and re-verified (see
[MIGRATION_MAP.md](../MIGRATION_MAP.md)).

## Related areas

- Task-oriented consumer guides: [guides/](../guides/).
- Configuration knobs the commands expose:
  [reference/](../reference/).
- Component-level command details:
  [api/components/Commands.md](../api/components/Commands.md) and
  [api/components/L1CommandSetter.md](../api/components/L1CommandSetter.md).

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
