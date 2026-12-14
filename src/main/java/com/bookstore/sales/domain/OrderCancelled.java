package com.bookstore.sales.domain;

import com.bookstore.shared.domain.DomainEvent;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.OrderId;
import java.util.List;

/**
 * An order was cancelled before it was shipped. Billing refunds a paid invoice, Inventory releases
 * the reserved copies and Notification tells the customer.
 *
 * @param orderId the order
 * @param customerEmail where the cancellation notice goes
 * @param items the books and copies that were reserved
 */
public record OrderCancelled(OrderId orderId, EmailAddress customerEmail, List<OrderedItem> items)
    implements DomainEvent {}
