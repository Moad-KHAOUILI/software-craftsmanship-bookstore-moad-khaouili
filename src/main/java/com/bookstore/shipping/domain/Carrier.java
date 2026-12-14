package com.bookstore.shipping.domain;

import com.bookstore.shared.domain.Country;
import java.util.Set;

/** A company that delivers our parcels, and the rule for which one serves which destination. */
public enum Carrier {
  BPOST,
  BPOST_EXPRESS,
  POSTNL,
  DHL,
  UPS;

  private static final Set<String> DHL_COUNTRIES = Set.of("FR", "DE", "LU");

  /**
   * Chooses the carrier for a parcel.
   *
   * @param destination the country the parcel goes to
   * @param priority whether the customer paid for priority delivery; only changes the carrier
   *     within Belgium
   * @return bpost in Belgium, PostNL in the Netherlands, DHL in France, Germany and Luxembourg and
   *     UPS everywhere else
   */
  public static Carrier forDestination(Country destination, boolean priority) {
    String code = destination.code();
    if (destination.isHomeCountry()) {
      return priority ? BPOST_EXPRESS : BPOST;
    }
    if (code.equals("NL")) {
      return POSTNL;
    }
    if (DHL_COUNTRIES.contains(code)) {
      return DHL;
    }
    return UPS;
  }

  /** The two letters that start every tracking code of this carrier. */
  public String trackingPrefix() {
    return name().substring(0, 2);
  }
}
