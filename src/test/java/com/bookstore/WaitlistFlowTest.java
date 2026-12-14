package com.bookstore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookstore.catalog.domain.Book;
import com.bookstore.catalog.domain.PriceRule;
import com.bookstore.customers.application.Registration;
import com.bookstore.sales.application.PlaceOrderCommand;
import com.bookstore.sales.domain.Order;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.CustomerType;
import com.bookstore.shared.domain.Isbn;
import com.bookstore.shared.domain.Money;
import com.bookstore.waitlist.domain.Reservation;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

/**
 * The waiting list end to end, through the composition root: the real contexts, wired by events,
 * with a clock the test moves forward.
 */
class WaitlistFlowTest {

  private static final Isbn RARE_BOOK = new Isbn("978-0137081073");

  private final MutableClock clock = new MutableClock(Instant.parse("2026-12-14T12:00:00Z"));
  private final Bookstore shop = new Bookstore(clock);

  @Test
  void aDeliveryServesTheWaitingCustomerAndAnUncollectedCopyMovesOn() {
    shop.catalog()
        .addBook(
            new Book(
                RARE_BOOK,
                "The Clean Coder",
                "Robert C. Martin",
                "TECH",
                Money.of(35.0),
                300,
                PriceRule.listPrice()),
            1);
    CustomerId ann = register("Ann Peeters", "ann@example.com");
    CustomerId luc = register("Luc Martin", "luc@example.fr");
    CustomerId sam = register("Sam De Wit", "sam@example.com");

    buyTheLastCopy(sam);
    shop.waitlist().joinWaitingList(ann, RARE_BOOK.value());
    shop.waitlist().joinWaitingList(luc, RARE_BOOK.value());

    shop.inventory().restock(RARE_BOOK, 1);

    Reservation forAnn = shop.waitlist().reservation("RES-1");
    assertEquals(ann, forAnn.customerId());
    assertEquals(0, shop.inventory().available(RARE_BOOK), "the copy is held, not on sale");

    clock.advance(Duration.ofDays(3));
    shop.waitlist().expireOverdueReservations();

    assertEquals(luc, shop.waitlist().reservation("RES-2").customerId());
    assertTrue(shop.waitlist().waitingFor(RARE_BOOK).isEmpty());

    shop.waitlist().collect("RES-2");
    assertEquals(1, shop.inventory().available(RARE_BOOK), "collected: back on sale for Luc");
    shop.carts().addToCart(luc, RARE_BOOK.value(), 1);
    assertEquals(1, shop.carts().itemCount(luc));
  }

  @Test
  void aCancelledOrderServesTheWaitingCustomer() {
    shop.catalog()
        .addBook(
            new Book(
                RARE_BOOK,
                "The Clean Coder",
                "Robert C. Martin",
                "TECH",
                Money.of(35.0),
                300,
                PriceRule.listPrice()),
            1);
    CustomerId ann = register("Ann Peeters", "ann@example.com");
    CustomerId sam = register("Sam De Wit", "sam@example.com");
    Order samsOrder = buyTheLastCopy(sam);
    shop.waitlist().joinWaitingList(ann, RARE_BOOK.value());

    shop.orders().cancelOrder(samsOrder.id());

    assertEquals(ann, shop.waitlist().reservation("RES-1").customerId());
  }

  private Order buyTheLastCopy(CustomerId customer) {
    shop.carts().addToCart(customer, RARE_BOOK.value(), 1);
    return shop.orders()
        .placeOrder(
            PlaceOrderCommand.forCustomer(customer).payingWith("CARD", "4111111111111111").build());
  }

  private CustomerId register(String name, String email) {
    return shop.customers()
        .register(new Registration(name, email, Fixtures.belgianAddress(), CustomerType.NORMAL))
        .id();
  }
}
