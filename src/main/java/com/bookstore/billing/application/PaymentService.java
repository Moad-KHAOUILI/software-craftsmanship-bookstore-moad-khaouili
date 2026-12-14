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
  private final PaymentReceipts receipts;
  private final Logger logger;

  /**
   * Creates the service.
   *
   * @param provider the payment provider
   * @param receipts where the receipt of an accepted payment goes
   * @param logger the operations log
   */
  public PaymentService(PaymentProvider provider, PaymentReceipts receipts, Logger logger) {
    this.provider = provider;
    this.receipts = receipts;
    this.logger = logger;
  }

  /**
   * Charges a card or PayPal account and issues the receipt.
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
    receipts.paymentAccepted(result.transactionId(), result.amountInCents());
    return result.transactionId();
  }
}
