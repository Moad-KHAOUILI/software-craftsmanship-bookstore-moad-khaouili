package com.bookstore.customers.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.bookstore.Fixtures;
import com.bookstore.RecordingLogger;
import com.bookstore.customers.domain.Customer;
import com.bookstore.customers.infrastructure.InMemoryCustomerRepository;
import com.bookstore.shared.domain.CustomerType;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.InvalidValueException;
import com.bookstore.shared.domain.Money;
import java.util.List;
import org.junit.jupiter.api.Test;

class CustomerServiceTest {

  private final RecordingLogger logger = new RecordingLogger();
  private final CustomerService service =
      new CustomerService(new InMemoryCustomerRepository(), logger);

  @Test
  void registeringGivesTheCustomerTheNextIdAndLogsIt() {
    Customer ann = service.register(registration("Ann Peeters", "ann@example.com"));

    assertEquals("CUST-1", ann.id().value());
    assertEquals(List.of("registered client CUST-1 (ann@example.com)"), logger.messages);
  }

  @Test
  void anEmailAddressCanOnlyBeRegisteredOnce() {
    service.register(registration("Ann Peeters", "ann@example.com"));

    DomainException error =
        assertThrows(
            DomainException.class,
            () -> service.register(registration("Ann Other", "ann@example.com")));
    assertEquals("email already used", error.getMessage());
  }

  @Test
  void aCustomerNeedsAName() {
    DomainException error =
        assertThrows(DomainException.class, () -> service.register(registration(" ", "a@b.com")));

    assertEquals("name is required", error.getMessage());
  }

  @Test
  void anInvalidEmailAddressIsRefused() {
    assertThrows(
        InvalidValueException.class, () -> service.register(registration("Ann", "no-at-sign")));
  }

  @Test
  void aCustomerEarnsOneLoyaltyPointPerTenEuros() {
    Customer ann = service.register(registration("Ann Peeters", "ann@example.com"));

    service.awardLoyaltyPoints(ann.id(), Money.of(73.45));

    assertEquals(7, service.findCustomer(ann.id()).orElseThrow().loyaltyPoints());
  }

  private static Registration registration(String name, String email) {
    return new Registration(name, email, Fixtures.belgianAddress(), CustomerType.GOLD);
  }
}
