# Review — step `rp-ci-sha-pin-2` (round r1)

- Step: `rp-ci-sha-pin-2` — re-pin `.github/workflows/ci.yml` action SHAs to core's bumped versions.
- Stage: W1 review. Review round: r1. Date: 2026-12-18.
- Target repo: `infra-plane-integration-sdk` (branch `dev`; worktree changes uncommitted).
- Reference: `core/.github/workflows/ci.yml` at `origin/main` = `d8510f228f5594f5e71d7a0b6c4bab5471467b90` (verified via `git rev-parse origin/main` and `git show origin/main:.github/workflows/ci.yml`).

## Verdict: APPROVED

## Evidence inspected (all produced by reviewer independently)

1. `git diff .github/workflows/ci.yml` (SDK worktree): exactly 9 single-line substitutions, all on `uses:` lines. No `with:`, `run:`, `if:`, or structural edits. Diff hunks at lines 26, 49, 55, 68, 82, 85, 110, 151, 163.
2. `grep -n "uses:" .github/workflows/ci.yml` (SDK): 10 pins — checkout ×5, setup-java ×2, upload-artifact ×1, setup-node ×1, trivy-action ×1.
3. Line-by-line comparison against `git show origin/main:.github/workflows/ci.yml` (core, 8 pins):

   | action | SHA | comment | core pin match |
   |---|---|---|---|
   | actions/checkout | `3d3c42e5aac5ba805825da76410c181273ba90b1` | `# v7.0.1` | exact, all 5 SDK sites; consistent with all 3 core sites |
   | actions/setup-java | `d1374f8ac74474200d16ef8ecee22c7ae7a51880` | `# v6.3.0` | exact, both SDK sites; consistent with both core sites |
   | actions/setup-node | `8fccf151e3ba8038c300f83b40c8fd1e94f9c5ce` | `# v7.2.0` | exact |
   | actions/upload-artifact | `cf430e030ddbb5b0abf93d22962f4752f3646cd9` | `# v7.0.2` | exact |
   | aquasecurity/trivy-action | `ed142fd0673e97e23eac54620cfb913e5ce36c25` | `# v0.36.0` | exact — unchanged, already matched |

   Every SDK pin (SHA + `# vX` comment) is byte-identical to the corresponding core pin.

4. `git diff --check` — clean (exit 0, no output).
5. YAML parse: `python3 yaml.safe_load(.github/workflows/ci.yml)` → OK.
6. Consistency within SDK file: each action uses one identical SHA+comment across all its sites; matches core's per-action SHA exactly. Core uses checkout/setup-java in multiple jobs — SDK's extra checkout sites (L163, core-repo checkout for dependency-check) all carry the same v7.0.1 pin.

## Findings

- **Blocking: none.**
- Non-blocking observations:
  - SDK workflow has 2 checkout sites that have no core counterpart (L49 second repo checkout mirrors core's pattern anyway; L163 core-repo checkout is SDK-specific because dependency-check needs the core SNAPSHOT) — all correctly pinned to the same SHA.
  - Core's local `dev` HEAD is `9a6d653` (ahead of `origin/main` via merge), but `ci.yml` is identical at `origin/main`; comparison performed against `origin/main` blob per plan baseline `d8510f2`.
  - `infra-plane-integration-sdk/pom.xml` also shows uncommitted changes — belongs to parallel step `rp-pom-sync-2`, correctly out of this step's scope; untouched by this diff.

## Conclusion

All acceptance criteria satisfied: every `uses:` pin SHA and `# vX` comment exactly matches core's ci.yml at `d8510f2`; only uses-lines changed; `git diff --check` clean; YAML parses. No further review pass required for this step.
