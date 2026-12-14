# 3. A golden master guards the behaviour

Date: 2026-12-14 · Status: accepted

## Context

The assignment says the behaviour must not change, but the template had no tests. Writing unit
tests for the old classes first would have pinned the very design we wanted to change.

## Decision

`GoldenMasterTest` runs `Main` in a separate JVM (so static state of one run cannot leak into
another) and compares its whole output with `expected-output.txt`, the recorded output of the
original code. The line with the date of the order report is ignored. Every refactoring commit
keeps this test green.

The output was changed on purpose in exactly two places, each in its own commit, and the expected
output was updated in that same commit:

1. The line that printed the database URL, user and password was removed: printing credentials is
   a security flaw, and the database it pointed to never existed.
2. The line with the number of executed queries was removed: there are no queries any more once
   the fake database is gone (ADR 7), so the number described nothing.

## Consequences

- Any change of a cent, a message or the order of the lines fails the build. We saw it fail on a
  deliberate one-cent change before we trusted it.
- The test says *that* something changed, not *where* in the design. The unit tests added later
  answer that.
- A few decisions were taken only to keep the output identical (ADR 5, the order of the event
  subscriptions in `Bookstore`, `HashMap` order in the bestseller report).

## Alternatives rejected

- **Unit tests first, then refactor.** They would have tested `OrderDao` and other classes we were
  about to delete.
- **Approval testing library.** Does the same with an extra dependency; the test is about 50 lines.
