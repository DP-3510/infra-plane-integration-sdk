# Platform support — `2.0.0-beta-01-SNAPSHOT`

The SDK is a Java 21 library embedded in a consumer application; it is not a
standalone application server and provides no operating-system distribution of
its own. Runtime platform behaviour (terminal, file logging, OOM handling) is
inherited from the `io.github.dp-3510:core` dependency and is documented in the
core repository's `docs/operations/platform-support.md`; this page describes
what the SDK itself verifies and what it adds on top.

## Verification matrix

| Platform | Current status | Notes |
| --- | --- | --- |
| Linux, `ubuntu-latest`, Temurin Java 21 | Verified in repository CI | The SDK CI workflow compiles and tests the library on Ubuntu with Java 21. |
| macOS and other Unix-like systems | Unverified; not claimed as supported | They may provide compatible `sh`/`stty`/`/dev/tty` facilities for core's enhanced terminal, but this repository does not CI-verify them. |
| Windows | Not claimed for platform-sensitive features | Basic library use may work when the enhanced terminal is not started, but Windows is not CI-verified and core's enhanced terminal raw mode is Unix-specific. |
| Linux container | Same constraints as the host/runtime environment | Docker does not remove TTY, shell, filename, or filesystem requirements; see the consumer-template expectations under `expl/docker/`. |

"Verified" here means the repository's current automated build/test evidence.
It is not a claim that every Linux distribution, terminal emulator, shell,
filesystem, container runtime, or security policy was tested.

## Java and dependency platform

- SDK classes are compiled for Java 21 (`maven.compiler.release=21`).
- The Maven enforcer requires Java `[21,22)` and Maven `[3.8,)` when building
  the SDK itself (`infra-plane-integration-sdk/pom.xml`).
- The SDK is consumed as a classpath library; it provides no
  `module-info.java`.
- Public API signatures expose Jackson 3 types
  (`tools.jackson.databind.JsonNode`, `ObjectMapper`) — consumers must be on
  the Jackson 3 line (see [known-issues.md](known-issues.md)).
- The SDK depends on `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT`, which is
  currently an unpublished SNAPSHOT: consumers must install core locally
  (`mvn -B -ntp -f core/core/pom.xml clean install -DskipTests` in the core
  repository) or wait for a published release.

## Interactive terminal behavior (inherited from core)

The SDK registers its commands on core's terminal and inherits its platform
constraints unchanged:

- the enhanced terminal uses `sh -c "stty ... < /dev/tty"` raw-mode operations —
  a Unix-specific implementation with no Windows raw-mode support;
- when no interactive console is attached or raw-mode setup fails, core falls
  back to simple `System.in` mode: no input redraw isolation, possible visual
  interleaving of output and the prompt;
- `$ ld-infr-sec` is an input-consuming command whose long-running network work
  must respond to cooperative interruption (`$ interrupt`).

See the core repository's `docs/operations/terminal.md` and
`docs/operations/platform-support.md` for the authoritative terminal contract.

## File logging (core-owned)

The SDK adds no file-logging configuration or surface; when the consuming
application enables core file logging, the platform contract (run-folder
naming, `current-run` probing, archive renames, `ALL_IN_ONE`/`PER_TYPE`/`MIXED`
modes, async-sink tail loss on hard kill) is core's. See
[known-issues.md](known-issues.md) for the tail-loss caveat and the core
`docs/core/logging/FileLogging.md` page for the authoritative layout.

## Docker and TTY expectations

Container usage does not change core's Unix-specific terminal implementation.
The SDK ships no container image; consumers should point at the shared
`java-21` template in the `docker-images` repository — see
[expl/docker/java-21-template-expectations.md](../../expl/docker/java-21-template-expectations.md).
`tty: true`/`stdin_open: true`-style settings matter only for interactive
terminal sessions inside attached containers.

## Infra-plane and Vault connectivity

The SDK's runtime platform requirements beyond the JVM are network reachability
to the configured infra-plane server and, when Vault is enabled, to the Vault
server:

- `INFRASTRUCTURE_SERVER_PROTOCOL` selects `http` or `https`; TLS validation
  uses the JVM truststore unless the opt-in trust-all HTTP client is enabled
  (off by default — see
  [known-issues.md](known-issues.md)).
- Vault modes (`VAULT_USE`, `NTW_VAULT_*`, `INFR_VAULT_*`) add HTTPS calls with
  optional mutual TLS (`KEY_STORE_*`/`TRUST_STORE_*`/`mTLS_ENABLED`); the
  process user needs read access to the configured stores.
- Outbound HTTP timeouts and retry behaviour are core-owned
  (`HTTP_REQUESTS_RETRY_*`, `HTTP_RESPONSE_*_MAX_BODY_BYTES`); see the
  [configuration variable reference](../reference/configuration/variables/)
  for the SDK-surfaced core knobs.

## Out-of-memory behavior (inherited)

Core's minimal OOM cut — detection flag, one bounded emergency report,
observability shed — applies unchanged; it is a cut, not a survival guarantee.
See [known-issues.md](known-issues.md) and the core platform-support page for
the `-XX:+ExitOnOutOfMemoryError` / `-XX:+HeapDumpOnOutOfMemoryError`
recommendations.

## No parity claim

This documentation does not add Windows or macOS CI and does not redesign
terminal, filesystem, or network semantics. Future platform support must be
verified and documented separately — in this repository for SDK-owned surface
and in `DP-3510/core` for inherited runtime behaviour.

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-18
