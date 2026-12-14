# Architecture

The bookstore is one Java program, split into bounded contexts that talk to each other through
domain events. This document describes the contexts, how they depend on each other, and the words
we use. The reasons behind it are in the [ADRs](adr) and the [report](REPORT.md).

The diagrams are written as code ([Mermaid](https://mermaid.js.org)), so they live in git next to
the code they describe and GitHub draws them.

## 1. System context (C4 level 1)

```mermaid
%%{init: {"flowchart": {"htmlLabels": false}}}%%
flowchart TB
  customer["Customer<br/>[Person]<br/>Buys books, or waits<br/>for a sold-out book"]
  staff["Shop staff<br/>[Person]<br/>Adds books, restocks,<br/>reads the reports"]
  bookstore["Bookstore<br/>[Software system]<br/>Catalog, carts, orders, invoices,<br/>shipments, stock, waiting lists"]
  payment["Payment provider<br/>[External system]<br/>Charges cards and PayPal, refunds<br/>Legacy API v1.3"]
  mail["Mail server<br/>[External system]<br/>Delivers e-mails<br/>In this version: the console"]
  carriers["Carriers<br/>[External system]<br/>bpost, PostNL, DHL<br/>deliver the parcels"]

  customer -- "orders books,<br/>joins waiting lists" --> bookstore
  staff -- "manages catalog and stock,<br/>reads reports" --> bookstore
  bookstore -- "charges and refunds" --> payment
  bookstore -- "sends confirmations<br/>and reservations" --> mail
  bookstore -- "prints labels with<br/>a tracking code for" --> carriers

  classDef person fill:#08427b,stroke:#052e56,color:#fff
  classDef system fill:#1168bd,stroke:#0b4884,color:#fff
  classDef external fill:#8a8a8a,stroke:#6b6b6b,color:#fff
  class customer,staff person
  class bookstore system
  class payment,mail,carriers external
```

## 2. Containers (C4 level 2)

There is a single container: the Java application. Everything is stored in memory; the
repositories are interfaces, so a database can replace them without changing the domain
([ADR 0007](adr/0007-in-memory-repositories.md)).

```mermaid
%%{init: {"flowchart": {"htmlLabels": false}}}%%
flowchart TB
  customer["Customer<br/>[Person]"]
  subgraph boundary["Bookstore [software system]"]
    app["Bookstore application<br/>[Container: Java 17]<br/>Bounded contexts wired by<br/>an in-process event bus"]
    memory[("In-memory repositories<br/>[Container: Java collections]<br/>One repository per aggregate")]
  end
  payment["Payment provider<br/>[External system]<br/>LegacyPaymentGatewayClient"]

  customer -- "uses" --> app
  app -- "saves and loads aggregates" --> memory
  app -- "charges and refunds<br/>(Java calls through an adapter)" --> payment

  classDef person fill:#08427b,stroke:#052e56,color:#fff
  classDef system fill:#1168bd,stroke:#0b4884,color:#fff
  classDef external fill:#8a8a8a,stroke:#6b6b6b,color:#fff
  class customer person
  class app,memory system
  class payment external
```

## 3. Components: the bounded contexts (C4 level 3)

Every context has the same layers: `domain` (aggregates, value objects, events, repository
interfaces), `application` (use cases and ports) and `infrastructure` (repositories and adapters).
`Bookstore`, the composition root, is the only class that knows them all.

```mermaid
%%{init: {"flowchart": {"htmlLabels": false}}}%%
flowchart TB
  subgraph core["Core domain"]
    sales["sales<br/>Cart, Order,<br/>OrderPricing"]
  end
  subgraph supporting["Supporting subdomains"]
    catalog["catalog<br/>Book, PriceRule"]
    customers["customers<br/>Customer"]
    inventory["inventory<br/>StockItem"]
    shipping["shipping<br/>Shipment, Carrier"]
    waitlist["waitlist<br/>WaitingList,<br/>Reservation"]
    reporting["reporting<br/>OrderReport"]
  end
  subgraph generic["Generic subdomains"]
    billing["billing<br/>Invoice"]
    notification["notification<br/>e-mails"]
  end
  payment[("payment provider<br/>(external)")]

  sales -- "prices, buyer details, stock" --> catalog & customers & inventory
  sales -. "order events" .-> inventory & shipping & billing & notification & customers & waitlist
  billing -. "InvoicePaid" .-> sales
  catalog -. "BookAddedToCatalog" .-> inventory
  inventory -. "StockReplenished" .-> waitlist
  waitlist -. "CopyReserved,<br/>ReservationExpired" .-> notification
  waitlist -- "ports and adapters" --> inventory
  reporting -- "reads" --> sales & inventory
  billing -- "anti-corruption layer" --> payment
```

Solid arrows are direct calls (a query or a port), dotted arrows are domain events; which order
event reaches which context is in the table of section 5. The events
are published on a synchronous in-process bus ([ADR 0006](adr/0006-domain-events-on-a-synchronous-bus.md));
the order of the subscriptions in `Bookstore` is the order of the reactions.

### The path of a request: placing an order

```mermaid
sequenceDiagram
  participant Main as Main (caller)
  participant OS as OrderService<br/>sales.application
  participant O as Order<br/>sales.domain
  participant P as PaymentService<br/>billing.application
  participant A as LegacyPaymentGatewayAdapter<br/>billing.infrastructure
  participant R as OrderRepository<br/>(in memory)
  participant Bus as EventBus

  Main->>OS: placeOrder(PlaceOrderCommand)
  OS->>OS: load customer and cart, check stock and prices
  OS->>O: Order.place(id, buyer, lines, delivery, payment, coupon, pricing)
  O-->>OS: order with its amounts (NEW)
  OS->>P: chargeAtCheckout(email, card, total)
  P->>A: charge(...)
  A-->>P: PaymentResult (accepted, transaction id)
  OS->>O: confirm(transaction id)
  Note over O: status PAID, raises OrderPlaced
  OS->>R: save(order)
  OS->>Bus: publish(OrderPlaced)
  Note over Bus: inventory reserves, billing issues the invoice,<br/>shipping creates the shipment, notification mails,<br/>customers earn loyalty points
  OS-->>Main: order
```

A refused payment throws before anything is saved or published, so no other context reacts to an
order that does not exist.

### Context map

| Upstream → downstream | Relationship | How |
|---|---|---|
| sales → billing, shipping, inventory, notification, customers | Published language | Order events in `sales.domain` |
| billing → sales | Published language | `InvoicePaid` |
| catalog, inventory, customers → sales | Customer/supplier | `sales` calls their application services for prices, stock and buyer details, and copies what it needs into the order (snapshot) |
| payment provider → billing | **Anti-corruption layer** | `LegacyPaymentGatewayAdapter` translates `txn_stat`, `err_cd`, `amt_cents` into `PaymentResult` |
| inventory, customers, catalog → waitlist | Conformist behind ports | `WarehouseStock`, `CustomerDirectory`, `BookListing` and their adapters |
| everyone ↔ shared | **Shared kernel** | `Money`, `Isbn`, `Address`, `Country`, `EmailAddress`, ids, `DomainEvent`, `EventBus` |

### Subdomains

- **Core: sales.** Pricing an order (discount per customer type, coupons, VAT per country,
  shipping by weight and destination) is what the shop competes on.
- **Supporting:** catalog, inventory, customers, shipping, reporting and the **waitlist**
  extension. Needed and specific to a bookstore, but not what sets it apart.
- **Generic:** billing (payments are bought from a provider) and notification (sending mail).

## 4. Aggregates and their invariants

| Aggregate (root) | Context | Invariants it guards |
|---|---|---|
| `Order` | sales | at least 1 and at most 20 lines; amounts computed once at placement; status moves one step at a time (`OrderStatus.canMoveTo`); cannot be cancelled once shipped or twice |
| `Cart` | sales | one item per book; quantity is positive |
| `Book` | catalog | price is never negative; the price comes from its `PriceRule` |
| `StockItem` | inventory | cannot reserve more than available; available = on hand − reserved |
| `Customer` | customers | has a name and a valid e-mail address; earns 1 loyalty point per 10 EUR |
| `Invoice` | billing | amounts copied from the order; paid once; refunded only when paid |
| `Shipment` | shipping | carrier follows from the destination; tracking code is fixed at creation |
| `WaitingList` | waitlist | first come first served; a customer waits once per book |
| `Reservation` | waitlist | one copy held until a deadline; collected only before it, expired only after it |

Aggregates refer to each other by id (`CustomerId`, `OrderId`, `Isbn`), never by object. An order
keeps a snapshot of what it needs (title, unit price, weight, buyer name and address), so a later
change of price or address does not change a placed order.

## 5. Domain events

| Event | Raised by | Handled by |
|---|---|---|
| `BookAddedToCatalog` | `CatalogService` | inventory registers the first stock |
| `OrderPlaced` | `Order.confirm` | inventory reserves, billing issues the invoice, shipping creates the shipment, notification confirms, customers earn points |
| `InvoicePaid` | `Invoice.pay` | sales marks the order paid |
| `OrderShipped` | `Order.advanceTo` | shipping hands over to the carrier, inventory ships out |
| `OrderDelivered` | `Order.advanceTo` | shipping marks delivered |
| `OrderCancelled` | `Order.cancel` | billing refunds, inventory releases, notification tells, waitlist offers the copies |
| `StockReplenished` | `StockItem.restock` | waitlist holds copies for waiting customers |
| `CopyReserved` | `Reservation` (on creation) | notification tells the customer until when |
| `ReservationExpired` | `Reservation.expire` | notification tells the customer |

## 6. Design patterns

Each pattern answers a smell in the original code; the report gives the smell and the
alternatives.

| Pattern | Kind | Where | Instead of |
|---|---|---|---|
| Factory Method | creational | `Order.place` | a public constructor that left the totals to the caller |
| Factory | creational | `ReservationFactory` (extension) | callers computing the deadline themselves |
| Builder | creational | `PlaceOrderCommand.Builder` | seven positional parameters, two of them booleans |
| Adapter / ACL | structural | `LegacyPaymentGatewayAdapter`; the three waitlist adapters | provider field names in two services |
| Decorator | structural | `SeasonalDiscount` around another `PriceRule` | the `SeasonalDiscountedBook extends DiscountedBook` subclass chain |
| Strategy | behavioural | `DiscountPolicy`, `PriceRule`, `Carrier`, `Country.vatRate` | `if`/`else` chains copied over services |
| Observer | behavioural | `EventBus` and the domain events | services calling five other services directly |
| Template Method | behavioural | `OrderReport` with `TextOrderReport`, `CsvOrderReport` | two copies of the same report loop |

Not used on purpose: **State** for `OrderStatus` and `ReservationStatus`. Each has a handful of
statuses and its transitions fit in one `switch`; classes per state would add files without
removing a conditional. Revisit if a status gets behaviour of its own.

## 7. Glossary (ubiquitous language)

| Term | Meaning | Replaces in the old code |
|---|---|---|
| **Book** | A title the shop sells, identified by its ISBN | article, `titel` |
| **Customer** | A person registered with the shop | client, user |
| **Customer type** | NORMAL, STUDENT, GOLD or STAFF; decides the discount | `type` string |
| **Cart** | The books a customer has picked but not ordered | |
| **Order** | A cart that was checked out; has lines, amounts and a status | |
| **Order line** | One book in an order, with quantity and unit price at the time of ordering | |
| **Order status** | NEW, PAID, SHIPPED, DELIVERED, CANCELLED | `"P"`, `"S1"`, `"DONE"`, `"CANC"` (kept only as display codes) |
| **Subtotal / discount / VAT / shipping cost / total** | The amounts of an order, in that order of calculation | |
| **Invoice** | The bill for one order; OPEN, PAID or REFUNDED | |
| **Shipment** | The parcel of one order, with carrier and tracking code | |
| **Stock: on hand / reserved / available** | Copies in the warehouse / held for orders and reservations / the difference | `aantal`, `stock` on the book |
| **Waiting list** | The customers waiting for a sold-out book, first come first served | (new) |
| **Reservation** | A copy held for one waiting customer until a deadline | (new) |
| **Hold period** | How long a reservation lasts: 48 hours | (new) |
| **Collect** | The customer comes for the held copy | (new) |
