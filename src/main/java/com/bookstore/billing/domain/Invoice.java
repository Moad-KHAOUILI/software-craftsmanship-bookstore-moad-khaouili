package com.bookstore.billing.domain;

import com.bookstore.shared.domain.AggregateRoot;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Money;
import com.bookstore.shared.domain.OrderId;

/**
 * What a customer owes for one order. Aggregate root of Billing. It references its order by id and
 * keeps its own copy of the customer's name and address, as an invoice must not change when the
 * customer later does.
 */
public class Invoice extends AggregateRoot {

  private final String id;
  private final OrderId orderId;
  private final String customerName;
  private final EmailAddress customerEmail;
  private final InvoiceAmounts amounts;
  private InvoiceStatus status;
  private String transactionId;

  private Invoice(
      String id,
      OrderId orderId,
      String customerName,
      EmailAddress customerEmail,
      InvoiceAmounts amounts) {
    this.id = id;
    this.orderId = orderId;
    this.customerName = customerName;
    this.customerEmail = customerEmail;
    this.amounts = amounts;
    this.status = InvoiceStatus.OPEN;
  }

  /**
   * Issues the invoice of an order.
   *
   * @param id the id of the new invoice
   * @param orderId the order
   * @param customerName the name printed on the invoice
   * @param customerEmail the address of the customer
   * @param amounts the amounts of the order
   * @param paidWithTransaction the transaction if the order was paid at checkout, or null
   * @return a PAID invoice when the order was paid at checkout, an OPEN one otherwise
   */
  public static Invoice issue(
      String id,
      OrderId orderId,
      String customerName,
      EmailAddress customerEmail,
      InvoiceAmounts amounts,
      String paidWithTransaction) {
    Invoice invoice = new Invoice(id, orderId, customerName, customerEmail, amounts);
    if (paidWithTransaction != null) {
      invoice.status = InvoiceStatus.PAID;
      invoice.transactionId = paidWithTransaction;
    }
    return invoice;
  }

  /**
   * Records the payment of an open invoice and raises InvoicePaid.
   *
   * @param paymentTransactionId the transaction of the payment
   * @throws DomainException if the invoice is not open
   */
  public void pay(String paymentTransactionId) {
    if (status != InvoiceStatus.OPEN) {
      throw new DomainException("invoice " + id + " is already paid");
    }
    status = InvoiceStatus.PAID;
    transactionId = paymentTransactionId;
    raise(new InvoicePaid(id, orderId, paymentTransactionId));
  }

  /**
   * Records that the payment was given back.
   *
   * @throws DomainException if the invoice was not paid
   */
  public void refund() {
    if (status != InvoiceStatus.PAID) {
      throw new DomainException("invoice " + id + " was not paid");
    }
    status = InvoiceStatus.REFUNDED;
  }

  /** Whether the invoice was paid and not refunded. */
  public boolean isPaid() {
    return status == InvoiceStatus.PAID;
  }

  public String id() {
    return id;
  }

  public OrderId orderId() {
    return orderId;
  }

  public String customerName() {
    return customerName;
  }

  public EmailAddress customerEmail() {
    return customerEmail;
  }

  public Money amountExclVat() {
    return amounts.exclVat();
  }

  public Money vat() {
    return amounts.vat();
  }

  public Money total() {
    return amounts.total();
  }

  public InvoiceStatus status() {
    return status;
  }

  public String transactionId() {
    return transactionId;
  }
}
