package com.bookstore.sales.domain;

import com.bookstore.shared.domain.DomainException;

/** How a customer pays for an order. */
public enum PaymentMethod {
  CARD,
  PAYPAL,
  TRANSFER;

  /** Whether the order is paid while it is placed, rather than later by bank transfer. */
  public boolean isPaidAtCheckout() {
    return this != TRANSFER;
  }

  /**
   * Reads a payment method by name.
   *
   * @throws DomainException if the bookstore does not accept this method
   */
  public static PaymentMethod fromCode(String code) {
    for (PaymentMethod method : values()) {
      if (method.name().equals(code)) {
        return method;
      }
    }
    throw new DomainException("unsupported payment method " + code);
  }
}
