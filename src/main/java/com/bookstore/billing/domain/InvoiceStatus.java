package com.bookstore.billing.domain;

/** Whether an invoice still has to be paid. */
public enum InvoiceStatus {
  OPEN,
  PAID,
  REFUNDED
}
