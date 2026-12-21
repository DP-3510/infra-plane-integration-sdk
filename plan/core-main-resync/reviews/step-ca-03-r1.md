# Review — step ca-03 (r1)

- Step: `ca-03` — Reorganize main-source packages to core taxonomy
- Stage: implementation
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED**

## Evidence inspected (produced independently by reviewer)

- `git status --short` in `/home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk`:
  12 entries — 8 `RM` renames + 2 `M` import-edit files under `src/main`, plus sibling-step
  `M .github/workflows/ci.yml` and `M infra-plane-integration-sdk/pom.xml` (belong to
  `rp-ci-sha-pin`/`rp-pom-enforcer`; disjoint, pre-existing). No other modified files.
- `git diff -M --stat` → 12 files, 24+/24−; every hunk is a `package` declaration or `import`
  line. Zero logic edits.
- `git diff -M -- '*.java'` full read: all 8 moved files show only package-decl/import changes;
  `InfraPlaneAdapter.java` shows exactly the four §4.1-mandated import updates
  (`request_builders.*` wildcard, `recovery.DocumentsRecover`,
  `network.HttpClientsFallbackHandler`, `response_handlers.ResponseHandler` unchanged);
  `InfrastructureSecretsLoader.java` and `L1AppStarter.java` each show the single predicted
  import-line change.
- §4.1 mapping verified file-by-file: `tools/infra_plane/main/InfraPlaneAdapter` →
  `tools/adapters/infra_plane/`; all 5 `request_builders` files →
  `tools/adapters/infra_plane/request_builders/`; `recovery/DocumentsRecover` →
  `tools/adapters/infra_plane/recovery/`; `tools/clients/HttpClientsFallbackHandler` →
  `tools/network/`. `tools/response_handlers/ResponseHandler.java` correctly left in place
  (recorded §4.1 decision). No extras, none missing. Empty `tools/infra_plane/` and
  `tools/clients/` dirs removed; `tools/` now contains only `adapters/`, `network/`,
  `response_handlers/`.
- `grep -rn "tools\.clients\|tools\.infra_plane" infra-plane-integration-sdk/src/main` → no
  matches (exit 1); secondary gate `grep -rn "infra_plane\.main" .../src/main` → no matches.
- `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean compile` → **BUILD SUCCESS**,
  24 source files recompiled with javac release 21 (reviewer ran `clean` to force full
  recompilation rather than trusting the incremental "Nothing to compile" pass; a plain
  `mvn compile` also exited 0).
- `git diff --name-status` confirms rename pairs only under the declared touches domain;
  `L1ModuleBuilderController.java` untouched as predicted (references only unmoved
  `ResponseHandler`).

## Acceptance criteria check

| Criterion | Result |
|---|---|
| `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml compile` exits 0 | PASS (independently re-run, incl. `clean compile`, 24 sources) |
| `grep -rn "tools\.clients\|tools\.infra_plane" .../src/main` prints nothing | PASS (exit 1, plus `infra_plane\.main` gate empty) |
| `git status --short` shows only expected moves/edits under `src/main` | PASS (8 renames + 2 import-edit files; sibling `ci.yml`/`pom.xml` belong to other steps) |

## Findings

None blocking. No findings at all.

## Non-blocking observations

- Renames appear as `RM` in `git status --short` (staged via `git mv`, content edits unstaged
  in worktree). Nothing committed — consistent with the no-publication rule; `ca-03`+`ca-04`
  will land as ONE commit per PLAN.md §commit-boundary rule.
- `src/test`, `expl/`, `docs/` still reference old FQNs — expected and owned by `ca-04` /
  `rp-expl-fqn` / `rp-docs-fqn`; out of this step's scope.
- The `infra_plane/` subpackage nesting under `tools/adapters/` deviates from core's flat
  `tools/adapters/` — deliberate, recorded in §4.1 with reviewer sign-off requested; this
  review signs off on it (domain grouping rationale is sound, avoids collision with future
  non-infra-plane adapters).

## Second pass required?

No.
