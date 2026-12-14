package com.bookstore.sales.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookstore.sales.domain.PaymentMethod;
import com.bookstore.sales.domain.ShippingMethod;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainException;
import org.junit.jupiter.api.Test;

class PlaceOrderCommandTest {

  private static final CustomerId ANN = new CustomerId("CUST-1");

  @Test
  void withoutOptionsTheOrderIsShippedStandardAndPaidByTransfer() {
    PlaceOrderCommand command = PlaceOrderCommand.forCustomer(ANN).build();

    assertEquals(ShippingMethod.STANDARD, command.delivery().method());
    assertEquals(PaymentMethod.TRANSFER, command.paymentMethod());
    assertFalse(command.delivery().priority());
    assertFalse(command.delivery().giftWrap());
    assertNull(command.couponCode());
  }

  @Test
  void everyOptionIsNamedWhereItIsChosen() {
    PlaceOrderCommand command =
        PlaceOrderCommand.forCustomer(ANN)
            .payingWith("PAYPAL", "4111111111111111")
            .shippedBy("EXPRESS")
            .withPriority()
            .giftWrapped()
            .withCoupon("WELCOME10")
            .build();

    assertEquals(PaymentMethod.PAYPAL, command.paymentMethod());
    assertEquals("4111111111111111", command.cardNumber());
    assertEquals(ShippingMethod.EXPRESS, command.delivery().method());
    assertTrue(command.delivery().priority());
    assertTrue(command.delivery().giftWrap());
    assertEquals("WELCOME10", command.couponCode());
  }

  @Test
  void anUnsupportedPaymentMethodIsRefusedWithItsName() {
    DomainException error =
        assertThrows(
            DomainException.class,
            () -> PlaceOrderCommand.forCustomer(ANN).payingWith("BITCOIN", "4111111111111111"));

    assertEquals("unsupported payment method BITCOIN", error.getMessage());
  }

  @Test
  void anUnsupportedShippingMethodIsRefusedWithItsName() {
    DomainException error =
        assertThrows(
            DomainException.class, () -> PlaceOrderCommand.forCustomer(ANN).shippedBy("DRONE"));

    assertEquals("unsupported shipping method DRONE", error.getMessage());
  }
}
