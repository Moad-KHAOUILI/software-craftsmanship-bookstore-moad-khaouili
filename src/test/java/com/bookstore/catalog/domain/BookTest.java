package com.bookstore.catalog.domain;

import static com.bookstore.Fixtures.CLEAN_CODE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.Money;
import org.junit.jupiter.api.Test;

class BookTest {

  @Test
  void withoutADiscountABookSellsAtItsListPrice() {
    assertEquals(Money.of(42.50), book(42.50, PriceRule.listPrice()).price());
  }

  @Test
  void aPercentageDiscountIsTakenOffTheListPrice() {
    Book book = book(49.99, new PercentageDiscount(15.0));

    assertEquals(42.4915, book.price().toDouble(), 1e-9);
  }

  @Test
  void aSummerDiscountTakesAnotherFivePercentOffTheOtherRule() {
    Book book = book(47.95, new SeasonalDiscount(new PercentageDiscount(10.0), Season.SUMMER));

    assertEquals(40.99725, book.price().toDouble(), 1e-9);
  }

  @Test
  void aDiscountForAnotherSeasonAddsNothing() {
    Book book = book(47.95, new SeasonalDiscount(new PercentageDiscount(10.0), Season.WINTER));

    assertEquals(43.155, book.price().toDouble(), 1e-9);
  }

  @Test
  void aListPriceCannotBeNegative() {
    DomainException error =
        assertThrows(DomainException.class, () -> book(-1, PriceRule.listPrice()));

    assertEquals("price cannot be negative", error.getMessage());
  }

  private static Book book(double listPrice, PriceRule rule) {
    return new Book(
        CLEAN_CODE, "Clean Code", "Robert C. Martin", "TECH", Money.of(listPrice), 700, rule);
  }
}
