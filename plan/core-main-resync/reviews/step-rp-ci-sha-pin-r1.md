# Step review — rp-ci-sha-pin (round 1)

- Step id: `rp-ci-sha-pin`
- Stage: implementation
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED**

## Evidence inspected (all produced independently by this reviewer)

- `git -C /home/main/Projects/Repositories/own/sdks/infra-plane-integration-sdk status --short`
  → ` M .github/workflows/ci.yml`, ` M infra-plane-integration-sdk/pom.xml`. Only two modified
  files; `pom.xml` belongs to sibling step `rp-pom-enforcer` (W0, disjoint touch). This step's
  touch domain (`.github/workflows/ci.yml` only) is respected — no scope creep.
- `git diff .github/workflows/ci.yml` → exactly **10 changed lines, all `uses:` refs**,
  10+/10−. Diff hunks confirm only the `uses:` value changed; `name:`, `with:` blocks, `if:`
  gates, comments, jobs, and core-install preludes untouched.
- `grep -n "uses:" .github/workflows/ci.yml` (SDK) → 10 sites:
  checkout ×5 (lines 26, 49, 82, 110, 163), setup-java ×2 (55, 151), setup-node (85),
  upload-artifact (68), trivy-action (118) — matches §1.1 pin map and its correction note
  (assignment said 9; actual is 10 including the two `DP-3510/core` checkouts).
- `grep -n "uses:" /home/main/Projects/Repositories/own/sdks/core/.github/workflows/ci.yml`
  (read-only evidence root) → every SDK pinned SHA/comment verified **verbatim**:
  - `actions/checkout@11d5960a326750d5838078e36cf38b85af677262 # v4` (core lines 26, 73, 101;
    SDK uses at 26, 49, 82, 110, 163 — identical ref+comment)
  - `actions/setup-java@cf277c60eb25467037889841efdb72551f06f6c3 # v4` (core 49, 142; SDK 55, 151)
  - `actions/setup-node@49933ea5288caeca8642d1e84afbd3f7d6820020 # v4` (core 76; SDK 85)
  - `actions/upload-artifact@ea165f8d65b6e75b540449e92b4886f43607fa02 # v4` (core 59; SDK 68)
  - `aquasecurity/trivy-action@ed142fd0673e97e23eac54620cfb913e5ce36c25 # v0.36.0` (core 109; SDK 118)
  Zero floating tags remain (`@v4`/`@v0.36.0` all replaced by `@<sha> # vX`).
- `git diff --check .github/workflows/ci.yml` → clean (no whitespace errors).
- `python3 -c "import yaml; yaml.safe_load(...)"` → YAML parses OK.
- Acceptance criteria (PLAN.md `rp-ci-sha-pin` schema): all three satisfied —
  (1) every `uses:` line matches the §1.1 map with zero floating tags; (2) YAML structure
  otherwise unchanged (diff proves only `uses:` lines touched); (3) `git diff --check` clean
  and YAML parses.

## Findings

None — no blocking findings.

## Non-blocking observations

- The implementer's STATUS.md evidence entry says pins verified against "core ci.yml lines
  26/49/59/76/101/109/142" — that list omits core line 73 (the third `actions/checkout`
  occurrence); cosmetic evidence-log imprecision only, the actual verification here confirms
  all SDK pins match core verbatim regardless.

## Follow-up

No further review pass required. Step may proceed to publication stage per plan.
