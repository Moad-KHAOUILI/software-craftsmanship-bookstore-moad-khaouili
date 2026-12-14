package com.bookstore.shared.domain;

/**
 * An amount of euros.
 *
 * <p>Money keeps the exact amount it was calculated with and rounds to whole cents only when it is
 * shown or compared. That reproduces the arithmetic of the original code exactly, which the golden
 * master depends on: rounding every intermediate result would move some totals by a cent. See ADR
 * 0005 for why the amount is a double rather than a BigDecimal.
 */
public final class Money implements Comparable<Money> {

  /** No money at all. */
  public static final Money ZERO = new Money(0.0);

  private final double amount;

  private Money(double amount) {
    this.amount = amount;
  }

  /**
   * Creates an amount.
   *
   * @param amount the amount in euros, such as 42.50
   * @return the amount as money
   */
  public static Money of(double amount) {
    return new Money(amount);
  }

  /** Returns the sum of this amount and the other one. */
  public Money plus(Money other) {
    return new Money(amount + other.amount);
  }

  /** Returns this amount minus the other one; the result can be negative. */
  public Money minus(Money other) {
    return new Money(amount - other.amount);
  }

  /** Returns this amount multiplied by a factor, such as a VAT rate or a discount percentage. */
  public Money times(double factor) {
    return new Money(amount * factor);
  }

  /** Returns this amount divided by a number, such as 100 to turn a percentage into a fraction. */
  public Money dividedBy(double divisor) {
    return new Money(amount / divisor);
  }

  /** Returns this amount rounded to whole cents, half a cent rounding up. */
  public Money rounded() {
    return new Money(Math.round(amount * 100.0) / 100.0);
  }

  /** Returns the amount in whole cents, as payment providers expect it. */
  public long cents() {
    return Math.round(amount * 100.0);
  }

  /** Whether this amount is strictly larger than the given number of euros. */
  public boolean isMoreThan(double euros) {
    return amount > euros;
  }

  /** Whether this amount is below zero. */
  public boolean isNegative() {
    return amount < 0;
  }

  /**
   * Returns the exact amount as a number. Only for code that has to print a plain number, such as
   * the CSV report; calculations stay in Money.
   */
  public double toDouble() {
    return amount;
  }

  /** Returns the amount as shown to customers, such as {@code 42.50 EUR}. */
  public String formatted() {
    return String.format("%.2f", amount) + " EUR";
  }

  @Override
  public int compareTo(Money other) {
    return Long.compare(cents(), other.cents());
  }

  /** Two amounts are equal when they are the same number of cents. */
  @Override
  public boolean equals(Object other) {
    return other instanceof Money && ((Money) other).cents() == cents();
  }

  @Override
  public int hashCode() {
    return Long.hashCode(cents());
  }

  @Override
  public String toString() {
    return formatted();
  }
}
