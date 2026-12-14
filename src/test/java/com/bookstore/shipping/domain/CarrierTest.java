package com.bookstore.shipping.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bookstore.shared.domain.Country;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CarrierTest {

  @ParameterizedTest(name = "a parcel to {0} with priority {1} goes with {2}")
  @CsvSource({
    "BE, false, BPOST",
    "BE, true, BPOST_EXPRESS",
    "NL, true, POSTNL",
    "FR, true, DHL",
    "DE, false, DHL",
    "LU, false, DHL",
    "US, false, UPS"
  })
  void choosesTheCarrierByDestination(String country, boolean priority, Carrier expected) {
    assertEquals(expected, Carrier.forDestination(new Country(country), priority));
  }

  @ParameterizedTest(name = "{0} tracking codes start with {1}")
  @CsvSource({"BPOST, BP", "BPOST_EXPRESS, BP", "DHL, DH", "UPS, UP"})
  void trackingCodesStartWithTheFirstTwoLettersOfTheCarrier(Carrier carrier, String prefix) {
    assertEquals(prefix, carrier.trackingPrefix());
  }
}
