package com.bookstore.shipping.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bookstore.Fixtures;
import com.bookstore.shared.domain.Money;
import com.bookstore.shared.domain.OrderId;
import org.junit.jupiter.api.Test;

class ShipmentTest {

  private final Shipment shipment =
      new Shipment(
          "SHIP-1", new OrderId("ORD-1"), Fixtures.belgianAddress(), false, Money.ZERO, 1150);

  @Test
  void theCarrierFollowsFromTheDestination() {
    assertEquals(Carrier.BPOST, shipment.carrier());
  }

  @Test
  void theTrackingCodeCombinesCarrierShipmentNumberAndOrder() {
    assertEquals("BP1ORD-1", shipment.trackingCode());
  }

  @Test
  void aNewShipmentWaitsForTheCarrier() {
    assertEquals(ShipmentStatus.CREATED, shipment.status());
  }

  @Test
  void aShipmentIsShippedAndThenDelivered() {
    shipment.markShipped();
    assertEquals(ShipmentStatus.SHIPPED, shipment.status());

    shipment.markDelivered();
    assertEquals(ShipmentStatus.DELIVERED, shipment.status());
  }
}
