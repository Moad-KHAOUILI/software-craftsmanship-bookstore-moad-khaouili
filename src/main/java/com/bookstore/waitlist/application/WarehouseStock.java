package com.bookstore.waitlist.application;

import com.bookstore.shared.domain.Isbn;

/**
 * What the waiting list needs from the warehouse, in its own words (a port). The adapter in the
 * infrastructure translates it to the inventory context.
 */
public interface WarehouseStock {

  /** Returns how many copies of a book can still be sold. */
  int available(Isbn isbn);

  /** Holds one copy for a reservation, so it cannot be sold to someone else. */
  void holdOneCopy(Isbn isbn);

  /** Puts a held copy back on sale. */
  void releaseOneCopy(Isbn isbn);
}
