# Access policy

Approve a token's access to an infra-plane endpoint through
`InfraPlaneAdapter.approveAccessToEndPoint(...)`. Unlike the remote-document
features there is **no dedicated `HAS_*` flag** — the operation is available
once the shared adapter preconditions hold.

The verified operator-facing example is
[expl/access-policy/README.md](../../../expl/access-policy/README.md).

## Environment variables

Access-policy calls need a connected application, not a remote document. The
relevant variables match the reference pages under
[reference/configuration/variables/](../../reference/configuration/variables/):

| Variable | Reference page | Effect |
|----------|----------------|--------|
| `IS_CONNECTED_TO_INFRASTRUCTURE` | [infrastructure/IS_CONNECTED_TO_INFRASTRUCTURE.md](../../reference/configuration/variables/infrastructure/IS_CONNECTED_TO_INFRASTRUCTURE.md) | Must be `true`; every adapter call rejects otherwise. |
| `INFRASTRUCTURE_SERVER_PROTOCOL` / `INFRASTRUCTURE_SERVER_HOST` / `INFRASTRUCTURE_SERVER_PORT` | [infrastructure/](../../reference/configuration/variables/infrastructure/) | Build `INFRASTRUCTURE_SERVER_ADDR` (`protocol://host:port`) that prefixes the endpoint. |
| `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` | [secrets/](../../reference/configuration/variables/secrets/) | Must be present in the core secret manager; `APP_ACCESS_TOKEN` is checked for presence by `checkBeforeProcessing` even though the built request does not send it as a header. |
| `MAIN_MODULE_APP_NAME` | core-owned — see [reference/configuration/variables/core/](../../reference/configuration/variables/core/) | Sent as the `Request-Maker-Id` header on every request. |

`HAS_REMOTE_CONFIG` and `HAS_REMOTE_SERVICE_REPORT` are unrelated — keep them
`false` with `*_NAME` placeholders such as `not-set` when the remote-document
features are not used.

Copy and adapt
[expl/environment/sdk-bootstrap.env.example](../../../expl/environment/sdk-bootstrap.env.example),
which already sets `IS_CONNECTED_TO_INFRASTRUCTURE=true`, the
`INFRASTRUCTURE_SERVER_*` triple, and the `APP_*` placeholders. The Vault
variants `vault-secrets.env.example` and `vault-mtls.env.example` work equally
well when secrets come from Vault.

## Adapter call

`InfraPlaneAdapter.approveAccessToEndPoint(String tokenId, String tokenOwner,
String endPoint)`:

- Builds `GET /infra-plane/tokens/approve-access-to-end-point?endPoint=<url-encoded endpoint>`
  (constants in `EndPointModule`, builder `AdditionlRequestsBuilder`).
- Sends custom headers `Token-Owner: <tokenOwner>` and `Id: <tokenId>` in
  addition to the standard `Request-Maker-Id` and `Auth-Clear-Key` headers.
- Parses the boolean response body through `ResponseHandler` and returns
  `ProcessingResult<Boolean>`: `true` means access was approved; a failed
  result carries `LogStatus.SECURITY` diagnostics naming the endpoint, token
  id, and token owner.

## Usage

```java
import io.github.dp3510.core.core.ModuleManager;
import io.github.dp3510.core.tools.debugging.ProcessingResult;
import io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.InfraPlaneAdapter;

InfraPlaneAdapter adapter =
    (InfraPlaneAdapter) ModuleManager.getAdditionalModules("infra-plane-adapter");

ProcessingResult<Boolean> approvalResult = adapter.approveAccessToEndPoint(
    tokenId,      // clear token id owned by the caller
    tokenOwner,   // service name that owns the token
    endPoint      // infra-plane endpoint path to grant access to
);
if (!approvalResult.getSuccess())
    return ProcessingResult.error(approvalResult.getLogStatus(), approvalResult.getMessage());

boolean approved = approvalResult.getData();
```

## Related

- [integration/README.md](README.md) — shared preconditions and error model.
- [remote-config.md](remote-config.md) / [remote-report.md](remote-report.md)
  — the gated remote-document features.
- [secrets-and-vault.md](secrets-and-vault.md) — how `APP_*` credentials are
  loaded.
- [api/components/InfraPlaneAdapter.md](../../api/components/InfraPlaneAdapter.md)
  — full adapter contract including the `LogStatus.SECURITY` semantics.

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
