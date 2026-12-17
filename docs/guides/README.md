# Guides

Task-oriented guides for consuming `io.github.dp-3510:infra-plane-integration-sdk`
`2.0.0-beta-01-SNAPSHOT` in real applications — from first bootstrap to
infra-plane integration, remote configuration, remote reporting, and access
policy.

## Pages

| Page | Purpose |
|------|---------|
| [getting-started.md](getting-started.md) | Boot an L1-integrated application from zero; links the runnable `expl/consumer-maven` example |
| [configuration.md](configuration.md) | Environment-variable overview, template selection, and pointers into `reference/configuration/variables/` |
| [integration/README.md](integration/README.md) | Index of the infra-plane integration guides |
| [integration/remote-config.md](integration/remote-config.md) | Fetch the owned remote configuration document (`HAS_REMOTE_CONFIG` / `REMOTE_CONFIG_NAME`) |
| [integration/remote-report.md](integration/remote-report.md) | Fetch and replace the owned remote service report (`HAS_REMOTE_SERVICE_REPORT` / `REMOTE_SERVICE_REPORT_NAME`) |
| [integration/access-policy.md](integration/access-policy.md) | Approve token access to an infra-plane endpoint (`approveAccessToEndPoint`) |
| [integration/secrets-and-vault.md](integration/secrets-and-vault.md) | `VAULT_USE`-selected secret loading: env secrets vs Vault KV-v2 |

## Examples and environment templates

Runnable examples and `.env.example` templates live outside `docs/` under
[expl/](../../expl/):

- [expl/environment/](../../expl/environment/) — bootstrap, HTTP transport,
  Vault secrets/mTLS, and remote-config/report templates.
- [expl/consumer-maven/](../../expl/consumer-maven/) — compilable consumer
  example that boots the L1 layer; verified with
  `mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify`.
- [expl/downstream/](../../expl/downstream/) — L2 wiring expectations and a
  Maven dependency snippet.
- [expl/vault/](../../expl/vault/) — Vault secret shape and loader contract.
- [expl/remote-config/](../../expl/remote-config/),
  [expl/remote-report/](../../expl/remote-report/),
  [expl/access-policy/](../../expl/access-policy/) — SDK-domain usage notes.
- Operator index for all of the above: [expl/README.md](../../expl/README.md).

## Related areas

- Frozen 2.0.0 seeds: [docs/2.0.0/getting-started.md](../2.0.0/getting-started.md),
  [docs/2.0.0/usage/](../2.0.0/usage/),
  [docs/2.0.0/integration/README.md](../2.0.0/integration/README.md).
- Variable reference: [reference/](../reference/).
- API surface: [api/](../api/).
- Operations: [operations/](../operations/) — terminal commands and known
  issues.

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
