package com.bookstore.reporting.application;

import com.bookstore.sales.domain.Order;
import com.bookstore.shared.domain.Money;

/** The order report as semicolon-separated values for a spreadsheet. */
public class CsvOrderReport extends OrderReport {

  private static final String SEPARATOR = ";";

  @Override
  protected String header() {
    return "order;client;country;lines;subtotal;discount;vat;shipping;total;status\n";
  }

  @Override
  protected String row(Order order) {
    return String.join(
            SEPARATOR,
            order.id().value(),
            order.customerName(),
            order.deliveryAddress().country().code(),
            String.valueOf(order.itemCount()),
            String.valueOf(order.subTotal().toDouble()),
            String.valueOf(order.discount().toDouble()),
            String.valueOf(order.vat().toDouble()),
            String.valueOf(order.shippingCost().toDouble()),
            String.valueOf(order.total().toDouble()),
            order.status().code())
        + "\n";
  }

  @Override
  protected String footer(Money grandTotal) {
    return ";;;;;;;;" + grandTotal.toDouble() + ";\n";
  }
}
