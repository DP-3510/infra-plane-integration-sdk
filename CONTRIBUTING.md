# Contributing

## Requirements

- Java 21
- Maven 3.8+

## Build and test

From the SDK repository root:

```bash
mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify
```

The build enforces `-Xlint:all -Werror`, runs JUnit tests, and produces a JaCoCo coverage report at
`infra-plane-integration-sdk/target/site/jacoco/index.html`.

## Development rules

- Keep the project Java 21 compatible.
- Preserve the DP-3510 coding style used in the existing source.
- Use `ProcessingResult<T>` for operational failures instead of throwing exceptions across module
  boundaries.
- Do not introduce a logging framework for core output unless the logging architecture is changed
  deliberately and documented.
- Do not print secrets, tokens, passwords, private keys, or secret-bearing objects.
- Add or update tests for behavior changes.
- Update documentation when behavior, configuration, commands, or public APIs change.
- Keep commits small and logically separated: implementation, integration/refactoring, tests, and
  documentation should not be mixed unnecessarily.

## Before submitting

1. Run `mvn -B -ntp -f infra-plane-integration-sdk/pom.xml clean verify` from the SDK repository root.
2. Run `bash tools/docs/check-docs.sh` when documentation or examples changed.
3. Check `git diff --check`.
4. Confirm documentation still matches behavior.
5. Confirm no secrets or environment-specific local files are included.

## Reporting issues

Include the SDK version, Java version, operating system, relevant configuration keys (never secret
values), expected behavior, actual behavior, and a minimal reproduction.
