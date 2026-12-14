package com.bookstore.billing.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookstore.Fixtures;
import com.bookstore.RecordingLogger;
import com.bookstore.StubPaymentProvider;
import com.bookstore.billing.domain.Invoice;
import com.bookstore.billing.domain.InvoicePaid;
import com.bookstore.billing.domain.InvoiceStatus;
import com.bookstore.billing.infrastructure.InMemoryInvoiceRepository;
import com.bookstore.sales.domain.OrderCancelled;
import com.bookstore.sales.domain.OrderPlaced;
import com.bookstore.shared.domain.Money;
import com.bookstore.shared.domain.OrderId;
import com.bookstore.shared.infrastructure.InMemoryEventBus;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class BillingServiceTest {

  private static final OrderId ORDER = new OrderId("ORD-1");

  private final RecordingLogger logger = new RecordingLogger();
  private final InMemoryEventBus events = new InMemoryEventBus();
  private final List<InvoicePaid> paid = new ArrayList<>();

  @Test
  void theInvoiceTakesItsAmountsFromTheOrder() {
    BillingService billing = billing(StubPaymentProvider.accepting());

    billing.issueInvoiceFor(orderPlaced(true));

    Invoice invoice = billing.invoiceForOrder(ORDER).orElseThrow();
    assertEquals(Money.of(73.45), invoice.total());
    assertEquals(InvoiceStatus.PAID, invoice.status());
    assertEquals(List.of("invoice INV-1 created for order ORD-1"), logger.messages);
  }

  @Test
  void payingAnOpenInvoicePublishesInvoicePaid() {
    BillingService billing = billing(StubPaymentProvider.accepting());
    events.subscribe(InvoicePaid.class, paid::add);
    billing.issueInvoiceFor(orderPlaced(false));

    assertTrue(billing.payInvoice("INV-1", "4111111111111111"));

    assertEquals(List.of(new InvoicePaid("INV-1", ORDER, "TXN1")), paid);
  }

  @Test
  void aRefusedCardLeavesTheInvoiceOpenAndLogsTheReason() {
    BillingService billing = billing(StubPaymentProvider.refusing());
    billing.issueInvoiceFor(orderPlaced(false));

    assertFalse(billing.payInvoice("INV-1", "0000"));

    assertEquals(InvoiceStatus.OPEN, billing.invoiceForOrder(ORDER).orElseThrow().status());
    assertEquals(List.of("payment of invoice INV-1 failed: E42_INVALID_CARD"), logger.errors);
  }

  @Test
  void aPaidInvoiceIsNotPaidTwice() {
    StubPaymentProvider provider = StubPaymentProvider.accepting();
    BillingService billing = billing(provider);
    billing.issueInvoiceFor(orderPlaced(true));

    assertFalse(billing.payInvoice("INV-1", "4111111111111111"));

    assertEquals(0, provider.charges);
  }

  @Test
  void cancellingAPaidOrderRefundsItsInvoice() {
    StubPaymentProvider provider = StubPaymentProvider.accepting();
    BillingService billing = billing(provider);
    billing.issueInvoiceFor(orderPlaced(true));

    billing.refundInvoiceFor(new OrderCancelled(ORDER, Fixtures.ann().email(), List.of()));

    assertEquals(InvoiceStatus.REFUNDED, billing.invoiceForOrder(ORDER).orElseThrow().status());
    assertEquals(1, provider.refunds);
  }

  @Test
  void cancellingAnUnpaidOrderRefundsNothing() {
    StubPaymentProvider provider = StubPaymentProvider.accepting();
    BillingService billing = billing(provider);
    billing.issueInvoiceFor(orderPlaced(false));

    billing.refundInvoiceFor(new OrderCancelled(ORDER, Fixtures.ann().email(), List.of()));

    assertEquals(0, provider.refunds);
  }

  private BillingService billing(StubPaymentProvider provider) {
    return new BillingService(new InMemoryInvoiceRepository(), provider, events, logger);
  }

  private static OrderPlaced orderPlaced(boolean paidAtCheckout) {
    return new OrderPlaced(
        ORDER,
        Fixtures.ann().id(),
        "Ann Peeters",
        Fixtures.ann().email(),
        Fixtures.belgianAddress(),
        true,
        false,
        List.of(),
        1150,
        Money.of(60.70),
        Money.of(12.75),
        Money.ZERO,
        Money.of(73.45),
        paidAtCheckout,
        paidAtCheckout ? "TXN1001" : null);
  }
}
