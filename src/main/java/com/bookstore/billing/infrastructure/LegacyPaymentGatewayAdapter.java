package com.bookstore.billing.infrastructure;

import com.bookstore.billing.domain.PaymentProvider;
import com.bookstore.billing.domain.PaymentResult;
import com.bookstore.external.LegacyPaymentGatewayClient;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Money;
import java.util.Map;

/**
 * Adapter and anti-corruption layer around the payment provider's client. The provider's names
 * (txn_stat, err_cd, amt_cents, a map of strings) stop here; before, they had leaked into
 * OrderService and BillingService. The client itself is the provider's code and is not changed.
 */
public class LegacyPaymentGatewayAdapter implements PaymentProvider {

  private static final String ACCEPTED = "OK";
  private static final String CURRENCY = "EUR";

  private final LegacyPaymentGatewayClient client;

  /**
   * Creates the adapter.
   *
   * @param client the provider's client
   */
  public LegacyPaymentGatewayAdapter(LegacyPaymentGatewayClient client) {
    this.client = client;
  }

  @Override
  public PaymentResult charge(EmailAddress payer, String cardNumber, Money amount) {
    return toResult(client.doPayment(payer.value(), cardNumber, (int) amount.cents(), CURRENCY));
  }

  @Override
  public PaymentResult refund(String transactionId, Money amount) {
    return toResult(client.doRefund(transactionId, (int) amount.cents()));
  }

  private static PaymentResult toResult(Map<String, String> response) {
    return new PaymentResult(
        ACCEPTED.equals(response.get("txn_stat")),
        response.getOrDefault("txn_id", ""),
        response.getOrDefault("err_cd", ""),
        Long.parseLong(response.get("amt_cents")));
  }
}
