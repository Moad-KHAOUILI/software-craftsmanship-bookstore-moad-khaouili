package com.bookstore.sales.domain;

import static com.bookstore.Fixtures.CLEAN_CODE;
import static com.bookstore.Fixtures.REFACTORING;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainException;
import java.util.List;
import org.junit.jupiter.api.Test;

class CartTest {

  private final Cart cart = new Cart("CART-1", new CustomerId("CUST-1"));

  @Test
  void addingANewBookAddsAnItem() {
    assertTrue(cart.add(CLEAN_CODE, 1));

    assertEquals(List.of(new CartItem(CLEAN_CODE, 1)), cart.items());
  }

  @Test
  void addingTheSameBookAgainRaisesItsQuantityInsteadOfAddingAnItem() {
    cart.add(CLEAN_CODE, 1);

    assertFalse(cart.add(CLEAN_CODE, 2));

    assertEquals(List.of(new CartItem(CLEAN_CODE, 3)), cart.items());
  }

  @Test
  void theItemCountIsTheNumberOfCopies() {
    cart.add(CLEAN_CODE, 2);
    cart.add(REFACTORING, 1);

    assertEquals(3, cart.itemCount());
  }

  @Test
  void aQuantityMustBePositive() {
    DomainException error = assertThrows(DomainException.class, () -> cart.add(CLEAN_CODE, 0));

    assertEquals("quantity must be positive", error.getMessage());
  }

  @Test
  void clearingEmptiesTheCart() {
    cart.add(CLEAN_CODE, 2);

    cart.clear();

    assertEquals(0, cart.itemCount());
  }
}
