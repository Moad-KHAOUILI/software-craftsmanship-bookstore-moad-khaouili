package com.bookstore.shipping.application;

import com.bookstore.sales.domain.Order;
import com.bookstore.shared.domain.Country;
import com.bookstore.shared.infrastructure.Logger;
import com.bookstore.shared.infrastructure.Utils;
import com.bookstore.shipping.domain.Carrier;
import com.bookstore.shipping.domain.Shipment;
import com.bookstore.shipping.infrastructure.ShipmentDao;

public class ShippingService {

  private ShipmentDao shipmentDao = new ShipmentDao();
  private Logger logger = Logger.getInstance();

  public Shipment createShipment(Order order) {
    Shipment shipment = new Shipment();
    shipment.setId(shipmentDao.nextId());
    shipment.setOrderId(order.getId());
    shipment.setStreet(order.getCustomer().getStreet());
    shipment.setHouseNumber(order.getCustomer().getHouseNumber());
    shipment.setZipCode(order.getCustomer().getZipCode());
    shipment.setCity(order.getCustomer().getCity());
    shipment.setCountry(order.getCustomer().getCountry());

    int weight = 0;
    for (int i = 0; i < order.getLines().size(); i++) {
      weight =
          weight
              + (order.getLines().get(i).getBook().getWeightGrams()
                  * order.getLines().get(i).getQuantity());
    }
    shipment.setTotalWeightGrams(weight);

    Carrier carrier =
        Carrier.forDestination(new Country(order.getCustomer().getCountry()), order.isPriority());
    shipment.setCarrier(carrier.name());
    shipment.setTrackingCode(
        carrier.trackingPrefix() + shipment.getId().replace("SHIP-", "") + order.getId());
    shipment.setStatus("CREATED");
    shipment.setCost(order.getShippingCost());
    shipmentDao.save(shipment);

    order.setTrackingCode(shipment.getTrackingCode());
    logger.log(
        "shipment "
            + shipment.getId()
            + " created with "
            + carrier
            + " for order "
            + order.getId());
    return shipment;
  }

  public void markAsShipped(String orderId) {
    Shipment shipment = shipmentDao.findByOrderId(orderId);
    if (shipment == null) {
      logger.error("no shipment for order " + orderId);
      return;
    }
    shipment.setStatus("SHIPPED");
    shipmentDao.save(shipment);
    logger.log("shipment " + shipment.getId() + " handed over to " + shipment.getCarrier());
  }

  public void markAsDelivered(String orderId) {
    Shipment shipment = shipmentDao.findByOrderId(orderId);
    shipment.setStatus("DELIVERED");
    shipmentDao.save(shipment);
  }

  public String printLabel(String orderId) {
    Shipment shipment = shipmentDao.findByOrderId(orderId);
    String label = "";
    label = label + "+----------------------------------+\n";
    label = label + "| " + Utils.pad(shipment.getCarrier(), 33) + "|\n";
    label =
        label
            + "| "
            + Utils.pad(shipment.getStreet() + " " + shipment.getHouseNumber(), 33)
            + "|\n";
    label = label + "| " + Utils.pad(shipment.getZipCode() + " " + shipment.getCity(), 33) + "|\n";
    label = label + "| " + Utils.pad(shipment.getCountry(), 33) + "|\n";
    label = label + "| " + Utils.pad("track: " + shipment.getTrackingCode(), 33) + "|\n";
    label = label + "+----------------------------------+";
    return label;
  }

  public Shipment getShipmentForOrder(String orderId) {
    return shipmentDao.findByOrderId(orderId);
  }
}
