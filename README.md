# Bookstore

The backend of an online bookstore: a catalog of books, customers, carts and orders, invoices
and payments, shipments, stock, e-mail notifications and reports. Customers can also wait for a
sold-out book and get a copy held for them when it comes back.

It started as a legacy code base and was refactored step by step into a domain-driven design. The
git history shows every step; [docs/REPORT.md](docs/REPORT.md) explains why each was taken.

## Requirements

- JDK 17 or newer
- Maven 3.9 or newer

## Build, test and run

```sh
mvn verify                                  # compile, run every test, check the code style
java -cp target/classes com.bookstore.Main  # run the demo after a build
mvn spotless:apply                          # reformat the code to the project style
```

`mvn verify` fails when a test fails or when a file does not follow the code style.

## Tests

`mvn test` runs every test. The tests are in `src/test/java`, in the same package as the class
they test.

- **Golden master** (`GoldenMasterTest`): runs `Main` in a separate JVM and compares its output
  with `expected-output.txt`, the output of the original code. Only the line with the date of the
  order report is ignored. This test guarded every refactoring step: if it fails, the behaviour
  changed.
- **Unit tests** for the aggregates, value objects, pricing rules and application services. One
  behaviour per test, Arrange/Act/Assert, names that read as a sentence. Real domain objects are
  used everywhere; the only doubles are the payment provider (a stub), the logger (a fake that
  records), a receipt printer that does nothing and, in `WaitlistServiceTest`, the ports of the
  waiting list.
- **Integration tests**: `LegacyPaymentGatewayAdapterTest` against the provider's real client, and
  `WaitlistFlowTest` through the whole system with a clock the test moves forward.
- **Architecture test** (`ArchitectureTest`): fails when the domain imports the application or
  infrastructure layer, when the application layer imports infrastructure, or when either writes
  to the console.

## Layout

One package per bounded context, each with the same three layers:

```
com.bookstore
├── catalog        books and their prices
├── inventory      copies in the warehouse
├── customers      registration and loyalty points
├── sales          carts, orders and their pricing   (core domain)
├── billing        invoices and payments
├── shipping       shipments and carriers
├── notification   e-mails to customers
├── reporting      order, bestseller and stock reports
├── waitlist       waiting lists and reservations for sold-out books (extension)
├── shared         shared kernel: Money, Isbn, Address, ids, events, event bus
├── external       the payment provider's client library (third-party, not changed)
├── Bookstore      composition root: creates and wires everything
└── Main           demo of seven scenarios; its output is the golden master
```

```
<context>/domain           aggregates, value objects, events, repository interfaces
<context>/application      use cases (services) and ports
<context>/infrastructure   in-memory repositories and adapters
```

The architecture, its diagrams and the glossary are in
[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md). The decisions are in [docs/adr](docs/adr).

## Code style

The project follows the [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html).

- The build checks it with [Spotless](https://github.com/diffplug/spotless) and
  google-java-format 1.25.2 (`mvn verify` runs `spotless:check`). Unused imports are removed too.
- `.idea/codeStyles/Project.xml` holds the same settings for IntelliJ IDEA, so *Reformat Code*
  gives the same result: 2-space indent, 4-space continuation indent, 100 columns, no wildcard
  imports, braces always.

Rules changed from the guide: **none**. We added two rules of our own on top of it:

- no abbreviations in names, and English only (`quantity`, not `qty` or `aantal`);
- one name per concept, the one in the glossary of [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)
  (a *customer* is never a *client* or *user* in the code; the printed
  output still says "client" where the golden master does).
