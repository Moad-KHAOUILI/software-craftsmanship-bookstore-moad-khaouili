package com.bookstore.sales.domain;

import com.bookstore.sales.domain.discount.DiscountPolicies;
import com.bookstore.shared.domain.Money;

/**
 * Calculates the discount, VAT, shipping cost and total of an order. A domain service: the rules
 * involve the buyer and the delivery as much as the order lines.
 */
public class OrderPricing {

  private static final Money GIFT_WRAP_PRICE = Money.of(3.5);
  private static final int LOYALTY_BONUS_THRESHOLD = 500;
  private static final Money LOYALTY_BONUS = Money.of(5.0);
  private static final int HEAVY_PARCEL_GRAMS = 2000;
  private static final Money HEAVY_PARCEL_SURCHARGE = Money.of(3.0);
  private static final double PRIORITY_FACTOR = 1.5;
  private static final Money FOREIGN_SURCHARGE = Money.of(7.5);
  private static final double FREE_STANDARD_SHIPPING_ABOVE = 50;

  private final DiscountPolicies discountPolicies = new DiscountPolicies();

  /**
   * Calculates the price of an order.
   *
   * @param subTotal the sum of the order lines
   * @param weightGrams the weight of the whole order
   * @param buyer the customer, whose category, loyalty points and country affect the price
   * @param delivery the delivery the customer chose
   * @param couponCode the coupon the customer entered, or null
   * @return the price, not rounded
   */
  public PriceBreakdown price(
      Money subTotal, int weightGrams, Buyer buyer, DeliveryOptions delivery, String couponCode) {
    Money discount = discount(subTotal, buyer, couponCode);
    Money vat = subTotal.minus(discount).times(buyer.address().country().vatRate());
    Money shippingCost = shippingCost(subTotal, weightGrams, buyer, delivery);
    Money total = subTotal.minus(discount).plus(vat).plus(shippingCost);
    if (delivery.giftWrap()) {
      total = total.plus(GIFT_WRAP_PRICE);
    }
    return new PriceBreakdown(subTotal, discount, vat, shippingCost, total);
  }

  private Money discount(Money subTotal, Buyer buyer, String couponCode) {
    Money discount = discountPolicies.forType(buyer.type()).discountOn(subTotal, couponCode);
    if (buyer.loyaltyPoints() > LOYALTY_BONUS_THRESHOLD) {
      discount = discount.plus(LOYALTY_BONUS);
    }
    return discount;
  }

  private Money shippingCost(
      Money subTotal, int weightGrams, Buyer buyer, DeliveryOptions delivery) {
    Money cost = delivery.method().baseCost();
    if (weightGrams > HEAVY_PARCEL_GRAMS) {
      cost = cost.plus(HEAVY_PARCEL_SURCHARGE);
    }
    if (delivery.priority()) {
      cost = cost.times(PRIORITY_FACTOR);
    }
    if (!buyer.address().country().isHomeCountry()) {
      cost = cost.plus(FOREIGN_SURCHARGE);
    }
    if (subTotal.isMoreThan(FREE_STANDARD_SHIPPING_ABOVE)
        && delivery.method() == ShippingMethod.STANDARD) {
      cost = Money.ZERO;
    }
    return cost;
  }
}
