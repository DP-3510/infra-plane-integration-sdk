# HttpClientsFallbackHandler

**Source:** `io.github.dp3510.infra_plane_integration_sdk.tools.network` — `HttpClientsFallbackHandler`
**Audience:** consumers calling the SDK HTTP path programmatically

## Purpose

Executes an HTTP operation through the best available core HTTP client,
falling back across candidates on failure and pinning the last successful
client for subsequent calls. Used by `InfraPlaneAdapter` for every
infra-plane API request and by `InfrastructureSecretsLoader` for the Vault
secret fetch.

## Contract

```java
public class HttpClientsFallbackHandler {
    public interface ClientOperationInt<T> {
        ProcessingResult<T> execute(HttpClient client);
    }

    public boolean existClients();
    public <T> ProcessingResult<T> executeWithFallback(ClientOperationInt<T> operation);
}
```

## Fallback policy (core parity)

Candidate order is **custom → default → trust-all**, honoring the three
`*_FALLBACK_ENABLED` flags on core's `ClientsModule` — resolved only when
`ModuleManager.getClientsModule()` is non-null **and**
`clientsModule.ARE_SET` is `true`. Otherwise the secure defaults apply:

| Flag | Secure default | Effect when `false` |
|------|----------------|---------------------|
| `CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED` | `true` | skips `ModuleManager.getCustomHttpClient()` |
| `DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED` | `true` | skips `ModuleManager.getDefaultHttpClient()` |
| `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` | `false` | skips `ModuleManager.getTrustEveryOneHttpClient()` — the insecure trust-all client is **opt-in only** |

This mirrors core's `NetworkSecretsLoaderModule` flag resolution verbatim.
Duplicate client instances are deduplicated, and the pinned `workingClient`
fast path is tried first on every call.

The trust-all candidate is additionally gated by core's build-time double
opt-in: `ModuleManager.getTrustEveryOneHttpClient()` returns a client only
when core's `TrustEveryOneHttpClientBuilder` accepted the build, which it
refuses unless **both** `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=true` and
`TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true` are set (enforced in every
environment — core has no production indicator). The handler does not
consult `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` at the use site; without the
two build-time flags the trust-all client simply does not exist, so
`TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true` alone cannot make it
reachable. Effective chain: OVERRIDE + BUILD (client exists) →
FALLBACK_ENABLED (handler may select it).

## Behavior notes

- `existClients()` reports whether any client object exists — it does **not**
  account for flag-disabled candidates; if every existing client is disabled
  by flags, `executeWithFallback` ends at `"Request failed through every
  available HTTP client."` (or the `clientCount == 0` error).
- When the trust-all client actually serves a request, a `LogStatus.SECURITY`
  notice is emitted — now reachable only after explicit opt-in.
- A pinned client that fails is cleared (`workingClient = null`) and the
  fallback scan skips it for that call.
- Per-candidate exceptions are captured into `EXCEPTION` results and the next
  candidate is tried; the last failure result is returned when all candidates
  fail.

## `ClientsModule` precondition

The flags live on core's `ClientsModule`, registered during core bootstrap.
**Programmatic use outside a full core bootstrap** (`new L1AppStarter(...)`
never ran, or `ModuleManager.resetForTests()` cleared the registry) sees
`getClientsModule() == null` → secure defaults apply. Separately, the 2-arg
`NetworkRequestSenderModule.trySend(request, bodyHandler)` overload that
`InfraPlaneAdapter` uses hard-requires a registered `ClientsModule` and
returns an error when it is null — so programmatic `InfraPlaneAdapter` /
`InfrastructureSecretsLoader` HTTP use requires the core bootstrap to have
registered `CLIENTS_MODULE`. See [InfraPlaneAdapter.md](InfraPlaneAdapter.md).

## Related

- [InfraPlaneAdapter.md](InfraPlaneAdapter.md)
- [SecretLoaders.md](SecretLoaders.md)
- Core contract: `ClientsModule` flags are parsed by core's
  `ClientsModuleBuilder` from `CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED`,
  `DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED`,
  `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` (core-owned env vars — see
  [../../reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md](../../reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md));
  the trust-all client itself is gated by core's build-time
  `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` + `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`
  double opt-in

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
