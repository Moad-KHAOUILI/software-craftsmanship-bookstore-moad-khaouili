package com.bookstore.billing.domain;

import com.bookstore.shared.domain.Money;

/**
 * The three amounts printed on an invoice, taken over from the order so the invoice total always
 * equals the order total.
 *
 * @param exclVat the amount before VAT, after discount
 * @param vat the VAT
 * @param total what the customer pays, shipping and gift wrapping included
 */
public record InvoiceAmounts(Money exclVat, Money vat, Money total) {}
