# 7. Repositories are interfaces in the domain with in-memory implementations

Date: 2026-12-14 · Status: accepted

## Context

The template had a `Database` singleton that pretended to be MySQL (it counted "queries" and
printed a connection string) and a DAO per table, called from services and from model classes.
Nothing was ever stored outside memory.

## Decision

Each aggregate has a repository interface in its `domain` package, named after the collection
(`OrderRepository`, `StockRepository`, ...), with the operations the use cases need and nothing
more. The implementations in `infrastructure` keep the aggregates in a `LinkedHashMap` (so
listings keep insertion order) and hand out the ids. `Database`, the DAOs and the query counter
were deleted.

## Consequences

- The domain no longer depends on persistence; tests use the real in-memory repositories instead
  of mocks.
- A database can be added later as another implementation of the same interfaces.
- Data is lost when the program stops, as it was before.

## Alternatives rejected

- **Keep the DAOs behind interfaces.** They were organised per table, not per aggregate, and let
  callers change part of an aggregate without its root.
- **A generic `Repository<T, ID>`.** Saves a few lines, but every aggregate would expose finders it
  does not need.
