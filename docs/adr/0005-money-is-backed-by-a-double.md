# 5. Money is a value object backed by a double

Date: 2026-12-14 · Status: accepted

## Context

The template computed every amount with raw `double`s and rounded them in many places through
`Utils.round2` (`Math.round(x * 100.0) / 100.0`) and `Utils.formatMoney` (`String.format("%.2f")`). Money is normally represented with `BigDecimal`
or a number of cents.

Exact decimal arithmetic rounds at different points than the original double arithmetic. That
risks moving a cent somewhere in the golden master (ADR 3), which would be a behaviour change
hidden inside a refactoring.

## Decision

`Money` is an immutable value object in the shared kernel with `plus`, `minus`, `times`,
`dividedBy`, `rounded()` (to cents, half up) and `formatted()` ("73.45 EUR"). Inside, it keeps a
`double` and does not round until `rounded()` or `formatted()` is called, exactly as the original
code did. Two amounts are equal when they are the same number of cents.

## Consequences

- The output is identical to the original, and all money code goes through one class.
- Switching to `BigDecimal` later is a change inside `Money` plus an expected-output update, made
  as a separate, deliberate behaviour change.
- Equality compares whole cents, so amounts that differ by less than half a cent are equal. Tests
  that need the exact unrounded value use `toDouble()` with a delta.

## Alternatives rejected

- **`BigDecimal` now.** Correct, but would mix a behaviour change into the refactoring.
- **`long` cents.** Same problem: rounding at every step changes some totals.
- **Keep raw doubles.** Leaves the primitive obsession and the scattered rounding in place.
