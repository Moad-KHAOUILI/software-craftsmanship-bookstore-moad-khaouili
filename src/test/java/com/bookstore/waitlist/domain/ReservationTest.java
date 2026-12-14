package com.bookstore.waitlist.domain;

import static com.bookstore.Fixtures.CLEAN_CODE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookstore.MutableClock;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.waitlist.infrastructure.InMemoryReservationRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReservationTest {

  private static final Instant MONDAY_NOON = Instant.parse("2026-12-14T12:00:00Z");
  private static final Instant WEDNESDAY_NOON = Instant.parse("2026-12-16T12:00:00Z");
  private static final Waiter ANN =
      new Waiter(new CustomerId("CUST-1"), new EmailAddress("ann@example.com"));

  private final MutableClock clock = new MutableClock(MONDAY_NOON);
  private final ReservationFactory factory =
      new ReservationFactory(
          new InMemoryReservationRepository(), clock, ReservationFactory.DEFAULT_HOLD_PERIOD);

  @Test
  void aCopyIsHeldForFortyEightHours() {
    Reservation reservation = factory.hold(CLEAN_CODE, ANN);

    assertEquals("RES-1", reservation.id());
    assertEquals(WEDNESDAY_NOON, reservation.expiresAt());
    assertEquals(ReservationStatus.ACTIVE, reservation.status());
  }

  @Test
  void holdingACopyRaisesCopyReserved() {
    Reservation reservation = factory.hold(CLEAN_CODE, ANN);

    assertEquals(
        List.of(
            new CopyReserved("RES-1", CLEAN_CODE, ANN.customerId(), ANN.email(), WEDNESDAY_NOON)),
        reservation.pullEvents());
  }

  @Test
  void theCustomerCanCollectBeforeTheDeadline() {
    Reservation reservation = factory.hold(CLEAN_CODE, ANN);

    reservation.collect(WEDNESDAY_NOON.minusSeconds(1));

    assertEquals(ReservationStatus.COLLECTED, reservation.status());
  }

  @Test
  void theCustomerCannotCollectAtOrAfterTheDeadline() {
    Reservation reservation = factory.hold(CLEAN_CODE, ANN);

    assertThrows(DomainException.class, () -> reservation.collect(WEDNESDAY_NOON));
  }

  @Test
  void aReservationIsOverdueFromItsDeadline() {
    Reservation reservation = factory.hold(CLEAN_CODE, ANN);

    assertFalse(reservation.isOverdueAt(WEDNESDAY_NOON.minusSeconds(1)));
    assertTrue(reservation.isOverdueAt(WEDNESDAY_NOON));
  }

  @Test
  void expiringRaisesReservationExpired() {
    Reservation reservation = factory.hold(CLEAN_CODE, ANN);
    reservation.pullEvents();

    reservation.expire(WEDNESDAY_NOON);

    assertEquals(ReservationStatus.EXPIRED, reservation.status());
    assertEquals(
        List.of(new ReservationExpired("RES-1", CLEAN_CODE, ANN.customerId(), ANN.email())),
        reservation.pullEvents());
  }

  @Test
  void aReservationCannotExpireBeforeItsDeadline() {
    Reservation reservation = factory.hold(CLEAN_CODE, ANN);

    assertThrows(DomainException.class, () -> reservation.expire(MONDAY_NOON));
  }

  @Test
  void aCollectedReservationCannotExpire() {
    Reservation reservation = factory.hold(CLEAN_CODE, ANN);
    reservation.collect(MONDAY_NOON);

    DomainException error =
        assertThrows(DomainException.class, () -> reservation.expire(WEDNESDAY_NOON));

    assertEquals("reservation RES-1 is COLLECTED", error.getMessage());
  }

  @Test
  void theHoldPeriodMustBePositive() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new ReservationFactory(new InMemoryReservationRepository(), clock, Duration.ZERO));
  }
}
