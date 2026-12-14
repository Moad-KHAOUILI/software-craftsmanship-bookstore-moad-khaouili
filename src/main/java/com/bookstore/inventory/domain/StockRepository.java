package com.bookstore.inventory.domain;

import com.bookstore.shared.domain.Isbn;
import java.util.List;
import java.util.Optional;

/** The stock of every book in the warehouse. Implemented outside the domain. */
public interface StockRepository {

  /** Adds or replaces the stock of a book. */
  void save(StockItem item);

  /** Finds the stock of a book, if the warehouse has a record of it. */
  Optional<StockItem> findByIsbn(Isbn isbn);

  /** Returns all stock, in the order the books were first registered. */
  List<StockItem> findAll();
}
