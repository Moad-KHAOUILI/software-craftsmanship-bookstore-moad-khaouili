package com.bookstore.services;

public interface NotificationGateway {

  void sendEmail(String to, String subject, String body);
}
