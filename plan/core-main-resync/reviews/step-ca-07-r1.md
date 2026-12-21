# Step review — ca-07 (round 1)

- Step id: ca-07
- Stage: tests (implementation/audit)
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED**

## Acceptance criteria (PLAN.md ca-07)

1. `grep -rn "LogStatus.CORE\|LxModuleSecInt\|LxTokenManagerInt\|RegistryUnlockToken\|issueRootUnlockToken" infra-plane-integration-sdk/src` prints nothing (or only comments documenting non-use).
2. `grep -rn "LogStatus.MESSAGE" .../main/L1AppStarter.java` still shows the two L1 banner lines.
3. `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` exits 0.

Plus step goal: confirm §2.3–§2.6 non-adoption dispositions against real code and record them in `STATUS.md`.

## Evidence inspected (produced independently by reviewer, not reused)

- **SDK-wide security/token grep** — ran
  `grep -rn "checkPermission\|LxModuleSecInt\|LxTokenManagerInt\|LxTokenInt\|RegistryUnlockToken\|issueRootUnlockToken\|LxRegistryInt\|registerConsumerRegistryStore\|RegistryManager\|TokenManager\|LogStatus.CORE" infra-plane-integration-sdk/src expl/` (excluding `target/`) → **zero hits** (grep exit 1). Acceptance grep satisfied with margin (superset of the required pattern, also covering `expl/`).
- **SDK registration path** — `grep -rn "addAdditionalModule" src/main` → exactly 3 open-path calls: `builders/L1ModuleBuilderController.java:37` (`"infrastructure-module"`), `:40` (`"infra-plane-response-parser"`), `main/L1AppStarter.java:87` (`"infra-plane-adapter"`). No `addModule`/registry-store/token APIs used.
- **Core side (read-only evidence root)** — `/home/main/Projects/Repositories/own/sdks/core/core/src/main/java/io/github/dp3510/core/core/`:
  - `ModuleManager.java:415-421` — `addAdditionalModule(String,Object)` delegates to `registry().addModule(key, moduleObject)`; typed `addModule` at `:365-366` same pattern.
  - `ModuleManagerModule.java:276-291` — `checkPermission` defined; its only call sites are the `SECURITY_CONTRACT` view ops at `:821` (LOCK), `:847` (UNLOCK), `:863` (PROTECT), `:882` (UNPROTECT) plus the delegate at `:898-902`. The design comment at `:268-275` states verbatim: "module add/replace/remove never call this gate — functional-module registration stays token-free by design".
  - Keyed `addModule` path (`~:444-459`): only `isFixedRootKey` guard + `MODULE_STORE.register(OWNER_MODULE_REGISTRY, key, module)` — **no `checkPermission`**. Typed path (`:294-307`) same. Disposition §2.4 confirmed: SDK's registration is token-free by core design; SDK never touches core-root registry or its mutation APIs.
- **Banner check** — `grep -n "LogStatus" .../main/L1AppStarter.java` → `LogStatus.MESSAGE` at `:61` (`<=== L1 INFRA-PLANE-INTEGRATION-SDK STARTED ===>`), `:70`, `:115` (`… LAYER LOGS ENDS HERE ===>`), `:117` (completion). No `LogStatus.CORE` anywhere in SDK (`grep -rln "LogStatus.CORE" src/ expl/` → empty). §2.3 disposition confirmed.
- **Secret flow / TokenManager** — `grep -rn "getSecretManager\|LxSecretStoreInt" src/main` → 17+ hits across `InfraPlaneAdapter.java:57`, `BaseRequestsBuilder.java`, all request builders, `VaultSecretsEnvLoader.java:48`, `InfrastructureSecretsEnvLoader.java:48`, `InfrastructureSecretsLoader.java:56,91`. `grep -rn "getTokenManager\|TokenManager" src/ expl/` → **zero hits**. §2.5/§2.6 dispositions confirmed.
- **Disposition record** — `STATUS.md` verification log (2026-12-17 ca-07 entry) records all four non-adoption conclusions (§2.3 CORE, §2.4 module security contract, §2.5 TokenManagerInt, §2.6 registry tokens) with file:line evidence; matches `sections/core-adoption.md` §2.3–§2.6 text.
- **Test gate (reviewer-produced)** — `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test` → **BUILD SUCCESS** (5.559 s, finished 2026-12-17T22:20:00+01:00), surefire **Tests run: 93, Failures: 0, Errors: 0, Skipped: 0**.
- **Working tree** — `git status --short` shows only prior reviewed-step modifications (rp-*/ca-* files, expl renames); ca-07 `touches: [none]` respected — no source/test edits attributable to this step.

## Findings

None blocking.

## Non-blocking observations

1. Implementer's core line cites are approximate (e.g. comment cited as `:246-249`, actually `:268-275`; keyed `addModule` register cited as `:439-468`, actual `~:444-459`) — substance is correct; line drift only.
2. `sections/core-adoption.md` §2.3 phrasing "`L1AppStarterTest` still asserts the MESSAGE banners" is imprecise — `L1AppStarterTest` asserts bootstrap outcomes, not banner text (implementer already flagged this in the disposition record; disposition unaffected).
3. ca-07 ran `clean test` after an initial stale-`target/` failure caused by ca-03/ca-04 package moves; reviewer re-ran plain `test` green — no action needed, noted for ca-09 awareness (double-run flake check already planned there).

## Second pass required?

No. Audit-only step; all acceptance criteria independently verified; no production changes to review.
