# Review — step ca-03 (round 1)

- Step id: `ca-03`
- Stage: tests
- Review round: r1
- Date: 2026-12-17
- Reviewer: independent reviewer subagent

## Verdict: APPROVED

## Evidence inspected

1. **Plan inputs**: `plan/core-main-parity/sections/step-decomposition.md` ca-03 entry; `sections/core-adoption.md` §1.2 (import mapping), §1.3 (file inventory), and the post-migration grep gate; `STATUS.md` implementer note.
2. **Actual diff**: `git diff` on `infra-plane-integration-sdk/src/test/**` — exactly 8 files changed, 14 changed lines, every changed line is a single `import io.github.dp3510.core.interfaces.*` → `interfaces.<role>.*` FQN inside the `// core` import-header block. No other lines touched. `git diff --check` clean (no output). `git status --short` shows only the ca-02/ca-03 working-tree modifications plus untracked `plan/`.
3. **Pre-change inventory (independently produced)**: `git grep -n "import io.github.dp3510.core.interfaces\.[A-Z]" HEAD -- infra-plane-integration-sdk/src/test` → 14 import lines across exactly **8 files** (`L1AppStarterTest.java` ×7 imports; `FailingPutSecretStore`, `InfrastructureModuleBuilderTest`, `InfrastructureSecretsEnvLoaderTest`, `InfrastructureSecretsLoaderTest`, `L1DataLoadControllerTest`, `RequestsBuilderContractTest`, `VaultSecretsEnvLoaderTest` ×1 each). Confirms the implementer's deviation claim.
4. **Post-change grep gate (independently produced)**: `grep -rn "core.interfaces\.[A-Z]" --include="*.java" infra-plane-integration-sdk/src/test` → empty (exit 1).
5. **Mapping correctness**: verified each new FQN against the core source tree (authorized read-only root): `LxAppActivityInt`, `LxStoppableInt` → `interfaces/lifecycle/`; `LxEnvironmentInt`, `LxSecretStoreInt` → `interfaces/environment/`; `LxLogSinkInt` → `interfaces/logging/`; `LxProgressControllerInt`, `LxProgressSessionInt` → `interfaces/progress/`. All match §1.2 exactly.
6. **Build verification (independently produced)**: `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean test-compile` → BUILD SUCCESS, "Compiling 24 source files" (main) and "Compiling 14 source files" (test). A prior incremental `test-compile` run reported "Nothing to compile", so the clean run was used as the real evidence.

## Findings by severity

### Blocking

None.

### Non-blocking observations

1. **Plan text typo, not an implementation defect.** `step-decomposition.md` ca-03 title/touches/outputs say "10 test files", but `core-adoption.md` §1.3's own test table lists exactly 8 files, and the `git grep` inventory on `HEAD` confirms 8 files / 14 imports. The implementer correctly followed the verified inventory and recorded the deviation in `STATUS.md`. Acceptable; no action required beyond what was done. (Orchestrator may want to fix the step text for traceability, but that is outside this step's touches.)
2. **Import ordering preserved in place, not re-sorted.** In `L1AppStarterTest.java` the rewritten FQNs keep their original line positions, so `interfaces.lifecycle.*` lines are not grouped/sorted purely alphabetically among the `// core` imports. This matches the §1.2 rule "sorted as the file already is" (in-place FQN replacement) and is identical to the approved ca-02 approach; javac is unaffected.

## Acceptance criteria check

- `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test-compile` exits 0 — **verified independently** via `clean test-compile` (BUILD SUCCESS).
- `grep -rn "core.interfaces\.[A-Z]" --include="*.java" infra-plane-integration-sdk/src/test` prints nothing — **verified independently** (empty).
- Touches limited to test files listed in §1.3 — **verified**: the 8 changed files are exactly the §1.3 test inventory; all 14 flat imports accounted for.

## Another review pass required?

No. Evidence fully supports approval; no changes requested.
