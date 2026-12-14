package com.bookstore.catalog.domain;

import com.bookstore.shared.domain.Money;

/**
 * How the selling price of a book follows from its list price. Strategy pattern: a book is composed
 * with the rule that applies to it, instead of inheriting it from a subclass.
 */
public interface PriceRule {

  /**
   * Calculates the selling price.
   *
   * @param listPrice the price the publisher lists, excluding VAT
   * @return the price the bookstore sells the book for, excluding VAT, not rounded
   */
  Money apply(Money listPrice);

  /** The rule for a book without discount: the selling price is the list price. */
  static PriceRule listPrice() {
    return listPrice -> listPrice;
  }
}
