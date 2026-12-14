package com.bookstore.shared.domain;

/**
 * Identifies an order. Invoices and shipments hold this id instead of the Order itself.
 *
 * @param value the id, such as ORD-1
 */
public record OrderId(String value) {

  @Override
  public String toString() {
    return value;
  }
}
