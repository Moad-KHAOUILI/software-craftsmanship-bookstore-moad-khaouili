package com.bookstore.waitlist.domain;

import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainEvent;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Isbn;

/**
 * The customer did not collect the held copy in time; the hold has ended.
 *
 * @param reservationId the reservation
 * @param isbn the book
 * @param customerId the customer
 * @param email where to tell them
 */
public record ReservationExpired(
    String reservationId, Isbn isbn, CustomerId customerId, EmailAddress email)
    implements DomainEvent {}
