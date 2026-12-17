# Conventions

This directory indexes the binding conventions of
`infra-plane-integration-sdk` `2.0.0-beta-01-SNAPSHOT`. Each convention has
exactly one canonical owner page — other pages link to it instead of
restating the rules. Conventions that core owns (terminal command naming for
core commands, `ProcessingResult` status semantics in depth) are adapted
here for the SDK surface and link to the core canonical pages.

| Convention | Canonical page | Scope |
|------------|----------------|-------|
| `$` command naming | [command-naming.md](command-naming.md) | Rules for the SDK's own `$` commands (`$ infra-stats`, `$ ld-infr-sec`) and the `$ help` / `$ all-stats` replacements; core command registry stays core-owned |
| `ProcessingResult` statuses | [result-statuses.md](result-statuses.md) | `success`/`error` pairing with `LogStatus`, adapted WARNING rule for SDK loaders/builders |
| Coding style | [coding-style-pointer.md](coding-style-pointer.md) | Pointer to the repository `STYLE_GUIDE.md` — no duplication here |

## Notes

- Core-owned conventions — the full core command registry, module
  orientation, progress-vs-`MESSAGE` reporting — live in the core repository's
  `docs/reference/conventions/` and `docs/architecture/` trees. The SDK links
  to them rather than copying them.
- Component-level behavior (which `LogStatus` each class emits) is documented
  per page under [../../api/components/](../../api/components/).

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
