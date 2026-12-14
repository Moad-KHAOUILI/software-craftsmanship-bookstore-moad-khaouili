package com.bookstore.shared.domain;

/**
 * Base class for a broken business rule. The message is part of the observable behaviour: Main
 * prints it, so it is written for the person using the bookstore.
 */
public class DomainException extends RuntimeException {

  /**
   * Creates the exception.
   *
   * @param message the broken rule, in the words of the business
   */
  public DomainException(String message) {
    super(message);
  }
}
