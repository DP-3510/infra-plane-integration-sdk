# Review — step ca-05 (round r1)

- Step id: ca-05
- Stage: implementation
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED**

## Evidence inspected

- `git diff` of `infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/tools/clients/HttpClientsFallbackHandler.java` (+18/−3) and `src/test/java/.../HttpClientsFallbackHandlerTest.java` (+122/−3) — the only two files in the step `touches` domain.
- Core reference (authorized read-only root): `core/core/src/main/java/io/github/dp3510/core/loaders/remote/secrets/NetworkSecretsLoaderModule.java:20-60`, `core/.../modules/ClientsModule.java` (no-arg ctor `ARE_SET=false` at line 75, full ctor `ARE_SET=true` at line 255), `core/.../core/ModuleManager.java:241-244` (`getClientsModule`), `:284-289` (`setClientsModule` public static).
- Core sink API: `core/.../interfaces/logging/LxLogSinkInt.java` (`print(String, boolean)` + default 3-arg overload), `core/.../tools/debugging/LogOutputModule.java:57-86` (`getInstance`/`setSink`/`resetSink`), `ProcessingResult.java:305-310` (events routed through `LogOutputModule.getInstance()`).
- Reviewer-ran commands:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test -Dtest=HttpClientsFallbackHandlerTest` → BUILD SUCCESS, `Tests run: 12, Failures: 0, Errors: 0, Skipped: 0`.
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean test` → BUILD SUCCESS, `Tests run: 77, Failures: 0, Errors: 0, Skipped: 0` (72 prior + 5 new), JaCoCo analyzed 27 classes.
  - `git diff --check -- infra-plane-integration-sdk/src` → clean.

## Acceptance verification

1. **Flag-gated candidate selection (`ARE_SET`-guarded)** — Production diff resolves `ModuleManager.getClientsModule()` once, defaults `custom=true, default=true, trustEveryOne=false`, and overrides only when `clientsModule != null && clientsModule.ARE_SET` (`HttpClientsFallbackHandler.java:55-67`). This is verbatim core policy from `NetworkSecretsLoaderModule.java:26-41`; all three candidate blocks are gated (`:73,79,85`). The pinned-`workingClient` fast path (`:33-49`) and `failedPinnedClient` skip (`:97-98`) are unchanged. D1 adopted per approved PLAN.md — correct outcome.
2. **Three trust-all-dependent tests preserved** — `fallsBackThroughClientsUntilOneSucceeds`, `reusesEstablishedClientWithoutReprobing`, `pinnedClientFailureClearsPinAndFallsBack` each gained only `installClientsModule(true, true, true)`; the diff contains zero assertion-line changes in those tests. Assertion weakening would have shown in the diff — none present.
3. **Test seam verified** — `ModuleManager.setClientsModule` is `public static` (`ModuleManager.java:284`); the 14-arg `ClientsModule` ctor delegates to the 21-arg ctor which sets `ARE_SET = true` (`ClientsModule.java:255`); the no-arg ctor sets `ARE_SET = false` (`:75`). `installClientsModule` passes exactly the 14 parameters in declared order (9 client-config + `HTTP_REQUESTS_TIME_OUT_MS`=30000 + `HTTP_RESPONSE_MAX_BODY_BYTES` + 3 flags). `new ClientsModule()` in `appliesSecureDefaultsForNonConfiguredClientsModule` correctly exercises the `ARE_SET=false` path.
4. **New coverage matches acceptance** — 5 new tests cover: null-module secure defaults (`skipsTrustEveryOneClientByDefault`), trust-all enabled + SECURITY notice asserted via `capturedLog` containing `TRUST_EVERY_ONE_HTTP_CLIENT` (`usesTrustEveryOneClientOnlyWhenEnabled`), custom-flag gating (`skipsDisabledCustomClient`), default-flag gating (`skipsDisabledDefaultClient`), non-`ARE_SET` module defaults (`appliesSecureDefaultsForNonConfiguredClientsModule`).
5. **Cleanup safety** — `@BeforeEach`/`@AfterEach` now call `ModuleManager.resetForTests()` (ca-04 machinery), which clears typed module entries including `ClientsModule`; the old manual `setX(null)` teardown is fully replaced. The `LogOutputModule` sink is installed per-test and `resetSink()` restores `ConsoleLogSinkModule` in `@AfterEach`. `capturedLog` is a per-instance `StringBuilder` (JUnit creates a fresh test instance per test), so no cross-test leakage.
6. **Diff scope** — Only the two declared `touches` files changed for this step; `git diff --numstat` confirms +18/−3 main, +122/−3 test. Other `M` entries in `git status` belong to approved prior steps (ca-02/03/04 etc.), not ca-05.

## Findings

None blocking.

## Non-blocking observations

- `existClients()` (`HttpClientsFallbackHandler.java:20-24`) still reports clients present regardless of fallback flags — preexisting behavior outside this step's `touches`/acceptance; flag-gating it would be a separate concern.
- SDK dedup uses identity comparisons (`!= customHttpClient`) where core uses `isClientQueued`; functionally equivalent for `HttpClient` instances and preserves preexisting SDK behavior — consistent with keeping the SDK's own approach per D1.
- Import ordering nit: `LxLogSinkInt`/`ClientsModule`/`LogOutputModule` were inserted into the `// core` import block slightly out of alphabetical order (`Modules`/`tools` ordering). Matches surrounding loose ordering; harmless.

## Verification evidence produced by this reviewer

- Focused test run: 12/0/0/0 green.
- Full `clean test`: 77/0/0/0 green.
- `git diff --check`: clean.
- Core seam signatures and `ARE_SET` semantics confirmed by direct source reads.

## Next action

None required for ca-05. Proceed to ca-06 per wave plan. No second review pass needed.
