package com.bookstore.sales.domain;

import com.bookstore.shared.domain.Isbn;

/**
 * A book and a number of copies, as other contexts see an order line in the events of Sales.
 *
 * @param isbn the book
 * @param quantity the number of copies
 */
public record OrderedItem(Isbn isbn, int quantity) {}
