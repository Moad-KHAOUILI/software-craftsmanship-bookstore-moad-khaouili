package com.bookstore.reporting.application;

import com.bookstore.sales.domain.Order;
import com.bookstore.shared.domain.Money;
import java.util.List;

/**
 * A report with one row per order and a grand total. Template Method: the skeleton (header, rows,
 * total) is written once here; each format only says how its header, rows and footer look.
 */
public abstract class OrderReport {

  /**
   * Generates the report.
   *
   * @param orders the orders, in the order they should appear
   * @return the report, ending with a newline
   */
  public final String generate(List<Order> orders) {
    StringBuilder report = new StringBuilder(header());
    Money grandTotal = Money.ZERO;
    for (Order order : orders) {
      report.append(row(order));
      grandTotal = grandTotal.plus(order.total());
    }
    return report.append(footer(grandTotal.rounded())).toString();
  }

  /** Returns the lines above the rows, each ending with a newline. */
  protected abstract String header();

  /** Returns the line of one order, ending with a newline. */
  protected abstract String row(Order order);

  /** Returns the lines below the rows, each ending with a newline. */
  protected abstract String footer(Money grandTotal);
}
