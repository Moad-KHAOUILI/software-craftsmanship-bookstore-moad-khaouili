package com.bookstore.sales.domain;

import com.bookstore.shared.domain.Isbn;
import com.bookstore.shared.domain.Money;

/**
 * One book on an order. Part of the Order aggregate: it can only be reached through its order. It
 * records the title, price and weight at the moment of ordering, so a later price change in the
 * catalog does not change an order that was already placed.
 *
 * @param isbn the book
 * @param title the title, as printed on the summary
 * @param quantity the number of copies
 * @param unitPrice the price of one copy, excluding VAT, not rounded
 * @param weightGramsPerCopy the weight of one copy
 */
public record OrderLine(
    Isbn isbn, String title, int quantity, Money unitPrice, int weightGramsPerCopy) {

  /** Returns the price of all copies on this line, not rounded. */
  public Money lineTotal() {
    return unitPrice.times(quantity);
  }

  /** Returns the weight of all copies on this line. */
  public int weightGrams() {
    return weightGramsPerCopy * quantity;
  }
}
