package com.bookstore.sales.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bookstore.shared.domain.Address;
import com.bookstore.shared.domain.Country;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.CustomerType;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Money;
import org.junit.jupiter.api.Test;

class OrderPricingTest {

  private static final DeliveryOptions STANDARD =
      new DeliveryOptions(ShippingMethod.STANDARD, false, false);
  private static final DeliveryOptions PICKUP =
      new DeliveryOptions(ShippingMethod.PICKUP, false, false);

  private final OrderPricing pricing = new OrderPricing();

  @Test
  void goldCustomerGetsTenPercentOffASmallOrderWithFreeStandardShipping() {
    PriceBreakdown price =
        pricing.price(Money.of(67.45), 1150, buyer(CustomerType.GOLD, "BE", 0), STANDARD, null);

    assertEquals(Money.of(6.75), price.discount().rounded());
    assertEquals(Money.of(12.75), price.vat().rounded());
    assertEquals(Money.ZERO, price.shippingCost().rounded());
    assertEquals(Money.of(73.45), price.total().rounded());
  }

  @Test
  void foreignPriorityExpressOrderPaysWeightSurchargeForeignSurchargeAndGiftWrap() {
    DeliveryOptions expressPriorityGiftWrapped =
        new DeliveryOptions(ShippingMethod.EXPRESS, true, true);

    PriceBreakdown price =
        pricing.price(
            Money.of(177.4615),
            4550,
            buyer(CustomerType.NORMAL, "FR", 0),
            expressPriorityGiftWrapped,
            "WELCOME10");

    assertEquals(Money.of(10.0), price.discount());
    assertEquals(Money.of(30.75), price.shippingCost().rounded());
    assertEquals(Money.of(235.20), price.total().rounded());
  }

  @Test
  void studentPicksUpForFreeAndGetsFivePercent() {
    PriceBreakdown price =
        pricing.price(Money.of(40.99725), 880, buyer(CustomerType.STUDENT, "BE", 0), PICKUP, null);

    assertEquals(Money.of(2.05), price.discount().rounded());
    assertEquals(Money.ZERO, price.shippingCost());
    assertEquals(Money.of(47.13), price.total().rounded());
  }

  @Test
  void moreThanFiveHundredLoyaltyPointsAddFiveEurosOfDiscount() {
    PriceBreakdown price =
        pricing.price(Money.of(40), 500, buyer(CustomerType.NORMAL, "BE", 501), PICKUP, null);

    assertEquals(Money.of(5), price.discount());
  }

  @Test
  void standardShippingCostsFiveEurosUpToFiftyEuros() {
    PriceBreakdown price =
        pricing.price(Money.of(50), 500, buyer(CustomerType.NORMAL, "BE", 0), STANDARD, null);

    assertEquals(Money.of(4.99), price.shippingCost());
  }

  @Test
  void aPickedUpOrderAbroadStillPaysTheForeignSurcharge() {
    PriceBreakdown price =
        pricing.price(Money.of(20), 500, buyer(CustomerType.NORMAL, "NL", 0), PICKUP, null);

    assertEquals(Money.of(7.5), price.shippingCost());
  }

  private static Buyer buyer(CustomerType type, String country, int loyaltyPoints) {
    return new Buyer(
        new CustomerId("CUST-1"),
        "Ann Peeters",
        new EmailAddress("ann@example.com"),
        new Address("Kerkstraat", "12", "2000", "Antwerpen", new Country(country)),
        type,
        loyaltyPoints);
  }
}
