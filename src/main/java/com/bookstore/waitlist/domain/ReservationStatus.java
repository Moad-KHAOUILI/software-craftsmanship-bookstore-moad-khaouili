package com.bookstore.waitlist.domain;

/** Where a reservation is in its life: held, then either collected or expired. */
public enum ReservationStatus {
  /** A copy is held for the customer. */
  ACTIVE,
  /** The customer came for the copy. */
  COLLECTED,
  /** The customer did not come in time; the copy went back on sale. */
  EXPIRED
}
