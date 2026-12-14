package com.bookstore.waitlist.domain;

import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainEvent;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Isbn;
import java.time.Instant;

/**
 * A copy of a book the customer was waiting for is now held for them.
 *
 * @param reservationId the reservation
 * @param isbn the book
 * @param customerId the customer
 * @param email where to tell them
 * @param expiresAt until when the copy is held
 */
public record CopyReserved(
    String reservationId, Isbn isbn, CustomerId customerId, EmailAddress email, Instant expiresAt)
    implements DomainEvent {}
