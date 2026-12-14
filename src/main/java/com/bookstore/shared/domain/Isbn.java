package com.bookstore.shared.domain;

/**
 * The ISBN that identifies a book everywhere in the bookstore: in the catalog, in the warehouse, in
 * a cart and on an order line.
 *
 * @param value the ISBN as written, such as 978-0132350884
 */
public record Isbn(String value) {

  private static final int DIGITS = 13;

  /**
   * Creates an ISBN.
   *
   * @throws InvalidValueException if the value does not have thirteen characters once the dashes
   *     are removed
   */
  public Isbn {
    if (value == null || value.replace("-", "").length() != DIGITS) {
      throw new InvalidValueException("invalid isbn: " + value);
    }
  }

  @Override
  public String toString() {
    return value;
  }
}
