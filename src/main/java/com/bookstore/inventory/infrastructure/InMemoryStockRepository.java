package com.bookstore.inventory.infrastructure;

import com.bookstore.inventory.domain.StockItem;
import com.bookstore.inventory.domain.StockRepository;
import com.bookstore.shared.domain.Isbn;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Keeps the warehouse stock in memory, in the order the books were registered. */
public class InMemoryStockRepository implements StockRepository {

  private final Map<Isbn, StockItem> items = new LinkedHashMap<>();

  @Override
  public void save(StockItem item) {
    items.put(item.isbn(), item);
  }

  @Override
  public Optional<StockItem> findByIsbn(Isbn isbn) {
    return Optional.ofNullable(items.get(isbn));
  }

  @Override
  public List<StockItem> findAll() {
    return new ArrayList<>(items.values());
  }
}
