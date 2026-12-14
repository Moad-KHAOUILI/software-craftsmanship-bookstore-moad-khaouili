package com.bookstore.shared.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CountryTest {

  @ParameterizedTest(name = "{0} pays {1} VAT")
  @CsvSource({"BE, 0.21", "NL, 0.21", "LU, 0.17", "FR, 0.20", "DE, 0.19", "US, 0.07"})
  void knowsTheVatRateOfEveryCountryWeShipTo(String code, double expectedRate) {
    assertEquals(expectedRate, new Country(code).vatRate());
  }

  @Test
  void anUnknownCountryPaysTheBelgianRate() {
    assertEquals(0.21, new Country("JP").vatRate());
  }

  @Test
  void rejectsACodeThatIsNotTwoLetters() {
    InvalidValueException error =
        assertThrows(InvalidValueException.class, () -> new Country("BEL"));
    assertEquals("country must be a 2 letter code", error.getMessage());
  }

  @Test
  void onlyBelgiumIsTheHomeCountry() {
    assertTrue(new Country("BE").isHomeCountry());
    assertFalse(new Country("NL").isHomeCountry());
  }

  @Test
  void twoCountriesWithTheSameCodeAreEqual() {
    assertEquals(new Country("FR"), new Country("FR"));
  }
}
