package com.bookstore.sales.infrastructure;

import com.bookstore.sales.domain.Cart;
import com.bookstore.sales.domain.CartRepository;
import com.bookstore.shared.domain.CustomerId;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps the carts in memory and hands out ids CART-1, CART-2, ... */
public class InMemoryCartRepository implements CartRepository {

  private final Map<CustomerId, Cart> carts = new LinkedHashMap<>();
  private int sequence = 0;

  @Override
  public String nextId() {
    sequence++;
    return "CART-" + sequence;
  }

  @Override
  public void save(Cart cart) {
    carts.put(cart.owner(), cart);
  }

  @Override
  public Optional<Cart> findByOwner(CustomerId owner) {
    return Optional.ofNullable(carts.get(owner));
  }
}
