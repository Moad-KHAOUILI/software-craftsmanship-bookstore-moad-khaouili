package com.bookstore.sales.domain;

import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.Isbn;
import java.util.ArrayList;
import java.util.List;

/**
 * The books a customer collects before ordering. Aggregate root: items can only be changed through
 * the cart, which keeps one item per book.
 */
public class Cart {

  private final String id;
  private final CustomerId owner;
  private final List<CartItem> items = new ArrayList<>();

  /**
   * Creates an empty cart.
   *
   * @param id the id, such as CART-1
   * @param owner the customer the cart belongs to
   */
  public Cart(String id, CustomerId owner) {
    this.id = id;
    this.owner = owner;
  }

  /**
   * Adds copies of a book. If the book is already in the cart, its quantity goes up.
   *
   * @param isbn the book
   * @param quantity the number of copies to add
   * @return true if the book is new in the cart, false if its quantity went up
   * @throws DomainException if the quantity is not positive
   */
  public boolean add(Isbn isbn, int quantity) {
    if (quantity <= 0) {
      throw new DomainException("quantity must be positive");
    }
    for (int i = 0; i < items.size(); i++) {
      CartItem item = items.get(i);
      if (item.isbn().equals(isbn)) {
        items.set(i, new CartItem(isbn, item.quantity() + quantity));
        return false;
      }
    }
    items.add(new CartItem(isbn, quantity));
    return true;
  }

  /** Removes every item. */
  public void clear() {
    items.clear();
  }

  /** Returns the number of copies of all books together. */
  public int itemCount() {
    return items.stream().mapToInt(CartItem::quantity).sum();
  }

  /** Returns the items, in the order they were added; the list cannot be changed. */
  public List<CartItem> items() {
    return List.copyOf(items);
  }

  public String id() {
    return id;
  }

  public CustomerId owner() {
    return owner;
  }
}
