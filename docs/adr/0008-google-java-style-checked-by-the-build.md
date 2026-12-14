# 8. Google Java Style, checked by the build

Date: 2026-12-14 · Status: accepted

## Context

The template had no agreed style and nothing that checked one: it used 4-space indentation and
long lines, and its code style scheme was not in the repository. A style that is only written down
drifts.

## Decision

We follow the Google Java Style Guide without changes. The build applies it with Spotless and
google-java-format 1.25.2: `mvn verify` fails on a badly formatted file and `mvn spotless:apply`
fixes it. `.idea/codeStyles` holds the same settings for IntelliJ. The whole code base was
reformatted in one commit that changes nothing else.

## Consequences

- No style discussions in reviews; the formatter decides.
- The reformat commit is large but pure; `git blame --ignore-rev` can skip it.

## Alternatives rejected

- **Checkstyle with the Google rules.** Reports problems but does not fix them.
- **The IntelliJ scheme only.** Depends on every developer pressing *Reformat*.
