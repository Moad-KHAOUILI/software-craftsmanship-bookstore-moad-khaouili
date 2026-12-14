package com.bookstore.waitlist.domain;

import static com.bookstore.Fixtures.CLEAN_CODE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.EmailAddress;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class WaitingListTest {

  private static final Waiter ANN = waiter("CUST-1", "ann@example.com");
  private static final Waiter LUC = waiter("CUST-2", "luc@example.fr");

  private final WaitingList list = new WaitingList(CLEAN_CODE);

  @Test
  void joiningGivesThePositionInLine() {
    assertEquals(1, list.join(ANN));
    assertEquals(2, list.join(LUC));
  }

  @Test
  void aCustomerWaitsOnlyOnceForTheSameBook() {
    list.join(ANN);

    DomainException error = assertThrows(DomainException.class, () -> list.join(ANN));

    assertEquals("already on the waiting list for 978-0132350884", error.getMessage());
  }

  @Test
  void theCustomerWhoWaitedLongestIsServedFirst() {
    list.join(ANN);
    list.join(LUC);

    assertEquals(Optional.of(ANN), list.serveNext());
    assertEquals(List.of(LUC), list.waiters());
  }

  @Test
  void nobodyIsServedFromAnEmptyList() {
    assertEquals(Optional.empty(), list.serveNext());
  }

  @Test
  void aCustomerCanLeaveTheLine() {
    list.join(ANN);
    list.join(LUC);

    list.leave(ANN.customerId());

    assertFalse(list.contains(ANN.customerId()));
    assertTrue(list.contains(LUC.customerId()));
  }

  @Test
  void aCustomerWhoIsNotWaitingCannotLeave() {
    assertThrows(DomainException.class, () -> list.leave(ANN.customerId()));
  }

  private static Waiter waiter(String id, String email) {
    return new Waiter(new CustomerId(id), new EmailAddress(email));
  }
}
