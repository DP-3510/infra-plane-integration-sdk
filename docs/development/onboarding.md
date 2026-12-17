# Onboarding: clone, build, test, run, first contribution

This page walks a new contributor from an empty machine to a verified local
build of `io.github.dp-3510:infra-plane-integration-sdk` and a first pull
request. Every command below is copy-paste verified against this repository —
the same commands CI runs in [.github/workflows/ci.yml](../../.github/workflows/ci.yml)
and [CONTRIBUTING.md](../../CONTRIBUTING.md).

The SDK is a **Java 21 library** (the L1 layer built on core L0), not a
standalone application. There is **no root aggregator pom**: the Maven project
is the nested `infra-plane-integration-sdk/pom.xml`, so all Maven commands run
from the clone root in the canonical `-f` form shown below.

## Prerequisites

| Requirement | Version | Enforced by |
|-------------|---------|-------------|
| JDK | Java 21 (`[21,22)` per the Maven enforcer) | `infra-plane-integration-sdk/pom.xml` `enforce-build-requirements` |
| Maven | 3.8 or newer | `infra-plane-integration-sdk/pom.xml` `enforce-build-requirements` |
| Node.js | 22 | only needed for the documentation checks below |

## 1. Clone

```bash
git clone https://github.com/DP-3510/infra-plane-integration-sdk.git
cd infra-plane-integration-sdk
```

The repository is public under the Apache License, Version 2.0. Local build output under
`*/target/` is gitignored build output — never commit it.

## 2. Install the core SNAPSHOT

The SDK depends on `io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT`, which is
**not published** to any remote repository. Before the SDK can resolve its
dependency, build and install core locally. With a sibling core checkout
(the layout this repository's CI uses):

```bash
git clone https://github.com/DP-3510/core.git ../core-repo
mvn -B -ntp -f ../core-repo/core/pom.xml clean install -DskipTests
```

When developing against the in-place core checkout used by this workspace,
the equivalent command is:

```bash
mvn -B -ntp -f /home/main/Projects/Repositories/own/sdks/core/core/pom.xml clean install -DskipTests
```

Either way, the result is the same `~/.m2` snapshot the SDK build resolves.
CI performs this step automatically in the `verify` job.

## 3. Build and test

The canonical verification command — identical to the CI `verify` job:

```bash
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify
```

This compiles with `-Xlint:all -Werror`, runs the JUnit suite through
Surefire, writes a JaCoCo coverage report to
`infra-plane-integration-sdk/target/site/jacoco/index.html` (advisory only —
no coverage thresholds), and attaches a CycloneDX SBOM
(`target/bom.{xml,json}`). To install the SDK snapshot into your local Maven
repository for consumption by another project (including
`expl/consumer-maven`):

```bash
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean install -DskipTests
```

## 4. Test tiers

The default `verify` run **excludes** tests tagged `@Tag("slow")`,
`@Tag("concurrency")`, and `@Tag("integration")` (Surefire `excludedGroups`,
default `slow,concurrency,integration` in `infra-plane-integration-sdk/pom.xml`).
Opt-in Maven profiles re-include each tier:

| Profile | Runs |
|---------|------|
| `-Pslow-tests` | everything except `concurrency` + `integration` |
| `-Pconcurrency-tests` | everything except `slow` + `integration` |
| `-Pintegration-tests` | everything except `slow` + `concurrency` |
| `-Pall-tests` | the full unfiltered suite |

```bash
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify -Pall-tests
```

No test carries a JUnit tag yet, so the default run and `-Pall-tests`
currently execute the same set — see
[testing/README.md](../testing/README.md) for the tagging contract.

Test isolation uses `ModuleManager.resetForTests()`; every
`ModuleManager`-installed fake must be reinstalled after each reset inside
`@BeforeEach`. The full convention is documented in
[testing/README.md](../testing/README.md#test-isolation).

## 5. Optional quality gates

These profiles are **opt-in only** — they are not bound to the default
lifecycle, so plain `clean verify` never runs them:

| Profile | What it runs | Notes |
|---------|--------------|-------|
| `-Psecurity-scan` | OWASP dependency-check, `failBuildOnCVSS=7` | requires the `NVD_API_KEY` environment variable; see [RELEASING.md](../../RELEASING.md) |
| `-Prelease` | sources + javadoc jars + GPG signatures | **maintainer-only** — requires local GPG keys; never run in CI |

## 6. Run

The SDK is a library — there is no server to start. To see it run, build and
verify the worked consumer example:

```bash
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml install -DskipTests
mvn -B -ntp -f expl/consumer-maven/pom.xml clean verify
```

`expl/consumer-maven` boots `L1AppStarter` against the documented module keys
and runs a bootstrap test. Copy a scenario template from
[expl/environment/](../../expl/environment/) (start with
`sdk-bootstrap.env.example`) into a local untracked `.env` file and export
the values as process environment variables — the SDK does not load `.env`
files itself (see [expl/README.md](../../expl/README.md) for the safety
rules).

## 7. Configure

Runtime configuration is environment-variable driven: SDK-owned variables
are parsed by `builders/env/modules/InfrastructureModuleBuilder` (eleven
`INFRASTRUCTURE_*`/`IS_*`/`REMOTE_*` variables) and the secrets loaders
(`APP_ACCESS_TOKEN`, `APP_AUTH_CLEAR_KEY`, `INFR_VAULT_*`); core-owned
variables are parsed by core builders during L0 bootstrap. The complete knob
list with real defaults and parse-source citations is the
[configuration reference](../reference/configuration/README.md); the
per-variable index is [reference/configuration/variables/README.md](../reference/configuration/variables/README.md).

## 8. Documentation checks

Docs are linted, link-checked, Mermaid-validated, and freshness-checked by a
**blocking** CI job. Before committing doc changes, run the same check
locally:

```bash
npm ci --prefix tools/docs
bash tools/docs/check-docs.sh
```

This runs markdownlint, the internal link checker
(`tools/docs/check-links.py`), the Mermaid syntax check
(`tools/docs/check-mermaid.mjs`), and the freshness lint
(`tools/docs/check-freshness.py` — `Last verified` footers plus the
guarantees-registry Status enum) over every committable markdown file. New
pages must follow
[DOCUMENTATION_STANDARDS.md](../DOCUMENTATION_STANDARDS.md) and, for
subsystem pages, [templates/subsystem-page.md](../templates/subsystem-page.md).

## 9. First contribution

1. **Work on `dev`, never `main`.** This repository is public under the Apache
   License, Version 2.0 and all
   changes land on `dev` first; promotion to `main` happens only after the
   GitHub CI run on `dev` is green (see [AGENTS.md](../../AGENTS.md)). Branch
   your work from `dev`.
2. **Read the style rules first.** [STYLE_GUIDE.md](../../STYLE_GUIDE.md) is
   authoritative — `ProcessingResult<T>` returns, `LogStatus` semantics,
   validator placement, import sections, naming. Summary in
   [CONTRIBUTING.md](../../CONTRIBUTING.md).
3. **Keep changes small and split by concern** — implementation, tests, and
   docs in logically separate commits; commit messages are short capitalized
   English sentences ending with a period.
4. **Add or update tests** for behavior changes; keep them deterministic and
   free of real secrets, and follow the `resetForTests()` isolation
   convention in [testing/README.md](../testing/README.md#test-isolation).
5. **Verify before submitting:**

   ```bash
   git diff --check
   mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify
   bash tools/docs/check-docs.sh   # if you touched docs/
   ```

6. **Report issues** per [CONTRIBUTING.md](../../CONTRIBUTING.md); security
   reports go through [SECURITY.md](../../SECURITY.md), not public issues.

## Related

- [versioning.md](versioning.md) — how this documentation tree is versioned
- [maintenance.md](maintenance.md) — docs freshness and review process
- [../README.md](../README.md) — documentation index and reading order
- [../reference/configuration/README.md](../reference/configuration/README.md) — configuration reference
- [../testing/README.md](../testing/README.md) — suite layout and test tiers
- [../../expl/README.md](../../expl/README.md) — runnable examples index
- [../../RELEASING.md](../../RELEASING.md) — maintainer-only release process (not part of contributing)

---

**Last verified:** 2.0.0-beta-01-SNAPSHOT — 2026-12-17
