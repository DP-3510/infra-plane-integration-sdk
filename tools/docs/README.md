# Doc-check tooling

Blocking documentation validation for `DP-3510/infra-plane-integration-sdk`.
Runs in CI as the required `docs` job in `.github/workflows/ci.yml`; any
violation fails the build. Ported from `DP-3510/core` `tools/docs/`.

## What runs

`check-docs.sh` executes four validators over every committable markdown file
(tracked + untracked-not-ignored, minus `orch/` — see `list-md-files.sh`):

1. **markdownlint-cli2** — style/structure lint. Rule config lives in
   `.markdownlint-cli2.jsonc` at the repo root (base `config` + per-area
   `overrides` for the frozen `docs/2.0.0/` snapshot and `docs/templates/`).
   Keep that file self-contained: a sibling `.markdownlint.json` silently
   bypasses the overrides.
2. **`check-links.py`** — resolves every relative markdown link (inline and
   reference-style) to a file/directory, including `#fragment` anchors checked
   against GitHub heading slugs. Links to planned top-level doc directories
   that do not exist yet are reported as `KNOWN-VIOLATION` via the
   `PLANNED_TARGETS` set — currently empty; the mechanism is retained for
   future planned directories. `FROZEN_BROKEN_TARGETS` is the parallel
   mechanism for unresolved targets inside the frozen `docs/2.0.0/` snapshot
   (frozen content is never edited); it currently lists `docs/arguments`
   for the `../arguments/` defect in `docs/2.0.0/getting-started.md`.
3. **`check-mermaid.mjs`** — extracts every ```` ```mermaid ```` fenced block and
   renders it with `@mermaid-js/mermaid-cli` (`mmdc`, headless Chromium via
   puppeteer). Invalid diagram syntax fails with `file:line`.
4. **`check-freshness.py`** — enforces the `Last verified` footer convention on
   evergreen `docs/` pages: every in-scope page must end with
   `**Last verified:** <version> — <YYYY-MM-DD>`; marker age >180 days warns,
   >365 days fails; missing/unparseable footers fail. Frozen `docs/<version>/`
   snapshots and `docs/templates/` placeholders are exempt (enumerated in the
   script header — no silent whitelist). It also restricts the
   `docs/testing/guarantees-registry.md` Status column to
   `covered` / `partial` / `documented-limitation` when that file exists.
   `FOOTER_PENDING_PREFIXES` is the documented baseline for in-flight
   migration dirs: a missing footer there reports `KNOWN-VIOLATION`
   (non-failing) while present footers stay fully enforced. It is empty;
   any future entry must be enumerated in the script header — never
   extended silently.

## Local usage

```bash
npm ci --prefix tools/docs
bash tools/docs/check-docs.sh
```

`npm ci` also downloads the puppeteer Chrome build used by `mmdc`
(`tools/docs/puppeteer-config.json` supplies CI-safe launch flags).
