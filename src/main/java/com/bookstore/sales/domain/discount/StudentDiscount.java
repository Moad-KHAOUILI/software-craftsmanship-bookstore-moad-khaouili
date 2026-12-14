package com.bookstore.sales.domain.discount;

import com.bookstore.shared.domain.Money;

/** Students: 5%, 8% with the summer coupon, and 10% above 100 euros whatever the coupon. */
public class StudentDiscount implements DiscountPolicy {

  @Override
  public Money discountOn(Money subTotal, String couponCode) {
    if (subTotal.isMoreThan(100)) {
      return subTotal.times(0.10);
    }
    return subTotal.times(SUMMER_COUPON.equals(couponCode) ? 0.08 : 0.05);
  }
}
