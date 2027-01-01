# Review — step ca-10 (round 1)

- Step: `ca-10` — Core drift re-sync: audit `d868a9b..e9de3c8` delta + SNAPSHOT rebuild
- Stage: implementation/audit (tests stage per step table)
- Review round: r1
- Date: 2026-12-18
- Verdict: **APPROVED**

## Evidence inspected (produced by reviewer, not reused)

### Core repo state (`/home/main/Projects/Repositories/own/sdks/core`)

- `git rev-parse origin/main` → `e9de3c89032ea2e286821b2334ebcae4a8d8d978` (matches implementer's recorded SHA).
- `git log --oneline -1 dev` → `646502d`; `git diff --stat origin/main dev` → **empty** (exit 0). Tree-equality claim confirmed.
- `git log --oneline d868a9b..e9de3c8` → exactly **8 commits**, matching the implementer's enumeration in order:
  `68a588d` (CHANGELOG −1), `eb01664` (merge), `8f3a771` (token TOCTOU/root-unlock hardening — only code commit), `16c9e17`, `453df08`, `2c2323c`, `646502d` (docs/changelog), `e9de3c8` (merge).
- `git diff --stat d868a9b..e9de3c8 -- core/src` → 22 files, all confined to the claimed set:
  `ModuleManagerModule` +26, `RegistryBootstrapModule` +42, `LxTokenManagerInt` +13, `LxTokenTypeInt` +20, `RegistryModule` +76, `RegistryUnlockTokenTypeModule` +10, `TokenManagerModule` +217, `TokenModule` +17, plus test/jcstress files (~1.4k lines). No file outside token/registry/security internals touched. `ModuleManager.java` itself is **absent** from the diff.
- `git status --short` in core → only `?? orch/` untracked; zero tracked modifications (read-only evidence root respected; `target/` outputs are gitignored).

### Load-bearing code verification

- `ModuleManagerModule.java` diff read in full: the +26 is a **pure comment block** (FSR-03/SEC-004 replaceModule review notes, "documentation only — replacement semantics intentionally unchanged"). `addModule`/`addAdditionalModule` bodies unchanged.
- `RegistryModule.java` diff read in full (all hunks): changes are confined to (a) `mutateUnlocked`→`applyUnlockedBatch` signature gaining a precomputed `tokenApplicable` boolean resolved **before** `MUTATION_LOCK` (final-sec-002 TOCTOU fix), (b) `isUnlockTokenApplicable` gaining `&& isPrivilegedTypeTokenAuthorized(unlockToken)` **only on the `this.ROOT` branch**, (c) new `isPrivilegedTypeTokenAuthorized` requiring `unlockToken instanceof TokenModule && isPrivilegedTypeToken()` — fail-closed. Non-root semantics (`unlockToken == null || isTokenApplicableToRegistry`) unchanged.
- `MODULE_STORE` confirmed non-root: `ModuleManagerModule.java:152` → `new RegistryModule(MODULE_STORE_ID, false)` with `MODULE_STORE_ID = "core-module-registry"` (:82).
- `RegistryModule.register` typed (:401) and keyed (:550) contain **no** `checkPermission`/token gate — they validate args and go straight to `applyTypedRegister`/`applyKeyedRegister` under `MUTATION_LOCK`. The SDK-facing `ModuleManager.addAdditionalModule` → keyed `register` path is unaffected by the delta. CONFIRMED.
- `LxTokenTypeInt` diff: only adds `default boolean isPubliclyIssuable() { return true; }` — additive default method, binary compatible; SDK does not implement the interface anyway. `LxTokenManagerInt` diff: javadoc-only.
- SDK-side grep (reviewer-run): `grep -rn "TokenManager|checkPermission|issueRootUnlockToken|LxRegistryInt|LxTokenInt|LxTokenTypeInt|RegistryUnlockToken|isPrivilegedTypeToken|registerConsumerRegistryStore|RegistryManager" infra-plane-integration-sdk/src expl` → **zero hits** (exit 1). SDK registration surface remains exactly the 3 `addAdditionalModule` calls (`L1ModuleBuilderController.java:37,40`, `L1AppStarter.java:87`).

### SNAPSHOT freshness

- `ls -l ~/.m2/repository/io/github/dp-3510/core/2.0.0-beta-01-SNAPSHOT/*.jar` → `core-2.0.0-beta-01-SNAPSHOT.jar` 975,022 B @ **2026-12-18 00:46** (today, post-ca-10; size differs from ca-01's 973,923 B jar → genuinely rebuilt, not stale).

### Independent build verification

- Reviewer ran `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` → **BUILD SUCCESS** (6.417 s, finished 2026-12-18T00:47:58+01:00), **Tests run: 93, Failures: 0, Errors: 0, Skipped: 0** against the new SNAPSHOT. Reproduces the implementer's claim independently.

### Docs-impact disposition spot-check

- SDK `docs/api/interfaces.md:28-40` security paragraph claims verified still accurate: "SDK neither implements nor consumes these contracts … never mints or validates tokens … functional registration never enters the protected `core-root` path" — confirmed by the zero-hit grep and by core `docs/core/module-security.md:20-22` which still states "functional modules that never implement the contract (or report `UNPROTECTED`) are unaffected".
- `docs/operations/known-issues.md` — only infra-plane auth-token mentions (`APP_AUTH_CLEAR_KEY`/`APP_ACCESS_TOKEN` header fix); no root-protection/token-infra claims to invalidate.
- `docs/testing/guarantees-registry.md` — no rows cite core token/registry internals; `ModuleManager.resetForTests()` row (:44) unaffected.
- Core docs delta file list (`docs/api/interfaces/{security,registry}.md`, `docs/core/{module-security,universal-registry,output-and-progress-conventions}.md`, `docs/operations/known-issues.md`, `docs/testing/guarantees-registry.md`, `docs/2.0.0/**`, `docs/guides/**`, `docs/DOCUMENTATION_STANDARDS.md`, `docs/api/spi/execution-spi.md`, CHANGELOG) matches the implementer's enumeration. "No SDK impact" disposition is sound.

## Findings

None. All six PLAN.md ca-10 acceptance criteria satisfied with reviewer-produced evidence:

1. Runtime `rev-parse`/`diff --stat` recorded — re-verified independently (origin/main = e9de3c8, dev diff empty).
2. Per-commit delta audit complete (8/8 commits dispositioned); SDK-facing register path verified unaffected by reading the actual `RegistryModule`/`ModuleManagerModule` hunks.
3. Core docs delta reviewed; every SDK doc claim spot-checked remains true; `docs/**` untouched is consistent with the no-impact disposition (check-docs.sh correctly not required).
4. Core `clean install -DskipTests` — implementer evidence accepted; fresh jar independently confirmed in `~/.m2`.
5. SDK `clean verify` exits 0 — **independently reproduced**: BUILD SUCCESS, 93/93 tests.
6. `check-docs.sh` — correctly skipped (no `docs/**` changes attributable to this step).

## Non-blocking observations

- O1: Per-step file attribution in an uncommitted shared working tree is not independently provable (all wave edits are uncommitted); the "STATUS.md only" claim for ca-10 is consistent with the verified no-doc-impact conclusion and with the absence of any doc content contradicting the new core delta.
- O2: The `applyUnlockedBatch` privileged-type gate is ROOT-registry-only; `core-module-registry` is non-root, so even the mutation-batch path the SDK never uses is unaffected. No action.

## Second pass

Not required.
