# Review — step ca-04 (tests stage), round 1

- Step id: `ca-04` — Mirror test tree to package layout
- Stage: tests
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED**

## Evidence inspected (all produced independently by reviewer)

- `git status --short` (repo root `/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk`, branch `dev`): under `src/test` exactly 13 `RM` renames (`L1ModuleBuilderControllerTest`→`builders/`, `InfrastructureModuleBuilderTest`→`builders/env/modules/`, `L1DataLoadControllerTest`→`loaders/`, `InfrastructureSecretsEnvLoaderTest`+`VaultSecretsEnvLoaderTest`→`loaders/env/secrets/`, `InfrastructureSecretsLoaderTest`→`loaders/remote/secrets/`, `L1AppStarterTest`→`main/`, `L1CommandSetterTest`→`setters/`, `DocumentsRecoverTest`→`tools/adapters/infra_plane/recovery/`, `RequestBodyValidatorTest`+`RequestsBuilderContractTest`→`tools/adapters/infra_plane/request_builders/`, `HttpClientsFallbackHandlerTest`→`tools/network/`, `ResponseHandlerTest`→`tools/response_handlers/`) plus `M FailingPutSecretStore.java`. Remaining dirty files are sibling-step owned (`ci.yml`, `pom.xml`, ca-03 `src/main` renames) — disjoint.
- `git diff -M` on `src/test` (full read): every moved file changes only (a) the `package` declaration to the mirrored package and (b) import lines — same-package imports of the class under test dropped, `import ...FailingPutSecretStore;` added to the three loader tests (`InfrastructureSecretsEnvLoaderTest`, `VaultSecretsEnvLoaderTest`, `InfrastructureSecretsLoaderTest`). Spot-checked `DocumentsRecoverTest`, `RequestsBuilderContractTest`, `HttpClientsFallbackHandlerTest`, `L1AppStarterTest`, `L1CommandSetterTest`, `L1DataLoadControllerTest` — zero logic edits, zero test-method changes.
- `FailingPutSecretStore.java` (test root, `FailingPutSecretStore.java:12,16`): `public class FailingPutSecretStore implements LxSecretStoreInt` and `public FailingPutSecretStore(LxSecretStoreInt delegate)`; `getDelegate()` remains package-private — exactly per §4.2 spec.
- Reviewer ran `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` → **BUILD SUCCESS**, exit 0, total 4.438 s (finished 2026-12-17T22:05:04+01:00); surefire **Tests run: 78, Failures: 0, Errors: 0, Skipped: 0**; jacoco 27 classes.
- `find infra-plane-integration-sdk/src/test -name '*.java' | wc -l` → **14**; 13 `*Test` classes + `FailingPutSecretStore` helper.
- `grep -rn "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src` → no matches (exit 1). Covers `src/main` + `src/test` per the rescoped gate.
- Mapping vs `sections/core-adoption.md` §4.2 table: all 13 destinations match exactly (verified against actual `find` output and against ca-03's main-package locations).
- `git status --short -- docs expl` → empty: docs/expl untouched by this step.
- Handoff spot-checks (files actually contain old FQNs): `docs/api/README.md:29-34` (4 hits), `docs/testing/guarantees-registry.md:50-63` (9 hits incl. `tools.clients.HttpClientsFallbackHandler` + `tools.infra_plane.*`), `expl/consumer-maven/src/main/java/consumer_example/Main.java:13` (`tools.infra_plane.main.InfraPlaneAdapter`), `STYLE_GUIDE.md` (1 hit). Repo-wide count of non-frozen old-FQN files: 16 docs-side (incl. STYLE_GUIDE) + 7 expl files — matching the STATUS.md enumeration.
- Verify-only claims: `docs/MIGRATION_MAP.md`, `RELEASING.md`, `docs/development/**` → zero old-FQN hits (grep exit 1).

## Findings

None blocking.

### Non-blocking observations

1. **STATUS.md handoff count typo**: the `rp-expl-fqn` line reads "6 files / 6 hits" but the enumerated file list (and actual grep) shows **7 files / 7 hits** — `Main.java`, `L1ConsumerBootstrapTest.java`, `downstream/integration-expectations.md`, `downstream/l2-service-wiring.example.java`, `access-policy/README.md`, `remote-config/README.md`, `remote-report/README.md`. The file enumeration itself is complete and correct; only the count label is off. Cosmetic — recommend correcting at the next STATUS touch, no re-review needed.
2. `expl/downstream/l2-service-wiring.example.java` correctly appears in the handoff list even though it is a `.java` file under `expl/` (not covered by the `src`-scoped grep gate) — good catch by the implementer.

## Acceptance criteria check (ca-04 step schema)

| Criterion | Result |
|---|---|
| `mvn ... test` exits 0, all green, none lost (13 `*Test` classes) | PASS — 78 tests green, 13 `*Test` classes in mirrored dirs |
| `FailingPutSecretStore` `public class` + `public` ctor | PASS — `:12,:16`; `getDelegate()` package-private allowed |
| `find src/test -name '*.java' \| wc -l` = 14 | PASS — 14 |
| `grep -rn "tools\.clients\|tools\.infra_plane" .../src` empty | PASS — exit 1 |
| docs/expl hits enumerated as handoffs, not edited | PASS — enumeration complete (one count typo, see obs. 1); `git status` shows no docs/expl changes |

## Second review pass

Not required. Step is approved as implemented.
