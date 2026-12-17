# Subsystem Page Template

Copy this skeleton for every subsystem/component page. Delete sections that do
not apply, but never delete a **mandatory** section — write `N/A — <reason>`
instead. Rules: [DOCUMENTATION_STANDARDS.md](../DOCUMENTATION_STANDARDS.md).

```markdown
# <Subsystem name>

**Source:** `io.github.dp3510.infra_plane_integration_sdk.<package>` — `<PrimaryClass>`
**API surface:** <links to api/components/ pages or api/interfaces.md, or "internal — no public contract">
**Audience:** <consumers | operators | contributors>

## Purpose

<Mandatory. What the subsystem does, when it runs in the L1 bootstrap/runtime
lifecycle, and what problem it solves. Two to four sentences, verified against
source.>

## Configuration

<Mandatory if the subsystem reads env vars or builders; otherwise "N/A — no
configuration surface." One row per knob. Defaults MUST be copied from
`modules/*Module.java` / `builders/env/*` / `loaders/env/*` (SDK-owned) or
cited to the core source (core-owned), never guessed.>

| Variable / knob | Default | Since | Notes |
|-----------------|---------|-------|-------|
| `EXAMPLE_MODULE_ENABLED` | `false` | 1.x | parsed in `builders/env/...` |

## Usage

<Mandatory. Minimal working example (java/bash/text), then the common variants.
Code must be runnable-shaped — compilable against the real API.>

## Behavior notes

<Conditional-mandatory for modules/commands/tools: `ProcessingResult` contract —
what success/error payloads mean, which `LogStatus` levels are emitted and when,
failure paths the caller must handle, thread-safety and side effects.>

## Diagrams

<Conditional. Mermaid block(s) for lifecycle/state/bootstrap flows. Omit the
section only if the subsystem has no meaningful flow.>

```mermaid
flowchart LR
    A[Boot] --> B[Configured]
```

## Related

- <links to sibling pages, api/ pages, reference/configuration/variables/ pages,
  expl/ examples, and source>

---

**Last verified:** <version> — <YYYY-MM-DD>
```
