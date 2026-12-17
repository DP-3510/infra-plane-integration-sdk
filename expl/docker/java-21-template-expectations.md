# Java 21 Docker template expectations

The SDK is a library and ships no container image, no Dockerfile, and no Compose template of its own.
`docker/README.md` in this repository states the same ownership boundary: container images and
deployment environment templates for the DP-3510 ecosystem are maintained in the `docker-images`
repository.

## Where the template lives

Consuming applications — including L2 services built on this SDK — run inside the Java 21 template
owned by the `docker-images` repository. That template targets an `eclipse-temurin:21-jdk` base image
and expects the consuming application to be built as an executable Java 21 JAR; the SDK itself is only
a Maven dependency inside that JAR, never a container entry point.

This repository deliberately does not duplicate the template: a second copy would drift from the
`docker-images` source of truth. If the template shape or env-file layout changes, it changes there.

## What the SDK consumer must still provide

The Docker template supplies runtime plumbing only. The application JAR inside it must still be wired
as described in [../downstream/integration-expectations.md](../downstream/integration-expectations.md):

- the eleven `InfrastructureModuleBuilder` environment variables plus `IS_CONNECTED_TO_INFRASTRUCTURE`
  (see [../environment/sdk-bootstrap.env.example](../environment/sdk-bootstrap.env.example));
- `APP_AUTH_CLEAR_KEY` and `APP_ACCESS_TOKEN`, either as environment variables
  (`VAULT_USE=false`) or through the Vault KV-v2 path documented in
  [../vault/vault-expectations.md](../vault/vault-expectations.md);
- at least one core HTTP client build flag (`BUILD_CUSTOM_HTTP_CLIENT` /
  `BUILD_DEFAULT_HTTP_CLIENT`) so `InfraPlaneAdapter` requests have a transport;
- `MAIN_MODULE_CORE_AUTO_START=true` when the container should run the full L0+L1 bootstrap.

## Operator notes

- Copy-and-adapt workflow, `.env.example` → real `.env` hygiene, external Docker network, TTY/STDIN
  terminal behavior, and TLS mount guidance are documented with the template itself in
  `docker-images`; follow that repository's README and template comments.
- Never commit operator-created `.env`/`*.env` files, real tokens, clear keys, access tokens, private
  keys, or host-specific paths — the same secret-hygiene rules as the rest of `expl/` apply.

## Related files

- [../../docker/README.md](../../docker/README.md) — the repository-level pointer to `docker-images`.
- [../README.md](../README.md) — the `expl/` operator index.
