# Presets

Remote-config / remote-report example documents for DP-3510 ecosystem repos.

The infra-plane-integration-sdk is a **library**: it defines no persisted
collections of its own. The collections it reaches through the universal and
owned-entity endpoints belong to the **consumer** application, so copy-pasteable
documents for those collections live in each consuming repo's `presets/` tree
(see the repo-organization standard, `standards/repo-organization.md` §5).

This directory intentionally holds no documents — it exists so the canonical
top-level layout is uniform across the ecosystem. If the SDK ever ships an
example remote-config/report document of its own, it lands here as
`presets/<db>/<collection>/*.json` plus an `import.sh` when import tooling
exists.
