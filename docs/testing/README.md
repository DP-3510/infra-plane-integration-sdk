# Testing

Contributor-facing pages about how `io.github.dp-3510:infra-plane-integration-sdk`
is tested, verified, and kept honest over time.

## Pages

| Page | Covers |
|------|--------|
| [guarantees-registry.md](guarantees-registry.md) | Engineering Guarantees Registry: every guarantee the SDK makes, the code that enforces it, and the test(s) that prove it. Status enum: `covered` / `partial` / `documented-limitation` — enforced by `tools/docs/check-freshness.py` |

Build, test, and profile commands are documented in
[development/onboarding.md](../development/onboarding.md); the blocking docs gate
is `tools/docs/check-docs.sh`.

## Suite layout

Tests live in a single flat package mirroring the artifact coordinates:

```text
infra-plane-integration-sdk/src/test/java/io/github/dp3510/infra_plane_integration_sdk/
```

The suite currently holds thirteen `*Test` classes plus one shared helper
(`FailingPutSecretStore`) — fourteen files total. Classes are named after the class under test
(`L1AppStarterTest`, `HttpClientsFallbackHandlerTest`,
`RequestsBuilderContractTest`, ...); helpers do not carry the `Test` suffix.

**Mirror-as-suite-grows rule (plan decision D9).** The flat package is
deliberate for this wave: the suite is small enough that one directory is
faster to scan than a mirrored tree. When the suite grows beyond what a flat
listing stays readable — or when `src/main` gains enough surface that
per-package grouping pays off — introduce test subpackages that mirror the
production package layout (`builders/`, `commands/`, `loaders/`, `modules/`,
`setters/`, `tools/`, `main/`) and move the affected classes in the same
change. Do not create empty placeholder packages ahead of need.

## Test tiers

Surefire excludes tests tagged `@Tag("slow")`, `@Tag("concurrency")`, and
`@Tag("integration")` from the default run via the
`test.excluded.groups` property (`slow,concurrency,integration` in
`infra-plane-integration-sdk/pom.xml`). Opt-in Maven profiles re-include each
tier:

| Profile | Runs |
|---------|------|
| `-Pslow-tests` | everything except `concurrency` + `integration` |
| `-Pconcurrency-tests` | everything except `slow` + `integration` |
| `-Pintegration-tests` | everything except `slow` + `concurrency` |
| `-Pall-tests` | the full unfiltered suite |

```bash
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify -Pall-tests
```

No test carries a JUnit tag yet, so the default `verify` run and
`-Pall-tests` currently execute the same set. Tag a test only when it is
genuinely slow, concurrency-sensitive, or needs external infrastructure —
tagging is a contract, not a label.

## Test isolation

Every test class that mutates `ModuleManager` shared state calls
`ModuleManager.resetForTests()` in `@BeforeEach` (and again in `@AfterEach`
where teardown symmetry matters). The reset clears typed modules, keyed
`addAdditionalModule` entries, **and fixed-root registry entries**, then
re-seeds the default modules — it is the supported isolation boundary, not a
snapshot/restore workaround.

**Post-reset fake reinstall convention.** Because the reset also clears
fixed-root entries, every `ModuleManager`-installed fake — progress
controller, HTTP clients, `ClientsModule`, secret-manager replacements, log
sinks — must be (re)installed **after each `resetForTests()` call inside
`@BeforeEach`**. Never install a fake in `@BeforeAll` or a field initializer:
the first reset would silently drop it and the failure would surface as an
unrelated null-module error. `L1AppStarterTest.setUp()` is the reference
pattern (`ModuleManager.resetForTests()` first, then
`setTerminalProgressController(...)`, `setCustomHttpClient(null)` and the
other registry writes).

## Guarantees registry

[guarantees-registry.md](guarantees-registry.md) is the canonical
guarantee → enforcing-code → proving-test map. Its `Status` column is
restricted to `covered`, `partial`, and `documented-limitation`; the
freshness lint (`tools/docs/check-freshness.py`, stage 4 of
`tools/docs/check-docs.sh`) fails the build on any other value in the
guarantee tables. `partial` and `documented-limitation` rows are honest
markers — never silently upgraded; see
[development/maintenance.md](../development/maintenance.md) for the audit
rules.

## Related

- [development/onboarding.md](../development/onboarding.md) — clone → build →
  test → run commands
- [development/maintenance.md](../development/maintenance.md) — docs
  maintenance and guarantees-registry review rules
- [api/README.md](../api/README.md) — the public surface the tests exercise
- [operations/terminal.md](../operations/terminal.md) — command surface under
  test (`$ help`, `$ all-stats`, `$ infra-stats`, `$ ld-infr-sec`)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
