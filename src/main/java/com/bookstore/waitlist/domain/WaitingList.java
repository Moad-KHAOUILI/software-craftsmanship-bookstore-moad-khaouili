package com.bookstore.waitlist.domain;

import com.bookstore.shared.domain.AggregateRoot;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.Isbn;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The customers waiting for a sold-out book, first come first served. One waiting list per book; a
 * customer waits at most once per book.
 */
public class WaitingList extends AggregateRoot {

  private final Isbn isbn;
  private final List<Waiter> queue = new ArrayList<>();

  /** Creates an empty waiting list for a book. */
  public WaitingList(Isbn isbn) {
    this.isbn = isbn;
  }

  /**
   * Puts a customer at the end of the line.
   *
   * @return the customer's position, 1 being the first in line
   * @throws DomainException if the customer is already waiting for this book
   */
  public int join(Waiter waiter) {
    if (contains(waiter.customerId())) {
      throw new DomainException("already on the waiting list for " + isbn);
    }
    queue.add(waiter);
    return queue.size();
  }

  /** Takes the customer who waited longest off the list; empty if nobody is waiting. */
  public Optional<Waiter> serveNext() {
    if (queue.isEmpty()) {
      return Optional.empty();
    }
    return Optional.of(queue.remove(0));
  }

  /**
   * Takes a customer off the list who no longer wants to wait.
   *
   * @throws DomainException if the customer is not waiting for this book
   */
  public void leave(CustomerId customerId) {
    if (!queue.removeIf(waiter -> waiter.customerId().equals(customerId))) {
      throw new DomainException("not on the waiting list for " + isbn);
    }
  }

  /** Returns whether a customer is waiting for this book. */
  public boolean contains(CustomerId customerId) {
    return queue.stream().anyMatch(waiter -> waiter.customerId().equals(customerId));
  }

  public Isbn isbn() {
    return isbn;
  }

  /** Returns the customers in line, the first in line first. */
  public List<Waiter> waiters() {
    return List.copyOf(queue);
  }
}
