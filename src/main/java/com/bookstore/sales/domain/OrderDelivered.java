package com.bookstore.sales.domain;

import com.bookstore.shared.domain.DomainEvent;
import com.bookstore.shared.domain.OrderId;

/**
 * An order reached the customer.
 *
 * @param orderId the order
 */
public record OrderDelivered(OrderId orderId) implements DomainEvent {}
