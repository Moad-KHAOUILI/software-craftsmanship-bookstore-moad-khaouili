package com.bookstore;

import com.bookstore.shared.application.Logger;
import java.util.ArrayList;
import java.util.List;

/** A fake logger that remembers what was logged, for tests that check the operations log. */
public class RecordingLogger implements Logger {

  public final List<String> messages = new ArrayList<>();
  public final List<String> errors = new ArrayList<>();

  @Override
  public void log(String message) {
    messages.add(message);
  }

  @Override
  public void error(String message) {
    errors.add(message);
  }
}
