package com.bookstore.shared.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MoneyTest {

  @Test
  void isFormattedWithTwoDecimalsAndTheCurrency() {
    assertEquals("42.50 EUR", Money.of(42.5).formatted());
  }

  @Test
  void keepsTheExactAmountUntilItIsRounded() {
    Money discountedPrice = Money.of(49.99).times(0.85);

    assertEquals(42.4915, discountedPrice.toDouble(), 1e-9);
    assertEquals(42.49, discountedPrice.rounded().toDouble());
  }

  @Test
  void roundsHalfACentUp() {
    assertEquals(Money.of(6.75), Money.of(6.745000000000001).rounded());
  }

  @Test
  void addsAndSubtracts() {
    assertEquals(Money.of(60.70), Money.of(67.45).minus(Money.of(6.75)));
    assertEquals(Money.of(73.45), Money.of(60.70).plus(Money.of(12.75)));
  }

  @Test
  void convertsToWholeCentsForThePaymentProvider() {
    assertEquals(13885, Money.of(138.85).cents());
  }

  @Test
  void amountsOfTheSameNumberOfCentsAreEqual() {
    assertEquals(Money.of(41.0), Money.of(40.99725).rounded());
  }

  @Test
  void comparesWithAPlainAmountOfEuros() {
    assertTrue(Money.of(50.01).isMoreThan(50));
    assertFalse(Money.of(50).isMoreThan(50));
  }

  @Test
  void knowsWhenItIsNegative() {
    assertTrue(Money.of(-0.01).isNegative());
    assertFalse(Money.ZERO.isNegative());
  }
}
