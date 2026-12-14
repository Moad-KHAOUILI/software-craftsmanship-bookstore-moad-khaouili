package com.bookstore.waitlist.domain;

import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.EmailAddress;

/**
 * A customer in a waiting list, with the address to tell them a copy is held. The address is a copy
 * taken when they joined, so the waiting list does not depend on the customers context.
 *
 * @param customerId who is waiting
 * @param email where to send the news
 */
public record Waiter(CustomerId customerId, EmailAddress email) {}
