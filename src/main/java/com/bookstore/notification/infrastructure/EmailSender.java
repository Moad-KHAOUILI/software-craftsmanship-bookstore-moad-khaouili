package com.bookstore.notification.infrastructure;

import com.bookstore.notification.application.NotificationGateway;

public class EmailSender implements NotificationGateway {

  public void sendEmail(String to, String subject, String body) {
    System.out.println("[MAIL] to=" + to + " subject=" + subject);
    System.out.println("       " + body.replace("\n", "\n       "));
  }
}
