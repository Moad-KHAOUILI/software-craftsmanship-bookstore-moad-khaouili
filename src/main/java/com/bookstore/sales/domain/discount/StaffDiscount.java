package com.bookstore.sales.domain.discount;

import com.bookstore.shared.domain.Money;

/** Staff: always a quarter off; coupons do not add anything. */
public class StaffDiscount implements DiscountPolicy {

  @Override
  public Money discountOn(Money subTotal, String couponCode) {
    return subTotal.times(0.25);
  }
}
