package com.bookstore.notification.application;

/** Sends messages to customers. A port: how the mail travels is decided in the infrastructure. */
public interface NotificationGateway {

  /**
   * Sends an e-mail.
   *
   * @param to the address
   * @param subject the subject line
   * @param body the text, lines separated by a newline
   */
  void sendEmail(String to, String subject, String body);
}
