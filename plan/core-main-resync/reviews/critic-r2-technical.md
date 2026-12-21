# Critic verdict — round 2, technical-correction verification lens

- Lens: **Round-2 technical verification** — verify every round-1 correction was actually applied
  to `plan/core-main-resync/PLAN.md` + `sections/*.md`, and that no new errors were introduced.
- Round-1 verdicts re-checked: `reviews/critic-{ecosystem,completeness,sizing,contracts,verification}.md`.
- Plan reviewed: PLAN.md STATUS `IN_REVIEW`, last-updated 2026-12-17 ("critic round-1 revision").
- Evidence roots: SDK `dev` @ `f66a1a4`; core dev tree ≡ `origin/main` (read-only).

## Verdict: CHANGES

All eight mandated re-verification items are correctly applied in `PLAN.md` and — with two
exceptions noted below — in the section files. However, the `ca-09` step schema inside
`sections/core-adoption.md` §7 was **not** re-synced with the corrected `PLAN.md` version, and two
smaller residuals of round-1 findings remain. Corrections are mechanical; a delta re-check (not a
full round) suffices after the planner touch-up.

## Re-verification results (mandated checklist)

1. **PUT vs POST — PASS.** Every load-bearing claim now says only POST collapses to
   `maxAttempts=1`; PUT/GET/DELETE keep retry. Verified at `PLAN.md:222-230` (consumer note,
   incl. the `isRetryPermittedForMethod` precision the ecosystem critic asked for),
   `PLAN.md:377` (ca-06), `PLAN.md:475` (rp-docs-core-vars), `PLAN.md:551` (rp-changelog "never
   POST/PUT"), `sections/core-adoption.md:88` (§2.2 full rewrite), `:339` (ca-06),
   `sections/repo-parity.md:143-147` (§1.4 pointer-page rationale), `:354` (rp-docs-core-vars
   deps). Residual `POST/PUT` strings are only meta-references ("an earlier draft wrongly claimed
   POST/PUT", `PLAN.md:226`; "never \"POST/PUT\"", `:551`) or the factual statement that the SDK
   *emits* both methods (`repo-parity.md:146`, immediately clarified "PUT keeps retries").
   Source-confirmed: core `isIdempotentMethod`
   (`core/.../tools/network/NetworkRequestSenderModule.java:319-331`) lists PUT as idempotent.
2. **ca-01 SHA handling — PASS.** `817ba0a` survives only as historical drift context
   (`PLAN.md:12,80-85,300,594,729`; `core-adoption.md:18-19,125,262`); no acceptance pins it.
   Execution-time `rev-parse origin/main` + `diff --stat origin/main dev` empty + record-in-
   STATUS.md is the specified mechanism (`PLAN.md:300-303`, `core-adoption.md:18-19,262-265`).
3. **ca-05 ctor — PASS.** 14-arg base ctor (`ClientsModule.java:176-224`) and the explicit
   OVERRIDE=true vector `0,0,0,0,null,ClientsModule.DEFAULT_HTTP_RESPONSE_AGGREGATE_MAX_BODY_BYTES,true`
   are specified concretely (`PLAN.md:177-179,361`; `core-adoption.md:74`). Source-verified:
   ctor arities are 14 (`:176`), 20 (`:226`), **21 (`:288`)**, 23 (`:353`) — the plan's "21-arg
   overload at `:288-351`" and 14+7 appended-arg arithmetic are exact, and the appended order
   matches the ctor's parameter order (4 retry longs → `Set<String>` stages → aggregate cap →
   OVERRIDE). No "15-arg" remains anywhere.
4. **ca-03/ca-04 grep scoping + `FailingPutSecretStore` — PASS.** ca-03 gate scoped to
   `src/main` (`PLAN.md:330`; `core-adoption.md:164,292`); ca-04 carries the repo-wide
   `src`+`expl` hard gate with docs as enumerate-and-handoff (`PLAN.md:347`;
   `core-adoption.md:309`). `FailingPutSecretStore` class+ctor `public` widening is specified in
   §4.2 (`core-adoption.md:190`) and both ca-04 schemas (`PLAN.md:342,345`;
   `core-adoption.md:304,307`). Source-verified: the class and ctor are indeed package-private
   today (`FailingPutSecretStore.java:12,16`).
5. **ca-08 bounded list + ca-09 double-run/npm-ci — PARTIAL PASS (see F1).** ca-08 is bounded to
   the §4.4 pre-enumerated list (13 covered + ≤4 new + 4 exemptions; `PLAN.md:399-406`;
   `core-adoption.md:200-219`). `PLAN.md` ca-09 has the `npm ci --prefix tools/docs` prelude and
   the twice-consecutive `clean verify` (`PLAN.md:419`), but the section-level ca-09 schema was
   not updated — see F1.
6. **Dependency edges, touches, FQN gate — PASS.** `rp-docs-fqn depends_on
   [ca-03,ca-04,ca-05,ca-08,rp-docs-trust-all]` (`PLAN.md:519`; `repo-parity.md:415`);
   `rp-docs-core-vars depends_on [ca-05,ca-06]` (`PLAN.md:475`; `repo-parity.md:351`);
   `rp-changelog` extended to both tracks incl. `ca-05,ca-06,ca-08` (`PLAN.md:551`;
   `repo-parity.md:480-484`); `rp-docs-trust-all depends_on ca-05` (`PLAN.md:460`;
   `repo-parity.md:327`). `STYLE_GUIDE.md` and `docs/MIGRATION_MAP.md` are in `rp-docs-fqn`
   touches with the rename note (`PLAN.md:520,522,525-526`; `repo-parity.md:240-247,427,440-442`);
   `RELEASING.md`/`docs/development/**` verify-only (`PLAN.md:520`; `repo-parity.md:428`). The
   repo-wide FQN gate with `docs/2.0.0/`, `plan/`, `target/`, `CHANGELOG.md` exemptions is
   recorded (`PLAN.md:524,617`; `repo-parity.md:256-261,436-439`). Dependency graph remains
   acyclic; all new edges are satisfied within the existing W0–W8 map.
7. **Commit messages — PARTIAL PASS (see F2).** `PLAN.md` publication plan now uses bare
   capitalized sentences and explicitly bans conventional prefixes (`PLAN.md:644-669`).
   `sections/core-adoption.md` §6 still proposes `refactor:`/`feat:`/`test:` labels.
8. **Source spot-checks — PASS.** `isIdempotentMethod` treats PUT idempotent
   (`NetworkRequestSenderModule.java:319-331` — verified verbatim); `ClientsModule` ctor
   arities 14/20/21/23 verified by parameter count; `FailingPutSecretStore` package-private
   class+ctor verified (`:12,:16`).

## Findings (severity-ordered)

### F1 — MEDIUM: `sections/core-adoption.md` ca-09 schema is stale — missing the `npm ci` and SDK-install preludes

- **Location:** `sections/core-adoption.md` §7, Step ca-09 acceptance (`:381-384`).
- **Evidence:** `PLAN.md:271-272` declares "Full step schemas for `ca-*` live in
  `sections/core-adoption.md` §7". The section's ca-09 acceptance contains the double
  `clean verify` and `check-docs.sh` but **omits** (a) the `npm ci --prefix tools/docs` prelude
  that `ca-09`'s own docs gate requires on a clean tree (`node_modules/` is gitignored — the
  exact defect critic-verification F3 flagged) and (b) the SDK `clean install -DskipTests`
  prelude before `expl/consumer-maven/pom.xml clean verify` (`PLAN.md:419,421`; the consumer
  resolves the SDK SNAPSHOT from `~/.m2`, verified necessary). The corrected versions exist only
  in `PLAN.md:419-421`.
- **Correction required:** sync the section ca-09 acceptance with `PLAN.md` ca-09 — add the
  `npm ci --prefix tools/docs` prelude line and the SDK snapshot-install prelude before the
  consumer-maven verify.

### F2 — LOW: `sections/core-adoption.md` §6 commit labels still use conventional-commit prefixes

- **Location:** `sections/core-adoption.md:239-241` — "Commit A `refactor:`", "Commit B `feat:`",
  "Commit C `test:`".
- **Evidence:** this is the same defect class critic-verification F2 flagged; the fix was applied
  only to `PLAN.md`'s publication plan (`:644-669`, "no conventional-commit prefixes"). The
  section's commit plan is subordinate to `PLAN.md` but is the detailed record a publisher may
  follow.
- **Correction required:** drop the `refactor:`/`feat:`/`test:` prefixes (keep "Commit A/B/C —"
  labels) or add a note deferring to `PLAN.md`'s message list.

### F3 — TRIVIAL: `sections/repo-parity.md` header still pins `origin/main @ 817ba0a`

- **Location:** `sections/repo-parity.md:4` — "core `origin/main` @ `817ba0a`".
- **Evidence:** stale pin in descriptive scope text (current `origin/main` is `d868a9b`; the
  plan elsewhere mandates execution-time resolution). Non-load-bearing — no acceptance depends
  on it — but inconsistent with the ca-01 correction.
- **Correction required:** change to "current `origin/main` HEAD (SHA resolved at `ca-01`
  execution time)".

### F4 — TRIVIAL (round-1 residual): sibling pointer pages' "Related variables" links unowned

- **Location:** `sections/repo-parity.md` §1.4/§3 `rp-docs-core-vars`; `PLAN.md:474-483`.
- **Evidence:** completeness F4(b) noted `CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md:47` and
  `DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED.md:46` carry "Related variables" lists that won't link
  the new `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE.md` page. `CUSTOM_HTTP_CLIENT_FALLBACK_ENABLED.md`
  is in `rp-docs-fqn` touches (FQN-only scope); `DEFAULT_HTTP_CLIENT_FALLBACK_ENABLED.md` is in
  no step's touches, and no exemption was recorded.
- **Correction required:** either add the two sibling pages' related-variable links to
  `rp-docs-core-vars` touches/outputs, or record an explicit index-only exemption in §1.4/§6.

## Open questions / unverified assumptions

- None new. All round-1 findings were dispositioned; the residuals above are sync gaps, not
  design gaps.
