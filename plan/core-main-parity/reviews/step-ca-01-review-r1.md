# Review — step ca-01 (round 1)

- Step id: ca-01 — Install core `origin/main` SNAPSHOT for SDK builds
- Stage: expl (environment preparation)
- Review round: r1
- Date: 2026-12-17
- Reviewer: independent reviewer subagent
- Verdict: **APPROVED**

## Evidence inspected

### Acceptance criteria (from `sections/step-decomposition.md` §ca-01)

1. `git -C /home/main/Projects/Repositories/own/sdks/core rev-parse HEAD` resolves to `8aced6a` (local `dev`), orchestrator tree-verified equal to `origin/main` `1121ceb`.
2. `mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests` exits 0.
3. `git -C /home/main/Projects/Repositories/own/sdks/core status --short` shows no tracked modifications (only untracked `target/` and pre-existing `orch/`).

### Verification produced by this reviewer (independent)

- `git -C core rev-parse HEAD` → `8aced6a7696af9143c06dd95281152e4d842310c` (branch `dev`); `rev-parse origin/main` → `1121ceb18ced432e6ad459993f86a84b530b3924`. **Verified myself.**
- `rev-parse HEAD^{tree}` and `origin/main^{tree}` both → `e0fcd829a9984452294801b10e509157c334683c`. Tree-identical confirmed independently. **Verified myself.**
- `git -C core status --short` → `?? orch/` only. No tracked modifications; `target/` absent (gitignored). Matches acceptance exactly. **Verified myself.**
- `~/.m2/repository/io/github/dp-3510/core/2.0.0-beta-01-SNAPSHOT/`: `core-2.0.0-beta-01-SNAPSHOT.jar` (897182 bytes, mtime 2026-12-17 00:32), `maven-metadata-local.xml`, `_remote.repositories`, plus cyclonedx outputs — all timestamped with the same install run. **Verified myself.**
- Jar contents (`unzip -l` on the installed snapshot): 101 `interfaces/<role>/` entries across `commands/`, `configuration/`, `environment/`, `execution/`, `lifecycle/`, `logging/`, `modules/`, `network/`, `performance/`, `progress/`, `registry/`, `terminal/`; zero flat `interfaces/[A-Z]*.class` files. The role-subpackage layout that ca-02..ca-03 migrate to is present. **Verified myself.**

### Evidence reused (implementer report / STATUS log)

- `mvn -B -ntp -f .../core/core/pom.xml clean install -DskipTests` → BUILD SUCCESS (18.268 s), recorded in `STATUS.md` verification evidence log (2026-12-17 ca-01 entries). Not rerun — the installed jar's mtime and contents are direct proof the install succeeded; a full Maven rebuild would add no information for this step.

## Findings by severity

- **Blocking**: none.
- **Non-blocking / observations**: none requiring action. The `?? orch/` untracked entry is pre-existing and explicitly permitted by the acceptance criteria.

## Scope / plan conformance

- Touches limited to `~/.m2` snapshot artifacts and `target/` build output inside the authorized core root — no source edits, consistent with D8 and the critic-r1 reconciliation of the earlier contradiction.
- Output (`core-2.0.0-beta-01-SNAPSHOT.jar` in `~/.m2`) matches the declared output.
- No scope creep; no dependency on later steps; correctly sequenced as W0.

## Another review pass required?

No. All three acceptance criteria are independently verified. Step ca-01 is approved to proceed to `ca-02`.
