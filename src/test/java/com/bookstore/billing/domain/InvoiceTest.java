package com.bookstore.billing.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Money;
import com.bookstore.shared.domain.OrderId;
import java.util.List;
import org.junit.jupiter.api.Test;

class InvoiceTest {

  private static final InvoiceAmounts AMOUNTS =
      new InvoiceAmounts(Money.of(60.70), Money.of(12.75), Money.of(73.45));

  @Test
  void anOrderPaidAtCheckoutGetsAPaidInvoice() {
    assertEquals(InvoiceStatus.PAID, issue("TXN1001").status());
  }

  @Test
  void anOrderPaidByTransferGetsAnOpenInvoice() {
    assertEquals(InvoiceStatus.OPEN, issue(null).status());
  }

  @Test
  void payingAnOpenInvoiceRaisesInvoicePaidForItsOrder() {
    Invoice invoice = issue(null);

    invoice.pay("TXN1003");

    assertEquals(InvoiceStatus.PAID, invoice.status());
    assertEquals(
        List.of(new InvoicePaid("INV-1", new OrderId("ORD-1"), "TXN1003")), invoice.pullEvents());
  }

  @Test
  void aPaidInvoiceCannotBePaidAgain() {
    Invoice invoice = issue("TXN1001");

    DomainException error = assertThrows(DomainException.class, () -> invoice.pay("TXN1002"));

    assertEquals("invoice INV-1 is already paid", error.getMessage());
  }

  @Test
  void onlyAPaidInvoiceCanBeRefunded() {
    Invoice open = issue(null);

    assertThrows(DomainException.class, open::refund);
  }

  @Test
  void refundingAPaidInvoiceMarksItRefunded() {
    Invoice invoice = issue("TXN1001");

    invoice.refund();

    assertEquals(InvoiceStatus.REFUNDED, invoice.status());
  }

  private static Invoice issue(String transactionId) {
    return Invoice.issue(
        "INV-1",
        new OrderId("ORD-1"),
        "Ann Peeters",
        new EmailAddress("ann@example.com"),
        AMOUNTS,
        transactionId);
  }
}
