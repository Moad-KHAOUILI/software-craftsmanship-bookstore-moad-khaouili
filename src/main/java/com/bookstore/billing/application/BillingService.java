package com.bookstore.billing.application;

import com.bookstore.billing.domain.Invoice;
import com.bookstore.billing.domain.InvoiceAmounts;
import com.bookstore.billing.domain.InvoiceRepository;
import com.bookstore.billing.domain.PaymentProvider;
import com.bookstore.billing.domain.PaymentResult;
import com.bookstore.sales.domain.OrderCancelled;
import com.bookstore.sales.domain.OrderPlaced;
import com.bookstore.shared.application.EventBus;
import com.bookstore.shared.application.Logger;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.OrderId;
import java.util.Optional;

/** Use cases of Billing: issuing, paying and refunding invoices. */
public class BillingService {

  private final InvoiceRepository invoices;
  private final PaymentProvider payments;
  private final EventBus events;
  private final Logger logger;

  /**
   * Creates the service.
   *
   * @param invoices where the invoices are kept
   * @param payments the payment provider
   * @param events where InvoicePaid is published
   * @param logger the operations log
   */
  public BillingService(
      InvoiceRepository invoices, PaymentProvider payments, EventBus events, Logger logger) {
    this.invoices = invoices;
    this.payments = payments;
    this.events = events;
    this.logger = logger;
  }

  /** Reacts to OrderPlaced: issues the invoice, already paid if the order was paid at checkout. */
  public void issueInvoiceFor(OrderPlaced order) {
    Invoice invoice =
        Invoice.issue(
            invoices.nextId(),
            order.orderId(),
            order.customerName(),
            order.customerEmail(),
            new InvoiceAmounts(order.amountExclVat(), order.vat(), order.total()),
            order.paid() ? order.paymentTransactionId() : null);
    invoices.save(invoice);
    logger.log("invoice " + invoice.id() + " created for order " + order.orderId());
  }

  /**
   * Pays an open invoice by card and publishes InvoicePaid.
   *
   * @return true if the invoice is now paid; false if it was already paid or the card was refused
   * @throws DomainException if there is no such invoice
   */
  public boolean payInvoice(String invoiceId, String cardNumber) {
    Invoice invoice =
        invoices
            .findById(invoiceId)
            .orElseThrow(() -> new DomainException("unknown invoice " + invoiceId));
    if (invoice.isPaid()) {
      logger.error("invoice " + invoiceId + " is already paid");
      return false;
    }
    PaymentResult result = payments.charge(invoice.customerEmail(), cardNumber, invoice.total());
    if (!result.accepted()) {
      logger.error("payment of invoice " + invoiceId + " failed: " + result.errorCode());
      return false;
    }
    invoice.pay(result.transactionId());
    invoices.save(invoice);
    events.publishAll(invoice.pullEvents());
    logger.log("invoice " + invoiceId + " paid, txn " + result.transactionId());
    return true;
  }

  /** Reacts to OrderCancelled: refunds the invoice of the order if it was paid. */
  public void refundInvoiceFor(OrderCancelled order) {
    Optional<Invoice> paidInvoice = invoices.findByOrderId(order.orderId()).filter(Invoice::isPaid);
    if (paidInvoice.isEmpty()) {
      return;
    }
    Invoice invoice = paidInvoice.get();
    if (payments.refund(invoice.transactionId(), invoice.total()).accepted()) {
      invoice.refund();
      invoices.save(invoice);
      logger.log("invoice " + invoice.id() + " refunded");
    }
  }

  /** Finds the invoice of an order. */
  public Optional<Invoice> invoiceForOrder(OrderId orderId) {
    return invoices.findByOrderId(orderId);
  }

  /**
   * Returns the invoice of an order as printed for the customer.
   *
   * @throws DomainException if the order has no invoice
   */
  public String printInvoice(OrderId orderId) {
    Invoice invoice =
        invoiceForOrder(orderId)
            .orElseThrow(() -> new DomainException("no invoice for order " + orderId));
    return "INVOICE "
        + invoice.id()
        + " ("
        + invoice.status()
        + ")\n"
        + "order    : "
        + invoice.orderId()
        + "\n"
        + "client   : "
        + invoice.customerName()
        + " <"
        + invoice.customerEmail()
        + ">\n"
        + "excl vat : "
        + invoice.amountExclVat().formatted()
        + "\n"
        + "vat      : "
        + invoice.vat().formatted()
        + "\n"
        + "total    : "
        + invoice.total().formatted();
  }
}
