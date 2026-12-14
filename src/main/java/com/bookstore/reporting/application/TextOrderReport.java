package com.bookstore.reporting.application;

import com.bookstore.sales.domain.Order;
import com.bookstore.shared.application.Text;
import com.bookstore.shared.domain.Money;
import java.time.Clock;
import java.time.LocalDate;

/** The order report as a dated, fixed-width table for reading on screen. */
public class TextOrderReport extends OrderReport {

  private static final String RULE = "==========================================================";

  private final Clock clock;

  /**
   * Creates the report.
   *
   * @param clock the clock that dates the report
   */
  public TextOrderReport(Clock clock) {
    this.clock = clock;
  }

  @Override
  protected String header() {
    return "ORDER REPORT " + LocalDate.now(clock) + "\n" + RULE + "\n";
  }

  @Override
  protected String row(Order order) {
    return Text.pad(order.id().value(), 10)
        + Text.pad(order.customerName(), 20)
        + Text.pad(order.deliveryAddress().country().code(), 5)
        + Text.pad(order.itemCount() + " items", 12)
        + Text.pad(order.total().formatted(), 14)
        + order.status().code()
        + "\n";
  }

  @Override
  protected String footer(Money grandTotal) {
    return RULE + "\n" + "TOTAL: " + grandTotal.formatted() + "\n";
  }
}
