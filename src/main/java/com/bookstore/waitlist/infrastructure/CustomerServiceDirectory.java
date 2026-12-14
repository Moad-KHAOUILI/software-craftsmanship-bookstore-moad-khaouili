package com.bookstore.waitlist.infrastructure;

import com.bookstore.customers.application.CustomerService;
import com.bookstore.customers.domain.Customer;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.waitlist.application.CustomerDirectory;
import java.util.Optional;

/** Adapter: looks customers up in the customers context. */
public class CustomerServiceDirectory implements CustomerDirectory {

  private final CustomerService customers;

  /** Creates the adapter. */
  public CustomerServiceDirectory(CustomerService customers) {
    this.customers = customers;
  }

  @Override
  public Optional<EmailAddress> emailOf(CustomerId customerId) {
    return customers.findCustomer(customerId).map(Customer::email);
  }
}
