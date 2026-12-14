package com.bookstore.catalog.domain;

import com.bookstore.shared.domain.Money;

/**
 * A discount granted for a season, on top of another price rule. A summer discount takes another 5%
 * off the price the other rule gives (Decorator: it wraps a rule and adds to it).
 */
public class SeasonalDiscount implements PriceRule {

  private static final double SUMMER_FACTOR = 0.95;

  private final PriceRule base;
  private final Season season;

  /**
   * Creates the discount.
   *
   * @param base the rule whose price the seasonal discount reduces further
   * @param season the season the discount was granted for
   */
  public SeasonalDiscount(PriceRule base, Season season) {
    this.base = base;
    this.season = season;
  }

  @Override
  public Money apply(Money listPrice) {
    Money price = base.apply(listPrice);
    if (season == Season.SUMMER) {
      return price.times(SUMMER_FACTOR);
    }
    return price;
  }
}
