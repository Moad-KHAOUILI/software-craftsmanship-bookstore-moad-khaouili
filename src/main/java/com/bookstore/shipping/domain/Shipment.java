package com.bookstore.shipping.domain;

import com.bookstore.shared.domain.Address;
import com.bookstore.shared.domain.Money;
import com.bookstore.shared.domain.OrderId;

/**
 * The parcel that delivers one order. Aggregate root of Shipping. It references its order by id and
 * records the delivery address and the shipping cost the customer paid, as they were when the order
 * was placed.
 */
public class Shipment {

  private final String id;
  private final OrderId orderId;
  private final Address destination;
  private final Carrier carrier;
  private final String trackingCode;
  private final Money cost;
  private final int weightGrams;
  private ShipmentStatus status = ShipmentStatus.CREATED;

  /**
   * Creates the shipment of an order; the carrier follows from the destination.
   *
   * @param id the id, such as SHIP-1; its number becomes part of the tracking code
   * @param orderId the order
   * @param destination where the parcel goes
   * @param priority whether the customer paid for priority handling
   * @param cost the shipping cost the customer paid
   * @param weightGrams the weight of the parcel
   */
  public Shipment(
      String id,
      OrderId orderId,
      Address destination,
      boolean priority,
      Money cost,
      int weightGrams) {
    this.id = id;
    this.orderId = orderId;
    this.destination = destination;
    this.carrier = Carrier.forDestination(destination.country(), priority);
    this.trackingCode = carrier.trackingPrefix() + sequenceNumber(id) + orderId;
    this.cost = cost;
    this.weightGrams = weightGrams;
  }

  /** Records that the parcel was handed to the carrier. */
  public void markShipped() {
    status = ShipmentStatus.SHIPPED;
  }

  /** Records that the parcel reached the customer. */
  public void markDelivered() {
    status = ShipmentStatus.DELIVERED;
  }

  private static String sequenceNumber(String id) {
    return id.substring(id.indexOf('-') + 1);
  }

  public String id() {
    return id;
  }

  public OrderId orderId() {
    return orderId;
  }

  public Address destination() {
    return destination;
  }

  public Carrier carrier() {
    return carrier;
  }

  public String trackingCode() {
    return trackingCode;
  }

  public Money cost() {
    return cost;
  }

  public int weightGrams() {
    return weightGrams;
  }

  public ShipmentStatus status() {
    return status;
  }
}
