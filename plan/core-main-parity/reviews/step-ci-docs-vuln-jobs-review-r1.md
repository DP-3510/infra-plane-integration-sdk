# Review — step `ci-docs-vuln-jobs` (round 1)

- Step id: `ci-docs-vuln-jobs`
- Stage: implementation
- Review round: r1
- Date: 2026-12-17
- Reviewer: independent subagent reviewer
- Verdict: **APPROVED**

## Evidence inspected

- `.github/workflows/ci.yml` (full file, 190 lines) — target of the step.
- `core/.github/workflows/ci.yml` (authorized read-only root) — parity reference, lines 1-164.
- `plan/core-main-parity/sections/step-decomposition.md` lines 266-279 — step contract.
- `plan/core-main-parity/sections/repo-parity.md` §2 (lines 101-145) — target workflow shape incl. SDK-specific OWASP core-prelude deviation.
- `plan/core-main-parity/STATUS.md` — step table and evidence log.
- `tools/docs/` inventory — `check-docs.sh`, `package.json`, `package-lock.json`, etc. present (docs-tooling dependency landed, APPROVED).
- `infra-plane-integration-sdk/pom.xml:329-333` — `security-scan` profile present (build-quality-profiles dependency landed, APPROVED).
- Commands run by reviewer:
  - `python3 -c "import yaml; yaml.safe_load(open('.github/workflows/ci.yml'))"` → **YAML OK** (note: PyYAML 1.1 parses `on:` as boolean key — expected quirk, GitHub's parser is unaffected).
  - `git diff --check -- .github/workflows/ci.yml` → exit 0, no whitespace errors; no trailing whitespace found by grep.
  - `grep -n "if:" .github/workflows/ci.yml` → guards confirmed at lines 22, 78, 150, 162, 169, 173.

## Acceptance criteria verification

1. **Both jobs present; schedule cron; verify/docs `if` guards** — PASS.
   - `schedule: - cron: '0 5 * * 1'` at ci.yml:10-11 (matches core:10-11 exactly).
   - `verify` job `if: github.event_name != 'schedule'` at line 22; `docs` job same at line 78.
   - `vulnerability-scan` correctly carries NO schedule guard (runs on all events), matching core:92-97.

2. **OWASP lane core prelude with exact gating** — PASS.
   - `Set up Java 21` (line 146), `Checkout core` → `repository: DP-3510/core`, `path: core-repo` (157-166), `Install core` → `mvn -B -ntp -f core-repo/core/pom.xml clean install -DskipTests` (168-170), and `OWASP dependency-check scan` → `mvn ... verify -Psecurity-scan -Dmaven.test.skip=true` with `NVD_API_KEY` env (172-179).
   - All four gated steps carry the byte-identical condition `steps.nvd-key.outputs.available == 'true' && (github.event_name == 'schedule' || github.event_name == 'workflow_dispatch')` — exactly the condition mandated by repo-parity §2 and step-decomposition acceptance.
   - Step ordering is correct: setup-java precedes the core install which precedes the Maven scan.

3. **ci-verify-parity outputs preserved** — PASS.
   - Triggers `branches: [main, dev]` for push and pull_request (lines 5, 7); `permissions: contents: read` (14-15); `fetch-depth: 0` (28); whitespace gate block (30-46) byte-identical to core ci.yml:30-46; verify-job core checkout + `clean install -DskipTests` prelude (48-62) and `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` (64-65) unchanged; JaCoCo artifact upload path `infra-plane-integration-sdk/target/site/jacoco/` (67-72) preserved.

4. **Core parity of new jobs** — PASS.
   - `docs` job (74-99): checkout → `actions/setup-node@v4` `node-version: '22'` → `npm ci --prefix tools/docs` → `bash tools/docs/check-docs.sh`. Step-for-step identical to core docs job (65-90) modulo comments.
   - `vulnerability-scan` job (101-179): `timeout-minutes: 60`, Trivy `aquasecurity/trivy-action@v0.36.0` with `scan-type: fs`, `scanners: vuln`, `severity: HIGH,CRITICAL`, `vuln-type: os,library`, `ignore-unfixed: true`, `exit-code: ${{ github.event_name != 'pull_request' && '1' || '0' }}` — all identical to core:103-123. `nvd-key` step identical to core:125-135. OWASP `if` identical to core:149 plus the required SDK prelude.
   - Trailing comment block (181-190) correctly adapted: SDK verify commands incl. core install path, `npm ci --prefix tools/docs && bash tools/docs/check-docs.sh`, and the schedule-scope explanation.

## Findings

None blocking.

## Non-blocking observations

- The `verify` job's `Checkout core` step (ci.yml:48-52) lacks `fetch-depth`/token config — identical to the pre-existing ci-verify-parity state and to how the OWASP lane checkout is written; consistent, no action needed.
- On `pull_request` events the `vulnerability-scan` job still runs Trivy (report-only via `exit-code: 0`) and skips the OWASP lane — this is verbatim core behavior, intentional per comments.
- PyYAML safe_load quirk noted above is informational only; the file is valid GitHub Actions YAML.

## Scope check

- `touches` for this step is `.github/workflows/ci.yml` only. The working tree contains many other modified/untracked files, but those belong to sibling steps already reviewed/approved (ca-*, repo-root-parity, build-quality-profiles, docs-tooling, expl-*, docs-evergreen-skeleton). No evidence of out-of-scope edits attributable to this step; the ci.yml diff content is fully accounted for by ci-verify-parity (approved) + this step.

## STATUS.md accuracy

- Row for `ci-docs-vuln-jobs` accurately described the implementation (schedule cron, guards, docs job, vuln job with gated prelude, preserved verify/prelude/triggers). Review state updated REVIEWING → APPROVED by this review; evidence-log entry appended.

## Another review pass required?

No. All acceptance criteria verified with reviewer-produced evidence (YAML parse, diff-check, gate greps, full file comparison against core ci.yml and the plan contract).
