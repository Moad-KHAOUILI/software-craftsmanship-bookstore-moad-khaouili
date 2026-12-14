package com.bookstore.sales.domain;

import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.OrderId;
import java.util.List;
import java.util.Optional;

/** The orders, each stored with its lines. Implemented outside the domain. */
public interface OrderRepository {

  /** Returns a new, unused id. */
  OrderId nextId();

  /** Adds or replaces an order together with its lines. */
  void save(Order order);

  /** Finds an order by id. */
  Optional<Order> findById(OrderId id);

  /** Returns every order, in the order they were placed. */
  List<Order> findAll();

  /** Returns the orders of one customer, in the order they were placed. */
  List<Order> findByCustomer(CustomerId customerId);
}
