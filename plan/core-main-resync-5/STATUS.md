# core-main-resync-5 — STATUS

Initiative: resync SDK to core `main` @ `540599f` (delta `531e5ad..540599f`).

| Step | Status | Review | Notes |
|------|--------|--------|-------|
| ca-19 core SNAPSHOT rebuild | approved | — | core dev tree ≡ origin/main verified |
| ca-20 failsafe wiring | approved | — | D1: wire into L1AppStarter |
| ca-21 delta audit | approved | — | .log suffix, console gating, IS_CUSTOM, perf, fallback flag |
| rp-docs-resync-5 | in_progress | — | 5 new pointer pages + doc updates |
| rp-changelog-5 | pending | — | CHANGELOG |
| ca-22 final gate | pending | — | verify ×2, docs gate, consumer-maven |

## Log

- Research complete: `research/core-delta.md`, `research/sdk-impact.md`.
- User decisions: D1 wire failsafe into L1; D2 fallback stays L0-only; D3 never-terminate doc-only.
- ca-19 APPROVED: SNAPSHOT rebuilt (1,012,477 B, TerminalKeepAliveModule present), SDK verify 96/0/0, classpath fresh.
- ca-21 APPROVED: .log suffix no-op on templates; DEBUGGING_MODULE_CORE_EVENT_OUT_PUT + FILE_LOGGING_CORE_EVENT_OUT_PUT missing from all 5 templates (insertion lines mapped); IS_CUSTOM/trust-all/perf docs accurate; fallback regression test spec recorded; docker presets unaffected.
- Plan APPROVED by user (incl. L1-command-gap documented-only: L0 terminal commands suffice). Execution started.|
- User stepped away: running exec-auto through publication (dev push, green CI, merge main).
- ca-20 APPROVED after independent review: failsafe wired on all 4 failure exits via this.environment, helper mirrors CoreBootstrapModule, 6 new tests (102 total, 0 failures — independently re-verified mvn clean verify). Outer-catch test omitted (not deterministically triggerable — same gap as core precedent). L1-command gap documented-only per user.
