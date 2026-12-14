package com.bookstore.catalog.domain;

import com.bookstore.shared.domain.DomainEvent;
import com.bookstore.shared.domain.Isbn;

/**
 * A book was added to the catalog with a first delivery of copies.
 *
 * @param isbn the book
 * @param initialStock the number of copies delivered with it
 */
public record BookAddedToCatalog(Isbn isbn, int initialStock) implements DomainEvent {}
