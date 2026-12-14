package com.bookstore.billing.application;

/** Hands the customer a receipt for an accepted payment (a port: the medium is decided outside). */
public interface PaymentReceipts {

  /**
   * Issues the receipt of an accepted payment.
   *
   * @param transactionId the provider's transaction id
   * @param amountInCents the amount the provider charged, in cents
   */
  void paymentAccepted(String transactionId, long amountInCents);
}
