package com.bookstore.sales.domain;

import com.bookstore.shared.domain.Address;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainEvent;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Money;
import com.bookstore.shared.domain.OrderId;
import java.util.List;

/**
 * A customer placed an order. Billing issues the invoice, Shipping creates the shipment, Inventory
 * reserves the copies, Customers awards loyalty points and Notification sends the confirmation,
 * each on its own.
 *
 * @param orderId the order
 * @param customerId who placed it
 * @param customerName the name on the invoice and the confirmation
 * @param customerEmail where the confirmation goes
 * @param deliveryAddress where the order is delivered
 * @param needsShipment false when the customer picks the order up
 * @param priority whether the customer paid for priority handling
 * @param items the books and copies ordered
 * @param weightGrams the weight of the whole order
 * @param amountExclVat the subtotal minus the discount
 * @param vat the VAT
 * @param shippingCost what the customer paid for delivery
 * @param total what the customer pays in all
 * @param paid whether the order was paid at checkout
 * @param paymentTransactionId the transaction of that payment, or null
 */
public record OrderPlaced(
    OrderId orderId,
    CustomerId customerId,
    String customerName,
    EmailAddress customerEmail,
    Address deliveryAddress,
    boolean needsShipment,
    boolean priority,
    List<OrderedItem> items,
    int weightGrams,
    Money amountExclVat,
    Money vat,
    Money shippingCost,
    Money total,
    boolean paid,
    String paymentTransactionId)
    implements DomainEvent {}
