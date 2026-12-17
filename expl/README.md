# infra-plane-integration-sdk examples

Runnable examples and environment templates for consumers of
`io.github.dp-3510:infra-plane-integration-sdk`. The SDK is a Java 21 library JAR, not a
standalone application: an L2 service owns its entry point and calls the SDK's L1 layer.

Use this README as the operator index for the directory. It explains every example artifact and
the safe way to copy it. This README itself is only a guide: do not copy it as an environment
file, Maven file, Java source file, Vault payload, or deployment configuration.

## Safety and secret hygiene

1. Every committed example value is a placeholder, reserved example name, or safe documented
   default. No real secret is intentionally stored in this directory.
2. Never commit real Vault tokens, clear keys, access tokens, keystore passwords, private keys,
   certificates containing private material, operator hosts, operator-local paths, or
   operator-created `.env`/`*.env` files.
3. Copy an `*.env.example` file before editing it. Edit only the operator-created copy. The copy
   is local deployment configuration and must remain outside publication content.
4. The SDK does not automatically load `.env` files. A consuming application, test, process
   manager, container runtime, or deployment template must provide the values as process
   environment variables or inject them through `io.github.dp3510.core.tools.EnvironmentModule`.
5. `*.example.invalid` hosts are reserved example names, not real servers. `REPLACE_ME` and
   angle-bracket values are placeholders, not usable credentials or paths.
6. The trust-all HTTP client is insecure and opt-in only. Prefer a correct truststore or a
   protected secret deployment mechanism; do not use the trust-all fallback in production.
7. The current artifacts are development snapshots. Until an approved release exists, build and
   install core and the SDK locally before building a consumer; see
   [downstream/integration-expectations.md](downstream/integration-expectations.md).

## Canonical layout

```text
expl/
├── README.md
├── consumer-maven/
│   ├── pom.xml
│   └── src/
│       ├── main/java/consumer_example/Main.java
│       └── test/java/consumer_example/L1ConsumerBootstrapTest.java
├── environment/
│   ├── infrastructure-http.env.example
│   ├── remote-config-report.env.example
│   ├── sdk-bootstrap.env.example
│   ├── vault-mtls.env.example
│   └── vault-secrets.env.example
├── downstream/
│   ├── integration-expectations.md
│   ├── l2-service-wiring.example.java
│   └── maven-dependency.example.xml
├── vault/
│   ├── network-secret.example.json
│   └── vault-expectations.md
├── docker/
│   └── java-21-template-expectations.md
├── remote-config/
│   └── README.md
├── remote-report/
│   └── README.md
└── access-policy/
    └── README.md
```

`expl/consumer-maven` is the only canonical compilable consumer location. The `environment/`
files are copy-and-adapt `.env.example` templates; the remaining directories are review-verified
documentation examples, not compiled code.

## Compilable consumer: `consumer-maven/`

[consumer-maven/](consumer-maven/) is a minimal Maven project that boots the SDK L1 layer through
`L1AppStarter.processingWithResult()` and verifies the documented additional-module keys
(`infrastructure-module`, `infra-plane-adapter`, `infra-plane-response-parser`) registered in
`ModuleManager`. `Main.java` reads the process environment, so copy one of the
[environment/](environment/) templates and export its variables before running the packaged
application.

The consumer depends on the SNAPSHOT coordinate
`io.github.dp-3510:infra-plane-integration-sdk:2.0.0-beta-01-SNAPSHOT`, which is not published to a
repository. Build and install both snapshots locally first — core from its own checkout, then the
SDK from this repository — and only then verify the example:

```bash
mvn -B -ntp -f core/pom.xml clean install -DskipTests
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean install -DskipTests
mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify
```

There is no root aggregator POM, so CI never builds `expl/consumer-maven`; the local
`clean verify` above is its verification gate.

## Environment templates: `environment/`

The five files in [environment/](environment/) are alternative starting points, not files the SDK
reads by itself. Choose one scenario, or merge several intentionally after checking every variable.
The generic copy shape is:

```bash
cp expl/environment/sdk-bootstrap.env.example <deployment-dir>/sdk-bootstrap.env
```

Replace `<deployment-dir>` with the consuming application's private deployment directory, edit
only the copy, and then supply those variables through the selected runtime mechanism.

- `sdk-bootstrap.env.example` — minimal full SDK boot: the eleven
  `InfrastructureModuleBuilder` variables, the `APP_AUTH_CLEAR_KEY`/`APP_ACCESS_TOKEN`
  environment secrets, and `VAULT_USE=false`.
- `infrastructure-http.env.example` — plain-HTTP variant with
  `INFRASTRUCTURE_SERVER_PROTOCOL=http`; TLS variables are intentionally unset.
- `vault-secrets.env.example` — `VAULT_USE=true` variant where the two `APP_*` credentials come
  from the Vault KV-v2 response instead of the environment.
- `vault-mtls.env.example` — Vault plus mTLS variant combining `VAULT_USE`, `NTW_VAULT_*`
  connection variables, and the core mTLS variables (`SSL_ENABLED`, `mTLS_ENABLED`,
  `KEY_STORE_*`, `TRUST_STORE_*`).
- `remote-config-report.env.example` — variant with `HAS_REMOTE_CONFIG`, `REMOTE_CONFIG_NAME`,
  `REMOTE_CONFIG_AUTO_LOAD`, `HAS_REMOTE_SERVICE_REPORT`, and `REMOTE_SERVICE_REPORT_NAME`
  enabled for the SDK-domain remote features documented under
  [remote-config/](remote-config/), [remote-report/](remote-report/), and
  [access-policy/](access-policy/).

## Downstream integration: `downstream/`

[downstream/integration-expectations.md](downstream/integration-expectations.md) is the concrete
integration contract for L2 consumers: Maven coordinates and local install order, package roots,
the L0 → L1 → L2 layer contract, the registered module keys, the eleven required infrastructure
environment variables, the `VAULT_USE`-selected secret sources, the `InfraPlaneAdapter`
preconditions, and the Jackson 3 alignment. [l2-service-wiring.example.java](downstream/l2-service-wiring.example.java)
is a copy-and-adapt L2 starter showing adapter lookup and representative calls, and
[maven-dependency.example.xml](downstream/maven-dependency.example.xml) is the ready dependency
snippet.

## Vault expectations: `vault/`

[vault/vault-expectations.md](vault/vault-expectations.md) documents the two secret sources
selected by `VAULT_USE` — environment secrets versus the Vault KV-v2 path through
`VaultSecretsEnvLoader` and `InfrastructureSecretsLoader` — including the `/data/data` response
shape. [network-secret.example.json](vault/network-secret.example.json) is a placeholder KV-v2
response containing only example credential names.

## Docker expectations: `docker/`

[docker/java-21-template-expectations.md](docker/java-21-template-expectations.md) is a pointer
document only: the SDK ships no container image, and consuming applications run inside the Java 21
template owned by the `docker-images` repository. The SDK-side environment prerequisites are listed
there; no template is duplicated in this repository.

## SDK-domain feature examples

These three directories document SDK-owned infra-plane features that have no core counterpart.
Each page lists the trigger environment variables, the verified `InfraPlaneAdapter` endpoints and
headers, and the shared `checkBeforeProcessing` preconditions (an available core HTTP client,
`IS_CONNECTED_TO_INFRASTRUCTURE=true`, and both `APP_*` secrets in the secret manager).

- [remote-config/README.md](remote-config/README.md) — owned remote configuration document:
  `fetchOwnedConfigById()` gated by `HAS_REMOTE_CONFIG`/`REMOTE_CONFIG_NAME`. Note that
  `REMOTE_CONFIG_AUTO_LOAD` is a stored hint flag only; the SDK has no auto-loader.
- [remote-report/README.md](remote-report/README.md) — owned remote service report:
  `fetchOwnedReportById()` and `replaceOwnedReportContentById(JsonNode)` gated by
  `HAS_REMOTE_SERVICE_REPORT`/`REMOTE_SERVICE_REPORT_NAME`.
- [access-policy/README.md](access-policy/README.md) — token access approval through
  `approveAccessToEndPoint(...)`; no dedicated `HAS_*` flag exists.
