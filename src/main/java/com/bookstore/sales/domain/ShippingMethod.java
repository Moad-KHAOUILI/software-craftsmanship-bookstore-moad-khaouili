package com.bookstore.sales.domain;

import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.Money;

/** How an order reaches the customer, and the base price of that delivery. */
public enum ShippingMethod {
  STANDARD(4.99),
  EXPRESS(12.50),
  PICKUP(0.0);

  private final Money baseCost;

  ShippingMethod(double baseCost) {
    this.baseCost = Money.of(baseCost);
  }

  /** Returns the price of this delivery before surcharges. */
  public Money baseCost() {
    return baseCost;
  }

  /** Whether a carrier delivers the order; a picked-up order needs no shipment. */
  public boolean needsShipment() {
    return this != PICKUP;
  }

  /**
   * Reads a shipping method by name.
   *
   * @throws DomainException if the bookstore does not offer this method
   */
  public static ShippingMethod fromCode(String code) {
    for (ShippingMethod method : values()) {
      if (method.name().equals(code)) {
        return method;
      }
    }
    throw new DomainException("unsupported shipping method " + code);
  }
}
