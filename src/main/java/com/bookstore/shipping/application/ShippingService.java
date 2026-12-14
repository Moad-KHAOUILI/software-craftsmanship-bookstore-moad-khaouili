package com.bookstore.shipping.application;

import com.bookstore.sales.domain.OrderPlaced;
import com.bookstore.shared.application.Logger;
import com.bookstore.shared.application.Text;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.OrderId;
import com.bookstore.shipping.domain.Shipment;
import com.bookstore.shipping.domain.ShipmentRepository;
import java.util.Optional;

/** Use cases of Shipping: creating parcels, following them and printing their labels. */
public class ShippingService {

  private static final String LABEL_BORDER = "+----------------------------------+";
  private static final int LABEL_WIDTH = 33;

  private final ShipmentRepository shipments;
  private final Logger logger;

  /**
   * Creates the service.
   *
   * @param shipments where the shipments are kept
   * @param logger the operations log
   */
  public ShippingService(ShipmentRepository shipments, Logger logger) {
    this.shipments = shipments;
    this.logger = logger;
  }

  /** Reacts to OrderPlaced: creates the shipment, unless the customer picks the order up. */
  public void createShipmentFor(OrderPlaced order) {
    if (!order.needsShipment()) {
      return;
    }
    Shipment shipment =
        new Shipment(
            shipments.nextId(),
            order.orderId(),
            order.deliveryAddress(),
            order.priority(),
            order.shippingCost(),
            order.weightGrams());
    shipments.save(shipment);
    logger.log(
        "shipment "
            + shipment.id()
            + " created with "
            + shipment.carrier()
            + " for order "
            + order.orderId());
  }

  /** Reacts to OrderShipped: records that the parcel was handed to the carrier. */
  public void handOverToCarrier(OrderId orderId) {
    Optional<Shipment> shipment = shipments.findByOrderId(orderId);
    if (shipment.isEmpty()) {
      logger.error("no shipment for order " + orderId);
      return;
    }
    shipment.get().markShipped();
    shipments.save(shipment.get());
    logger.log("shipment " + shipment.get().id() + " handed over to " + shipment.get().carrier());
  }

  /** Reacts to OrderDelivered: records that the parcel reached the customer. */
  public void markDelivered(OrderId orderId) {
    shipments
        .findByOrderId(orderId)
        .ifPresent(
            shipment -> {
              shipment.markDelivered();
              shipments.save(shipment);
            });
  }

  /** Finds the shipment of an order. */
  public Optional<Shipment> shipmentForOrder(OrderId orderId) {
    return shipments.findByOrderId(orderId);
  }

  /**
   * Returns the label to stick on the parcel of an order.
   *
   * @throws DomainException if the order has no shipment
   */
  public String printLabel(OrderId orderId) {
    Shipment shipment =
        shipmentForOrder(orderId)
            .orElseThrow(() -> new DomainException("no shipment for order " + orderId));
    return LABEL_BORDER
        + "\n"
        + labelLine(shipment.carrier().name())
        + labelLine(shipment.destination().streetLine())
        + labelLine(shipment.destination().cityLine())
        + labelLine(shipment.destination().country().code())
        + labelLine("track: " + shipment.trackingCode())
        + LABEL_BORDER;
  }

  private static String labelLine(String text) {
    return "| " + Text.pad(text, LABEL_WIDTH) + "|\n";
  }
}
