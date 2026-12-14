package com.bookstore.sales.domain.discount;

import com.bookstore.shared.domain.Money;

/**
 * Normal customers: no discount, unless they enter the summer coupon (5%) or the welcome coupon (10
 * euros off).
 */
public class CouponDiscount implements DiscountPolicy {

  static final String WELCOME_COUPON = "WELCOME10";

  @Override
  public Money discountOn(Money subTotal, String couponCode) {
    if (SUMMER_COUPON.equals(couponCode)) {
      return subTotal.times(0.05);
    }
    if (WELCOME_COUPON.equals(couponCode)) {
      return Money.of(10.0);
    }
    return Money.ZERO;
  }
}
