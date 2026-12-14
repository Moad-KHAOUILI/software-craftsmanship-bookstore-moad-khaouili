package com.bookstore.shared.infrastructure;

public class Utils {

  public static double round2(double value) {
    return Math.round(value * 100.0) / 100.0;
  }

  public static String formatMoney(double value) {
    return String.format("%.2f", value) + " EUR";
  }

  public static boolean isValidEmail(String email) {
    if (email == null) {
      return false;
    }
    return email.contains("@") && email.contains(".") && email.length() > 5;
  }

  public static boolean isValidIsbn(String isbn) {
    if (isbn == null) {
      return false;
    }
    String cleaned = isbn.replace("-", "");
    return cleaned.length() == 13;
  }

  public static String pad(String text, int length) {
    String result = text;
    while (result.length() < length) {
      result = result + " ";
    }
    return result;
  }

  public static String today() {
    return new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
  }
}
