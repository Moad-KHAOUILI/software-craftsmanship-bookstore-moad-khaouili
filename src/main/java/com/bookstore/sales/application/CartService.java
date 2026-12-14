package com.bookstore.sales.application;

import com.bookstore.catalog.application.CatalogService;
import com.bookstore.catalog.domain.Book;
import com.bookstore.customers.application.CustomerService;
import com.bookstore.customers.domain.Customer;
import com.bookstore.inventory.application.InventoryService;
import com.bookstore.sales.domain.Cart;
import com.bookstore.sales.domain.CartItem;
import com.bookstore.sales.domain.CartRepository;
import com.bookstore.shared.application.Logger;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.Isbn;
import com.bookstore.shared.domain.Money;

/**
 * Use cases of the cart. Asks Customers, Catalog and Inventory for what it needs to know; changes
 * only the cart.
 */
public class CartService {

  private final CartRepository carts;
  private final CustomerService customers;
  private final CatalogService catalog;
  private final InventoryService inventory;
  private final Logger logger;

  /**
   * Creates the service.
   *
   * @param carts where the carts are kept
   * @param customers to check that the customer exists and to find their country
   * @param catalog to look up books and their prices
   * @param inventory to check that enough copies are available
   * @param logger the operations log
   */
  public CartService(
      CartRepository carts,
      CustomerService customers,
      CatalogService catalog,
      InventoryService inventory,
      Logger logger) {
    this.carts = carts;
    this.customers = customers;
    this.catalog = catalog;
    this.inventory = inventory;
    this.logger = logger;
  }

  /**
   * Adds copies of a book to a customer's cart.
   *
   * @param customerId the customer
   * @param isbn the ISBN of the book, as typed
   * @param quantity the number of copies
   * @throws DomainException if the customer or book is unknown, the ISBN or quantity is invalid, or
   *     fewer copies are available
   */
  public void addToCart(CustomerId customerId, String isbn, int quantity) {
    customer(customerId);
    Isbn bookIsbn = new Isbn(isbn);
    if (quantity <= 0) {
      throw new DomainException("quantity must be positive");
    }
    Book book = catalog.book(bookIsbn);
    if (inventory.available(bookIsbn) < quantity) {
      throw new DomainException("not enough stock for " + book.title());
    }
    Cart cart = cartOf(customerId);
    boolean newInCart = cart.add(bookIsbn, quantity);
    carts.save(cart);
    if (newInCart) {
      logger.log("added " + quantity + "x " + isbn + " to cart " + cart.id());
    } else {
      logger.log("increased quantity of " + isbn + " in cart " + cart.id());
    }
  }

  /**
   * Returns what the cart would cost today, including the VAT of the customer's country but before
   * discount and shipping, rounded to cents.
   */
  public Money cartTotal(CustomerId customerId) {
    Cart cart = cartOf(customerId);
    Customer customer = customer(customerId);
    Money total = Money.ZERO;
    for (CartItem item : cart.items()) {
      total = total.plus(catalog.book(item.isbn()).price().times(item.quantity()));
    }
    double vatRate = customer.address().country().vatRate();
    return total.plus(total.times(vatRate)).rounded();
  }

  /** Returns the number of copies in a customer's cart. */
  public int itemCount(CustomerId customerId) {
    return cartOf(customerId).itemCount();
  }

  /** Empties a customer's cart, if the customer has one. */
  public void clearCart(CustomerId customerId) {
    carts
        .findByOwner(customerId)
        .ifPresent(
            cart -> {
              cart.clear();
              carts.save(cart);
            });
  }

  private Cart cartOf(CustomerId customerId) {
    return carts
        .findByOwner(customerId)
        .orElseGet(
            () -> {
              Cart cart = new Cart(carts.nextId(), customerId);
              carts.save(cart);
              return cart;
            });
  }

  private Customer customer(CustomerId customerId) {
    return customers
        .findCustomer(customerId)
        .orElseThrow(() -> new DomainException("unknown user " + customerId));
  }
}
