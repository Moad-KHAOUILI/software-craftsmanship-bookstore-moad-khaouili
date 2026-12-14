package com.bookstore;

import com.bookstore.billing.domain.Invoice;
import com.bookstore.catalog.domain.Book;
import com.bookstore.catalog.domain.PercentageDiscount;
import com.bookstore.catalog.domain.PriceRule;
import com.bookstore.catalog.domain.Season;
import com.bookstore.catalog.domain.SeasonalDiscount;
import com.bookstore.customers.application.Registration;
import com.bookstore.customers.domain.Customer;
import com.bookstore.sales.application.PlaceOrderCommand;
import com.bookstore.sales.domain.Order;
import com.bookstore.shared.application.Text;
import com.bookstore.shared.domain.Address;
import com.bookstore.shared.domain.Country;
import com.bookstore.shared.domain.CustomerType;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.Isbn;
import com.bookstore.shared.domain.Money;
import com.bookstore.shared.domain.OrderId;
import com.bookstore.shipping.domain.Shipment;
import java.util.List;
import java.util.Optional;

/**
 * Runs seven scenarios through the whole order flow and prints what happens. Its output is the
 * golden master in expected-output.txt.
 */
public class Main {

  private static final Isbn CLEAN_CODE = new Isbn("978-0132350884");
  private static final Isbn DESIGN_PATTERNS = new Isbn("978-0201633610");
  private static final String CARD_NUMBER = "4111111111111111";

  public static void main(String[] args) {
    Bookstore shop = new Bookstore();

    System.out.println("=== THE BOOKSTORE ===");
    System.out.println();

    seedCatalog(shop);
    Customer ann =
        shop.customers()
            .register(
                new Registration(
                    "Ann Peeters",
                    "ann@example.com",
                    new Address("Kerkstraat", "12", "2000", "Antwerpen", new Country("BE")),
                    CustomerType.GOLD));
    Customer luc =
        shop.customers()
            .register(
                new Registration(
                    "Luc Martin",
                    "luc@example.fr",
                    new Address("Rue du Pont", "8", "75001", "Paris", new Country("FR")),
                    CustomerType.NORMAL));
    Customer sam =
        shop.customers()
            .register(
                new Registration(
                    "Sam De Wit",
                    "sam@student.example.com",
                    new Address("Langestraat", "44", "9000", "Gent", new Country("BE")),
                    CustomerType.STUDENT));

    System.out.println();
    System.out.println("--- SCENARIO 1: gold client, standard shipping, card payment ---");
    shop.carts().addToCart(ann.id(), "978-0132350884", 1);
    shop.carts().addToCart(ann.id(), "978-0135957059", 1);
    System.out.println(
        "cart contains "
            + shop.carts().itemCount(ann.id())
            + " items, cart total before discount and shipping is "
            + shop.carts().cartTotal(ann.id()).formatted());
    Order order1 =
        shop.orders()
            .placeOrder(
                PlaceOrderCommand.forCustomer(ann.id())
                    .payingWith("CARD", CARD_NUMBER)
                    .shippedBy("STANDARD")
                    .build());
    System.out.println();
    System.out.println(shop.orders().printOrderSummary(order1.id()));
    System.out.println();
    System.out.println(shop.billing().printInvoice(order1.id()));
    System.out.println();
    Shipment shipment1 = shop.shipping().shipmentForOrder(order1.id()).orElseThrow();
    System.out.println(shop.shipping().printLabel(order1.id()));
    System.out.println("shipping cost on the order    : " + order1.shippingCost().formatted());
    System.out.println("shipping cost on the shipment : " + shipment1.cost().formatted());

    System.out.println();
    System.out.println("--- SCENARIO 2: order lifecycle ---");
    advance(shop, order1.id(), "S1");
    advance(shop, order1.id(), "DONE");
    advance(shop, order1.id(), "P");

    System.out.println();
    System.out.println("--- SCENARIO 3: french client, express, gift wrap, priority, coupon ---");
    shop.carts().addToCart(luc.id(), "978-0201633610", 1);
    shop.carts().addToCart(luc.id(), "978-0596007126", 2);
    shop.carts().addToCart(luc.id(), "978-0321125215", 1);
    Order order2 =
        shop.orders()
            .placeOrder(
                PlaceOrderCommand.forCustomer(luc.id())
                    .payingWith("PAYPAL", CARD_NUMBER)
                    .shippedBy("EXPRESS")
                    .giftWrapped()
                    .withPriority()
                    .withCoupon("WELCOME10")
                    .build());
    System.out.println();
    System.out.println(shop.orders().printOrderSummary(order2.id()));

    System.out.println();
    System.out.println("--- SCENARIO 4: student, bank transfer, invoice paid later ---");
    shop.carts().addToCart(sam.id(), "978-0134757599", 1);
    Order order3 =
        shop.orders()
            .placeOrder(
                PlaceOrderCommand.forCustomer(sam.id())
                    .payingByTransfer()
                    .shippedBy("PICKUP")
                    .build());
    System.out.println();
    System.out.println(shop.orders().printOrderSummary(order3.id()));
    Invoice invoice3 = shop.billing().invoiceForOrder(order3.id()).orElseThrow();
    System.out.println("invoice status before payment : " + invoice3.status());
    shop.billing().payInvoice(invoice3.id(), "4111111111111111");
    System.out.println("invoice status after payment  : " + invoice3.status());
    System.out.println(
        "order status after payment    : " + shop.orders().order(order3.id()).status().code());

    System.out.println();
    System.out.println("--- SCENARIO 5: cancelling an order ---");
    shop.carts().addToCart(sam.id(), "978-0132350884", 3);
    Order order4 =
        shop.orders()
            .placeOrder(
                PlaceOrderCommand.forCustomer(sam.id())
                    .payingWith("CARD", CARD_NUMBER)
                    .shippedBy("STANDARD")
                    .build());
    shop.orders().cancelOrder(order4.id());
    System.out.println("order 4 status: " + shop.orders().order(order4.id()).status().code());

    System.out.println();
    System.out.println("--- SCENARIO 6: things that go wrong ---");
    try {
      shop.orders()
          .placeOrder(
              PlaceOrderCommand.forCustomer(ann.id())
                  .payingWith("CARD", CARD_NUMBER)
                  .shippedBy("STANDARD")
                  .build());
    } catch (DomainException e) {
      System.out.println("caught: " + e.getMessage());
    }
    try {
      shop.carts().addToCart(ann.id(), "978-0132350884", 1);
      shop.orders()
          .placeOrder(
              PlaceOrderCommand.forCustomer(ann.id())
                  .payingWith("BITCOIN", CARD_NUMBER)
                  .shippedBy("STANDARD")
                  .build());
    } catch (DomainException e) {
      System.out.println("caught: " + e.getMessage());
    }
    try {
      shop.carts().addToCart(ann.id(), "978-9999999999", 1);
    } catch (DomainException e) {
      System.out.println("caught: " + e.getMessage());
    }
    shop.carts().clearCart(ann.id());

    System.out.println();
    System.out.println("--- SCENARIO 7: catalog prices ---");
    System.out.println(
        "Clean Code excl vat        : " + shop.catalog().book(CLEAN_CODE).price().formatted());
    System.out.println(
        "Clean Code incl vat for BE : "
            + shop.catalog().priceWithVat(CLEAN_CODE, new Country("BE")).formatted());
    System.out.println(
        "Design Patterns excl vat   : "
            + shop.catalog().book(DESIGN_PATTERNS).price().formatted()
            + " (list price 49.99 EUR with a 15% discount)");

    System.out.println();
    System.out.println("--- CONSISTENCY CHECK ---");
    for (Order placed : List.of(order1, order2, order3, order4)) {
      Order order = shop.orders().order(placed.id());
      Invoice invoice = shop.billing().invoiceForOrder(order.id()).orElseThrow();
      Optional<Shipment> shipment = shop.shipping().shipmentForOrder(order.id());
      String shippingLine =
          shipment
              .map(
                  found ->
                      order.shippingCost().formatted()
                          + " on the order, "
                          + found.cost().formatted()
                          + " on the shipment")
              .orElse("no shipment");
      System.out.println(
          Text.pad(order.id().value(), 8)
              + Text.pad("order " + order.total().formatted(), 22)
              + Text.pad("invoice " + invoice.total().formatted(), 24)
              + shippingLine);
    }

    System.out.println();
    System.out.println("--- REPORTS ---");
    System.out.println(shop.reports().textOrderReport());
    System.out.println(shop.reports().csvOrderReport());
    System.out.println(shop.reports().bestsellerReport());
    System.out.println(shop.reports().stockReport());

    System.out.println();
    System.out.println(
        "lifetime value of "
            + ann.name()
            + ": "
            + shop.orders().lifetimeValue(ann.id()).formatted());
    System.out.println("log messages: " + shop.logMessageCount());
  }

  private static void seedCatalog(Bookstore shop) {
    addBook(
        shop,
        "978-0132350884",
        "Clean Code",
        "Robert C. Martin",
        42.50,
        700,
        PriceRule.listPrice());
    addBook(
        shop,
        "978-0321125215",
        "Domain-Driven Design",
        "Eric Evans",
        54.99,
        950,
        PriceRule.listPrice());
    addBook(
        shop,
        "978-0201633610",
        "Design Patterns",
        "Erich Gamma",
        49.99,
        800,
        new PercentageDiscount(15.0));
    addBook(
        shop,
        "978-0134757599",
        "Refactoring",
        "Martin Fowler",
        47.95,
        880,
        new SeasonalDiscount(new PercentageDiscount(10.0), Season.SUMMER));
    addBook(
        shop,
        "978-0596007126",
        "Head First Design Patterns",
        "Eric Freeman",
        39.99,
        1400,
        PriceRule.listPrice());
    addBook(
        shop,
        "978-0135957059",
        "The Pragmatic Programmer",
        "Andrew Hunt",
        24.95,
        450,
        PriceRule.listPrice());
  }

  private static void addBook(
      Bookstore shop,
      String isbn,
      String title,
      String author,
      double listPrice,
      int weightGrams,
      PriceRule priceRule) {
    Book book =
        new Book(
            new Isbn(isbn), title, author, "TECH", Money.of(listPrice), weightGrams, priceRule);
    shop.catalog().addBook(book, 20);
  }

  private static void advance(Bookstore shop, OrderId orderId, String statusCode) {
    try {
      shop.orders().advanceStatus(orderId, statusCode);
    } catch (DomainException e) {
      System.out.println(e.getMessage());
    }
  }
}
