# Team report

Team: Moad Khaouili (team of one). Course: Software Craftsmanship 2026-27, UCLL.

This report says what the code looked like, what we changed, how and why, what we rejected and where we ran out of time. The documentation for the next developer is in the [README](https://github.com/Moad-KHAOUILI/software-craftsmanship-bookstore-moad-khaouili/blob/main/README.md), the [architecture document](https://github.com/Moad-KHAOUILI/software-craftsmanship-bookstore-moad-khaouili/blob/main/docs/ARCHITECTURE.md) and the [ADRs](https://github.com/Moad-KHAOUILI/software-craftsmanship-bookstore-moad-khaouili/blob/main/docs/adr).

## 1. What we started from

The template is a bookstore backend of 37 classes in technical packages: models, services, dao and util, plus the payment provider's client in external. It works, and Main prints the result of seven scenarios. Reading it with the course decks open, we found:

An anemic model. The model classes were getters and setters. All behaviour sat in services; OrderService.placeOrder was about 200 lines that priced, built, paid, shipped, mailed and logged an order, assembling it one setter at a time.

No boundaries. Order held Customer and Book objects, Customer held its orders, two services wrote orders through the same DAO, and model classes could reach the Database singleton.

Copied rules. The VAT table was copied into four classes (one copy had drifted), the shipping rules into two, and the total into three.

Primitive obsession. Money as double with rounding everywhere, ISBN, e-mail and a five-string address validated again in each service, status as two-letter codes, the customer type and the carrier as strings.

Leaking third-party names. The payment client's txn_stat, err_cd and amt_cents were read in both OrderService and BillingService.

A fake database that printed a production password and counted "queries" on a map.

Noise. A speculative PriceHistoryTracker, commented-out HTML, an interface that forced SMS, push, fax and letter on an e-mail sender, unused settings, feature flags and an SMTP password.

Three names for one person (customer, client, user), a book that was also an "article", and Dutch fields (titel, aantal).

No tests. ManualSmokeTest printed three numbers for a person to read.

## 2. How we worked

1. Make the behaviour checkable first. A Maven build, then GoldenMasterTest, which runs Main in its own JVM and compares the output with expected-output.txt. We checked that it fails on a one-cent change before we trusted it ([ADR 3](https://github.com/Moad-KHAOUILI/software-craftsmanship-bookstore-moad-khaouili/blob/main/docs/adr/0003-golden-master-as-a-characterisation-test.md)).
2. Style before structure. The code style scheme, the formatter in the build, then one commit that only reformats, so later diffs show real changes only.
3. Remove before you move. Dead code, speculative generality and noise went first: less code to restructure.
4. One hat per commit. A commit either restructures (golden master unchanged) or changes behaviour. Each behaviour change is its own commit whose message starts with "Deliberate behaviour change" and says whether the golden master covers it.
5. Name the move. Commit messages name the smell and the refactoring move, so the history is the first half of the decision log.
6. Green at every commit. mvn verify (tests, golden master, style check) passed before each commit.

One commit breaks rule 6's spirit of small steps: Restructure the model into aggregates that publish domain events (ebe2050). The old classes referenced each other in a cycle (order → customer → orders, both services → one DAO), so converting one context to aggregates with ids broke the others; there was no intermediate state that compiled and kept the output identical without writing throw-away adapters for every class. We prepared it with smaller commits (shared kernel value objects, ids, event bus, all tested before they were used) and then made the switch in one green commit with a long message listing every move in it. We would rather have had five commits there, and say so.

## 3. Decision log

One line per item: the smell or violation → the move → the reason. Commit ids in brackets.

### 3.1 Domain-driven design

| Smell / violation | Move | Reason |
| --- | --- | --- |
| Packages named after technical roles (dao, models, services, util) | Move every class into a package per bounded context, with domain / application / infrastructure inside (a890574) | The structure should reveal the business first; a change to billing should stay in billing ([ADR 4](https://github.com/Moad-KHAOUILI/software-craftsmanship-bookstore-moad-khaouili/blob/main/docs/adr/0004-packages-per-bounded-context.md)) |
| Anemic model: all behaviour in services | Move behaviour into aggregates: Order.place, advanceTo, cancel; Cart.add; StockItem.reserve; Invoice.pay (ebe2050) | The class that owns the data enforces its rules; services only orchestrate |
| Order lines reachable and changeable without their order; "total = sum of lines" enforced by nobody | Order lines become value objects inside Order; Order.place computes all amounts once (ebe2050) | The root guards the invariant; nobody can change a line behind its back |
| Aggregates holding each other (Order → Customer, Book; Customer → orders) | Reference by id (CustomerId, OrderId, Isbn) and snapshot what the order needs (Buyer, title, unit price, weight) (f5c55af, ebe2050) | Aggregate rule 1; a later price change must not change a placed order |
| Stock kept twice (Book.stock and StockItem.aantal), synchronised by hand | Remove Book.stock; available = on hand − reserved, in inventory only (ebe2050) | One source of truth; the duplication was a bug waiting to happen |
| Repositories (DAOs) per table, used by the model, implemented by a fake MySQL singleton | Repository interface per aggregate in the domain, in-memory implementation in infrastructure; Database deleted (ebe2050) | Dependency rule: the domain compiles without persistence ([ADR 7](https://github.com/Moad-KHAOUILI/software-craftsmanship-bookstore-moad-khaouili/blob/main/docs/adr/0007-in-memory-repositories.md)) |
| placeOrder, payInvoice, cancelOrder calling five other contexts directly | Domain events (OrderPlaced, InvoicePaid, OrderShipped, OrderDelivered, OrderCancelled, BookAddedToCatalog) on an event bus, subscriptions in the composition root (f5c55af, ebe2050) | The publisher no longer knows who reacts; adding a reaction touches no publisher ([ADR 6](https://github.com/Moad-KHAOUILI/software-craftsmanship-bookstore-moad-khaouili/blob/main/docs/adr/0006-domain-events-on-a-synchronous-bus.md)) |
| Money, ISBN, e-mail, address as primitives, validated in several services | Value objects Money, Isbn, EmailAddress, Address, Country in the shared kernel (3a4083f, f5c55af) | Validate once, at construction; a type the compiler checks |
| Three names for a customer, "article" for a book, Dutch fields, two-letter status codes | One language: Customer, Book, title, onHand, OrderStatus enum; the codes stay only for display; glossary in the architecture document (ebe2050) | A domain expert should be able to read the code |
| Payment provider's field names in two services | Anti-corruption layer: PaymentProvider port in billing, LegacyPaymentGatewayAdapter in infrastructure (ebe2050) | A provider change touches one class |

Not done: a Quantity value object. Quantities are checked in the two places they are entered (Cart.add, StockItem), and a type would only wrap "greater than zero". We judged it YAGNI.

### 3.2 Principles

| Smell / violation | Move | Reason |
| --- | --- | --- |
| Speculative generality: PriceHistoryTracker never used | Delete (f94dfd5) | YAGNI; git remembers it |
| Commented-out HTML report | Delete (7ce3256) | Nobody knew if it still compiled |
| ISP / refused bequest: NotificationGateway forced SMS, push, fax and letter, implemented by throwing | Shrink the interface to sendEmail (36081c4) | Clients should not depend on methods they do not use |
| Dead code that leaked a secret: SMTP settings and password | Delete (ef8360f) | Unused, and a password does not belong in the source |
| Unused settings and feature flags, with a false comment about an admin panel | Delete (6ed5f91) | A lying comment is worse than none |
| Dead methods (a third copy of the order total, unused finders, isLowStock, ...) | Delete after searching for callers (39ad04a) | Less code to refactor and to misread |
| Shotgun surgery / DRY: VAT table copied in three services | Replace conditional with a lookup in Country.vatRate() (60dc427) | A new country is one line in one file |
| Duplicated rules: shipping recomputed by ShippingService | Copy the cost from the order (60dd230) | The shipment and the order cannot disagree |
| Long method, divergent change: 200-line placeOrder | Extract class OrderPricing with a PriceBreakdown result (99eefbc) | Pricing changes for different reasons than checkout |
| Switch on a type code: discount per customer type | Replace conditional with polymorphism: DiscountPolicy per CustomerType (30a8cca) | A new customer type is one class and one map entry; open/closed |
| Change preventer: carrier choice in the middle of createShipment | Replace type code with class: Carrier enum (76d4cf2) | A new carrier or destination edits one enum |
| Refused bequest / LSP: DiscountedBook and SeasonalDiscountedBook overrode getPrice so a Book no longer promised its list price | Replace inheritance with composition: Book has a PriceRule (ebe2050) | Composition over inheritance; rules can be combined |
| DIP: services created their DAOs and reached for the Logger and Database singletons | Constructor injection, one composition root Bookstore (f5c55af, ebe2050) | Services can be tested with other implementations; no global state |
| Long parameter list, two unnamed booleans: placeOrder(…7 args…) | Introduce parameter object PlaceOrderCommand with a builder (3bfe777) | Swapping giftWrap and priority compiled silently |
| Long parameter list, data clump: register with eight strings | Introduce parameter object Registration with an Address (38bc9cc) | Zip code and city could be swapped unnoticed |
| Duplicated skeleton: text and CSV report | Form Template Method (382fe7c) | The loop and the total exist once |
| Dependency rule: an application service (PaymentService) printed its receipt with System.out | Move the receipt behind a PaymentReceipts port, printed by ConsoleReceipts in infrastructure; ArchitectureTest now forbids console output in domain and application (bd4e960) | The use case should not decide the output medium; found in a final self-review |
| Long method: placeOrder still mixed the payment decision into the order flow | Extract method chargeIfPaidAtCheckout (5f35988) | The method reads as its steps; the rule gets a name |
| Our own naming rule broken by one-letter lambda parameters | Rename them after what they hold (9d4ea71, acba89f) | A rule we state in the README must hold in the code |

Left apart on purpose (DRY is a question): OrderNotifications and WaitlistNotifications both build an e-mail body, and the in-memory repositories look alike. They would not change together: a new mail does not change the order mail, and a generic repository would give every aggregate finders it does not need ([ADR 7](https://github.com/Moad-KHAOUILI/software-craftsmanship-bookstore-moad-khaouili/blob/main/docs/adr/0007-in-memory-repositories.md)).

### 3.3 Design patterns

| Smell | Pattern | Alternative we rejected, and why |
| --- | --- | --- |
| Long conditionals for discount, VAT, carrier | Strategy (DiscountPolicy), lookup in a value object (Country), enum with behaviour (Carrier) | Full Strategy classes for VAT and carrier: they are data (a rate, a prefix), not behaviour; a class each would be ceremony |
| Inheritance chain for discounted books | Strategy + Decorator (PriceRule, PercentageDiscount, SeasonalDiscount) | A subclass per combination: grows with every new discount |
| Everything that happens when an order is placed/paid/shipped/cancelled | Observer (domain events, EventBus) | Direct calls (the coupling we removed); an async broker (no deterministic output order) |
| Provider field names in two services | Adapter / anti-corruption layer | Wrapping only the map access in a helper: the names would still be known by our services |
| Order assembled with setters in a long method | Factory Method Order.place | Public constructor: the caller could pass totals that do not match the lines |
| placeOrder parameter list | Builder for PlaceOrderCommand | Overloads per combination of options: 2⁴ variants |
| Two copies of the report loop | Template Method (OrderReport) | Strategy for the row format: also works, but the skeleton has three hooks (header, row, footer) that always change together; inheritance is simpler here |
| Not used: State for OrderStatus | An enum with canMoveTo and two guard clauses in Order | Five states with one transition each: classes per state would add files and no clarity (KISS). We would revisit it if a status got behaviour of its own |

Extension patterns are in section 5.

### 3.4 Documentation

| Smell | Move | Reason |
| --- | --- | --- |
| Four-line README, one line misleading ("configure MySQL") | New README: what, build, run, test, layout, style guide | A stranger can act on it |
| No architecture document, no diagram, no decisions | ARCHITECTURE.md with C4 diagrams as Mermaid code, context map, aggregates, events, glossary; nine ADRs with rejected alternatives | Diagrams as code are reviewed with the code |
| Comments that restate the code, a TODO from 2019, a note about a dashboard nobody built | Deleted; the BOOK-233 TODO resolved with the change it asked for (30a8cca) | Noise hides the comments that matter |
| No doc comments on the public surface | Javadoc on every public type and on the operations of the services and aggregates: what it does, what it needs, what it throws. Plain accessors have none | The next reader should not have to read the body |

### 3.5 Testing

| Smell | Move | Reason |
| --- | --- | --- |
| ManualSmokeTest: slow, not self-validating, needs a human | Golden master as an automated characterisation test, then delete the smoke test (d27ee8b, ebe2050) | It guarded every refactoring step |
| No unit tests | Unit tests per aggregate, value object, pricing rule and service; one behaviour per test, sentence names, Arrange/Act/Assert (1291563, 975008f) | They say where a change broke something, which the golden master cannot |
| Tests coupled to mocks of our own classes | Real domain objects and in-memory repositories; a stub only for the payment provider and a recording fake for the logger | The cheapest double that works; tests survive refactoring |
| Time-dependent logic (report date, reservation deadline) | Inject a Clock; tests use a fixed or a movable clock | Deterministic tests |
| A dependency rule that only lives in a document | ArchitectureTest fails the build on a forbidden import or on console output outside infrastructure | A rule nobody checks erodes |

### 3.6 Revisits

Packages first, model later. We moved the anemic classes into context packages (a890574) before reshaping them. It made the boundaries visible early, but the classes in sales.domain were still DAOs' data bags for a while. Done again, we would move each context when converting it.

Bestseller report order. After the restructure the golden master failed on one line: a bestseller row moved. We had counted copies with HashMap.merge; the original used get + put. Both give the same counts, but in a hash collision bucket they insert in a different order. We went back to put with a comment. Lesson: iteration order of a HashMap is behaviour when it is printed. A sorted report would be better, but that is a behaviour change we did not want to hide in a refactoring.

## 4. Behaviour changes

The golden master covers Main. Changes outside what Main exercises are not caught by it, so we list every one we know of.

| Change | Why | Covered by the golden master? |
| --- | --- | --- |
| The line with the database URL, user and password is no longer printed (9904671) | Published a password; the database did not exist | Yes, expected output updated in the same commit |
| The query count line is no longer printed (c97eba9) | It counted map lookups of a fake database, and would freeze the persistence structure | Yes, idem |
| The cart uses the same VAT table as the order (299c994) | The cart's copy lacked the US: a US customer saw 21 % in the cart and paid 7 % | No (Main has no US customer) |
| An unknown shipping method is refused (edb0f76) | "EXPRES" was charged the standard rate and still shipped | No |
| Registration uses the checkout e-mail rule (d1f24b5) | A customer registered as a@b.c could never order | No |
| The invoice copies its amounts from the order instead of recomputing them (ebe2050) | Two calculations that must agree; the recomputation used the customer's current country | No (they were equal for every order in Main) |
| Amounts are sent to the payment provider in cents rounded, not truncated (ebe2050) | (int) (x * 100) can lose a cent when x * 100 is just below a whole number | No |
| Advancing a cancelled order throws instead of printing a message and still logging "is now CANC" (ebe2050) | The old code logged a status change that did not happen | No (Main does not try it); Main prints the exception message where it advances orders |
| Cancelling an order twice is refused (ebe2050) | The old code released the stock a second time | No |

## 5. The extension: waiting lists and reservations

The problem. When a book is sold out, the shop loses the sale. Customers want to be told when it is back, and want a copy kept for them, not just a mail that starts a race.

Knowledge crunching. A timeline of events with the commands that trigger them, EventStorming style:

```
Customer: JoinWaitingList ──► (joined, position n)
Supplier: Restock ──► StockReplenished ──► [policy: serve the line]
                                           ──► CopyReserved ──► mail "held until …"
Customer: Collect ──► (collected, copy back on sale for their order)
Clock:    ExpireOverdue ──► ReservationExpired ──► mail "expired"
                                           ──► [policy: serve the line] ──► CopyReserved (next customer)
Customer: CancelOrder ──► OrderCancelled ──► [policy: serve the line]
```

The sticky notes split into two lifecycles that change at different times: the queue of a book (changes when customers join or are served) and a held copy (changes when its customer comes or its deadline passes). Those became the two aggregates.

Subdomain. Supporting. It matters to customers but is not what the shop competes on, so it got a clean, small model and no more.

Aggregates (one per team member is one; we have two because the model asked for two):

WaitingList, one per book: first come first served; a customer waits once per book.

Reservation: one copy held until a deadline; collected only before it, expired only after it.

Domain events across aggregates and contexts. StockItem (inventory) raises StockReplenished; the waitlist reacts by creating Reservations. Reservation raises CopyReserved and ReservationExpired; notification reacts with e-mails. The waitlist also reacts to OrderCancelled, since a cancelled order frees copies too.

Patterns.

| Pattern | Kind | Problem | Alternative |
| --- | --- | --- | --- |
| ReservationFactory | creational | A reservation needs an id and a deadline (now + hold period); no caller should compute either | A constructor taking the deadline: every caller would need the clock and the policy |
| Adapters InventoryWarehouseStock, CustomerServiceDirectory, CatalogBookListing behind ports | structural | The waitlist must not depend on the model of three other contexts | Calling InventoryService directly: simpler, but couples the waitlist to inventory's language |
| Observer (domain events) | behavioural | Inventory must not know the waitlist exists | InventoryService.restock calling the waitlist: the dependency we removed in Part 1 |
| Not used: State for Reservation |  | Three statuses, two transitions, each a guard clause | State classes would triple the size of the aggregate (KISS) |

Tests. Domain tests for both aggregates, WaitlistServiceTest with lambdas and a map-based fake for the ports, and WaitlistFlowTest through the whole system with a clock the test moves forward three days.

Decisions and limits are in [ADR 9](https://github.com/Moad-KHAOUILI/software-craftsmanship-bookstore-moad-khaouili/blob/main/docs/adr/0009-waiting-lists-in-their-own-context.md).

## 6. Where we ran out of time (technical debt)

The large restructure commit (ebe2050), explained in section 2.

Money on a double ([ADR 5](https://github.com/Moad-KHAOUILI/software-craftsmanship-bookstore-moad-khaouili/blob/main/docs/adr/0005-money-is-backed-by-a-double.md)): correct to the cent for every amount we print, but BigDecimal is the right long-term type.

Collecting a reservation puts the copy back on sale before the customer orders it; another customer could take it in between. A single step "collect into cart" would fix it.

Expiry needs a scheduler: expireOverdueReservations is not called by anything in production code yet.

Printed texts still say "client" (log lines, CSV header) because the golden master records them; the code says customer.

No front end, by choice: it is optional.

## 7. Team

We are a team of one. There was nobody to split the work with or to review a pull request, so the golden master, the architecture test and the style check in the build were the reviewers. Every line in the repository was written or checked by the one team member.

## 8. How we used AI

I did this project alone and in a single day, so I used AI heavily. Most of the code in the repository was generated by an AI assistant, not typed by me. My job was to supervise it: I said what each step should do, read what came back, and steered it back when it went in the wrong direction.

Accepted: generated code went into a commit only once I had read it and mvn verify passed, with the golden master, the architecture test and the style check all green (the "green at every commit" rule in section 2). That is also how the build acted as the reviewer I did not have (section 7).

Corrected: when the output drifted from what I wanted, I did not accept it as it was. I told the assistant what was wrong and had it redo that part until it did what I wanted and the build was green again.

Thrown away: output that broke the golden master or the build did not get committed.

Understanding: after the AI generated a piece of code, I had it explain that code to me, and that is how I came to understand it. I can follow the code now, but I understood most of it by reading an explanation, not by working it out myself.

Limit: the part I am least sure of is where one aggregate ends and the next begins. I can explain each aggregate on its own, but I would struggle to justify every boundary without help.
