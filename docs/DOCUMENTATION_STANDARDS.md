# Documentation Standards

Binding conventions for every page under `docs/`. The per-subsystem page
skeleton lives in [templates/subsystem-page.md](templates/subsystem-page.md);
this file defines the rules around it. The tree layout and area ownership are
defined by [README.md](README.md); the frozen-snapshot migration record is
[MIGRATION_MAP.md](MIGRATION_MAP.md).

## Hard rules

1. **No invented behavior.** Every claim — defaults, env var names, command
   names, state transitions, error semantics — is verified against source before
   it is written. Unverifiable items are listed as open questions, never guessed.
2. **Real config defaults only.** Any documented default is copied from the
   parsing source: SDK-owned variables from
   `infra-plane-integration-sdk/src/main/java/io/github/dp3510/infra_plane_integration_sdk/modules/*Module.java`,
   `builders/env/*`, and `loaders/env/*`; core-owned variables are documented as
   pointers with the core source cited (see
   `reference/configuration/variables/core/`). Never guess a default.
3. **`ProcessingResult` / error behavior is documented where relevant.** Pages
   for modules, commands, or tools that return `ProcessingResult` state the
   success / error / `LogStatus` semantics (`INFO`, `MESSAGE`, `WARNING`,
   `ERROR`, `SECURITY`, `EXCEPTION`) and what each outcome means for the caller.
4. **Every subsystem page links to its source package** (e.g.
   `io.github.dp3510.infra_plane_integration_sdk.tools.adapters.infra_plane`) and, where
   the surface is public, to the API page under `api/`.
5. **Markdown is canonical.** No HTML, no Javadoc-in-markdown duplication of
   source contracts — link to the interface page, the core contract page, or
   the Javadoc instead.
6. **Mermaid for diagrams.** Architecture, lifecycle, bootstrap, and operations
   diagrams are Mermaid blocks embedded in the relevant page; every diagram is
   verified against the real wiring (`L1AppStarter`, `L1ModuleBuilderController`,
   `L1DataLoadController`, `L1CommandSetter`, `ModuleManager` registries) before
   landing.
7. **Core contracts are pointers, not copies.** The SDK consumes core's `Lx*Int`
   interfaces; their reference lives in the core repository's
   `docs/api/interfaces/`. SDK pages link or point to that tree instead of
   duplicating core interface documentation.

## Page metadata

Every page starts with an H1 title and ends with a footer line:

```text
**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
```

- `Last verified` names the doc line the page was checked against plus the date.
  Update it only when the page's claims were re-verified against source.
- Pages that describe behavior introduced in a specific version keep a
  `Since:` note next to the claim.

## Voice and format

- American English, second person for guides ("you"), third person for
  reference pages.
- Tables for enumerations (env vars, commands, statuses); short paragraphs for
  rationale. Code blocks are `java`, `bash`, or `text` as appropriate and must
  be copy-paste runnable where the page claims they are.
- Relative links only inside `docs/`; links out of `docs/` go up with `../`
  (e.g. `../../README.md`, `../../expl/environment/`).
- One canonical owner per fact: index pages link to the owner page instead of
  restating rules.

## Versioning

- Evergreen pages (top-level `architecture/ api/ guides/ operations/
  reference/ testing/ development/`) describe the **current** development line
  and carry the `Last verified` marker.
- `docs/<version>/` trees are frozen snapshots of a release line; they are not
  edited after freeze except for link fixes.
- During the parity-wave migration, pages are **derived** from `docs/2.0.0/`
  into the evergreen tree — the `docs/2.0.0/` original stays frozen and
  unedited, and every copied claim is re-verified against current source
  (see [MIGRATION_MAP.md](MIGRATION_MAP.md) for the authoritative mapping).
- When a page is superseded by a migration or rewrite, the old page is removed
  and inbound links are repointed — no "deprecated" stubs inside `docs/`.

## Validation

- `bash tools/docs/check-docs.sh` is the **blocking** docs gate (wired into CI
  as the `docs` job): markdownlint, internal-link validation, Mermaid syntax
  validation, and freshness (`Last verified` footer presence, parse, and
  staleness thresholds) must all pass. Run it before committing docs changes.
- Self-check before committing docs: no broken relative links, valid table
  syntax, fenced code blocks closed, footer present and last.

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
