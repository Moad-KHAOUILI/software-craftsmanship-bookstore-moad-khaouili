package com.bookstore.sales.domain;

import com.bookstore.shared.domain.Country;
import com.bookstore.shared.domain.Money;

/** Calculates the discount, VAT, shipping cost and total of an order. */
public class OrderPricing {

  private static final Money GIFT_WRAP_PRICE = Money.of(3.5);

  /** Calculates the price of an order. */
  public PriceBreakdown price(
      Money subTotal,
      int weightGrams,
      String customerType,
      int loyaltyPoints,
      Country country,
      String shippingMethod,
      boolean priority,
      boolean giftWrap,
      String couponCode) {
    Money discount = discount(subTotal, customerType, loyaltyPoints, couponCode);
    Money vat = subTotal.minus(discount).times(country.vatRate());
    Money shippingCost = shippingCost(subTotal, weightGrams, country, shippingMethod, priority);
    Money total = subTotal.minus(discount).plus(vat).plus(shippingCost);
    if (giftWrap) {
      total = total.plus(GIFT_WRAP_PRICE);
    }
    return new PriceBreakdown(subTotal, discount, vat, shippingCost, total);
  }

  // TODO the marketing team wants configurable discount rules (ticket BOOK-233)
  private Money discount(
      Money subTotal, String customerType, int loyaltyPoints, String couponCode) {
    Money discount;
    if (customerType.equals("GOLD")) {
      if (subTotal.isMoreThan(100)) {
        if (couponCode != null && couponCode.equals("SUMMER")) {
          discount = subTotal.times(0.20);
        } else {
          discount = subTotal.times(0.15);
        }
      } else {
        if (couponCode != null && couponCode.equals("SUMMER")) {
          discount = subTotal.times(0.12);
        } else {
          discount = subTotal.times(0.10);
        }
      }
    } else if (customerType.equals("STUDENT")) {
      if (subTotal.isMoreThan(100)) {
        discount = subTotal.times(0.10);
      } else {
        if (couponCode != null && couponCode.equals("SUMMER")) {
          discount = subTotal.times(0.08);
        } else {
          discount = subTotal.times(0.05);
        }
      }
    } else if (customerType.equals("STAFF")) {
      discount = subTotal.times(0.25);
    } else {
      if (couponCode != null && couponCode.equals("SUMMER")) {
        discount = subTotal.times(0.05);
      } else if (couponCode != null && couponCode.equals("WELCOME10")) {
        discount = Money.of(10.0);
      } else {
        discount = Money.ZERO;
      }
    }
    if (loyaltyPoints > 500) {
      discount = discount.plus(Money.of(5.0));
    }
    return discount;
  }

  private Money shippingCost(
      Money subTotal, int weightGrams, Country country, String shippingMethod, boolean priority) {
    Money cost = Money.of(4.99);
    if (shippingMethod.equals("PICKUP")) {
      cost = Money.ZERO;
    } else if (shippingMethod.equals("EXPRESS")) {
      cost = Money.of(12.50);
    }
    if (weightGrams > 2000) {
      cost = cost.plus(Money.of(3.0));
    }
    if (priority) {
      cost = cost.times(1.5);
    }
    if (!country.isHomeCountry()) {
      cost = cost.plus(Money.of(7.5));
    }
    if (subTotal.isMoreThan(50) && shippingMethod.equals("STANDARD")) {
      cost = Money.ZERO;
    }
    return cost;
  }
}
