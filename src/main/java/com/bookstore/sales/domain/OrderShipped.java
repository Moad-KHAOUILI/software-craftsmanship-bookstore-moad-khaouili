package com.bookstore.sales.domain;

import com.bookstore.shared.domain.DomainEvent;
import com.bookstore.shared.domain.OrderId;
import java.util.List;

/**
 * An order was handed to the carrier.
 *
 * @param orderId the order
 * @param items the books and copies that left the warehouse
 */
public record OrderShipped(OrderId orderId, List<OrderedItem> items) implements DomainEvent {}
