package com.bookstore.notification.application;

public interface NotificationGateway {

  void sendEmail(String to, String subject, String body);
}
