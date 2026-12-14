package com.bookstore.sales.infrastructure;

import com.bookstore.sales.domain.OrderLine;
import com.bookstore.shared.infrastructure.Database;

public class OrderLineDao {

  private Database db = Database.getInstance();

  public void save(OrderLine line) {
    db.save("order_lines", line.getId(), line);
  }

  private static int sequence = 0;

  public String nextId() {
    sequence++;
    return "LINE-" + sequence;
  }
}
