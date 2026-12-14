package com.bookstore.util;

import com.bookstore.services.NotificationGateway;

public class EmailSender implements NotificationGateway {

  private String smtpHost = "smtp.bookstore.internal";
  private int smtpPort = 25;
  private String smtpUser = "noreply@bookstore.example";
  private String smtpPassword = "Sm7p!2019";

  public void sendEmail(String to, String subject, String body) {
    System.out.println("[MAIL] to=" + to + " subject=" + subject);
    System.out.println("       " + body.replace("\n", "\n       "));
  }

  public String getSmtpHost() {
    return smtpHost;
  }

  public int getSmtpPort() {
    return smtpPort;
  }
}
