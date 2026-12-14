package com.bookstore.waitlist.application;

import com.bookstore.shared.domain.Isbn;

/** Tells whether the shop sells a book at all (a port onto the catalog context). */
public interface BookListing {

  /** Returns whether the book is in the catalog. */
  boolean isListed(Isbn isbn);
}
