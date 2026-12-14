package com.bookstore.shipping.domain;

import com.bookstore.shared.domain.OrderId;
import java.util.Optional;

/** The shipments. Implemented outside the domain. */
public interface ShipmentRepository {

  /** Returns a new, unused shipment id. */
  String nextId();

  /** Adds or replaces a shipment. */
  void save(Shipment shipment);

  /** Finds the shipment of an order; an order that is picked up has none. */
  Optional<Shipment> findByOrderId(OrderId orderId);
}
