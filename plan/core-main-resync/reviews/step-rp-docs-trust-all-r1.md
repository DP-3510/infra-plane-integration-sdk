# Review — step `rp-docs-trust-all` (round 1)

- Step: `rp-docs-trust-all` (stage: docs) — initiative `core-main-resync`
- Review round: r1
- Date: 2026-12-17
- Verdict: **APPROVED**

## Evidence inspected

**Diffs (reviewer-produced, `git diff` on the 4 declared touches — nothing else changed by this step):**

- `SECURITY.md:24-32` — trust-all bullet rewritten: build refused unless
  `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=true` is also set; "core enforces this
  build-time double opt-in in `TrustEveryOneHttpClientBuilder`, in every
  environment"; fallback selection still gated by
  `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=true`; "both default to false"
  corrected to "all flags default to false".
- `docs/operations/known-issues.md:92-99` — "HTTP fallback policy" entry now
  states the full chain (build-time double opt-in BUILD+OVERRIDE → matching
  `*_FALLBACK_ENABLED` flag) and the `LogStatus.SECURITY` notice on use.
- `docs/api/components/HttpClientsFallbackHandler.md` — Source FQN corrected
  `tools.clients` → `tools.network`; new paragraph states the trust-all
  candidate exists only when core's build-time double opt-in is satisfied, that
  the handler does **not** consult OVERRIDE at the use site, and gives the
  effective chain "OVERRIDE + BUILD (client exists) → FALLBACK_ENABLED (handler
  may select it)"; Related bullet links the real
  `../../reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md`
  page (was "planned pages") and names the BUILD+OVERRIDE gate.
- `docs/reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md:36-45`
  — new paragraph: client gated upstream by core's build-time double opt-in;
  without it `ModuleManager.getTrustEveryOneHttpClient()` returns `null`; this
  flag alone cannot make the client reachable; handler does not consult
  OVERRIDE at use site.

**Independent code verification (evidence root: `/home/main/Projects/Repositories/own/sdks/core`, read-only):**

- Core `builders/clients/TrustEveryOneHttpClientBuilder.java:25-35` — refuses
  build unless `clientsModule.BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` **and**
  `clientsModule.TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE`; comment at `:30-32`
  confirms "core has no production-environment indicator … refused in EVERY
  environment" — matches the docs' "in every environment" wording verbatim in
  substance.
- Core `builders/env/modules/ClientsModuleBuilder.java:140-147` — flag names
  `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT`, `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED`,
  `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE` all verbatim as documented.
- SDK `tools/network/HttpClientsFallbackHandler.java:53-66,85` — consults only
  `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` under the
  `clientsModule != null && ARE_SET` guard; zero `OVERRIDE` references in SDK
  `src/main` (grep). Docs correctly describe OVERRIDE as a core BUILD-TIME gate,
  not an SDK use-site consult — matches the OQ-2 amendment.
- `ModuleManager.getTrustEveryOneHttpClient()` (`core/core/ModuleManager.java:529`)
  returns the module field, `null` when the client was never built — supports
  the "returns `null`" claim.
- SECURITY notice on use confirmed at handler `:111`
  (`LogStatus.SECURITY`, "Request was executed through the insecure
  TRUST_EVERY_ONE_HTTP_CLIENT fallback.").

**Acceptance criteria checks (reviewer-produced):**

- `grep -rn "TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE"` on the 3 grep-scoped files →
  hits in each (SECURITY.md:26, known-issues.md:95,
  HttpClientsFallbackHandler.md:48,50,92); the 4th touched file also carries it
  (:39).
- No stale "BUILD + FALLBACK_ENABLED only" claims in the touched files — every
  `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT` mention co-occurs with OVERRIDE in the
  same chain. Repo-wide non-frozen `.md` sweep: remaining `TRUST_EVERY_ONE`
  mentions (`InfraPlaneAdapter.md:92`, `guarantees-registry.md:51`,
  `variables/README.md`, `CHANGELOG.md:37`, expl files) are generic
  "opt-in only"/flag-role wording or owned by sibling steps — none claims the
  stale two-flag chain (§1.3 verify-only disposition holds).
- `**Last verified:**` footers: all 3 docs pages carry
  `2.0.0-beta-01-SNAPSHOT — 2026-12-17` as last non-empty line;
  `SECURITY.md` has no footer and never had one (freshness check scopes
  evergreen `docs/` pages only — confirmed `check-freshness.py` scans 3 files).
- FQN `tools.network.HttpClientsFallbackHandler` correct post-ca-03 (file lives
  at `tools/network/HttpClientsFallbackHandler.java`).
- Touch scope: `git status`/`git diff` show exactly the 4 declared files for
  this step; sibling files (`interfaces.md`, variables READMEs, expl files)
  belong to other steps.

**Gate evidence (reviewer-produced):**

- `bash tools/docs/check-docs.sh` → **exit 1**, but the sole failure is the
  internal-link stage: `docs/guides/getting-started.md:144` →
  `../../expl/downstream/l2-service-wiring.example.java` (target not found).
  Cause confirmed external: sibling `rp-expl-fqn` renamed the file to
  `L2ServiceWiringExample.java` (untracked `??` in `git status`); the linking
  page is owned by `rp-docs-fqn` (not yet run). Zero broken links in this
  step's 4 files.
- Per-file staged checks on the 4 touched files (reviewer-run):
  `markdownlint-cli2` → 0 issues; `check-links.py` → OK (incl. the new relative
  link); `check-freshness.py` → OK (3 files, 0 issues). The step's own files
  are gate-clean; the repo-wide red is transient wave state, identical to the
  caveat already recorded by `rp-docs-core-vars` and `rp-expl-trust-all`.
  `ca-09` remains the authoritative gate.

## Findings

None blocking.

## Non-blocking observations

1. `docs/testing/guarantees-registry.md:51` still carries the pre-move FQN
   `tools.clients.HttpClientsFallbackHandler` — owned by `rp-docs-fqn`'s
   docs-wide FQN sweep (W6), not this step. Recorded so the orchestrator does
   not lose track; `rp-docs-fqn`'s acceptance grep will catch it.
2. Implementer's evidence log cites 3 sibling-caused broken links
   (`getting-started.md:144`, `integration-expectations.md:91`,
   `expl/README.md:126`); at review time only `getting-started.md:144`
   remains — the other two appear fixed by the `rp-expl-fqn` sibling's
   continued work. Discrepancy is timing, not an inaccuracy that affects this
   step.
3. `SECURITY.md` retains no `Last verified` footer — correct per the
   freshness check's evergreen-`docs/` scope; noted only so a future docs pass
   does not "fix" it unnecessarily.

## Second pass required?

No. All acceptance criteria are satisfied on the step's own files; the single
repo-wide gate failure is demonstrably external (sibling rename + not-yet-run
`rp-docs-fqn`) and will be re-verified at `ca-09`.
