# Review — step ca-01 (round 1)

- Step id: `ca-01`
- Stage: `expl` (per `PLAN.md` step schema; review assignment header said "implementation" — cosmetic label difference only)
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED**

## Evidence inspected

Commands run by this reviewer (independent, not reused from implementer report):

1. `git -C /home/main/Projects/Repositories/own/sdks/core fetch origin main` + `git rev-parse origin/main dev`
   → `origin/main = d868a9b3dd7790f9b660d104f52b9abe995a1563`, `dev = 68a588d0544d6c79ea39b5dc430d09890abb09a6`. Matches STATUS.md evidence log.
2. `git -C .../core diff --stat origin/main dev`
   → `CHANGELOG.md | 1 -` (1 file, 1 deletion). Non-empty, but this is exactly the documented, orchestrator-approved deviation (see Findings F1).
3. `git -C .../core diff origin/main dev -- CHANGELOG.md`
   → single deletion of line `- Repository re-licensed from Apache License 2.0 to the MIT License.` (~line 205) — the OQ-3 stale-MIT-line fix intentionally committed to core `dev` as `68a588d`. No code/build-input delta.
4. `git -C .../core status --short` → `?? orch/` only. No tracked modifications; `target/` is gitignored. D8 write-scope respected.
5. `git -C .../core branch --show-current` → `dev` (correct per public-repo dev-first rule).
6. `ls -la ~/.m2/repository/io/github/dp-3510/core/2.0.0-beta-01-SNAPSHOT/` → jar `core-2.0.0-beta-01-SNAPSHOT.jar` 973,923 B @ Dec 17 21:59, cyclonedx files + `maven-metadata-local.xml` fresh @ 21:59.
7. `unzip -p .../core-2.0.0-beta-01-SNAPSHOT.jar core-version.properties` → `core.version=2.0.0-beta-01-SNAPSHOT`. `unzip -l ... | grep -c '\.class$'` → 477 classes.
8. `diff -q ~/.m2/.../core-2.0.0-beta-01-SNAPSHOT.pom .../core/core/pom.xml` → identical (explains the 21:45 pom mtime noted by implementer).
9. `core/core/pom.xml:148-153` → `<resources>` contains only `src/main/resources` (filtering=true). `CHANGELOG.md` (repo root) is not a Maven build input — deviation justification confirmed against actual pom.
10. `git status --porcelain` in SDK repo → only `M .github/workflows/ci.yml` and `M infra-plane-integration-sdk/pom.xml`, both attributed in STATUS evidence log to sibling steps `rp-ci-sha-pin`/`rp-pom-enforcer`. `git check-ignore -v plan/core-main-resync/STATUS.md` → `plan/` is gitignored (carried-over D2); plan artifacts do not dirty the tree. Zero tracked source modifications attributable to ca-01.

Artifacts inspected: `PLAN.md` step schema (lines 292–306), `sections/core-adoption.md` §7 step schema (lines 252–266), `STATUS.md` (deviation log lines 79–80, verification evidence lines 97–109).

## Acceptance criteria check (PLAN.md ca-01)

| Criterion | Result |
| --- | --- |
| `rev-parse origin/main` executed at run time, SHA recorded in STATUS.md | PASS — `d868a9b` recorded in evidence log (lines 99–100) |
| `diff --stat origin/main dev` empty | NOT literally met — 1-line CHANGELOG.md delta; covered by documented orchestrator-approved deviation (F1) |
| `mvn ... clean install -DskipTests` exits 0 | PASS (evidence: BUILD SUCCESS 24.362 s in STATUS; fresh installed artifacts independently verified by this reviewer — jar, pom, metadata all present and correct) |
| `git status --short` shows no tracked modifications | PASS — verified independently: only `?? orch/` |

## Findings

### Blocking

None.

### Non-blocking observations

- **F1 (recorded deviation, approved):** The tree-equality acceptance criterion is literally unmet (`diff --stat` returns 1 line). The implementer correctly halted on the failed gate, identified the delta as the OQ-3 CHANGELOG fix (`68a588d`), and escalated; the orchestrator ruled PROCEED with documented rationale. This reviewer verified: (a) the delta is exactly that one docs line, (b) `CHANGELOG.md` is not a build input per `core/core/pom.xml:148-153`, (c) the deviation is logged in STATUS.md deviation log with rationale. The step's *intent* — no unexpected code drift between the built SNAPSHOT and `origin/main` — is satisfied. Approval stands on the orchestrator-approved deviation, not on the literal criterion.
- **F2:** `-DskipTests` means the core test suite did not run during this build (367 main + 231 test sources compiled; surefire skipped). This is per plan — `ca-02`/`ca-09` SDK-side `clean verify` is the behavioral gate. No action.
- **F3:** Step table marks stage `expl`; the review assignment header said `implementation`. PLAN.md schema says `expl`. Cosmetic only.
- **F4:** The installed `.pom` mtime (21:45) predates the jar (21:59); verified content-identical to `core/core/pom.xml`, so the artifact set is coherent.

## Follow-up

No further review pass required for ca-01. Downstream `ca-02` remains the authoritative compile/test gate against this SNAPSHOT.
