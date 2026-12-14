package com.bookstore.sales.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bookstore.shared.domain.Country;
import com.bookstore.shared.domain.CustomerType;
import com.bookstore.shared.domain.Money;
import org.junit.jupiter.api.Test;

class OrderPricingTest {

  private static final Country BELGIUM = new Country("BE");
  private static final Country FRANCE = new Country("FR");

  private final OrderPricing pricing = new OrderPricing();

  @Test
  void goldCustomerGetsTenPercentOffASmallOrderWithFreeStandardShipping() {
    PriceBreakdown price =
        pricing.price(
            Money.of(67.45), 1150, CustomerType.GOLD, 0, BELGIUM, "STANDARD", false, false, null);

    assertEquals(Money.of(6.75), price.discount().rounded());
    assertEquals(Money.of(12.75), price.vat().rounded());
    assertEquals(Money.ZERO, price.shippingCost().rounded());
    assertEquals(Money.of(73.45), price.total().rounded());
  }

  @Test
  void foreignPriorityExpressOrderPaysWeightSurchargeForeignSurchargeAndGiftWrap() {
    PriceBreakdown price =
        pricing.price(
            Money.of(177.4615),
            4550,
            CustomerType.NORMAL,
            0,
            FRANCE,
            "EXPRESS",
            true,
            true,
            "WELCOME10");

    assertEquals(Money.of(10.0), price.discount());
    assertEquals(Money.of(30.75), price.shippingCost().rounded());
    assertEquals(Money.of(235.20), price.total().rounded());
  }

  @Test
  void studentPicksUpForFreeAndGetsFivePercent() {
    PriceBreakdown price =
        pricing.price(
            Money.of(40.99725),
            880,
            CustomerType.STUDENT,
            0,
            BELGIUM,
            "PICKUP",
            false,
            false,
            null);

    assertEquals(Money.of(2.05), price.discount().rounded());
    assertEquals(Money.ZERO, price.shippingCost());
    assertEquals(Money.of(47.13), price.total().rounded());
  }

  @Test
  void staffGetsAQuarterOffWhateverTheCoupon() {
    PriceBreakdown price =
        pricing.price(
            Money.of(40), 500, CustomerType.STAFF, 0, BELGIUM, "PICKUP", false, false, "SUMMER");

    assertEquals(Money.of(10), price.discount());
  }

  @Test
  void moreThanFiveHundredLoyaltyPointsAddFiveEurosOfDiscount() {
    PriceBreakdown price =
        pricing.price(
            Money.of(40), 500, CustomerType.NORMAL, 501, BELGIUM, "PICKUP", false, false, null);

    assertEquals(Money.of(5), price.discount());
  }

  @Test
  void standardShippingCostsFiveEurosUpToFiftyEuros() {
    PriceBreakdown price =
        pricing.price(
            Money.of(50), 500, CustomerType.NORMAL, 0, BELGIUM, "STANDARD", false, false, null);

    assertEquals(Money.of(4.99), price.shippingCost());
  }
}
