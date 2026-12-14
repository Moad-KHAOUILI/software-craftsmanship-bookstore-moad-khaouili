package com.bookstore.inventory.application;

import com.bookstore.inventory.domain.StockItem;
import com.bookstore.inventory.domain.StockRepository;
import com.bookstore.shared.application.EventBus;
import com.bookstore.shared.application.Logger;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.Isbn;
import java.util.List;
import java.util.Optional;

/** Use cases of the warehouse: registering, reserving, shipping and restocking copies. */
public class InventoryService {

  private final StockRepository stock;
  private final EventBus events;
  private final Logger logger;

  /**
   * Creates the service.
   *
   * @param stock where the stock is kept
   * @param events where the events of the stock items are published
   * @param logger the operations log
   */
  public InventoryService(StockRepository stock, EventBus events, Logger logger) {
    this.stock = stock;
    this.events = events;
    this.logger = logger;
  }

  /** Registers the first delivery of a book. */
  public void registerStock(Isbn isbn, int quantity) {
    stock.save(new StockItem(isbn, quantity));
  }

  /**
   * Holds copies for an order. A book without a stock record is logged as an error and skipped.
   *
   * @throws DomainException if fewer copies are available
   */
  public void reserve(Isbn isbn, int quantity) {
    Optional<StockItem> item = stock.findByIsbn(isbn);
    if (item.isEmpty()) {
      logger.error("no stock record for " + isbn);
      return;
    }
    item.get().reserve(quantity);
    stock.save(item.get());
  }

  /** Gives back copies held for an order that was cancelled. */
  public void release(Isbn isbn, int quantity) {
    StockItem item = existing(isbn);
    item.release(quantity);
    stock.save(item);
  }

  /** Takes copies out of the warehouse for an order that was handed to the carrier. */
  public void shipOut(Isbn isbn, int quantity) {
    StockItem item = existing(isbn);
    item.shipOut(quantity);
    stock.save(item);
  }

  /**
   * Adds copies delivered by a supplier; registers the book if the warehouse had no record of it.
   */
  public void restock(Isbn isbn, int quantity) {
    Optional<StockItem> item = stock.findByIsbn(isbn);
    if (item.isEmpty()) {
      registerStock(isbn, quantity);
      return;
    }
    item.get().restock(quantity);
    stock.save(item.get());
    events.publishAll(item.get().pullEvents());
  }

  /** Returns the copies of a book that can still be sold; zero if the warehouse has none. */
  public int available(Isbn isbn) {
    return stock.findByIsbn(isbn).map(StockItem::available).orElse(0);
  }

  /** Returns the stock of every book, in the order the books were registered. */
  public List<StockItem> stockLevels() {
    return stock.findAll();
  }

  private StockItem existing(Isbn isbn) {
    return stock
        .findByIsbn(isbn)
        .orElseThrow(() -> new DomainException("no stock record for " + isbn));
  }
}
