package com.bookstore.sales.domain;

import com.bookstore.shared.domain.Money;

/**
 * The price of an order, split the way the order summary and the invoice show it. The amounts are
 * exact; round them to cents when they are stored on the order.
 *
 * @param subTotal the sum of the order lines, before discount
 * @param discount the discount on the subtotal
 * @param vat the VAT on the subtotal minus the discount
 * @param shippingCost what the customer pays for delivery
 * @param total what the customer pays in all, gift wrapping included
 */
public record PriceBreakdown(
    Money subTotal, Money discount, Money vat, Money shippingCost, Money total) {}
