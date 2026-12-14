package com.bookstore.inventory.domain;

import com.bookstore.shared.domain.AggregateRoot;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.Isbn;

/**
 * The copies of one book in the warehouse. Aggregate root of Inventory: copies on hand, and how
 * many of them are reserved for orders that have not been shipped yet. Available copies are always
 * on hand minus reserved, so they can never be stored out of step.
 */
public class StockItem extends AggregateRoot {

  private final Isbn isbn;
  private int onHand;
  private int reserved;

  /**
   * Registers the stock of a book.
   *
   * @param isbn the book
   * @param onHand the copies in the warehouse
   */
  public StockItem(Isbn isbn, int onHand) {
    this.isbn = isbn;
    this.onHand = onHand;
  }

  /**
   * Holds copies for an order.
   *
   * @param quantity the number of copies
   * @throws DomainException if fewer copies are available
   */
  public void reserve(int quantity) {
    if (available() < quantity) {
      throw new DomainException("not enough stock");
    }
    reserved += quantity;
  }

  /** Gives back copies that were held for an order that will not be shipped. */
  public void release(int quantity) {
    reserved -= quantity;
  }

  /** Takes reserved copies out of the warehouse because their order was handed to the carrier. */
  public void shipOut(int quantity) {
    onHand -= quantity;
    reserved -= quantity;
  }

  /**
   * Adds copies delivered by a supplier and raises StockReplenished.
   *
   * @param quantity the number of copies delivered
   * @throws DomainException if the quantity is not positive
   */
  public void restock(int quantity) {
    if (quantity <= 0) {
      throw new DomainException("quantity must be positive");
    }
    onHand += quantity;
    raise(new StockReplenished(isbn, quantity));
  }

  /** Returns the copies that can still be sold: on hand minus reserved. */
  public int available() {
    return onHand - reserved;
  }

  public Isbn isbn() {
    return isbn;
  }

  public int onHand() {
    return onHand;
  }

  public int reserved() {
    return reserved;
  }
}
