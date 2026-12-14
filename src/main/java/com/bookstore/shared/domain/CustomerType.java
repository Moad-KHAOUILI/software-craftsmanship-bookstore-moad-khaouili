package com.bookstore.shared.domain;

/**
 * The category a customer registered in. Customers decides who belongs to which category; Sales
 * gives each category its own discount. Shared kernel, because both contexts must agree on the
 * list.
 */
public enum CustomerType {
  NORMAL,
  GOLD,
  STUDENT,
  STAFF;

  /**
   * Reads a category as it is written at registration.
   *
   * @param code the name of the category, such as GOLD
   * @return the category, or NORMAL for a name the bookstore does not know
   */
  public static CustomerType fromCode(String code) {
    for (CustomerType type : values()) {
      if (type.name().equals(code)) {
        return type;
      }
    }
    return NORMAL;
  }
}
