# Integration guide

Task-oriented pages for the SDK-domain infra-plane features: the owned remote
configuration document, the owned remote service report, token access-policy
approval, and secrets/Vault loading. These are SDK concepts built on top of
core's bootstrap — core deliberately omits them.

Every page assumes the L1 layer is already booted (`L1AppStarter` succeeded)
and documents the verified `InfraPlaneAdapter` calls, the trigger environment
variables, and the runnable `expl/` examples.

## Pages

| Page | Feature | Trigger variables |
|------|---------|-------------------|
| [remote-config.md](remote-config.md) | Fetch the application's owned remote configuration document | `HAS_REMOTE_CONFIG`, `REMOTE_CONFIG_NAME` (+ `REMOTE_CONFIG_AUTO_LOAD` hint) |
| [remote-report.md](remote-report.md) | Fetch and replace the application's owned remote service report | `HAS_REMOTE_SERVICE_REPORT`, `REMOTE_SERVICE_REPORT_NAME` |
| [access-policy.md](access-policy.md) | Approve a token's access to an infra-plane endpoint | none — always available once preconditions hold |
| [secrets-and-vault.md](secrets-and-vault.md) | Load `APP_*` credentials from env or Vault | `VAULT_USE` (core-owned) + `INFR_VAULT_*` |

## Shared preconditions

Every public `InfraPlaneAdapter` method runs `checkBeforeProcessing` first
and fails with `ProcessingResult.error` when any precondition is missing:

1. At least one core HTTP client is available (`ModuleManager.getCustomHttpClient()`,
   `getDefaultHttpClient()`, or `getTrustEveryOneHttpClient()`). The build
   flags are core-owned; the trust-all client is insecure and opt-in only —
   see [reference/configuration/variables/core/](../../reference/configuration/variables/core/).
2. `mainModule`, `infrastructureModule`, and `secretManager` are non-null.
3. `infrastructureModule.IS_CONNECTED_TO_INFRASTRUCTURE` is `true` —
   [variables/infrastructure/IS_CONNECTED_TO_INFRASTRUCTURE.md](../../reference/configuration/variables/infrastructure/IS_CONNECTED_TO_INFRASTRUCTURE.md).
4. `APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN` exist in the secret manager —
   [variables/secrets/](../../reference/configuration/variables/secrets/).

Programmatic adapter use outside a full core bootstrap additionally requires
a registered `ClientsModule` (the 2-arg `trySend` errors when it is null) —
see [expl/downstream/integration-expectations.md](../../../expl/downstream/integration-expectations.md).

## Adapter lookup

```java
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.InfraPlaneAdapter;

InfraPlaneAdapter adapter =
    (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");
```

The adapter, the `"infrastructure-module"` configuration snapshot, and the
`"infra-plane-response-parser"` `ResponseHandler` are registered during L1
bootstrap; see [getting-started.md](../getting-started.md) and
[api/components/InfraPlaneAdapter.md](../../api/components/InfraPlaneAdapter.md).

## Error handling

Adapter methods return `ProcessingResult` (`tools.jackson.databind.JsonNode`
or `Boolean` payloads). A failed result means the operation did not complete —
do not treat a missing document as an empty successful one, and propagate or
handle the `LogStatus` (`INFO`, `WARNING`, `ERROR`, `SECURITY`, `EXCEPTION`)
explicitly. Access-policy denials surface as `LogStatus.SECURITY`.

## Runnable examples

| expl/ artifact | Covers |
|----------------|--------|
| [expl/remote-config/README.md](../../../expl/remote-config/README.md) | `fetchOwnedConfigById()` endpoint, headers, env vars |
| [expl/remote-report/README.md](../../../expl/remote-report/README.md) | `fetchOwnedReportById()` / `replaceOwnedReportContentById()` |
| [expl/access-policy/README.md](../../../expl/access-policy/README.md) | `approveAccessToEndPoint(...)` |
| [expl/environment/remote-config-report.env.example](../../../expl/environment/remote-config-report.env.example) | Full remote-entity env template |
| [expl/environment/sdk-bootstrap.env.example](../../../expl/environment/sdk-bootstrap.env.example) | Connected-app template for access-policy calls |
| [expl/vault/](../../../expl/vault/) | Vault secret shape and loader contract |

## Related

- [configuration.md](../configuration.md) — environment-variable overview.
- [reference/configuration/variables/](../../reference/configuration/variables/)
  — per-variable reference pages.
- [operations/terminal.md](../../operations/terminal.md) — `$ infra-stats`
  shows the `HAS_REMOTE_*` flags; `$ ld-infr-sec` reloads secrets.
- Frozen 2.0.0 seed: [docs/2.0.0/integration/README.md](../../2.0.0/integration/README.md)
  and [docs/2.0.0/usage/](../../2.0.0/usage/).

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
