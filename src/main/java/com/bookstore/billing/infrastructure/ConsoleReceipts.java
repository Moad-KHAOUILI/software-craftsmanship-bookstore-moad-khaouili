package com.bookstore.billing.infrastructure;

import com.bookstore.billing.application.PaymentReceipts;

/** Prints receipts on the console, in the format the shop has always used. */
public class ConsoleReceipts implements PaymentReceipts {

  @Override
  public void paymentAccepted(String transactionId, long amountInCents) {
    System.out.println(
        "payment accepted, transaction "
            + transactionId
            + " for "
            + (amountInCents / 100.0)
            + " EUR");
  }
}
