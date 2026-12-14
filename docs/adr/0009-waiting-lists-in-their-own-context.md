# 9. Waiting lists and reservations form their own bounded context

Date: 2026-12-14 · Status: accepted

## Context

The extension lets customers wait for a sold-out book and holds a copy for them when it comes back.
It touches stock (hold a copy), customers (whom to tell) and the catalog (does the book exist).

## Decision

A new context `waitlist` (a supporting subdomain) with two aggregates:

- `WaitingList`, one per book: the queue of `Waiter`s, first come first served;
- `Reservation`: one copy held for one customer until a deadline, then collected or expired.

They are separate aggregates because they change for different reasons and at different times: the
queue changes when customers join, a reservation when its customer comes or its deadline passes.
A reservation keeps a copy of the waiter, not a reference to the list.

The context reaches the others only through three ports in its `application` layer
(`WarehouseStock`, `CustomerDirectory`, `BookListing`), implemented by adapters in its
`infrastructure`. It reacts to `StockReplenished` and `OrderCancelled`, and raises `CopyReserved`
and `ReservationExpired`, which the notification context turns into e-mails. Time comes from an
injected `Clock`; the hold period is 48 hours.

## Consequences

- The waiting list can be tested with fakes for the three ports, and end to end with a clock the
  test controls.
- Collecting a reservation puts the copy back on sale for the customer's order; between the two
  calls another customer could buy it. Acceptable in a single-threaded shop; a real shop would turn
  the reservation into a cart item in one step.
- Expiry runs when `expireOverdueReservations` is called; a scheduler must call it in production.

## Alternatives rejected

- **A waiting list inside `StockItem`.** Mixes warehouse counts with customer queues; stock would
  then need customer e-mail addresses.
- **Inside `sales` as a "pre-order".** A pre-order is paid upfront; a reservation is not.
- **One aggregate holding both queue and reservations.** Every expiry would lock the whole queue.
