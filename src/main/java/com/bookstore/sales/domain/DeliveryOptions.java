package com.bookstore.sales.domain;

/**
 * What the customer chose for the delivery of an order.
 *
 * @param method how the order travels
 * @param priority whether the customer pays extra for priority handling
 * @param giftWrap whether the books are gift wrapped
 */
public record DeliveryOptions(ShippingMethod method, boolean priority, boolean giftWrap) {}
