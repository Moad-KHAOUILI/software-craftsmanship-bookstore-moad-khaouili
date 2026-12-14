package com.bookstore.sales.domain.discount;

import com.bookstore.shared.domain.Money;

/** Gold customers: 10%, 15% above 100 euros, and two points more with the summer coupon. */
public class GoldCustomerDiscount implements DiscountPolicy {

  @Override
  public Money discountOn(Money subTotal, String couponCode) {
    boolean summer = SUMMER_COUPON.equals(couponCode);
    if (subTotal.isMoreThan(100)) {
      return subTotal.times(summer ? 0.20 : 0.15);
    }
    return subTotal.times(summer ? 0.12 : 0.10);
  }
}
