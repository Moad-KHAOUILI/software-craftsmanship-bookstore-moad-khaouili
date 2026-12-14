package com.bookstore.shared.domain;

import java.util.Map;
import java.util.Objects;

/**
 * A country, identified by its two-letter ISO code, and the VAT rate the bookstore charges there.
 *
 * <p>Part of the shared kernel: sales, billing and catalog all need the same VAT rate, and before
 * this class each of them had its own copy of the table.
 */
public final class Country {

  private static final Map<String, Double> VAT_RATES =
      Map.of("BE", 0.21, "NL", 0.21, "LU", 0.17, "FR", 0.20, "DE", 0.19, "US", 0.07);
  private static final double DEFAULT_VAT_RATE = 0.21;
  private static final String HOME_COUNTRY = "BE";

  private final String code;

  /**
   * Creates a country.
   *
   * @param code the two-letter country code, such as BE
   * @throws InvalidValueException if the code is missing or not two characters long
   */
  public Country(String code) {
    if (code == null || code.length() != 2) {
      throw new InvalidValueException("country must be a 2 letter code");
    }
    this.code = code;
  }

  /** Returns the two-letter code, such as BE. */
  public String code() {
    return code;
  }

  /**
   * Returns the VAT rate for this country as a fraction, such as 0.21. Countries the bookstore has
   * no agreement for pay the Belgian rate.
   */
  public double vatRate() {
    return VAT_RATES.getOrDefault(code, DEFAULT_VAT_RATE);
  }

  /** Whether this is the country the bookstore ships from, which has no foreign surcharge. */
  public boolean isHomeCountry() {
    return HOME_COUNTRY.equals(code);
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof Country && ((Country) other).code.equals(code);
  }

  @Override
  public int hashCode() {
    return Objects.hash(code);
  }

  @Override
  public String toString() {
    return code;
  }
}
