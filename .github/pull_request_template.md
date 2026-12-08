## What this PR does

<!-- One or two sentences. -->

## Checklist

- [*] The project is a Maven project: `pom.xml`, `src/main/java`, `src/test/java`
- [*] JUnit Jupiter is a dependency in **test** scope
- [*] `target/` is in `.gitignore`, and no build output is committed
- [*] `mvn test` passes on my machine
- [*] At least 8 tests, including: a boundary case, an `assertThrows` that checks the message, and a `@ParameterizedTest`
- [*] Issue #1 is fixed, with a test that failed before the fix and passes after it

## How to run

```
mvn test
```

## Proof

<!-- Paste a screenshot of the green test run, or the "Tests run: X, Failures: 0" line. -->

Fixes #1
![img.png](img.png)
