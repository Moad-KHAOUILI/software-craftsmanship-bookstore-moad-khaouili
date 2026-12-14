package com.bookstore.shared.application;

/** Writes what the bookstore did to the operations log. */
public interface Logger {

  /** Records something that happened, such as an order being placed. */
  void log(String message);

  /** Records something that went wrong but was handled. */
  void error(String message);
}
