package com.bookstore.shared.domain;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ValueObjectsTest {

  @Test
  void anIsbnHasThirteenDigitsWithoutItsDashes() {
    assertDoesNotThrow(() -> new Isbn("978-0132350884"));
  }

  @Test
  void anIsbnOfTheWrongLengthIsRejectedWithTheValueInTheMessage() {
    InvalidValueException error = assertThrows(InvalidValueException.class, () -> new Isbn("123"));
    assertEquals("invalid isbn: 123", error.getMessage());
  }

  @Test
  void twoIsbnsWithTheSameValueAreEqual() {
    assertEquals(new Isbn("978-0132350884"), new Isbn("978-0132350884"));
  }

  @Test
  void anEmailAddressNeedsAnAtSignADotAndSixCharacters() {
    assertDoesNotThrow(() -> new EmailAddress("ann@example.com"));
    assertThrows(InvalidValueException.class, () -> new EmailAddress("ann.example.com"));
    assertThrows(InvalidValueException.class, () -> new EmailAddress("a@b.c"));
  }

  @Test
  void anAddressPrintsTheTwoLinesOfALabel() {
    Address address = new Address("Kerkstraat", "12", "2000", "Antwerpen", new Country("BE"));

    assertEquals("Kerkstraat 12", address.streetLine());
    assertEquals("2000 Antwerpen", address.cityLine());
  }
}
