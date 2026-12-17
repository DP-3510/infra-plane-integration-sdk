# Architecture

Design pages for the **L1 layer** of `io.github.dp-3510:infra-plane-integration-sdk`:
how `L1AppStarter` composes the core (L0) bootstrap, the SDK module builders,
the command setter, and the secret loaders into one startup sequence.

The SDK has no core modules of its own — the L0 runtime architecture
(boot phases, module registry, terminal, execution engine) is documented in
the `DP-3510/core` repository's `docs/architecture/` and `docs/core/` trees.
This area covers only what the SDK adds on top.

## Planned pages

| Page | Covers | Status |
|------|--------|--------|
| `module-orientation.md` (or equivalent) | L1 package layout under `io.github.dp3510.infra_plane_integration_sdk`, the `...Module`/`...Builder`/`...Controller` role vocabulary, and how L1 modules register into core's `ModuleManager` | planned |
| bootstrap/lifecycle page | `L1AppStarter.processing()` / `processingWithResult()` sequence: core starter first, then `L1ModuleBuilderController`, `L1DataLoadController`, `L1CommandSetter`, and the `<=== L1 ... ===>` log banners | planned |

## Related areas

- Public entry points: [api/](../api/) component pages.
- Consumer-facing layer model: [guides/](../guides/) integration
  guides and the frozen
  [docs/2.0.0/integration/README.md](../2.0.0/integration/README.md).
- Runnable wiring example: `expl/downstream/l2-service-wiring.example.java`
  under [expl/downstream/](../../expl/downstream/).

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
