package com.bookstore.sales.domain.discount;

import com.bookstore.shared.domain.Money;

/**
 * The discount one category of customers gets on an order. Strategy pattern: OrderPricing picks the
 * policy for the customer's category, so a new category or a changed rule touches one class instead
 * of a nested conditional in the middle of the pricing.
 */
public interface DiscountPolicy {

  /** The coupon that raises the discount of most categories in the summer. */
  String SUMMER_COUPON = "SUMMER";

  /**
   * Calculates the discount.
   *
   * @param subTotal the sum of the order lines
   * @param couponCode the coupon the customer entered, or null
   * @return the discount, never more than the subtotal
   */
  Money discountOn(Money subTotal, String couponCode);
}
