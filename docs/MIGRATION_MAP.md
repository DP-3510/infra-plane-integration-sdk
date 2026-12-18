# docs/2.0.0 Migration Map

Transitional artifact for the core-parity documentation wave. Maps every
`docs/2.0.0/` area to its target location in the evergreen top-level tree
described by [README.md](README.md). Executed by the `docs-*` steps; this file
is retained as the migration status record and is reconciled when the evergreen
tree is complete.

**Rules for the migration** (see
[DOCUMENTATION_STANDARDS.md](DOCUMENTATION_STANDARDS.md)):

- Pages are **derived** into the evergreen tree — `docs/2.0.0/` stays the
  untouched frozen snapshot of the 2.0.0 line for the whole transition.
  (Copy semantics keep both trees valid: the frozen snapshot's internal links
  keep working while the evergreen copy evolves.)
- Each derived page gets a `Last verified` footer and is re-verified against
  current source — frozen content is a seed, never copied blindly.
- `docs/2.0.0/` is **not deleted** by this migration; it remains the
  point-in-time archive for the 2.0.0 release line.

## Directory map

| Source (`docs/2.0.0/`) | Target | Notes | Status |
|---|---|---|---|
| `arguments/` (11 infrastructure var pages + 2 secrets var pages + group READMEs) | `reference/configuration/variables/{infrastructure,secrets}/` | Per-var pages re-verified against `InfrastructureModuleBuilder` and the secrets loaders; core-owned vars the SDK surfaces get pointer pages under `reference/configuration/variables/core/` | landed — `docs-reference-vars` |
| `components/` (11 pages: `DocumentsRecover`, `EndPointModule`, `InfraPlaneAdapter`, `InfrastructureModule`, `L1AppStarter`, `L1CommandSetter`, `L1DataLoadController`, `L1ModuleBuilderController`, `RequestBodyValidator`, `RequestBuilders`, `ResponseHandler`) | `api/components/` | Public-contract pages covering every public class in `src/main`; the `ClientsModule`-registered precondition for programmatic adapter use is recorded per the ca-05 outcome | landed — `docs-api-components` |
| `getting-started.md` | `guides/getting-started.md` | Consumer bootstrap guide; links the `expl/consumer-maven` example | landed — `docs-guides` |
| `integration/README.md` | `guides/integration/` + `expl/` | L1 integration contract; SDK-domain remote-config/remote-report/access-policy content pairs with the `expl/` examples | landed — `docs-guides` |
| `known-issues.md` | `operations/known-issues.md` | Evergreen known issues; covers core-runtime caveats the SDK inherits (OOM degraded mode, async file-logging tail loss) | landed — `docs-operations` |
| `terminal/README.md` | `operations/terminal.md` | L1 command surface (`$ infra-stats`, `$ ld-infr-sec`, `$ help`/`$ all-stats` replacement); new core commands documented as core-provided | landed — `docs-operations` |
| root `usage/` (README + `configuration-and-secrets.md`, `http-integration.md`, `terminal.md`) | `guides/` | Task-oriented pages keep names where they still fit; `terminal.md` usage content folds into `operations/terminal.md` | landed — `docs-guides` |
| root `README.md` | superseded by [README.md](README.md) | Doc map ported into the evergreen index; the frozen `docs/2.0.0/README.md` stays as the snapshot's own index | superseded — this step |

## Core interfaces migration note

Core commit `384e1b9` split the flat `io.github.dp3510.core.interfaces`
package into role subpackages (`lifecycle`, `environment`, `progress`,
`commands`, `logging`, `execution`, `configuration`, `performance`, `modules`,
`network`, `registry`, `terminal`, `security`) with no forwarding stubs. The SDK's own
imports were migrated in place (see `sections/core-adoption.md` §1.3 of the
plan tree); **L2 consumers on an older core line must perform the same
import migration** when they upgrade to a core build containing the split.
The canonical per-interface reference lives in the core repository's
`docs/api/interfaces/` tree — the SDK's `api/interfaces.md` is a pointer page,
not a copy.

## SDK package renames (core-main-resync wave)

The SDK's own `tools` packages were reorganized to mirror core's taxonomy —
a **consumer-visible breaking change** for anyone importing SDK classes
directly (the public starter/builder API is unaffected):

| Old package | New package |
|---|---|
| `io.github.dp3510.infra_plane_integration_sdk.tools.clients` | `io.github.dp3510.infra_plane_integration_sdk.tools.network` |
| `io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.main` | `io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane` |
| `io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.request_builders` | `io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.request_builders` |
| `io.github.dp3510.infra_plane_integration_sdk.tools.infra_plane.recovery` | `io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.recovery` |

Affected classes: `HttpClientsFallbackHandler` (`tools.clients` →
`tools.network`) and `InfraPlaneAdapter`, `BaseRequestsBuilder`,
`AnyDataRequestsBuilder`, `OwnedEntitesRequestsBuilder`,
`AdditionlRequestsBuilder`, `RequestBodyValidator`, `DocumentsRecover`
(`tools.infra_plane.*` → `tools.adapters.infra_plane.*`; the old
`...infra_plane.main` level was dropped — `InfraPlaneAdapter` now sits
directly in `tools.adapters.infra_plane`). `tools.response_handlers` is
unchanged. L2 consumers that import these classes must update their
imports when upgrading; consumers that only wire modules through
`ModuleManager`/`L1AppStarter` need no change. Paired with the core
`interfaces.*` subpackage note above.

## New areas with no `docs/2.0.0/` source

| Target | Content owner | Status |
|---|---|---|
| `api/interfaces.md` pointer page to core `docs/api/interfaces/*` | `docs-api-components` | landed |
| `reference/configuration/variables/core/` core-owned var pointers | `docs-reference-vars` | landed |
| `reference/conventions/` adapted from core conventions | `docs-reference-vars` | landed |
| `testing/guarantees-registry.md` (Status enum: covered / partial / documented-limitation) | `docs-testing-development` | landed |
| `development/` onboarding, versioning, maintenance | `docs-testing-development` | landed |

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
