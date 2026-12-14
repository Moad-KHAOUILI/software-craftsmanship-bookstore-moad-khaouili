package com.bookstore.catalog.domain;

import com.bookstore.shared.domain.Money;

/** A permanent discount of a percentage of the list price. */
public class PercentageDiscount implements PriceRule {

  private final double percentage;

  /**
   * Creates the discount.
   *
   * @param percentage the discount in percent, such as 15 for 15%
   */
  public PercentageDiscount(double percentage) {
    this.percentage = percentage;
  }

  @Override
  public Money apply(Money listPrice) {
    // (price * percentage) / 100 in this order: the golden master depends on the exact result
    return listPrice.minus(listPrice.times(percentage).dividedBy(100.0));
  }
}
