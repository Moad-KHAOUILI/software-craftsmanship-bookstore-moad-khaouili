package com.bookstore;

import com.bookstore.sales.domain.Buyer;
import com.bookstore.sales.domain.DeliveryOptions;
import com.bookstore.sales.domain.Order;
import com.bookstore.sales.domain.OrderLine;
import com.bookstore.sales.domain.OrderPricing;
import com.bookstore.sales.domain.PaymentMethod;
import com.bookstore.sales.domain.ShippingMethod;
import com.bookstore.shared.domain.Address;
import com.bookstore.shared.domain.Country;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.CustomerType;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Isbn;
import com.bookstore.shared.domain.Money;
import com.bookstore.shared.domain.OrderId;
import java.util.List;

/** Real domain objects for tests, so tests do not need doubles for the model. */
public final class Fixtures {

  public static final Isbn CLEAN_CODE = new Isbn("978-0132350884");
  public static final Isbn REFACTORING = new Isbn("978-0134757599");

  private Fixtures() {}

  /** Ann, a gold customer in Antwerp without loyalty points. */
  public static Buyer ann() {
    return new Buyer(
        new CustomerId("CUST-1"),
        "Ann Peeters",
        new EmailAddress("ann@example.com"),
        belgianAddress(),
        CustomerType.GOLD,
        0);
  }

  /** An address in Antwerp. */
  public static Address belgianAddress() {
    return new Address("Kerkstraat", "12", "2000", "Antwerpen", new Country("BE"));
  }

  /** A line of copies of Clean Code at 42.50 each, 700 grams a copy. */
  public static OrderLine cleanCode(int quantity) {
    return new OrderLine(CLEAN_CODE, "Clean Code", quantity, Money.of(42.50), 700);
  }

  /** An order by Ann for the given lines, standard shipping, paid by card. */
  public static Order orderOf(String id, OrderLine... lines) {
    return Order.place(
        new OrderId(id),
        ann(),
        List.of(lines),
        new DeliveryOptions(ShippingMethod.STANDARD, false, false),
        PaymentMethod.CARD,
        null,
        new OrderPricing());
  }
}
