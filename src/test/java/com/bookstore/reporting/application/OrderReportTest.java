package com.bookstore.reporting.application;

import static com.bookstore.Fixtures.cleanCode;
import static com.bookstore.Fixtures.orderOf;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bookstore.sales.domain.Order;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

class OrderReportTest {

  private static final Clock DECEMBER_14 =
      Clock.fixed(Instant.parse("2026-12-14T10:00:00Z"), ZoneOffset.UTC);

  private final List<Order> orders = List.of(orderOf("ORD-1", cleanCode(1)));

  @Test
  void theTextReportIsDatedAndEndsWithTheGrandTotal() {
    String report = new TextOrderReport(DECEMBER_14).generate(orders);

    assertEquals(
        "ORDER REPORT 2026-12-14\n"
            + "==========================================================\n"
            + "ORD-1     Ann Peeters         BE   1 items     51.27 EUR     NEW\n"
            + "==========================================================\n"
            + "TOTAL: 51.27 EUR\n",
        report);
  }

  @Test
  void theCsvReportHasOneRowPerOrderAndATotalInTheTotalColumn() {
    String report = new CsvOrderReport().generate(orders);

    assertEquals(
        "order;client;country;lines;subtotal;discount;vat;shipping;total;status\n"
            + "ORD-1;Ann Peeters;BE;1;42.5;4.25;8.03;4.99;51.27;NEW\n"
            + ";;;;;;;;51.27;\n",
        report);
  }

  @Test
  void aReportWithoutOrdersStillHasItsHeaderAndAZeroTotal() {
    String report = new CsvOrderReport().generate(List.of());

    assertEquals(
        "order;client;country;lines;subtotal;discount;vat;shipping;total;status\n;;;;;;;;0.0;\n",
        report);
  }
}
