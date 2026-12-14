package com.bookstore.sales.infrastructure;

import com.bookstore.sales.domain.Order;
import com.bookstore.sales.domain.OrderRepository;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.OrderId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Keeps the orders in memory, with their lines, and hands out ids ORD-1, ORD-2, ... */
public class InMemoryOrderRepository implements OrderRepository {

  private final Map<OrderId, Order> orders = new LinkedHashMap<>();
  private int sequence = 0;

  @Override
  public OrderId nextId() {
    sequence++;
    return new OrderId("ORD-" + sequence);
  }

  @Override
  public void save(Order order) {
    orders.put(order.id(), order);
  }

  @Override
  public Optional<Order> findById(OrderId id) {
    return Optional.ofNullable(orders.get(id));
  }

  @Override
  public List<Order> findAll() {
    return new ArrayList<>(orders.values());
  }

  @Override
  public List<Order> findByCustomer(CustomerId customerId) {
    return orders.values().stream().filter(order -> order.customerId().equals(customerId)).toList();
  }
}
