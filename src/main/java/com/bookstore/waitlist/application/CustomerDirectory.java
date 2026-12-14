package com.bookstore.waitlist.application;

import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.EmailAddress;
import java.util.Optional;

/** Looks up how to reach a customer (a port onto the customers context). */
public interface CustomerDirectory {

  /** Returns the e-mail address of a customer; empty if there is no such customer. */
  Optional<EmailAddress> emailOf(CustomerId customerId);
}
