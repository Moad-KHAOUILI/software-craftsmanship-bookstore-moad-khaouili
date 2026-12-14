package com.bookstore.waitlist.domain;

import com.bookstore.shared.domain.Isbn;
import java.time.Clock;
import java.time.Duration;

/**
 * Creates reservations (Factory). Knows the two things a new reservation needs that the caller
 * should not decide: the next id and the deadline, which is the moment of creation plus the hold
 * period.
 */
public class ReservationFactory {

  /** How long a copy is held for a customer: two days. */
  public static final Duration DEFAULT_HOLD_PERIOD = Duration.ofHours(48);

  private final ReservationRepository reservations;
  private final Clock clock;
  private final Duration holdPeriod;

  /**
   * Creates the factory.
   *
   * @param reservations hands out the ids
   * @param clock tells the time of creation
   * @param holdPeriod how long a copy is held
   */
  public ReservationFactory(ReservationRepository reservations, Clock clock, Duration holdPeriod) {
    if (holdPeriod.isNegative() || holdPeriod.isZero()) {
      throw new IllegalArgumentException("the hold period must be positive");
    }
    this.reservations = reservations;
    this.clock = clock;
    this.holdPeriod = holdPeriod;
  }

  /** Holds one copy of a book for a customer, from now until the end of the hold period. */
  public Reservation hold(Isbn isbn, Waiter waiter) {
    return new Reservation(reservations.nextId(), isbn, waiter, clock.instant().plus(holdPeriod));
  }
}
