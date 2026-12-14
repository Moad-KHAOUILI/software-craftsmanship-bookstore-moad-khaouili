package com.bookstore.reporting.application;

import com.bookstore.inventory.application.InventoryService;
import com.bookstore.inventory.domain.StockItem;
import com.bookstore.sales.application.OrderService;
import com.bookstore.sales.domain.Order;
import com.bookstore.sales.domain.OrderLine;
import com.bookstore.shared.application.Text;
import java.time.Clock;
import java.util.HashMap;
import java.util.Map;

/** Reports for the bookstore owner. Reads Sales and Inventory; changes nothing. */
public class ReportService {

  private final OrderService orders;
  private final InventoryService inventory;
  private final Clock clock;

  /**
   * Creates the service.
   *
   * @param orders to read the orders
   * @param inventory to read the stock
   * @param clock the clock that dates the order report
   */
  public ReportService(OrderService orders, InventoryService inventory, Clock clock) {
    this.orders = orders;
    this.inventory = inventory;
    this.clock = clock;
  }

  /** Returns every order as a semicolon-separated table with a grand total. */
  public String csvOrderReport() {
    return new CsvOrderReport().generate(orders.allOrders());
  }

  /** Returns every order as a dated, fixed-width table with a grand total. */
  public String textOrderReport() {
    return new TextOrderReport(clock).generate(orders.allOrders());
  }

  /** /** Returns the number of copies sold per title, cancelled orders included. */
  public String bestsellerReport() {
    Map<String, Integer> copiesPerTitle = new HashMap<>();
    for (Order order : orders.allOrders()) {
      for (OrderLine line : order.lines()) {
        // put, not merge: merge inserts at the head of a hash bucket and changes the order
        copiesPerTitle.put(
            line.title(), copiesPerTitle.getOrDefault(line.title(), 0) + line.quantity());
      }
    }
    StringBuilder result = new StringBuilder("BESTSELLERS\n");
    for (Map.Entry<String, Integer> entry : copiesPerTitle.entrySet()) {
      result.append(Text.pad(entry.getKey(), 35)).append(entry.getValue()).append("\n");
    }
    return result.toString();
  }

  /**
   * Returns the stock of every book. The catalog column shows what customers can still order, which
   * is the available stock of the warehouse.
   */
  public String stockReport() {
    StringBuilder result = new StringBuilder("STOCK REPORT\n");
    result.append(row("ISBN", "CATALOG", "WAREHOUSE", "RESERVED", "AVAILABLE"));
    for (StockItem item : inventory.stockLevels()) {
      String available = String.valueOf(item.available());
      result.append("\n");
      result.append(
          row(
              item.isbn().value(),
              available,
              String.valueOf(item.onHand()),
              String.valueOf(item.reserved()),
              available));
    }
    return result.toString();
  }

  private static String row(
      String isbn, String catalog, String warehouse, String reserved, String available) {
    return Text.pad(isbn, 18)
        + Text.pad(catalog, 10)
        + Text.pad(warehouse, 12)
        + Text.pad(reserved, 10)
        + Text.pad(available, 10);
  }
}
