# 6. Contexts react to domain events on a synchronous in-process bus

Date: 2026-12-14 · Status: accepted

## Context

In the template, `OrderService.placeOrder` called billing, shipping, inventory, the customer and
the e-mail sender itself: one method knew five contexts, and adding a reaction meant editing it.

## Decision

Aggregates record domain events (`AggregateRoot.raise`); the application service publishes them on
the `EventBus` after saving the aggregate. Other contexts subscribe in the composition root
(`Bookstore`). `InMemoryEventBus` delivers every event synchronously, in the same thread, to the
handlers in the order they subscribed.

## Consequences

- The publisher does not know who listens; the waiting list was added without touching `sales` or
  `inventory` code apart from raising one more event.
- Synchronous delivery keeps the output order fixed, which the golden master needs, and a failing
  handler fails the use case, as before. There is no eventual consistency to reason about.
- The order of the subscriptions is now behaviour. It lives in one method, with a comment.
- No transaction spans the handlers: if one throws halfway, earlier handlers have run. The
  original code had the same property.

## Alternatives rejected

- **Direct calls between services**: the coupling we wanted to remove.
- **Asynchronous bus or message broker**: real decoupling in time, but the output order would no
  longer be deterministic, and it needs infrastructure the project does not have.
- **Spring application events**: same idea, with a framework the project does not use.
