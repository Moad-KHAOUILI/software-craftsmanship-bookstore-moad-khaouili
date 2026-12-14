package com.bookstore.billing.infrastructure;

import com.bookstore.billing.domain.Invoice;
import com.bookstore.billing.domain.InvoiceRepository;
import com.bookstore.shared.domain.OrderId;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Keeps the invoices in memory and hands out ids INV-1, INV-2, ... */
public class InMemoryInvoiceRepository implements InvoiceRepository {

  private final Map<String, Invoice> invoices = new LinkedHashMap<>();
  private int sequence = 0;

  @Override
  public String nextId() {
    sequence++;
    return "INV-" + sequence;
  }

  @Override
  public void save(Invoice invoice) {
    invoices.put(invoice.id(), invoice);
  }

  @Override
  public Optional<Invoice> findById(String id) {
    return Optional.ofNullable(invoices.get(id));
  }

  @Override
  public Optional<Invoice> findByOrderId(OrderId orderId) {
    return invoices.values().stream()
        .filter(invoice -> invoice.orderId().equals(orderId))
        .findFirst();
  }
}
