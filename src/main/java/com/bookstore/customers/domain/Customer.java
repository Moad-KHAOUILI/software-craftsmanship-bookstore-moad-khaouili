package com.bookstore.customers.domain;

import com.bookstore.shared.domain.Address;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.CustomerType;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Money;

/**
 * Someone registered with the bookstore. Aggregate root of the Customers context. The customer no
 * longer holds a list of orders: an order references its customer by id, and the orders of a
 * customer are asked from Sales.
 */
public class Customer {

  private static final double EUROS_PER_LOYALTY_POINT = 10;

  private final CustomerId id;
  private final String name;
  private final EmailAddress email;
  private final Address address;
  private final CustomerType type;
  private int loyaltyPoints;

  /**
   * Creates a customer with no loyalty points.
   *
   * @param id the id
   * @param name the full name
   * @param email the e-mail address
   * @param address the address orders are delivered to
   * @param type the category the customer registered in
   * @throws DomainException if the name is blank
   */
  public Customer(
      CustomerId id, String name, EmailAddress email, Address address, CustomerType type) {
    if (name == null || name.isBlank()) {
      throw new DomainException("name is required");
    }
    this.id = id;
    this.name = name;
    this.email = email;
    this.address = address;
    this.type = type;
  }

  /** Awards one loyalty point per full ten euros of an order. */
  public void earnLoyaltyPointsFor(Money orderTotal) {
    loyaltyPoints += (int) (orderTotal.toDouble() / EUROS_PER_LOYALTY_POINT);
  }

  public CustomerId id() {
    return id;
  }

  public String name() {
    return name;
  }

  public EmailAddress email() {
    return email;
  }

  public Address address() {
    return address;
  }

  public CustomerType type() {
    return type;
  }

  public int loyaltyPoints() {
    return loyaltyPoints;
  }
}
