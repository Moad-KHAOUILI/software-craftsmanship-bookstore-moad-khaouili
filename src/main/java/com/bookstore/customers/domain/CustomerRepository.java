package com.bookstore.customers.domain;

import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.EmailAddress;
import java.util.Optional;

/** The registered customers. Implemented outside the domain. */
public interface CustomerRepository {

  /** Returns a new, unused id. */
  CustomerId nextId();

  /** Adds or replaces a customer. */
  void save(Customer customer);

  /** Finds a customer by id. */
  Optional<Customer> findById(CustomerId id);

  /** Finds the customer registered with an e-mail address. */
  Optional<Customer> findByEmail(EmailAddress email);
}
