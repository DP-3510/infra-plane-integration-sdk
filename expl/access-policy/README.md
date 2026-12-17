# Infra-plane access policy example

This directory documents the SDK-domain access-policy operation: approving a token's access to an
infra-plane endpoint through
`io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane.InfraPlaneAdapter`.

Core deliberately omits this example — token/endpoint access approval is an SDK concept built on
top of core's bootstrap, not a core feature.

## Trigger environment variables

There is no dedicated `HAS_*` flag for access-policy calls — the operation is always available once
the adapter preconditions hold. The relevant variables are the shared connection and secret ones
(parsed by `InfrastructureModuleBuilder` and the secrets loaders, stored on `InfrastructureModule`
under additional module key `"infrastructure-module"`):

| Variable | Effect |
|----------|--------|
| `IS_CONNECTED_TO_INFRASTRUCTURE` | Must be `true`; every adapter call rejects with `IS_CONNECTED_TO_INFRASTRUCTURE is false` otherwise. |
| `INFRASTRUCTURE_SERVER_PROTOCOL` / `INFRASTRUCTURE_SERVER_HOST` / `INFRASTRUCTURE_SERVER_PORT` | Build `INFRASTRUCTURE_SERVER_ADDR` (`protocol://host:port`) that prefixes the endpoint. |
| `APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` | Must be present in the core secret manager (`ModuleManager.getSecretManager()`), loaded from env by `InfrastructureSecretsEnvLoader` or from Vault by `InfrastructureSecretsLoader`. `APP_ACCESS_TOKEN` is checked for presence by the adapter even though the built request does not send it as a header. |

`MAIN_MODULE_APP_NAME` matters too: it is sent as the `Request-Maker-Id` header on every request.

Programmatic adapter use outside a full core bootstrap requires a registered `ClientsModule`
(see `expl/downstream/integration-expectations.md`).

## Verified adapter behavior

`InfraPlaneAdapter.approveAccessToEndPoint(String tokenId, String tokenOwner, String endPoint)`:

- Builds a `GET` request to
  `/infra-plane/tokens/approve-access-to-end-point?endPoint=<url-encoded endpoint>` (constants in
  `EndPointModule`, builder `AdditionlRequestsBuilder`).
- Sends custom headers `Token-Owner: <tokenOwner>` and `Id: <tokenId>` in addition to the standard
  `Request-Maker-Id` and `Auth-Clear-Key` headers.
- Parses the boolean response body through `ResponseHandler` and returns
  `ProcessingResult<Boolean>`: `true` means access was approved; a failed result carries
  `LogStatus.SECURITY` diagnostics naming the endpoint, token id, and token owner.

Before any call, `checkBeforeProcessing` requires an available HTTP client (via
`HttpClientsFallbackHandler`), a non-null `responseHandler`, `mainModule`,
`infrastructureModule` with `IS_CONNECTED_TO_INFRASTRUCTURE=true`, and both infrastructure secrets
present in the secret manager.

## Environment template

Access-policy calls need a connected application, not a remote document — copy and adapt
[`expl/environment/sdk-bootstrap.env.example`](../environment/sdk-bootstrap.env.example), which
already sets `IS_CONNECTED_TO_INFRASTRUCTURE=true`, the `INFRASTRUCTURE_SERVER_*` triple, and the
`APP_AUTH_CLEAR_KEY` / `APP_ACCESS_TOKEN` placeholders with `HAS_REMOTE_CONFIG=false` and
`HAS_REMOTE_SERVICE_REPORT=false`.

The Vault variants [`expl/environment/vault-secrets.env.example`](../environment/vault-secrets.env.example)
and [`expl/environment/vault-mtls.env.example`](../environment/vault-mtls.env.example) work equally
well when secrets come from Vault instead of env.

## Usage sketch

```java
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
