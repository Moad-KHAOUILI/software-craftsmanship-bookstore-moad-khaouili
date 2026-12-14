# 1. Record architecture decisions

Date: 2026-12-14 · Status: accepted

## Context

The code base is refactored in many small steps. A step that looks strange later (why is Money
backed by a double?) needs its reason close to the code, longer than the commit message that
introduced it.

## Decision

We keep Architecture Decision Records in `docs/adr`, one Markdown file per decision, numbered in
order, in the format of Michael Nygard: context, decision, consequences, and the alternatives we
rejected. A decision that is replaced is not deleted; its status says which ADR replaced it.

## Consequences

- Reviewers find the reason for a structural choice without reading the whole history.
- An ADR costs a few minutes; we write one only for decisions that are expensive to reverse or
  surprising to a newcomer, not for every refactoring step (those are in the commit messages and
  the decision log of the report).

## Alternatives rejected

- **Only commit messages.** They explain one step, not a decision that spans many commits.
- **A wiki.** It drifts away from the code and is not reviewed with it.
