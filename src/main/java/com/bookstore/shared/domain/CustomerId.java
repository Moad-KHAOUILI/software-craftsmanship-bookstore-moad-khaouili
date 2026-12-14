package com.bookstore.shared.domain;

/**
 * Identifies a customer. Other aggregates hold this id instead of the Customer itself.
 *
 * @param value the id, such as CUST-1
 */
public record CustomerId(String value) {

  @Override
  public String toString() {
    return value;
  }
}
