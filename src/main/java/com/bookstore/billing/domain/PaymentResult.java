package com.bookstore.billing.domain;

/**
 * The answer of the payment provider, in our words.
 *
 * @param accepted whether the money was moved
 * @param transactionId the provider's reference for the transaction, empty when refused
 * @param errorCode why the payment was refused, empty when accepted
 * @param amountInCents the amount the provider handled, in cents
 */
public record PaymentResult(
    boolean accepted, String transactionId, String errorCode, long amountInCents) {}
