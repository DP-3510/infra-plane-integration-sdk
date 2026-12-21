# Review — ca-11 (round 1)

- Step: `ca-11` — core SNAPSHOT rebuild @ `d8510f2` + SDK baseline verify
- Stage: EXECUTION / W0
- Review round: r1
- Date: 2026-12-18
- Verdict: **APPROVED**

## Evidence inspected (all produced independently by reviewer)

1. Core repo `/home/main/Projects/Repositories/own/sdks/core`:
   - `git rev-parse origin/main` → `d8510f228f5594f5e71d7a0b6c4bab5471467b90` ✔ matches expected `d8510f2`.
   - `git rev-parse dev` → `9a6d653f0d1015543fdd2d0176a2d1805dac225f`; `git diff --quiet origin/main dev` → exit 0 → `dev` content-identical to `origin/main` (different commit hash, identical tree — consistent with PLAN's "local dev ≡ origin/main, verified").
   - `git status --porcelain` → clean worktree.
2. `~/.m2` SNAPSHOT freshness:
   - `ls -l ~/.m2/repository/io/github/dp-3510/core/2.0.0-beta-01-SNAPSHOT/core-2.0.0-beta-01-SNAPSHOT.jar` → 1,003,946 B, mtime `Dec 18 19:10` (today, ~1 min before review). Size differs from e9de3c8-era jar (975,022 B) as required — new artifact, not stale.
3. SDK baseline verify — re-run by reviewer:
   - `mvn -B -ntp -f infra-plane-integration-sdk/infra-plane-integration-sdk/pom.xml clean verify` → **BUILD SUCCESS**, exit 0, Total time 7.237 s. `Tests run: 93, Failures: 0, Errors: 0, Skipped: 0`. Artifact `infra-plane-integration-sdk-2.0.0-beta-01-SNAPSHOT.jar` built.
4. SDK worktree: `git status --porcelain` → only `M .github/workflows/ci.yml`, `M infra-plane-integration-sdk/pom.xml` — sibling steps `rp-ci-sha-pin-2` / `rp-pom-sync-2` changes, matching STATUS notes. No ca-11 source edits; ca-11's only write is STATUS.md (plan/ untracked/ignored).
5. PLAN.md ca-11 acceptance (W0): rebuild+install core SNAPSHOT @ d8510f2, SDK `clean verify` baseline — both independently reproduced.
6. STATUS.md evidence log for ca-11 is complete and consistent with what the reviewer reproduced.

## Findings

None blocking. No findings of any severity.

## Non-blocking observations

- Local core `dev` commit hash (`9a6d653`) differs from `origin/main` (`d8510f2`) while trees are identical; plan language "content-identical" is accurate, no action needed.
- The `~/.m2` jar size check is a freshness heuristic, not a cryptographic proof of provenance; combined with the fresh timestamp and the clean `dev`≡`origin/main` diff, provenance is adequately established.

## Follow-up

No further review pass required for ca-11. Unblocks W1 steps depending on the fresh SNAPSHOT (e.g., `ca-13`).
