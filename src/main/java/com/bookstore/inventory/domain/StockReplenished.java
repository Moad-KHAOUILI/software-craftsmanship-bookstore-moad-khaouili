package com.bookstore.inventory.domain;

import com.bookstore.shared.domain.DomainEvent;
import com.bookstore.shared.domain.Isbn;

/**
 * A supplier delivered copies of a book. Customers waiting for the book may now be served.
 *
 * @param isbn the book
 * @param quantity the number of copies delivered
 */
public record StockReplenished(Isbn isbn, int quantity) implements DomainEvent {}
