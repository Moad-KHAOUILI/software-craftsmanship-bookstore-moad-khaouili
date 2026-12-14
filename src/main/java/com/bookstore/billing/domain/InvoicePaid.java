package com.bookstore.billing.domain;

import com.bookstore.shared.domain.DomainEvent;
import com.bookstore.shared.domain.OrderId;

/**
 * An open invoice was paid. Sales marks the order as paid.
 *
 * @param invoiceId the invoice
 * @param orderId the order the invoice belongs to
 * @param transactionId the transaction of the payment
 */
public record InvoicePaid(String invoiceId, OrderId orderId, String transactionId)
    implements DomainEvent {}
