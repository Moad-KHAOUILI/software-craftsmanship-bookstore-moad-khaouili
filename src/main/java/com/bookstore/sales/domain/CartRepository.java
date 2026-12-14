package com.bookstore.sales.domain;

import com.bookstore.shared.domain.CustomerId;
import java.util.Optional;

/** The carts of the customers. Implemented outside the domain. */
public interface CartRepository {

  /** Returns a new, unused cart id. */
  String nextId();

  /** Adds or replaces a cart. */
  void save(Cart cart);

  /** Finds the cart of a customer, if the customer has one. */
  Optional<Cart> findByOwner(CustomerId owner);
}
