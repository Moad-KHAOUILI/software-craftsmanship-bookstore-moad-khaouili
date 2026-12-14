package com.bookstore.sales.application;

import static com.bookstore.Fixtures.CLEAN_CODE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bookstore.Fixtures;
import com.bookstore.RecordingLogger;
import com.bookstore.StubPaymentProvider;
import com.bookstore.billing.application.PaymentService;
import com.bookstore.catalog.application.CatalogService;
import com.bookstore.catalog.domain.Book;
import com.bookstore.catalog.domain.PriceRule;
import com.bookstore.catalog.infrastructure.InMemoryBookRepository;
import com.bookstore.customers.application.CustomerService;
import com.bookstore.customers.application.Registration;
import com.bookstore.customers.infrastructure.InMemoryCustomerRepository;
import com.bookstore.inventory.application.InventoryService;
import com.bookstore.inventory.infrastructure.InMemoryStockRepository;
import com.bookstore.sales.domain.Order;
import com.bookstore.sales.domain.OrderCancelled;
import com.bookstore.sales.domain.OrderPlaced;
import com.bookstore.sales.domain.OrderPricing;
import com.bookstore.sales.domain.OrderStatus;
import com.bookstore.sales.infrastructure.InMemoryCartRepository;
import com.bookstore.sales.infrastructure.InMemoryOrderRepository;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.CustomerType;
import com.bookstore.shared.domain.DomainEvent;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.Money;
import com.bookstore.shared.infrastructure.InMemoryEventBus;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class OrderServiceTest {

  private final RecordingLogger logger = new RecordingLogger();
  private final InMemoryEventBus events = new InMemoryEventBus();
  private final List<DomainEvent> published = new ArrayList<>();
  private final InMemoryBookRepository books = new InMemoryBookRepository();
  private final InventoryService inventory =
      new InventoryService(new InMemoryStockRepository(), events, logger);
  private final CustomerService customers =
      new CustomerService(new InMemoryCustomerRepository(), logger);
  private final CatalogService catalog = new CatalogService(books, events, logger);
  private final InMemoryCartRepository cartRepository = new InMemoryCartRepository();
  private final CartService carts =
      new CartService(cartRepository, customers, catalog, inventory, logger);

  private StubPaymentProvider provider = StubPaymentProvider.accepting();
  private CustomerId ann;

  @BeforeEach
  void setUp() {
    events.subscribe(DomainEvent.class, published::add);
    books.save(
        new Book(
            CLEAN_CODE,
            "Clean Code",
            "Robert C. Martin",
            "TECH",
            Money.of(42.50),
            700,
            PriceRule.listPrice()));
    inventory.registerStock(CLEAN_CODE, 5);
    ann =
        customers
            .register(
                new Registration(
                    "Ann Peeters", "ann@example.com", Fixtures.belgianAddress(), CustomerType.GOLD))
            .id();
  }

  @Test
  void placingAnOrderChargesTheCardAndPublishesOrderPlaced() {
    carts.addToCart(ann, CLEAN_CODE.value(), 1);

    Order order = service().placeOrder(byCard());

    assertEquals(OrderStatus.PAID, order.status());
    assertEquals(1, provider.charges);
    OrderPlaced placed = assertInstanceOf(OrderPlaced.class, published.get(0));
    assertEquals(order.id(), placed.orderId());
  }

  @Test
  void placingAnOrderEmptiesTheCart() {
    carts.addToCart(ann, CLEAN_CODE.value(), 2);

    service().placeOrder(byCard());

    assertEquals(0, carts.itemCount(ann));
  }

  @Test
  void aRefusedPaymentPlacesNoOrderAndKeepsTheCart() {
    provider = StubPaymentProvider.refusing();
    carts.addToCart(ann, CLEAN_CODE.value(), 1);
    OrderService service = service();

    DomainException error = assertThrows(DomainException.class, () -> service.placeOrder(byCard()));

    assertEquals("payment refused: E42_INVALID_CARD", error.getMessage());
    assertTrue(service.allOrders().isEmpty(), "no order may be saved");
    assertTrue(published.isEmpty(), "no event may be published");
    assertEquals(1, carts.itemCount(ann));
  }

  @Test
  void anEmptyCartCannotBeOrdered() {
    DomainException error =
        assertThrows(DomainException.class, () -> service().placeOrder(byCard()));

    assertEquals("cart is empty", error.getMessage());
  }

  @Test
  void booksThatSoldOutInTheMeantimeCannotBeOrdered() {
    carts.addToCart(ann, CLEAN_CODE.value(), 2);
    inventory.reserve(CLEAN_CODE, 4);

    DomainException error =
        assertThrows(DomainException.class, () -> service().placeOrder(byCard()));

    assertEquals("not enough stock for Clean Code", error.getMessage());
  }

  @Test
  void anOrderPaidByTransferIsNotChargedAndWaitsForPayment() {
    carts.addToCart(ann, CLEAN_CODE.value(), 1);

    Order order =
        service().placeOrder(PlaceOrderCommand.forCustomer(ann).payingByTransfer().build());

    assertEquals(OrderStatus.NEW, order.status());
    assertEquals(0, provider.charges);
  }

  @Test
  void cancellingAnOrderPublishesOrderCancelled() {
    carts.addToCart(ann, CLEAN_CODE.value(), 1);
    OrderService service = service();
    Order order = service.placeOrder(byCard());

    service.cancelOrder(order.id());

    assertInstanceOf(OrderCancelled.class, published.get(published.size() - 1));
    assertEquals(OrderStatus.CANCELLED, service.order(order.id()).status());
  }

  @Test
  void theLifetimeValueIsTheSumOfAllOrdersOfTheCustomer() {
    OrderService service = service();
    carts.addToCart(ann, CLEAN_CODE.value(), 1);
    Order first = service.placeOrder(byCard());
    carts.addToCart(ann, CLEAN_CODE.value(), 1);
    Order second = service.placeOrder(byCard());

    assertEquals(first.total().plus(second.total()), service.lifetimeValue(ann));
  }

  private PlaceOrderCommand byCard() {
    return PlaceOrderCommand.forCustomer(ann).payingWith("CARD", "4111111111111111").build();
  }

  private OrderService service() {
    return new OrderService(
        new InMemoryOrderRepository(),
        cartRepository,
        customers,
        catalog,
        inventory,
        new PaymentService(provider, (transactionId, cents) -> {}, logger),
        new OrderPricing(),
        events,
        logger);
  }
}
