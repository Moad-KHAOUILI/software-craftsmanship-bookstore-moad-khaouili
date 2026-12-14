package com.bookstore.waitlist.domain;

import com.bookstore.shared.domain.Isbn;
import java.util.Optional;

/** Stores the waiting lists, one per book. */
public interface WaitingListRepository {

  /** Stores a waiting list, replacing the earlier one of the same book. */
  void save(WaitingList waitingList);

  /** Finds the waiting list of a book. */
  Optional<WaitingList> findByIsbn(Isbn isbn);
}
