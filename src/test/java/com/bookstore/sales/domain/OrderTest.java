package com.bookstore.sales.domain;

import static com.bookstore.Fixtures.cleanCode;
import static com.bookstore.Fixtures.orderOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookstore.Fixtures;
import com.bookstore.shared.domain.DomainEvent;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.Money;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderTest {

  @Test
  void theSubtotalIsTheSumOfTheLines() {
    Order order = orderOf("ORD-1", cleanCode(1), cleanCode(2));

    assertEquals(Money.of(127.50), order.subTotal());
    assertEquals(3, order.itemCount());
  }

  @Test
  void anOrderWithoutLinesCannotBePlaced() {
    DomainException error = assertThrows(DomainException.class, () -> orderOf("ORD-1"));

    assertEquals("cart is empty", error.getMessage());
  }

  @Test
  void anOrderHasAtMostTwentyLines() {
    OrderLine[] lines = Collections.nCopies(21, cleanCode(1)).toArray(new OrderLine[0]);

    DomainException error = assertThrows(DomainException.class, () -> orderOf("ORD-1", lines));

    assertEquals("too many lines", error.getMessage());
  }

  @Test
  void confirmingWithATransactionMarksTheOrderPaidAndRaisesOrderPlaced() {
    Order order = orderOf("ORD-1", cleanCode(1));

    order.confirm("TXN1001");

    assertEquals(OrderStatus.PAID, order.status());
    OrderPlaced placed = (OrderPlaced) single(order.pullEvents());
    assertTrue(placed.paid());
    assertEquals("TXN1001", placed.paymentTransactionId());
    assertEquals(order.total(), placed.total());
  }

  @Test
  void confirmingWithoutATransactionLeavesTheOrderWaitingForPayment() {
    Order order = orderOf("ORD-1", cleanCode(1));

    order.confirm(null);

    assertEquals(OrderStatus.NEW, order.status());
    assertFalse(((OrderPlaced) single(order.pullEvents())).paid());
  }

  @Test
  void shippingAPaidOrderRaisesOrderShippedWithItsItems() {
    Order order = paidOrder();

    order.advanceTo(OrderStatus.SHIPPED);

    OrderShipped shipped = (OrderShipped) single(order.pullEvents());
    assertEquals(List.of(new OrderedItem(Fixtures.CLEAN_CODE, 1)), shipped.items());
  }

  @Test
  void anOrderCannotSkipAStatus() {
    Order order = paidOrder();

    DomainException error =
        assertThrows(DomainException.class, () -> order.advanceTo(OrderStatus.DELIVERED));

    assertEquals("cannot go from P to DONE", error.getMessage());
  }

  @Test
  void aDeliveredOrderCannotGoBackToPaid() {
    Order order = paidOrder();
    order.advanceTo(OrderStatus.SHIPPED);
    order.advanceTo(OrderStatus.DELIVERED);

    DomainException error =
        assertThrows(DomainException.class, () -> order.advanceTo(OrderStatus.PAID));

    assertEquals("cannot go from DONE to P", error.getMessage());
  }

  @Test
  void cancellingRaisesOrderCancelled() {
    Order order = paidOrder();

    order.cancel();

    assertEquals(OrderStatus.CANCELLED, order.status());
    assertInstanceOf(OrderCancelled.class, single(order.pullEvents()));
  }

  @Test
  void aShippedOrderCannotBeCancelled() {
    Order order = paidOrder();
    order.advanceTo(OrderStatus.SHIPPED);

    DomainException error = assertThrows(DomainException.class, order::cancel);

    assertEquals("order already shipped", error.getMessage());
  }

  @Test
  void aCancelledOrderCannotChangeStatus() {
    Order order = paidOrder();
    order.cancel();

    DomainException error =
        assertThrows(DomainException.class, () -> order.advanceTo(OrderStatus.SHIPPED));

    assertEquals("order ORD-1 is cancelled, cannot change status", error.getMessage());
  }

  @Test
  void aLatePaymentDoesNotMoveAShippedOrderBack() {
    Order order = paidOrder();
    order.advanceTo(OrderStatus.SHIPPED);

    order.recordPayment("TXN9999");

    assertEquals(OrderStatus.SHIPPED, order.status());
  }

  private static Order paidOrder() {
    Order order = orderOf("ORD-1", cleanCode(1));
    order.confirm("TXN1001");
    order.pullEvents();
    return order;
  }

  private static DomainEvent single(List<DomainEvent> events) {
    assertEquals(1, events.size(), "expected exactly one event, got " + events);
    return events.get(0);
  }

  @Test
  void aLineTotalIsTheUnitPriceTimesTheQuantity() {
    Order order = orderOf("ORD-1", cleanCode(2));

    assertEquals(Money.of(85.0), order.lines().get(0).lineTotal());
  }
}
