package com.bookstore.waitlist.infrastructure;

import com.bookstore.inventory.application.InventoryService;
import com.bookstore.shared.domain.Isbn;
import com.bookstore.waitlist.application.WarehouseStock;

/** Adapter: the waiting list's view of the warehouse, implemented by the inventory context. */
public class InventoryWarehouseStock implements WarehouseStock {

  private final InventoryService inventory;

  /** Creates the adapter. */
  public InventoryWarehouseStock(InventoryService inventory) {
    this.inventory = inventory;
  }

  @Override
  public int available(Isbn isbn) {
    return inventory.available(isbn);
  }

  @Override
  public void holdOneCopy(Isbn isbn) {
    inventory.reserve(isbn, 1);
  }

  @Override
  public void releaseOneCopy(Isbn isbn) {
    inventory.release(isbn, 1);
  }
}
