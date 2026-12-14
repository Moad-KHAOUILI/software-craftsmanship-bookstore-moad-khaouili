package com.bookstore.shared.domain;

/**
 * A postal address. It travels as one value: from the customer to the order and from the order to
 * the shipment label, instead of five loose strings copied field by field.
 *
 * @param street the street name
 * @param houseNumber the house number, possibly with a box
 * @param zipCode the postal code
 * @param city the city
 * @param country the country
 */
public record Address(
    String street, String houseNumber, String zipCode, String city, Country country) {

  /** Returns street and house number, as on the first line of a label. */
  public String streetLine() {
    return street + " " + houseNumber;
  }

  /** Returns postal code and city, as on the second line of a label. */
  public String cityLine() {
    return zipCode + " " + city;
  }
}
