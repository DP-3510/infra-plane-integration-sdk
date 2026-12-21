# Review — step ca-02 (round r1)

- Step id: ca-02
- Stage: implementation
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED**

## Evidence inspected

- `git status --short` / `git diff --stat` / `git diff` in `/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk`.
- `plan/core-main-parity/sections/step-decomposition.md` ca-02 acceptance criteria and `sections/core-adoption.md` §1.2-1.3.
- Core role-package tree under authorized read-only root `/home/main/Projects/Repositories/own/sdks/core/core/src/main/java/io/github/dp3510/core/interfaces/`.
- Full diff content of all 17 changed files (23 changed lines total, all `import` FQNs).

## Commands run (reviewer-produced evidence)

- `git diff --check` → clean (no whitespace errors).
- `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean compile` → **BUILD SUCCESS**, "Compiling 24 source files with javac [debug release 21]" (forced clean recompile; a plain `compile` reported "Nothing to compile" due to stale incremental state, so `clean compile` was used for independent proof).
- `grep -rn "core.interfaces\.[A-Z]" --include="*.java" infra-plane-integration-sdk/src/main` → exit 1, no matches (gate satisfied).
- `find` over core `interfaces/` tree → all 11 target role packages confirmed to exist:
  - `interfaces/lifecycle/`: `LxAppStarterInt`, `LxAppActivityInt`, `LxStoppableInt`
  - `interfaces/environment/`: `LxEnvironmentInt`, `LxSecretStoreInt`
  - `interfaces/progress/`: `LxProgressControllerInt`, `LxProgressSessionInt`, `LxProgressTaskInt`
  - `interfaces/commands/`: `LxCommandInt`, `LxNonInteractiveCommandInt`
  - `interfaces/logging/`: `LxLogSinkInt`

## Acceptance criteria check

1. `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml compile` exits 0 — **verified** (clean compile, 24 sources, BUILD SUCCESS).
2. `grep -rn "core.interfaces\.[A-Z]" --include="*.java" infra-plane-integration-sdk/src/main` prints nothing — **verified**.
3. Import-header comment sections (`// java`, `// mvn`, `// core`, `// sdk`, `// own`) preserved in order — **verified**; the diff changes exactly 23 lines, every one an `import io.github.dp3510.core.interfaces.*` FQN inside the `// core` block. Spot-checked `L1AppStarter.java` header intact; no other lines touched.

## Scope check

- Exactly the 17 files listed in `sections/core-adoption.md` §1.3 main table are modified; `git status --short` shows no other tracked modifications and no `src/test` changes (correctly deferred to ca-03).
- All 23 flat imports match the §1.2 mapping table verbatim (e.g., `LxSecretStoreInt` → `interfaces.environment.LxSecretStoreInt`, `LxAppStarterInt` → `interfaces.lifecycle.LxAppStarterInt`, `LxCommandInt`/`LxNonInteractiveCommandInt` → `interfaces.commands.*`, progress trio → `interfaces.progress.*`).
- Per-file import counts match §1.3 (e.g., `L1AppStarter` 5 imports, `InfrastructureSecretsEnvLoader`/`VaultSecretsEnvLoader` 2 each, the four `*RequestsBuilder` + `InfraPlaneAdapter`/`InfrastructureSecretsLoader` 1 each — totals 23).
- No scope creep: no production logic edits, no test edits, no new files.

## Findings

### Blocking

None.

### Non-blocking observations

- In `L1AppStarter.java` the rewritten import order is `lifecycle`, `environment`, `progress` — not lexically sorted by FQN. This matches core's own convention (core files such as `ModuleManager.java` and `PerfCoordinatorModule.java` also do not sort `interfaces.<role>.*` FQNs alphabetically; imports are grouped logically) and the file's pre-existing order was already non-alphabetical (`tools.debugging` imports precede `interfaces.*`). Compile is clean; no action required.
- `git status --short` shows untracked `plan/` — initiative plan state, expected; `.gitignore` coverage is owned by the later `repo-root-parity` step. Not a ca-02 concern.

## Review pass requirement

No further review pass required. Step is approved as implemented.
