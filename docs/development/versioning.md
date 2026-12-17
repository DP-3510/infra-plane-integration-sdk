# Documentation versioning

How the `docs/` tree is versioned, who keeps pages fresh, and what happens to
pages that fall behind. This page codifies the rules already stated in
[DOCUMENTATION_STANDARDS.md](../DOCUMENTATION_STANDARDS.md) §Versioning and
[MIGRATION_MAP.md](../MIGRATION_MAP.md); where they disagree, those two
files win and this page must be corrected.

## Two kinds of trees

| Tree | Meaning | Editable? |
|------|---------|-----------|
| Top-level `docs/{architecture,api,guides,operations,reference,testing,development}/` | **Evergreen** — describes the current development line (`2.0.0-beta-01-SNAPSHOT` today) | Yes — this is where documentation evolves |
| `docs/<version>/` (currently only [2.0.0/](../2.0.0/)) | **Frozen snapshot** of a release line | No — not edited after freeze except link fixes |

`docs/templates/` and the meta pages (`docs/README.md`,
`docs/MIGRATION_MAP.md`, `docs/DOCUMENTATION_STANDARDS.md`) sit beside the
evergreen areas: templates are exempt from footer enforcement, and the meta
pages carry footers like any other evergreen page.

Evergreen pages carry a `**Last verified:** <version> — <YYYY-MM-DD>` footer
as their last non-empty line. Update the marker only when the page's claims
were actually re-verified against source; it is the freshness signal
reviewers and the maintenance process rely on, and
`tools/docs/check-freshness.py` fails the docs gate on missing, malformed,
or >365-day-old markers.

## Copy semantics during the parity-wave migration

The migration from `docs/2.0.0/` into the top-level tree uses **copy, not
move**, and is tracked per page in
[MIGRATION_MAP.md](../MIGRATION_MAP.md):

1. Each `docs-*` step derives its target pages into the evergreen tree,
   adding the `Last verified` footer and re-verifying every copied claim
   against current source — frozen content is a seed, never copied blindly.
2. The `docs/2.0.0/` original stays **frozen and unedited** for the whole
   transition — moving pages out would strip them from the snapshot and
   break its internal links.
3. The top-level copy is the one that evolves; the `docs/2.0.0/` original is
   never edited.
4. `docs/2.0.0/` is **not deleted** by the migration.

Areas with no `docs/2.0.0/` source (`testing/guarantees-registry.md`,
`development/*`, `api/interfaces.md`, `reference/configuration/variables/core/`,
`reference/conventions/`) are authored fresh against current source and
recorded in the map's "new areas" table.

## Release cuts

At the next release cut:

- the top-level evergreen tree becomes the documentation source for that
  release line;
- the corresponding `docs/<version>/` snapshot is produced from it;
- stale `docs/2.0.0/` copies are reconciled against the new snapshot —
  `docs/2.0.0/` remains as the point-in-time archive of the 2.0.0 line.

`docs/MIGRATION_MAP.md` is a transitional artifact: it is deleted when the
migration completes and inbound links are repointed.

## Stale pages and ownership

- A page is **stale** when its `Last verified` marker predates behavior
  changes it describes, or when source it cites no longer exists. Behavior-
  changing steps are responsible for updating the pages they affect in the
  same change — documentation drift is a defect, not a follow-up.
- When a page is superseded by a migration or rewrite, the old page is
  **removed** and inbound links are repointed — no "deprecated" stubs inside
  `docs/`.
- Freshness cadence, review ownership, and the stale-page process are owned
  by the docs maintenance process — see
  [maintenance.md](maintenance.md). The `Last verified` footer plus the
  blocking doc CI (`tools/docs/check-docs.sh`) remain the objective gate.

## Related

- [DOCUMENTATION_STANDARDS.md](../DOCUMENTATION_STANDARDS.md) — binding page rules
- [MIGRATION_MAP.md](../MIGRATION_MAP.md) — per-page move map (transitional)
- [README.md](../README.md) — tree index and reading order
- [onboarding.md](onboarding.md) — contributor path that uses these rules
- [maintenance.md](maintenance.md) — freshness markers, stale-page list, audit cadence

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
