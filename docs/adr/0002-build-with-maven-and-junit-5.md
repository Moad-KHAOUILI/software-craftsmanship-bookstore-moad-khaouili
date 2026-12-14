# 2. Build with Maven and test with JUnit 5

Date: 2026-12-14 · Status: accepted

## Context

The template was compiled by hand (`javac` on a generated `sources.txt`), committed its `.class`
files and had no automated tests: `ManualSmokeTest` printed values for a person to read. We needed
a repeatable build that runs tests and checks the code style on every machine.

## Decision

We use Maven with a standard layout (`src/main/java`, `src/test/java`), Java release 17, JUnit
5.11 and the Surefire plugin. `mvn verify` compiles, runs all tests and checks the code style
(ADR 8). Compiled classes, IDE files (except the code style scheme) and `sources.txt` are no
longer tracked. `ManualSmokeTest` was deleted once the golden master and the unit tests covered
the same flow.

## Consequences

- One command builds and checks everything, also in a future CI pipeline.
- The project now needs Maven; the README says how to install and run it.
- No other libraries are used: no Mockito (hand-written stubs and fakes are short enough), no
  AssertJ.

## Alternatives rejected

- **Gradle.** Equally capable, but the course examples use Maven and its XML is easier to read for
  a reviewer who does not know the build tool.
- **Keep `javac` scripts.** No dependency management, so no JUnit without committing jar files.
- **JUnit 4.** In maintenance only; JUnit 5 has `assertThrows` and lambdas built in.
