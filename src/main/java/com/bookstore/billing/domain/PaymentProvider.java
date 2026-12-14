package com.bookstore.billing.domain;

import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Money;

/**
 * The company that moves the money. A port owned by Billing: the domain says what it needs in its
 * own words, and an adapter in the infrastructure translates to the provider's API.
 */
public interface PaymentProvider {

  /**
   * Charges a card or PayPal account.
   *
   * @param payer the e-mail address the provider knows the customer by
   * @param cardNumber the card number
   * @param amount the amount to charge
   * @return whether the payment was accepted, and its transaction
   */
  PaymentResult charge(EmailAddress payer, String cardNumber, Money amount);

  /**
   * Gives back the money of an earlier payment.
   *
   * @param transactionId the transaction to refund
   * @param amount the amount to give back
   * @return whether the refund was accepted
   */
  PaymentResult refund(String transactionId, Money amount);
}
