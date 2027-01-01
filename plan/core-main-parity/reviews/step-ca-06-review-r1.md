# Review — step ca-06 (round r1)

- Step id: ca-06
- Stage: tests
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED**

## Evidence inspected

- `git diff HEAD` of `L1CommandSetterTest.java` and `L1AppStarterTest.java` — the only two files in the step `touches` domain. The `L1AppStarterTest` diff is entirely ca-03/ca-04 content (import migration + `resetForTests()` adoption), already approved under those steps; ca-06 added nothing to it, matching the implementer report. The ca-06-specific delta in `L1CommandSetterTest` is: `// own` import of `L1HelpCommand` and one new `@Test` method `helpCommandTextContainsCoreAndSdkSectionsWithoutRemovedAlias` (the `resetForTests()` `@BeforeEach` in that file is ca-04 content, already approved).
- Production sources (unchanged by ca-06 — correct per §2.3 "no speculative production edits"):
  - `src/main/.../commands/main/L1HelpCommand.java:20-33` — builds `new HelpCommand().fetchCommandText() + Output.formatSection("INFRA-PLANE-INTEGRATION-SDK commands", ...)`; SDK section still appended.
  - `src/main/.../commands/status/L1AllCommandStatus.java:15-16` — delegates to core `AllStatusCommand` then `InfrastructureStatusCommand`.
  - `src/main/.../setters/L1CommandSetter.java` — `git diff HEAD` empty; registers only `replaceCommand("$ help", L1HelpCommand)`, `replaceCommand("$ all-stats", L1AllCommandStatus)`, `placeCommand("$ infra-stats", ...)`, `placeCommand("$ ld-infr-sec", ...)`. No `allsec` registration.
- Core reference (authorized read-only root `/home/main/Projects/Repositories/own/sdks/core`):
  - `core/.../terminal/available_commands/main/HelpCommand.java:22-63` — emits `=== CORE commands ===` header plus rows for `[$ gc]`, `[$ prf-stats]`, `[$ exe-stats]`, `[$ exe-status]`, `[$ log-sessions]`, `[$ log-audit]`, `[$ env]`, `[$ env-var]`, `[$ env-edit]`, `[$ rtm-stats]` etc. — all new core commands surface through L1 help automatically.
  - `core/.../terminal/available_commands/status/AllStatusCommand.java:12-24` — aggregates `PerfStatsCommand`, `ExecutionStatsCommand`, `ExecutionStatusCommand` sections.
  - `core/.../terminal/available_commands/status/AllSecretsStatusCommandTest.java:59` and `TerminalModuleTest.java:71` — core itself asserts `fetchCommand("$ allsec-stats")` returns null; the alias is genuinely removed in core `1121ceb`-equivalent tree.
- Reviewer-ran commands:
  - `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml test -Dtest='L1CommandSetterTest,L1AppStarterTest'` → BUILD SUCCESS, `Tests run: 7, Failures: 0, Errors: 0, Skipped: 0` (L1AppStarterTest 4, L1CommandSetterTest 3).
  - `grep -rn "allsec" infra-plane-integration-sdk/src` → **one match**: `L1CommandSetterTest.java:53` (`assertFalse(commandText.contains("allsec-stats"))`). See non-blocking observation.
  - `git diff --check` → clean.

## Acceptance verification

1. **Focused test command exits 0** — Independently rerun: 7 tests, 0 failures/errors/skips. Matches implementer claim.
2. **No SDK reference to `allsec-stats`; `L1HelpCommand` still appends SDK section** — Substantively confirmed: `L1CommandSetter` registers no `allsec` command; `L1HelpCommand` still appends the `INFRA-PLANE-INTEGRATION-SDK commands` section listing `[$ all-stats]`, `[$ infra-stats]`, `[$ ld-infr-sec]` (verified in source and via the passing test). The literal grep gate is **not empty** — see observation below.
3. **§2.3 verification-only scope** — No production file changed for this step; the only addition is the plan-suggested assertion-level coverage test. `L1AllCommandStatus` delegation to `AllStatusCommand` confirmed against core source (new core stats commands aggregate for free).
4. **Test correctness** — The new test asserts real, verified facts: core help header `=== CORE commands ===`, new-command rows (`[$ gc]`, `[$ prf-stats]`, `[$ exe-stats]`, `[$ exe-status]`, `[$ log-sessions]`), SDK section header and all three SDK commands, and absence of `allsec-stats`. Assertions match `HelpCommand.java` and `L1HelpCommand.java` exactly. Style conforms (JUnit 5, `assert*` statics already imported, 4-space indent, no tabs).

## Findings

None blocking.

## Non-blocking observations

- **Grep-gate literal vs. plan-suggested test (plan-internal tension, resolved in favor of intent):** the acceptance parenthetical `grep -rn "allsec" infra-plane-integration-sdk/src` empty now prints one match — the new test's `assertFalse(commandText.contains("allsec-stats"))` literal. `sections/core-adoption.md` §2.3 itself prescribes "assert ... does not contain `allsec-stats`", so any faithful implementation of the suggested coverage necessarily contains the literal; satisfying both clauses literally would require string obfuscation, which would violate house style. The substantive requirement — no SDK command registration, delegation, or help-text reference to the removed alias — is fully met (verified in `L1CommandSetter`, `L1HelpCommand`, and core's own null-assertion tests). The implementer report's claim "grep allsec empty" is inaccurate as stated; the accurate statement is "grep allsec returns only the new negative-assertion literal in the test." Recommend the orchestrator record this gate interpretation in `STATUS.md`/plan notes (e.g., future `allsec` gates should scope to `src/main` or exclude negative test assertions) so `ca-07`/`final-gate` do not re-flag it.
- Test coverage is assertion-level on help text only; `$ all-stats` runtime aggregation through `L1AllCommandStatus` is exercised indirectly by existing `L1AppStarterTest` flows. No gap worth a follow-up step — §2.3 explicitly scoped this as verification-only.

## Verification evidence produced by this reviewer

- Focused test run: `Tests run: 7, Failures: 0, Errors: 0, Skipped: 0` — BUILD SUCCESS.
- `grep -rn "allsec" infra-plane-integration-sdk/src` → 1 match (new test negative assertion only).
- `git diff --check` → clean.
- Direct source reads of `L1HelpCommand`, `L1AllCommandStatus`, `L1CommandSetter` (SDK) and `HelpCommand`, `AllStatusCommand`, allsec-removal tests (core).

## Next action

None required for ca-06. Proceed to `ca-07` (full `mvn clean verify` gate) per wave plan. No second review pass needed.
