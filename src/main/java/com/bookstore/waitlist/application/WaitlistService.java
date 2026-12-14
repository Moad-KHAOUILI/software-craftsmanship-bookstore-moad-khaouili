package com.bookstore.waitlist.application;

import com.bookstore.shared.application.EventBus;
import com.bookstore.shared.application.Logger;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Isbn;
import com.bookstore.waitlist.domain.Reservation;
import com.bookstore.waitlist.domain.ReservationFactory;
import com.bookstore.waitlist.domain.ReservationRepository;
import com.bookstore.waitlist.domain.Waiter;
import com.bookstore.waitlist.domain.WaitingList;
import com.bookstore.waitlist.domain.WaitingListRepository;
import java.time.Clock;
import java.util.List;
import java.util.Optional;

/**
 * Use cases of the waiting list: a customer waits for a sold-out book; when copies come in, the
 * first in line gets one held for a limited time; a hold that is not collected in time goes to the
 * next in line.
 */
public class WaitlistService {

  private final WaitingListRepository waitingLists;
  private final ReservationRepository reservations;
  private final ReservationFactory reservationFactory;
  private final WarehouseStock stock;
  private final CustomerDirectory customers;
  private final BookListing catalog;
  private final EventBus events;
  private final Clock clock;
  private final Logger logger;

  /**
   * Creates the service.
   *
   * @param waitingLists where the waiting lists are kept
   * @param reservations where the reservations are kept
   * @param reservationFactory creates reservations with their deadline
   * @param stock the warehouse, to see and hold copies
   * @param customers to find the address of a customer
   * @param catalog to check that the shop sells a book
   * @param events where reservation events are published
   * @param clock tells the time, to collect and expire reservations
   * @param logger the operations log
   */
  public WaitlistService(
      WaitingListRepository waitingLists,
      ReservationRepository reservations,
      ReservationFactory reservationFactory,
      WarehouseStock stock,
      CustomerDirectory customers,
      BookListing catalog,
      EventBus events,
      Clock clock,
      Logger logger) {
    this.waitingLists = waitingLists;
    this.reservations = reservations;
    this.reservationFactory = reservationFactory;
    this.stock = stock;
    this.customers = customers;
    this.catalog = catalog;
    this.events = events;
    this.clock = clock;
    this.logger = logger;
  }

  /**
   * Puts a customer on the waiting list of a sold-out book.
   *
   * @return the customer's position in line, 1 being the first
   * @throws DomainException if the customer or the book is unknown, the book is in stock, or the
   *     customer is already waiting for it
   */
  public int joinWaitingList(CustomerId customerId, String isbnText) {
    Isbn isbn = new Isbn(isbnText);
    EmailAddress email =
        customers.emailOf(customerId).orElseThrow(() -> new DomainException("unknown user"));
    if (!catalog.isListed(isbn)) {
      throw new DomainException("unknown article " + isbn);
    }
    if (stock.available(isbn) > 0) {
      throw new DomainException(isbn + " is in stock, it can be ordered now");
    }
    WaitingList waitingList = waitingList(isbn);
    int position = waitingList.join(new Waiter(customerId, email));
    waitingLists.save(waitingList);
    logger.log(customerId + " is number " + position + " on the waiting list for " + isbn);
    return position;
  }

  /**
   * Takes a customer off the waiting list of a book.
   *
   * @throws DomainException if the customer is not waiting for it
   */
  public void leaveWaitingList(CustomerId customerId, String isbnText) {
    Isbn isbn = new Isbn(isbnText);
    WaitingList waitingList = waitingList(isbn);
    waitingList.leave(customerId);
    waitingLists.save(waitingList);
    logger.log(customerId + " left the waiting list for " + isbn);
  }

  /**
   * Holds the copies that can be sold for the customers waiting longest, one copy each, as long as
   * there are copies and customers. Called when copies come in or are given back.
   */
  public void offerAvailableCopies(Isbn isbn) {
    Optional<WaitingList> found = waitingLists.findByIsbn(isbn);
    if (found.isEmpty()) {
      return;
    }
    WaitingList waitingList = found.get();
    while (stock.available(isbn) > 0) {
      Optional<Waiter> next = waitingList.serveNext();
      if (next.isEmpty()) {
        break;
      }
      Reservation reservation = reservationFactory.hold(isbn, next.get());
      stock.holdOneCopy(isbn);
      reservations.save(reservation);
      logger.log(
          "reserved a copy of "
              + isbn
              + " for "
              + reservation.customerId()
              + " as "
              + reservation.id());
      events.publishAll(reservation.pullEvents());
    }
    waitingLists.save(waitingList);
  }

  /**
   * The customer comes for the held copy: the reservation is collected and the copy is given back
   * to the shop floor, so the customer can put it in their cart and order it.
   *
   * @throws DomainException if the reservation is unknown, no longer active or overdue
   */
  public void collect(String reservationId) {
    Reservation reservation = reservation(reservationId);
    reservation.collect(clock.instant());
    stock.releaseOneCopy(reservation.isbn());
    reservations.save(reservation);
    logger.log("reservation " + reservationId + " collected by " + reservation.customerId());
  }

  /**
   * Ends every hold whose deadline has passed and offers the copies to the next customers in line.
   * Meant to run on a schedule, for instance every hour.
   *
   * @return how many reservations expired
   */
  public int expireOverdueReservations() {
    List<Reservation> overdue =
        reservations.findActive().stream()
            .filter(reservation -> reservation.isOverdueAt(clock.instant()))
            .toList();
    for (Reservation reservation : overdue) {
      reservation.expire(clock.instant());
      stock.releaseOneCopy(reservation.isbn());
      reservations.save(reservation);
      logger.log("reservation " + reservation.id() + " expired");
      events.publishAll(reservation.pullEvents());
      offerAvailableCopies(reservation.isbn());
    }
    return overdue.size();
  }

  /**
   * Returns a reservation.
   *
   * @throws DomainException if there is no such reservation
   */
  public Reservation reservation(String reservationId) {
    return reservations
        .findById(reservationId)
        .orElseThrow(() -> new DomainException("unknown reservation " + reservationId));
  }

  /** Returns the active reservations, oldest first. */
  public List<Reservation> activeReservations() {
    return reservations.findActive();
  }

  /** Returns the customers waiting for a book, the first in line first. */
  public List<Waiter> waitingFor(Isbn isbn) {
    return waitingLists.findByIsbn(isbn).map(WaitingList::waiters).orElse(List.of());
  }

  private WaitingList waitingList(Isbn isbn) {
    return waitingLists.findByIsbn(isbn).orElseGet(() -> new WaitingList(isbn));
  }
}
