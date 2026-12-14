package com.bookstore.shared.infrastructure;

import com.bookstore.shared.application.Logger;

/** Writes log lines to the console and counts the informational ones. */
public class ConsoleLogger implements Logger {

  private int messageCount = 0;

  @Override
  public void log(String message) {
    messageCount++;
    System.out.println("[LOG] " + message);
  }

  @Override
  public void error(String message) {
    System.out.println("[ERROR] " + message);
  }

  /** Returns how many informational messages were logged; errors are not counted. */
  public int messageCount() {
    return messageCount;
  }
}
