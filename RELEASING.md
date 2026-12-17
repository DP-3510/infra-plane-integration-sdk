# Releasing infra-plane-integration-sdk

This repository is prepared for artifact release readiness, but release
publication is a manual maintainer process. This document does not publish
anything, does not contain credentials, and does not authorize adding release
automation.

## Current status

- The current artifact line is `io.github.dp-3510:infra-plane-integration-sdk:2.0.0-beta-01-SNAPSHOT`.
- Snapshot versions are development artifacts and are not published releases.
- This initiative prepares metadata, documentation, build shape, and local
  validation guidance only.
- No real Maven Central publication, credential use, GPG signing, upload, tag,
  or automated release workflow is part of the current initiative.

## Maintainer prerequisites

Before any real release, the maintainer must complete these prerequisites
outside the repository:

1. Verify ownership/control of the lowercase Maven Central namespace
   `io.github.dp-3510` in the Central Portal.
2. Create and protect a maintainer-controlled GPG signing key.
3. Distribute the public GPG key to a key server supported by Maven Central and
   confirm that Central can validate it.
4. Create a Central Portal user token for publishing.
5. Store credentials only in the maintainer's private Maven `settings.xml`, a
   private GPG keyring or agent, or another approved secret store. Never commit
   them to this repository, print them in CI logs, or paste them into
   documentation or issues.
6. Confirm the coordinated-versioning decision below against the core release
   plan before cutting a non-SNAPSHOT version.

Credential shape example without secrets:

```xml
<settings>
    <servers>
        <server>
            <id>central</id>
            <username><!-- Central Portal token username --></username>
            <password><!-- Central Portal token password --></password>
        </server>
    </servers>
</settings>
```

The `central` server ID matches the `publishingServerId` configured in
`infra-plane-integration-sdk/pom.xml`. The example is a shape only; it must not
be committed with real values.

GPG credential shape without secrets:

- key identifier shape: `<GPG_KEY_ID>` or the maintainer's full fingerprint;
- private-key location: the maintainer's private GPG keyring or
  hardware/agent-backed key store;
- passphrase handling: interactive GPG agent/pinentry or an approved secret
  store, never a repository file, CI log, issue, or committed Maven settings
  example;
- public-key distribution: the exported public key only, never the private key.

GPG private-key material and passphrases are not repository content. Prefer the
maintainer's normal GPG keyring/agent or an approved secret store rather than
placing plaintext passphrases in project files.

## Release-time version decision

Maven Central requires a non-SNAPSHOT version. This document does not make that
decision and does not edit the POM version for release.

The SDK versions in lockstep with `io.github.dp-3510:core` on the coordinated
`2.0.0-beta-01` development line: the POM declares
`io.github.dp-3510:core:2.0.0-beta-01-SNAPSHOT` and the SDK artifact is
`2.0.0-beta-01-SNAPSHOT`. A release cut should therefore follow core's published
line — for example `2.0.0-beta-01` or a later `2.0.0` — and development should
then move to a new snapshot according to the maintainer's version policy. That
expectation is not a release promise, and the version decision must be made
explicitly together with core's, since the SDK cannot be released against an
unpublished core SNAPSHOT.

The decision must also account for the breaking `2.0.0` migrations recorded in
[CHANGELOG.md](CHANGELOG.md): new Maven coordinates, `io.github.dp3510.core.*`
imports, and the Jackson 3 `tools.jackson.databind.*` types in public
signatures. Strict semantic versioning treats incompatible API changes as
major-version changes for published consumers; keeping the release line at
`2.0.x` can be defended only as a pre-first-public-release/product decision and
must not be described as compatibility with old consumers.

**API-compatibility check (deferred):** core runs a japicmp baseline check in
its release pipeline. The SDK defers the equivalent japicmp gate until the
first published `2.0.0-beta-01` tag exists — there is no published baseline to
diff against before then. Revisit this deferral when the first tag lands.

## Local validation before release

Run the normal verification from the SDK repository root. The SDK builds
against the locally installed core SNAPSHOT, so install core first:

```bash
# inside the core repository checkout
mvn -B -ntp -f core/pom.xml clean install -DskipTests

# inside the infra-plane-integration-sdk repository checkout
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify
```

Then run the documentation gate and the whitespace check:

```bash
bash tools/docs/check-docs.sh
git diff --check
```

For the unsigned release-shape validation (sources, Javadoc, GPG plugin wired
but skipped):

```bash
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml -Prelease -Dgpg.skip=true clean verify
```

The second command intentionally uses the `verify` phase, not `deploy`. It does
not upload to Maven Central. With `gpg.skip=true`, it validates
compilation/tests plus source and Javadoc artifact production without requiring
GPG credentials. It does **not** validate real signatures, Central Portal
authentication, namespace ownership, upload behavior, or portal validation.

For the current snapshot shape, expected local artifacts include:

```bash
test -f infra-plane-integration-sdk/target/infra-plane-integration-sdk-2.0.0-beta-01-SNAPSHOT.jar
test -f infra-plane-integration-sdk/target/infra-plane-integration-sdk-2.0.0-beta-01-SNAPSHOT-sources.jar
test -f infra-plane-integration-sdk/target/infra-plane-integration-sdk-2.0.0-beta-01-SNAPSHOT-javadoc.jar
```

The build also produces a CycloneDX SBOM (`infra-plane-integration-sdk/target/bom.xml`)
attached to the build. Those artifact checks are a dry-run shape check only.
Unsigned artifacts are not publishable release artifacts.

## Real future publication outline — outside this initiative

Only after explicit maintainer approval and completion of all prerequisites:

1. Decide and set a non-SNAPSHOT release version in `infra-plane-integration-sdk/pom.xml`,
   coordinated with the matching core release.
2. Update `CHANGELOG.md` with truthful release notes and the release date only
   when the release is actually being made.
3. Reconfirm the migration, semantic-versioning, namespace, and git-history
   publication decisions.
4. Run the full local validation command set above.
5. Configure real maintainer-controlled GPG and Central Portal credentials
   outside the repository.
6. Run a real signed build and deploy command such as:

   ```bash
   mvn -B -ntp -f infra-plane-integration-sdk/pom.xml -Prelease clean deploy
   ```

7. Because `autoPublish` is not configured in the current POM, review the
   uploaded deployment in the Central Portal and publish manually only after
   portal validation and maintainer review.
8. Record the exact version, commit, date, and validation evidence in the
   maintainer's release notes or approved operational records.

Do not run the real deploy command as a test. It is the publication boundary
and uses real credentials.

## Artifact-content checklist

Before manual portal publication, inspect the produced artifacts and metadata.
The expected shape is:

- main JAR;
- sources JAR;
- Javadoc JAR;
- CycloneDX SBOM attachment (`bom.xml`);
- `.asc` signatures in the real signed build;
- checksums generated for Central publication by the publishing flow;
- required POM metadata: name, description, URL, license, developer, and SCM;
- LICENSE/NOTICE inclusion expectations verified for the distributed artifacts.

The unsigned `-Dgpg.skip=true` validation cannot satisfy the signature,
checksum-upload, portal, or immutability checks. It only reduces avoidable
build-shape risk before credentials are involved.

## Immutability and rollback

Maven Central publication is immutable. Do not expect to edit, delete, or
replace a published artifact because a mistake is discovered later. Rollback
means publishing a corrective later version and clearly documenting the
problem; it does not mean rewriting the original artifact.

## No automation or secrets in this repository

This initiative deliberately does not add a release workflow. Any future
automation must separately address secret storage, branch/tag protection,
manual approval, namespace ownership, GPG key handling, artifact inspection,
portal review, and immutable-publication risk. Contributors must never commit
real tokens, passwords, private keys, GPG passphrases, key-export files, or
secret-bearing `settings.xml` files.
