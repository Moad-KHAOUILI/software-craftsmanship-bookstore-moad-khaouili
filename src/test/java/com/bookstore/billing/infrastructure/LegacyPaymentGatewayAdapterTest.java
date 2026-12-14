package com.bookstore.billing.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookstore.billing.domain.PaymentResult;
import com.bookstore.external.LegacyPaymentGatewayClient;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Money;
import org.junit.jupiter.api.Test;

/** Integration test against the provider's real client, which runs in memory. */
class LegacyPaymentGatewayAdapterTest {

  private static final EmailAddress ANN = new EmailAddress("ann@example.com");

  private final LegacyPaymentGatewayAdapter adapter =
      new LegacyPaymentGatewayAdapter(new LegacyPaymentGatewayClient());

  @Test
  void anAcceptedPaymentIsTranslatedIntoOurWords() {
    PaymentResult result = adapter.charge(ANN, "4111111111111111", Money.of(73.45));

    assertTrue(result.accepted());
    assertTrue(result.transactionId().startsWith("TXN"));
    assertEquals(7345, result.amountInCents());
  }

  @Test
  void aShortCardNumberIsRefusedWithTheProvidersErrorCode() {
    PaymentResult result = adapter.charge(ANN, "4111", Money.of(73.45));

    assertFalse(result.accepted());
    assertEquals("E42_INVALID_CARD", result.errorCode());
  }

  @Test
  void aRefundIsAcceptedUnderTheTransactionOfThePayment() {
    PaymentResult result = adapter.refund("TXN1001", Money.of(73.45));

    assertTrue(result.accepted());
    assertEquals("TXN1001-R", result.transactionId());
  }
}
