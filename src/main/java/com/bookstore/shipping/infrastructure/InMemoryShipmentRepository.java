package com.bookstore.shipping.infrastructure;

import com.bookstore.shared.domain.OrderId;
import com.bookstore.shipping.domain.Shipment;
import com.bookstore.shipping.domain.ShipmentRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps the shipments in memory and hands out ids SHIP-1, SHIP-2, ... */
public class InMemoryShipmentRepository implements ShipmentRepository {

  private final Map<String, Shipment> shipments = new LinkedHashMap<>();
  private int sequence = 0;

  @Override
  public String nextId() {
    sequence++;
    return "SHIP-" + sequence;
  }

  @Override
  public void save(Shipment shipment) {
    shipments.put(shipment.id(), shipment);
  }

  @Override
  public Optional<Shipment> findByOrderId(OrderId orderId) {
    return shipments.values().stream()
        .filter(shipment -> shipment.orderId().equals(orderId))
        .findFirst();
  }
}
