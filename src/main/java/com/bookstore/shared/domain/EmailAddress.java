package com.bookstore.shared.domain;

/**
 * The e-mail address the bookstore uses to reach a customer.
 *
 * @param value the address, such as ann@example.com
 */
public record EmailAddress(String value) {

  private static final int MINIMUM_LENGTH = 6;

  /**
   * Creates an e-mail address.
   *
   * @throws InvalidValueException if the value has no '@', no '.' or fewer than six characters
   */
  public EmailAddress {
    if (value == null
        || !value.contains("@")
        || !value.contains(".")
        || value.length() < MINIMUM_LENGTH) {
      throw new InvalidValueException("invalid email");
    }
  }

  @Override
  public String toString() {
    return value;
  }
}
