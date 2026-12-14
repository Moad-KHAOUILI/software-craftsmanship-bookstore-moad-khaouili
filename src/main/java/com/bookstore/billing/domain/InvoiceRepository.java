package com.bookstore.billing.domain;

import com.bookstore.shared.domain.OrderId;
import java.util.Optional;

/** The invoices. Implemented outside the domain. */
public interface InvoiceRepository {

  /** Returns a new, unused invoice id. */
  String nextId();

  /** Adds or replaces an invoice. */
  void save(Invoice invoice);

  /** Finds an invoice by id. */
  Optional<Invoice> findById(String id);

  /** Finds the invoice of an order. */
  Optional<Invoice> findByOrderId(OrderId orderId);
}
