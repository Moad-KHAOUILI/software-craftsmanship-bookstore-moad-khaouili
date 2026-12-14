package com.bookstore.sales.domain;

import com.bookstore.shared.domain.Isbn;

/**
 * A book in a cart.
 *
 * @param isbn the book
 * @param quantity the number of copies
 */
public record CartItem(Isbn isbn, int quantity) {}
