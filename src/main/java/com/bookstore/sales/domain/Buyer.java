package com.bookstore.sales.domain;

import com.bookstore.shared.domain.Address;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.CustomerType;
import com.bookstore.shared.domain.EmailAddress;

/**
 * What Sales needs to know about the customer placing an order: who to bill and deliver to, and
 * what drives the price. A snapshot taken from the Customers context when the order is placed.
 *
 * @param id the customer
 * @param name the customer's name
 * @param email where the confirmation goes
 * @param address where the order is delivered
 * @param type the category that decides the discount
 * @param loyaltyPoints the points that may add a bonus discount
 */
public record Buyer(
    CustomerId id,
    String name,
    EmailAddress email,
    Address address,
    CustomerType type,
    int loyaltyPoints) {}
