package com.bookstore.sales.application;

import com.bookstore.sales.domain.DeliveryOptions;
import com.bookstore.sales.domain.PaymentMethod;
import com.bookstore.sales.domain.ShippingMethod;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainException;

/**
 * Everything a customer chooses when placing an order. Built with {@link #forCustomer}: the builder
 * names every option at the call site, where placeOrder used to take seven positional arguments,
 * two of them unnamed booleans.
 *
 * @param customerId the customer placing the order
 * @param paymentMethod how the customer pays
 * @param cardNumber the card number for card and PayPal payments, null for a bank transfer
 * @param delivery how the order is delivered
 * @param couponCode the coupon the customer entered, or null
 */
public record PlaceOrderCommand(
    CustomerId customerId,
    PaymentMethod paymentMethod,
    String cardNumber,
    DeliveryOptions delivery,
    String couponCode) {

  /** Starts building the order of a customer. */
  public static Builder forCustomer(CustomerId customerId) {
    return new Builder(customerId);
  }

  /** Builds a PlaceOrderCommand step by step. Without options: standard shipping, no extras. */
  public static final class Builder {

    private final CustomerId customerId;
    private PaymentMethod paymentMethod = PaymentMethod.TRANSFER;
    private String cardNumber;
    private ShippingMethod shippingMethod = ShippingMethod.STANDARD;
    private boolean priority;
    private boolean giftWrap;
    private String couponCode;

    private Builder(CustomerId customerId) {
      this.customerId = customerId;
    }

    /**
     * Pays by card or PayPal.
     *
     * @throws DomainException if the bookstore does not accept the method
     */
    public Builder payingWith(String paymentMethod, String cardNumber) {
      this.paymentMethod = PaymentMethod.fromCode(paymentMethod);
      this.cardNumber = cardNumber;
      return this;
    }

    /** Pays later, by bank transfer. */
    public Builder payingByTransfer() {
      this.paymentMethod = PaymentMethod.TRANSFER;
      this.cardNumber = null;
      return this;
    }

    /**
     * Chooses how the order is delivered.
     *
     * @throws DomainException if the bookstore does not offer the method
     */
    public Builder shippedBy(String shippingMethod) {
      this.shippingMethod = ShippingMethod.fromCode(shippingMethod);
      return this;
    }

    /** Asks for priority handling, at a higher shipping cost. */
    public Builder withPriority() {
      this.priority = true;
      return this;
    }

    /** Asks for gift wrapping. */
    public Builder giftWrapped() {
      this.giftWrap = true;
      return this;
    }

    /** Enters a coupon code. */
    public Builder withCoupon(String couponCode) {
      this.couponCode = couponCode;
      return this;
    }

    /** Returns the command. */
    public PlaceOrderCommand build() {
      return new PlaceOrderCommand(
          customerId,
          paymentMethod,
          cardNumber,
          new DeliveryOptions(shippingMethod, priority, giftWrap),
          couponCode);
    }
  }
}
