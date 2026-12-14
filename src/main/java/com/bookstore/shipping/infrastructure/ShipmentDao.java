package com.bookstore.shipping.infrastructure;

import com.bookstore.shared.infrastructure.Database;
import com.bookstore.shipping.domain.Shipment;
import java.util.List;

public class ShipmentDao {

  private Database db = Database.getInstance();

  public void save(Shipment shipment) {
    db.save("shipments", shipment.getId(), shipment);
  }

  public Shipment findByOrderId(String orderId) {
    List<Object> rows = db.findAll("shipments");
    for (int i = 0; i < rows.size(); i++) {
      Shipment shipment = (Shipment) rows.get(i);
      if (shipment.getOrderId().equals(orderId)) {
        return shipment;
      }
    }
    return null;
  }

  private static int sequence = 0;

  public String nextId() {
    sequence++;
    return "SHIP-" + sequence;
  }
}
