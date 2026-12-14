package com.bookstore;

import com.bookstore.billing.domain.PaymentProvider;
import com.bookstore.billing.domain.PaymentResult;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Money;

/** A stub payment provider that accepts or refuses every payment, and counts the charges. */
public class StubPaymentProvider implements PaymentProvider {

  private final boolean accepting;
  public int charges = 0;
  public int refunds = 0;

  private StubPaymentProvider(boolean accepting) {
    this.accepting = accepting;
  }

  /** A provider that accepts every payment. */
  public static StubPaymentProvider accepting() {
    return new StubPaymentProvider(true);
  }

  /** A provider that refuses every payment as an invalid card. */
  public static StubPaymentProvider refusing() {
    return new StubPaymentProvider(false);
  }

  @Override
  public PaymentResult charge(EmailAddress payer, String cardNumber, Money amount) {
    charges++;
    if (!accepting) {
      return new PaymentResult(false, "", "E42_INVALID_CARD", amount.cents());
    }
    return new PaymentResult(true, "TXN" + charges, "", amount.cents());
  }

  @Override
  public PaymentResult refund(String transactionId, Money amount) {
    refunds++;
    return new PaymentResult(true, transactionId + "-R", "", amount.cents());
  }
}
