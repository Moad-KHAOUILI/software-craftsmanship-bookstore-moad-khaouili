package com.bookstore.customers.infrastructure;

import com.bookstore.customers.domain.Customer;
import com.bookstore.customers.domain.CustomerRepository;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.EmailAddress;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps the customers in memory and hands out ids CUST-1, CUST-2, ... */
public class InMemoryCustomerRepository implements CustomerRepository {

  private final Map<CustomerId, Customer> customers = new LinkedHashMap<>();
  private int sequence = 0;

  @Override
  public CustomerId nextId() {
    sequence++;
    return new CustomerId("CUST-" + sequence);
  }

  @Override
  public void save(Customer customer) {
    customers.put(customer.id(), customer);
  }

  @Override
  public Optional<Customer> findById(CustomerId id) {
    return Optional.ofNullable(customers.get(id));
  }

  @Override
  public Optional<Customer> findByEmail(EmailAddress email) {
    return customers.values().stream()
        .filter(customer -> customer.email().equals(email))
        .findFirst();
  }
}
