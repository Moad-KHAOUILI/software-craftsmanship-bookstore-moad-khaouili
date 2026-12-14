package com.bookstore.notification.infrastructure;

import com.bookstore.notification.application.NotificationGateway;

/** Prints e-mails to the console instead of sending them; there is no mail server. */
public class ConsoleEmailSender implements NotificationGateway {

  private static final String INDENT = "       ";

  @Override
  public void sendEmail(String to, String subject, String body) {
    System.out.println("[MAIL] to=" + to + " subject=" + subject);
    System.out.println(INDENT + body.replace("\n", "\n" + INDENT));
  }
}
