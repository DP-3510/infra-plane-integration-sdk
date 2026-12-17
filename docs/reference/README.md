# Reference

Reference material for `io.github.dp-3510:infra-plane-integration-sdk`: the
configuration surface (every env var the SDK reads, with its parsing source)
and the coding/usage conventions the SDK follows.

## Pages

| Page | Covers |
|------|--------|
| [configuration/README.md](configuration/README.md) | Configuration overview: which layer owns which variables, load order, and the SDK-vs-core ownership split |
| [configuration/variables/README.md](configuration/variables/README.md) | Index of every env var the SDK reads, grouped by parsing source (`infrastructure/`, `secrets/`, `core/`) |
| [conventions/README.md](conventions/README.md) | Index of the binding SDK conventions: command naming, `ProcessingResult` statuses, coding-style pointer |

## Ownership rule

The SDK reads two kinds of variables:

- **SDK-owned** — parsed by SDK code
  (`InfrastructureModuleBuilder`, `InfrastructureSecretsEnvLoader`,
  `VaultSecretsEnvLoader`) and stored in `InfrastructureModule` or the
  `LxSecretStoreInt` secret store. Each has a dedicated page under
  [configuration/variables/](configuration/variables/).
- **Core-owned** — parsed by core builders/loaders during L0 bootstrap. The
  SDK surfaces a subset of them (HTTP client fallback, retry, body caps,
  execution cancellation); those are documented as pointer pages under
  [configuration/variables/core/](configuration/variables/core/) that link to
  the canonical core documentation instead of duplicating it.

## Frozen seed

The per-variable pages under [docs/2.0.0/arguments/](../2.0.0/arguments/) are
the frozen record of the 2.0.0 line; the evergreen pages under
`reference/configuration/variables/` supersede them and are re-verified
against `InfrastructureModuleBuilder` and the secrets loaders — never copied
blindly (see [MIGRATION_MAP.md](../MIGRATION_MAP.md)).

## Related areas

- Task-oriented consumer guides: [guides/](../guides/).
- Operator view of the same knobs: [operations/](../operations/).
- Component-level parsing details:
  [api/components/InfrastructureModuleBuilder.md](../api/components/InfrastructureModuleBuilder.md)
  and
  [api/components/SecretLoaders.md](../api/components/SecretLoaders.md).
- Runnable env templates: [expl/environment/](../../expl/environment/).

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
