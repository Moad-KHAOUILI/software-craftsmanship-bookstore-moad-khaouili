package com.bookstore.billing.application;

import com.bookstore.billing.domain.PaymentProvider;
import com.bookstore.billing.domain.PaymentResult;
import com.bookstore.shared.application.Logger;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Money;

/**
 * Charges the customer at checkout, for Sales, which needs the payment before it saves an order.
 */
public class PaymentService {

  private final PaymentProvider provider;
  private final Logger logger;

  /**
   * Creates the service.
   *
   * @param provider the payment provider
   * @param logger the operations log
   */
  public PaymentService(PaymentProvider provider, Logger logger) {
    this.provider = provider;
    this.logger = logger;
  }

  /**
   * Charges a card or PayPal account and prints the receipt line.
   *
   * @return the transaction id of the accepted payment
   * @throws DomainException if the provider refuses the payment
   */
  public String chargeAtCheckout(EmailAddress payer, String cardNumber, Money amount) {
    PaymentResult result = provider.charge(payer, cardNumber, amount);
    if (!result.accepted()) {
      logger.error("payment refused: " + result.errorCode());
      throw new DomainException("payment refused: " + result.errorCode());
    }
    // The receipt line goes to the console as it always did; the golden master records it.
    System.out.println(
        "payment accepted, transaction "
            + result.transactionId()
            + " for "
            + (result.amountInCents() / 100.0)
            + " EUR");
    return result.transactionId();
  }
}
