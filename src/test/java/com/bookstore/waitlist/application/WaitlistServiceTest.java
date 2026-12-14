package com.bookstore.waitlist.application;

import static com.bookstore.Fixtures.CLEAN_CODE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookstore.MutableClock;
import com.bookstore.RecordingLogger;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainEvent;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Isbn;
import com.bookstore.shared.infrastructure.InMemoryEventBus;
import com.bookstore.waitlist.domain.CopyReserved;
import com.bookstore.waitlist.domain.Reservation;
import com.bookstore.waitlist.domain.ReservationExpired;
import com.bookstore.waitlist.domain.ReservationFactory;
import com.bookstore.waitlist.domain.ReservationStatus;
import com.bookstore.waitlist.infrastructure.InMemoryReservationRepository;
import com.bookstore.waitlist.infrastructure.InMemoryWaitingListRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class WaitlistServiceTest {

  private static final CustomerId ANN = new CustomerId("CUST-1");
  private static final CustomerId LUC = new CustomerId("CUST-2");

  private final FakeWarehouse warehouse = new FakeWarehouse();
  private final MutableClock clock = new MutableClock(Instant.parse("2026-12-14T12:00:00Z"));
  private final InMemoryEventBus events = new InMemoryEventBus();
  private final List<DomainEvent> published = new ArrayList<>();
  private final InMemoryReservationRepository reservations = new InMemoryReservationRepository();
  private final WaitlistService service =
      new WaitlistService(
          new InMemoryWaitingListRepository(),
          reservations,
          new ReservationFactory(reservations, clock, ReservationFactory.DEFAULT_HOLD_PERIOD),
          warehouse,
          id -> Optional.of(new EmailAddress(id.value().toLowerCase() + "@example.com")),
          isbn -> isbn.equals(CLEAN_CODE),
          events,
          clock,
          new RecordingLogger());

  WaitlistServiceTest() {
    events.subscribe(DomainEvent.class, published::add);
  }

  @Test
  void customersJoinTheLineOfASoldOutBookInOrder() {
    assertEquals(1, service.joinWaitingList(ANN, CLEAN_CODE.value()));
    assertEquals(2, service.joinWaitingList(LUC, CLEAN_CODE.value()));
  }

  @Test
  void aBookInStockNeedsNoWaitingList() {
    warehouse.deliver(CLEAN_CODE, 1);

    DomainException error =
        assertThrows(DomainException.class, () -> service.joinWaitingList(ANN, CLEAN_CODE.value()));

    assertEquals("978-0132350884 is in stock, it can be ordered now", error.getMessage());
  }

  @Test
  void nobodyCanWaitForABookTheShopDoesNotSell() {
    DomainException error =
        assertThrows(DomainException.class, () -> service.joinWaitingList(ANN, "978-9999999999"));

    assertEquals("unknown article 978-9999999999", error.getMessage());
  }

  @Test
  void anIncomingCopyIsHeldForTheFirstInLineOnly() {
    service.joinWaitingList(ANN, CLEAN_CODE.value());
    service.joinWaitingList(LUC, CLEAN_CODE.value());
    warehouse.deliver(CLEAN_CODE, 1);

    service.offerAvailableCopies(CLEAN_CODE);

    CopyReserved reserved = assertInstanceOf(CopyReserved.class, published.get(0));
    assertEquals(ANN, reserved.customerId());
    assertEquals(1, published.size());
    assertEquals(0, warehouse.available(CLEAN_CODE));
    assertEquals(List.of(LUC), customersWaiting());
  }

  @Test
  void enoughCopiesServeTheWholeLine() {
    service.joinWaitingList(ANN, CLEAN_CODE.value());
    service.joinWaitingList(LUC, CLEAN_CODE.value());
    warehouse.deliver(CLEAN_CODE, 5);

    service.offerAvailableCopies(CLEAN_CODE);

    assertEquals(2, service.activeReservations().size());
    assertEquals(3, warehouse.available(CLEAN_CODE));
    assertTrue(customersWaiting().isEmpty());
  }

  @Test
  void anExpiredHoldGoesToTheNextCustomerInLine() {
    service.joinWaitingList(ANN, CLEAN_CODE.value());
    service.joinWaitingList(LUC, CLEAN_CODE.value());
    warehouse.deliver(CLEAN_CODE, 1);
    service.offerAvailableCopies(CLEAN_CODE);
    clock.advance(Duration.ofHours(48));

    assertEquals(1, service.expireOverdueReservations());

    assertEquals(ReservationStatus.EXPIRED, service.reservation("RES-1").status());
    assertInstanceOf(ReservationExpired.class, published.get(1));
    Reservation second = service.reservation("RES-2");
    assertEquals(LUC, second.customerId());
    assertEquals(0, warehouse.available(CLEAN_CODE));
  }

  @Test
  void aHoldThatIsNotOverdueStays() {
    service.joinWaitingList(ANN, CLEAN_CODE.value());
    warehouse.deliver(CLEAN_CODE, 1);
    service.offerAvailableCopies(CLEAN_CODE);
    clock.advance(Duration.ofHours(47));

    assertEquals(0, service.expireOverdueReservations());
  }

  @Test
  void collectingGivesTheCopyBackForTheCustomersOrder() {
    service.joinWaitingList(ANN, CLEAN_CODE.value());
    warehouse.deliver(CLEAN_CODE, 1);
    service.offerAvailableCopies(CLEAN_CODE);

    service.collect("RES-1");

    assertEquals(ReservationStatus.COLLECTED, service.reservation("RES-1").status());
    assertEquals(1, warehouse.available(CLEAN_CODE));
  }

  private List<CustomerId> customersWaiting() {
    return service.waitingFor(CLEAN_CODE).stream().map(w -> w.customerId()).toList();
  }

  /** A warehouse in a map: copies delivered minus copies held. */
  private static class FakeWarehouse implements WarehouseStock {

    private final Map<Isbn, Integer> copies = new HashMap<>();

    void deliver(Isbn isbn, int quantity) {
      copies.merge(isbn, quantity, Integer::sum);
    }

    @Override
    public int available(Isbn isbn) {
      return copies.getOrDefault(isbn, 0);
    }

    @Override
    public void holdOneCopy(Isbn isbn) {
      copies.merge(isbn, -1, Integer::sum);
    }

    @Override
    public void releaseOneCopy(Isbn isbn) {
      copies.merge(isbn, 1, Integer::sum);
    }
  }
}
