package com.bookstore.shared.application;

/** Lays out the fixed-width text of reports, labels and summaries. */
public final class Text {

  private Text() {}

  /**
   * Pads text with spaces on the right.
   *
   * @param text the text to pad
   * @param width the width to pad to; longer text is returned unchanged
   * @return the padded text
   */
  public static String pad(String text, int width) {
    StringBuilder result = new StringBuilder(text);
    while (result.length() < width) {
      result.append(' ');
    }
    return result.toString();
  }
}
