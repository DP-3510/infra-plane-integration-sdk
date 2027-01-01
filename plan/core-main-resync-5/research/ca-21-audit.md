# ca-21 audit — SDK vs remaining core-main delta items (branch dev)

Scope: all core delta items except failsafe wiring (ca-20). Inputs read first:
`plan/core-main-resync-5/research/core-delta.md`, `.../sdk-impact.md`.

## 1. `.log` suffix ownership — CONFIRMED, no work needed

All 5 templates set only `FILE_LOGGING_ALL_IN_ONE_FILE_NAME=core.log`
(already `.log`-suffixed; `ensureLogFileSuffix` is a no-op on it):

- `expl/environment/sdk-bootstrap.env.example:33`
- `expl/environment/vault-mtls.env.example:31`
- `expl/environment/vault-secrets.env.example:30`
- `expl/environment/remote-config-report.env.example:31`
- `expl/environment/infrastructure-http.env.example:31`

No other `FILE_LOGGING_*_FILE_NAME` var appears in the templates.
Grep over `docs/` for `\.log\b|core\.log|file name` → **zero matches**:
no SDK doc documents literal log file names. Nothing to touch.

## 2. Console gating — two new core vars missing from all 5 templates

The templates DO enumerate every per-status toggle and already carry the
pre-existing `*_CORE_OUT_PUT` lines — but NOT the new
`*_CORE_EVENT_OUT_PUT` pair (grep `CORE_EVENT` over the whole SDK repo →
zero matches). Core's own template
(`core/expl/environment/basic-bootstrap.env.example:42,61`) places each
new var immediately after its `*_CORE_OUT_PUT` sibling. Exact insertion
points (insert one line after each):

| File | `DEBUGGING_MODULE_CORE_EVENT_OUT_PUT=true` after line | `FILE_LOGGING_CORE_EVENT_OUT_PUT=true` after line |
|---|---|---|
| `expl/environment/sdk-bootstrap.env.example` | 25 (`DEBUGGING_MODULE_CORE_OUT_PUT=true`) | 41 (`FILE_LOGGING_CORE_OUT_PUT=true`) |
| `expl/environment/vault-mtls.env.example` | 23 | 39 |
| `expl/environment/vault-secrets.env.example` | 22 | 38 |
| `expl/environment/remote-config-report.env.example` | 23 | 39 |
| `expl/environment/infrastructure-http.env.example` | 23 | 39 |

Docker presets: confirmed unaffected — `docker/<preset>/` contains only
`infrastructure.env` + `secrets.env` (SDK-owned L1 surface only); READMEs
explicitly delegate core var families to the consumer. No SDK-owned var is
touched by console gating.

## 3. `*_IS_CUSTOM` docs — accurate post-delta

- `docs/reference/configuration/variables/core/README.md:30-34,94-105` —
  describes the three SDK-relevant flags correctly.
- Pointer pages `SECURITY_MODULE_IS_CUSTOM.md`, `TERMINAL_PROGRESS_IS_CUSTOM.md`,
  `EXECUTION_MODULE_IS_CUSTOM.md` — semantics unchanged; `buildDefaultPreset()`
  is a separate mechanism invoked only by L0's `ModuleBuilderControllerModule`.
- `docs/guides/configuration.md:37` — "Core-owned pointers | 14 surfaced"
  count will need bumping when the new pointer pages land.

## 4. `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED` — docs/comments accurate

- `tools/network/HttpClientsFallbackHandler.java:55-56,61,66,85-89` — matches
  post-delta core (default `false`, never implicit).
- `docs/reference/configuration/variables/core/TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED.md`,
  `docs/api/components/HttpClientsFallbackHandler.md`,
  `docs/testing/guarantees-registry.md`, `SECURITY.md`,
  `docs/operations/known-issues.md`, `expl/downstream/integration-expectations.md`,
  `expl/vault/vault-expectations.md`, `CHANGELOG.md` — all already state
  opt-in-only semantics.
- Minor gap: `expl/environment/vault-mtls.env.example:85-94` sets
  `BUILD_TRUST_EVERY_ONE_HTTP_CLIENT=false` and
  `TRUST_EVERY_ONE_HTTP_CLIENT_OVERRIDE=false` but does NOT list
  `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=false` itself even though the
  comment names it. Docs step may add the line for completeness.

## 5. Perf null-dep defaults — zero SDK dependency

Grep `PERF_|PerformanceModule|MemoryCapture|GcMonitor` over `src/main` →
**zero matches**. Confirmed: no SDK code dependency, no test risk.

## 6. Fallback regression test — feasible; spec only

Target: `src/test/java/.../builders/L1ModuleBuilderControllerTest.java`
(JUnit 5, `ModuleManager.resetForTests()` in `@BeforeEach`/`@AfterEach`,
`fullValues()` helper, controller as
`new L1ModuleBuilderController(EnvironmentModule.of(values))`).

Spec — new test `coreDefaultPresetFallbackDoesNotRescueDirectBuilds`:

```java
@Test
void coreDefaultPresetFallbackDoesNotRescueDirectBuilds() {
    Map<String, String> values = fullValues();
    values.put("SECURITY_TOKEN_SECRET_LENGTH_CHARS", "8"); // below min 16 — build() fails
    values.put("CORE_DEFAULT_PRESET_FALLBACK", "true");     // L0-only flag

    ProcessingResult<Boolean> buildResult =
        new L1ModuleBuilderController(EnvironmentModule.of(values)).buildCoreConfigModules();

    assertFalse(buildResult.getSuccess());
    assertNull(ModuleManager.getModule(SecurityModule.class));
}
```

Caveat: the flag is parsed ONLY inside core's `ModuleBuilderControllerModule`,
which the SDK path never reaches — the test pins a vacuous invariant (flag
ignored because never read). Value = regression guard; label it a pin.

## 7. Survivable-mode vars in the 5 templates — insertion point identified

None of the 5 templates contains the three vars (repo-wide grep → zero
matches). No `MAIN_MODULE` section header exists; each file has a
`# --- Core bootstrap (L0) ---` block holding `MAIN_MODULE_CORE_AUTO_START` /
`APP_NAME` / `IS_APP_ACTIVE`, followed by a `# Debugging defaults.` comment.

Core's wording to mirror (commit 315311e,
`core/expl/environment/basic-bootstrap.env.example:15-28`):

```
# On core bootstrap failure, true keeps a non-daemon terminal alive for
# operator access and returns the original failure result unchanged.
MAIN_MODULE_FAILSAFE_MODE=false

# For the whole app lifetime, true suppresses every failure-status shutdown
# (status != 0) so the process stays alive for operator access; intentional
# shutdown(0) / $ terminate still works.
MAIN_MODULE_NEVER_TERMINATE_MODE=false

# When a core module build fails, true falls back to that module's factory
# default preset (the original ERROR is kept and a WARNING is logged) instead
# of failing the module group. Off by default; enabling it can degrade the
# security posture (for example vault or TLS silently disabled).
CORE_DEFAULT_PRESET_FALLBACK=false
```

Insertion point per file — right after `MAIN_MODULE_IS_APP_ACTIVE=false`,
before the `# Debugging defaults.` block:

| File | Insert after line |
|---|---|
| `expl/environment/sdk-bootstrap.env.example` | 15 |
| `expl/environment/vault-mtls.env.example` | 13 |
| `expl/environment/vault-secrets.env.example` | 12 |
| `expl/environment/remote-config-report.env.example` | 13 |
| `expl/environment/infrastructure-http.env.example` | 13 |

Caveat: `MAIN_MODULE_FAILSAFE_MODE` is inert on the `L1AppStarter` path until
ca-20 lands; `CORE_DEFAULT_PRESET_FALLBACK` never reaches the SDK's direct
`builder.build()` calls. Mirroring core's wording verbatim would overpromise —
SDK comments must note the limitation explicitly (ca-20 makes failsafe live
on the L1 path; fallback stays L0-only per D2).

## Summary of touchpoints for the docs step

| Item | Files / lines |
|---|---|
| Add `DEBUGGING_MODULE_CORE_EVENT_OUT_PUT` | 5 templates (lines in §2) |
| Add `FILE_LOGGING_CORE_EVENT_OUT_PUT` | 5 templates (lines in §2) |
| Add 3 survivable vars with SDK-accurate comments | 5 templates (lines in §7) |
| Optionally add `TRUST_EVERY_ONE_HTTP_CLIENT_FALLBACK_ENABLED=false` | `expl/environment/vault-mtls.env.example` ~line 94 |
| Pointer-page count bump | `docs/guides/configuration.md:37`; `docs/reference/configuration/variables/core/README.md` |
| New pointer pages | `docs/reference/configuration/variables/core/` (5 vars) + `docs/reference/configuration/variables/README.md` |
| Regression test spec (§6) | `L1ModuleBuilderControllerTest.java` |
