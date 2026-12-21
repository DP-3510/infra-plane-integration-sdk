# Infra Plane Integration SDK Documentation

Documentation for the **`io.github.dp-3510:infra-plane-integration-sdk`** library
(`2.0.0-beta-01-SNAPSHOT`). This index covers the purpose-based evergreen tree:
version-agnostic pages live in the directories below; the point-in-time archive
of the `2.0.0` documentation line lives under [2.0.0/](2.0.0/).

The SDK is the **L1** layer built on top of
[core](https://github.com/DP-3510/core) (L0): it boots on core, builds the
infrastructure module, loads infrastructure secrets (environment or Vault),
registers the L1 terminal commands, and wraps the infra-plane REST API into
`ProcessingResult`-returning tools. The migration record from the frozen
`docs/2.0.0/` snapshot into this tree is
[MIGRATION_MAP.md](MIGRATION_MAP.md).

## Information architecture

| Directory | Audience | Content | Status |
|-----------|----------|---------|--------|
| [architecture/](architecture/) | Contributors, integrators | L1 layered bootstrap design: `L1AppStarter` → core bootstrap → module builders → command setter → secret loaders | skeleton — [architecture/README.md](architecture/README.md); content pages planned |
| [guides/](guides/) | Consumers | Task-oriented guides: getting started, configuration, integration (remote-config, remote-report, access policy, secrets/Vault) | populated — [guides/README.md](guides/README.md), [getting-started.md](guides/getting-started.md), [configuration.md](guides/configuration.md), [integration/](guides/integration/) |
| [api/](api/) | Consumers (Java) | Public API reference: SDK component pages plus a pointer page to core's `Lx*Int` contract reference | populated — [api/README.md](api/README.md), [components/](api/components/), [interfaces.md](api/interfaces.md) |
| [sdk/](sdk/) | Consumers (Java) | L1 domain docs: the infra-plane API surface the SDK exposes — endpoint families, GridFS binary streaming, universal collections, remote documents | populated — [sdk/README.md](sdk/README.md), [infra-plane-api.md](sdk/infra-plane-api.md), [binary-artifacts.md](sdk/binary-artifacts.md), [universal-collections.md](sdk/universal-collections.md), [remote-documents.md](sdk/remote-documents.md) |
| [operations/](operations/) | Operators | Runtime operations: L1 terminal commands, known issues, platform support | populated — [operations/README.md](operations/README.md), [terminal.md](operations/terminal.md), [known-issues.md](operations/known-issues.md), [platform-support.md](operations/platform-support.md) |
| [reference/](reference/) | All | Configuration reference (every SDK-owned env var with real defaults, core-owned vars as pointers) and conventions | populated — [reference/README.md](reference/README.md), [configuration/variables/](reference/configuration/variables/), [conventions/](reference/conventions/) |
| [testing/](testing/) | Contributors | How the SDK is tested: suite layout, test tiers, guarantees registry | populated — [testing/README.md](testing/README.md), [guarantees-registry.md](testing/guarantees-registry.md) |
| [development/](development/) | Contributors | Onboarding: clone → build → test → first contribution; docs versioning rules | populated — [development/README.md](development/README.md), [onboarding.md](development/onboarding.md), [versioning.md](development/versioning.md), [maintenance.md](development/maintenance.md) |
| [templates/](templates/) | Doc authors | Page templates every subsystem page follows | populated — [templates/subsystem-page.md](templates/subsystem-page.md) |
| [2.0.0/](2.0.0/) | All | Frozen snapshot of the 2.0.0 documentation line | frozen — point-in-time archive; superseded by the evergreen tree above for all topics |

Runnable consumer examples live outside `docs/` under
[expl/](../expl/) (environment templates, downstream expectations, Vault
expectations, and SDK-domain remote-config/remote-report/access-policy notes).

## Reading order

1. **New to the SDK:** [guides/getting-started.md](guides/getting-started.md)
   under [guides/](guides/) → the runnable consumer example under `expl/` →
   [architecture/](architecture/) for the L1 boot model (content pages planned).
2. **Integrating the SDK into an application:**
   [guides/integration/](guides/integration/) → [api/](api/) for the public
   surface.
3. **Operating a running SDK:** [operations/terminal.md](operations/terminal.md)
   and [operations/known-issues.md](operations/known-issues.md) under
   [operations/](operations/).
4. **Configuring:** the [reference/](reference/) configuration reference →
   per-variable pages under
   [reference/configuration/variables/](reference/configuration/variables/).
5. **Contributing to the SDK:** [development/](development/) →
   [CONTRIBUTING.md](../CONTRIBUTING.md) → [STYLE_GUIDE.md](../STYLE_GUIDE.md).

## Rules for this tree

- Every page follows [DOCUMENTATION_STANDARDS.md](DOCUMENTATION_STANDARDS.md)
  and, for subsystem pages, [templates/subsystem-page.md](templates/subsystem-page.md).
- Every factual claim is verified against source — no invented behavior,
  defaults, or commands. Config defaults cite the SDK builders/loaders and,
  for core-owned variables, the core sources they mirror.
- Pages carry a **Last verified** marker (version + date); the freshness lint
  in `tools/docs/check-docs.sh` enforces it on every evergreen page.
- Diagrams are Mermaid and must be verified against real wiring before landing.
- `docs/2.0.0/` is a frozen archive: never edit its content; new evergreen
  pages supersede it topic by topic.

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
