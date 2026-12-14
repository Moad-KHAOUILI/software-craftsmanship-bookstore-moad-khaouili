package com.bookstore.inventory.domain;

import static com.bookstore.Fixtures.CLEAN_CODE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bookstore.shared.domain.DomainException;
import java.util.List;
import org.junit.jupiter.api.Test;

class StockItemTest {

  private final StockItem stock = new StockItem(CLEAN_CODE, 20);

  @Test
  void reservedCopiesAreNoLongerAvailable() {
    stock.reserve(3);

    assertEquals(17, stock.available());
    assertEquals(20, stock.onHand());
  }

  @Test
  void moreCopiesThanAvailableCannotBeReserved() {
    stock.reserve(18);

    DomainException error = assertThrows(DomainException.class, () -> stock.reserve(3));

    assertEquals("not enough stock", error.getMessage());
  }

  @Test
  void releasingMakesReservedCopiesAvailableAgain() {
    stock.reserve(3);

    stock.release(3);

    assertEquals(20, stock.available());
  }

  @Test
  void shippingOutTakesReservedCopiesOutOfTheWarehouse() {
    stock.reserve(2);

    stock.shipOut(2);

    assertEquals(18, stock.onHand());
    assertEquals(0, stock.reserved());
    assertEquals(18, stock.available());
  }

  @Test
  void aDeliveryAddsCopies() {
    stock.restock(5);

    assertEquals(25, stock.onHand());
  }

  @Test
  void aDeliveryRaisesStockReplenished() {
    stock.restock(5);

    assertEquals(List.of(new StockReplenished(CLEAN_CODE, 5)), stock.pullEvents());
  }

  @Test
  void aDeliveryOfNoCopiesIsRefused() {
    assertThrows(DomainException.class, () -> stock.restock(0));
  }
}
