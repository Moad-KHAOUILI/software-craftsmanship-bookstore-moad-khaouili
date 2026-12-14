package com.bookstore.customers.application;

import com.bookstore.customers.domain.Customer;
import com.bookstore.customers.domain.CustomerRepository;
import com.bookstore.shared.application.Logger;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Money;
import java.util.Optional;

/** Use cases of the Customers context: registration and loyalty points. */
public class CustomerService {

  private final CustomerRepository customers;
  private final Logger logger;

  /**
   * Creates the service.
   *
   * @param customers where the customers are kept
   * @param logger the operations log
   */
  public CustomerService(CustomerRepository customers, Logger logger) {
    this.customers = customers;
    this.logger = logger;
  }

  /**
   * Registers a customer.
   *
   * @return the new customer, with a fresh id
   * @throws DomainException if the name is blank, the e-mail address is invalid or already used
   */
  public Customer register(Registration registration) {
    String name = registration.name();
    String email = registration.email();
    if (name == null || name.isBlank()) {
      throw new DomainException("name is required");
    }
    EmailAddress emailAddress = new EmailAddress(email);
    if (customers.findByEmail(emailAddress).isPresent()) {
      throw new DomainException("email already used");
    }
    Customer customer =
        new Customer(
            customers.nextId(), name, emailAddress, registration.address(), registration.type());
    customers.save(customer);
    logger.log("registered client " + customer.id() + " (" + email + ")");
    return customer;
  }

  /** Finds a customer by id. */
  public Optional<Customer> findCustomer(CustomerId id) {
    return customers.findById(id);
  }

  /** Awards the loyalty points a customer earned with an order. */
  public void awardLoyaltyPoints(CustomerId id, Money orderTotal) {
    customers
        .findById(id)
        .ifPresent(
            customer -> {
              customer.earnLoyaltyPointsFor(orderTotal);
              customers.save(customer);
            });
  }
}
