package com.bookstore.waitlist.infrastructure;

import com.bookstore.shared.domain.Isbn;
import com.bookstore.waitlist.domain.WaitingList;
import com.bookstore.waitlist.domain.WaitingListRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps the waiting lists in memory. */
public class InMemoryWaitingListRepository implements WaitingListRepository {

  private final Map<Isbn, WaitingList> lists = new HashMap<>();

  @Override
  public void save(WaitingList waitingList) {
    lists.put(waitingList.isbn(), waitingList);
  }

  @Override
  public Optional<WaitingList> findByIsbn(Isbn isbn) {
    return Optional.ofNullable(lists.get(isbn));
  }
}
