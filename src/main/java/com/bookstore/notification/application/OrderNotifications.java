package com.bookstore.notification.application;

import com.bookstore.billing.application.BillingService;
import com.bookstore.billing.domain.Invoice;
import com.bookstore.sales.domain.OrderCancelled;
import com.bookstore.sales.domain.OrderPlaced;
import com.bookstore.shipping.application.ShippingService;
import com.bookstore.shipping.domain.Shipment;
import java.util.Optional;

/** Tells customers what happened to their order. */
public class OrderNotifications {

  private final NotificationGateway gateway;
  private final BillingService billing;
  private final ShippingService shipping;
  private final String shopName;

  /**
   * Creates the notifications.
   *
   * @param gateway how messages are sent
   * @param billing to name the invoice in the confirmation
   * @param shipping to give the tracking code in the confirmation
   * @param shopName the name the mails are signed with
   */
  public OrderNotifications(
      NotificationGateway gateway,
      BillingService billing,
      ShippingService shipping,
      String shopName) {
    this.gateway = gateway;
    this.billing = billing;
    this.shipping = shipping;
    this.shopName = shopName;
  }

  /**
   * Reacts to OrderPlaced: confirms the order. Subscribed after Billing and Shipping, so the
   * invoice and the tracking code exist when the mail is written.
   */
  public void confirmOrder(OrderPlaced order) {
    StringBuilder body = new StringBuilder();
    body.append("Dear ").append(order.customerName()).append(",\n\n");
    body.append("Thank you for your order ").append(order.orderId()).append(".\n");
    body.append("Total: ").append(order.total().formatted()).append("\n");
    billing
        .invoiceForOrder(order.orderId())
        .map(Invoice::id)
        .ifPresent(id -> body.append("Invoice: ").append(id).append("\n"));
    Optional<String> trackingCode =
        shipping.shipmentForOrder(order.orderId()).map(Shipment::trackingCode);
    trackingCode.ifPresent(code -> body.append("Tracking code: ").append(code).append("\n"));
    body.append("\n").append(shopName);
    gateway.sendEmail(
        order.customerEmail().value(), "Order " + order.orderId() + " confirmed", body.toString());
  }

  /** Reacts to OrderCancelled: tells the customer the order was cancelled. */
  public void announceCancellation(OrderCancelled order) {
    gateway.sendEmail(
        order.customerEmail().value(),
        "Order " + order.orderId() + " cancelled",
        "Your order has been cancelled.");
  }
}
