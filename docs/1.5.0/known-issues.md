# Known issues and surprising behaviour

Current SDK line: `1.5.1-beta-01-SNAPSHOT`. Each entry states the observable behaviour and the
workaround; the `1.4.5` notes below are explicitly historical fixed-in release context.

---

### Jackson 3 is a downstream API break

Since `1.5.1-beta-01-SNAPSHOT` the SDK uses Jackson 3 (`tools.jackson.core:jackson-databind`,
managed by the Spring Boot `4.2.0` BOM). `JsonNode` and `ObjectMapper` in SDK public signatures —
`InfraPlaneAdapter`, the request builders, `RequestBodyValidator`, `DocumentsRecover` and
`ResponseHandler` — are `tools.jackson.databind.*` types. Consumers must migrate their own
`com.fasterxml.jackson` usage; there is no dual-Jackson bridge. Note that Jackson 3
`JsonNode.values()` returns a `Collection`, not an `Iterator` — use `.values().iterator()` where
an iterator is required.

---

### Live infra-plane verification is out of scope

SDK tests prove response parsing, request-body validation and document recovery against fixtures;
a live infra-plane round-trip is not covered by the test suite. Verify integrations against a real
infra-plane instance before relying on them in production.

---

### `DocumentsRecover` is marked `// TO FINISH`

The class comment says `// TO FINISH` — id extraction works (objects via `_id`, arrays via
value nodes) but no recovery logic beyond `extractIdsFromBodyRequest(...)` exists yet.

---

## Fixed in 1.4.5

The following issues existed in `1.4.0` and were fixed in `1.4.5`:

- **`HAS_REMOTE_SERVICE_REPORT` mirrored `HAS_REMOTE_CONFIG`** — `InfrastructureConfigurationsBuilder`
  passed `hasRemoteConfigResult.getData()` into the `HAS_REMOTE_SERVICE_REPORT` constructor
  parameter. The correct parse result is now used.
- **`AdditionlRequestsBuilder` and `OwnedEntitesRequestsBuilder` ignored their constructor
  arguments** — both builders now honour the passed `MainConfigurations`,
  `InfrastructureConfigurations` and `SecretManager` instead of re-reading them from
  `ModuleManager`.
- **`L1DataLoadController.loadEnvSecrets()` ran the remote loader** — it now invokes
  `InfrastructureSecretsEnvLoader`, so with Vault disabled `APP_AUTH_CLEAR_KEY` and
  `APP_ACCESS_TOKEN` load from the environment during bootstrap.
- **`replaceManyById` sent POST instead of PUT** — the server's universal replace-many endpoint
  is `@PutMapping`; the builder now uses PUT, so the call no longer fails with 405.
- **`approveAccessToEndPoint` sent swapped token headers** — `Token-Owner` now carries the token
  owner and `Id` the clear token id, matching the server contract.
- **The secure default HTTP client was skipped** — `InfraPlaneAdapter` and
  `InfrastructureSecretsLoader` now fall back custom -> default -> trust-all, so properly
  validating TLS is used before the insecure client.
