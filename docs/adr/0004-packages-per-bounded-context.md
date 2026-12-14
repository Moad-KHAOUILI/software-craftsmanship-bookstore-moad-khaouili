# 4. One package per bounded context, layered inside

Date: 2026-12-14 · Status: accepted

## Context

The template grouped classes by technical kind: `model`, `services`, `dao`, `util`. A change to
billing touched four packages, and nothing stopped a model class from calling the fake database.

## Decision

The top-level packages are the bounded contexts: `catalog`, `inventory`, `customers`, `sales`,
`billing`, `shipping`, `notification`, `reporting`, `waitlist`, plus a small shared kernel
`shared`. Inside each, three layers:

- `domain`: aggregates, value objects, events and repository interfaces; depends only on
  `shared.domain` and on events or value objects of other contexts;
- `application`: use cases and ports; may use domains, never infrastructure;
- `infrastructure`: repository implementations and adapters.

`ArchitectureTest` fails the build when a `domain` class imports `application` or
`infrastructure`, when an `application` class imports `infrastructure`, or when a class in either
layer writes to the console. `Bookstore` (the composition
root) is the only class that creates infrastructure objects.

## Consequences

- A context can be read, tested and later extracted on its own.
- Some contexts are small (reporting has no domain package); we accept that for a uniform layout.
- A rule checked by a test cannot erode silently.

## Alternatives rejected

- **Packages by layer** (`domain`, `application`, `infrastructure` at the top). Keeps the
  dependency rule visible but scatters each context over three trees.
- **Maven modules per context.** The compiler would enforce the boundaries, but at the cost of
  nine `pom.xml` files for a code base of this size. The test is enough for now.
- **ArchUnit.** A better architecture test, but one more dependency for two rules.
