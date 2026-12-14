package com.bookstore.shared.domain;

/** Thrown when a value object is created from a value that breaks its rules. */
public class InvalidValueException extends DomainException {

  /**
   * Creates the exception.
   *
   * @param message what was wrong with the value, shown to the caller as is
   */
  public InvalidValueException(String message) {
    super(message);
  }
}
