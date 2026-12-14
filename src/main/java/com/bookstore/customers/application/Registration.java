package com.bookstore.customers.application;

import com.bookstore.shared.domain.Address;
import com.bookstore.shared.domain.CustomerType;

/**
 * What a person fills in to register. Replaces the eight loose parameters of the old register
 * method, five of which were the parts of one address.
 *
 * @param name the full name
 * @param email the e-mail address, as typed; checked when the customer is registered
 * @param address the delivery address
 * @param type the category the person registers in
 */
public record Registration(String name, String email, Address address, CustomerType type) {}
