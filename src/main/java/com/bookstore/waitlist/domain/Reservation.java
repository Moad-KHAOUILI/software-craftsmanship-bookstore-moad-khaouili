package com.bookstore.waitlist.domain;

import com.bookstore.shared.domain.AggregateRoot;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Isbn;
import java.time.Instant;

/**
 * One copy of a book held for a customer from a waiting list, until a deadline. Created by the
 * {@link ReservationFactory}, which decides the deadline.
 */
public class Reservation extends AggregateRoot {

  private final String id;
  private final Isbn isbn;
  private final Waiter waiter;
  private final Instant expiresAt;
  private ReservationStatus status = ReservationStatus.ACTIVE;

  Reservation(String id, Isbn isbn, Waiter waiter, Instant expiresAt) {
    this.id = id;
    this.isbn = isbn;
    this.waiter = waiter;
    this.expiresAt = expiresAt;
    raise(new CopyReserved(id, isbn, waiter.customerId(), waiter.email(), expiresAt));
  }

  /**
   * The customer came for the copy.
   *
   * @param now the moment they came
   * @throws DomainException if the reservation is no longer active or its deadline has passed
   */
  public void collect(Instant now) {
    requireActive();
    if (isOverdueAt(now)) {
      throw new DomainException("reservation " + id + " expired at " + expiresAt);
    }
    status = ReservationStatus.COLLECTED;
  }

  /**
   * The deadline passed without the customer coming: the hold ends and ReservationExpired is
   * raised, so the copy can be offered to the next customer.
   *
   * @param now the current moment
   * @throws DomainException if the reservation is no longer active or not overdue yet
   */
  public void expire(Instant now) {
    requireActive();
    if (!isOverdueAt(now)) {
      throw new DomainException("reservation " + id + " runs until " + expiresAt);
    }
    status = ReservationStatus.EXPIRED;
    raise(new ReservationExpired(id, isbn, waiter.customerId(), waiter.email()));
  }

  /** Returns whether the reservation is active and its deadline has passed at the given moment. */
  public boolean isOverdueAt(Instant now) {
    return status == ReservationStatus.ACTIVE && !now.isBefore(expiresAt);
  }

  private void requireActive() {
    if (status != ReservationStatus.ACTIVE) {
      throw new DomainException("reservation " + id + " is " + status);
    }
  }

  public String id() {
    return id;
  }

  public Isbn isbn() {
    return isbn;
  }

  public CustomerId customerId() {
    return waiter.customerId();
  }

  public EmailAddress email() {
    return waiter.email();
  }

  public Instant expiresAt() {
    return expiresAt;
  }

  public ReservationStatus status() {
    return status;
  }
}
