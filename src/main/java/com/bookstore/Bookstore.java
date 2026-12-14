package com.bookstore;

import com.bookstore.billing.application.BillingService;
import com.bookstore.billing.application.PaymentService;
import com.bookstore.billing.domain.InvoicePaid;
import com.bookstore.billing.domain.PaymentProvider;
import com.bookstore.billing.infrastructure.ConsoleReceipts;
import com.bookstore.billing.infrastructure.InMemoryInvoiceRepository;
import com.bookstore.billing.infrastructure.LegacyPaymentGatewayAdapter;
import com.bookstore.catalog.application.CatalogService;
import com.bookstore.catalog.domain.BookAddedToCatalog;
import com.bookstore.catalog.infrastructure.InMemoryBookRepository;
import com.bookstore.customers.application.CustomerService;
import com.bookstore.customers.infrastructure.InMemoryCustomerRepository;
import com.bookstore.external.LegacyPaymentGatewayClient;
import com.bookstore.inventory.application.InventoryService;
import com.bookstore.inventory.domain.StockReplenished;
import com.bookstore.inventory.infrastructure.InMemoryStockRepository;
import com.bookstore.notification.application.OrderNotifications;
import com.bookstore.notification.application.WaitlistNotifications;
import com.bookstore.notification.infrastructure.ConsoleEmailSender;
import com.bookstore.reporting.application.ReportService;
import com.bookstore.sales.application.CartService;
import com.bookstore.sales.application.OrderService;
import com.bookstore.sales.domain.CartRepository;
import com.bookstore.sales.domain.OrderCancelled;
import com.bookstore.sales.domain.OrderDelivered;
import com.bookstore.sales.domain.OrderPlaced;
import com.bookstore.sales.domain.OrderPricing;
import com.bookstore.sales.domain.OrderShipped;
import com.bookstore.sales.domain.OrderedItem;
import com.bookstore.sales.infrastructure.InMemoryCartRepository;
import com.bookstore.sales.infrastructure.InMemoryOrderRepository;
import com.bookstore.shared.application.EventBus;
import com.bookstore.shared.infrastructure.ConsoleLogger;
import com.bookstore.shared.infrastructure.InMemoryEventBus;
import com.bookstore.shipping.application.ShippingService;
import com.bookstore.shipping.infrastructure.InMemoryShipmentRepository;
import com.bookstore.waitlist.application.WaitlistService;
import com.bookstore.waitlist.domain.CopyReserved;
import com.bookstore.waitlist.domain.ReservationExpired;
import com.bookstore.waitlist.domain.ReservationFactory;
import com.bookstore.waitlist.domain.ReservationRepository;
import com.bookstore.waitlist.infrastructure.CatalogBookListing;
import com.bookstore.waitlist.infrastructure.CustomerServiceDirectory;
import com.bookstore.waitlist.infrastructure.InMemoryReservationRepository;
import com.bookstore.waitlist.infrastructure.InMemoryWaitingListRepository;
import com.bookstore.waitlist.infrastructure.InventoryWarehouseStock;
import java.time.Clock;

/**
 * Composition root: creates every service with its repositories and adapters, and subscribes the
 * contexts to each other's events. The only class that knows the whole system; every other class
 * receives what it needs through its constructor.
 */
public class Bookstore {

  private static final String SHOP_NAME = "The Bookstore";

  private final ConsoleLogger logger = new ConsoleLogger();
  private final EventBus events = new InMemoryEventBus();

  private final CatalogService catalog;
  private final InventoryService inventory;
  private final CustomerService customers;
  private final CartService carts;
  private final OrderService orders;
  private final BillingService billing;
  private final ShippingService shipping;
  private final ReportService reports;
  private final WaitlistService waitlist;

  /** Creates a bookstore with empty in-memory storage and today's clock. */
  public Bookstore() {
    this(Clock.systemDefaultZone());
  }

  /**
   * Creates a bookstore with empty in-memory storage.
   *
   * @param clock the clock that dates reports and times reservations
   */
  public Bookstore(Clock clock) {
    PaymentProvider paymentProvider =
        new LegacyPaymentGatewayAdapter(new LegacyPaymentGatewayClient());
    CartRepository cartRepository = new InMemoryCartRepository();

    catalog = new CatalogService(new InMemoryBookRepository(), events, logger);
    inventory = new InventoryService(new InMemoryStockRepository(), events, logger);
    customers = new CustomerService(new InMemoryCustomerRepository(), logger);
    carts = new CartService(cartRepository, customers, catalog, inventory, logger);
    orders =
        new OrderService(
            new InMemoryOrderRepository(),
            cartRepository,
            customers,
            catalog,
            inventory,
            new PaymentService(paymentProvider, new ConsoleReceipts(), logger),
            new OrderPricing(),
            events,
            logger);
    billing = new BillingService(new InMemoryInvoiceRepository(), paymentProvider, events, logger);
    shipping = new ShippingService(new InMemoryShipmentRepository(), logger);
    reports = new ReportService(orders, inventory, clock);
    ReservationRepository reservations = new InMemoryReservationRepository();
    waitlist =
        new WaitlistService(
            new InMemoryWaitingListRepository(),
            reservations,
            new ReservationFactory(reservations, clock, ReservationFactory.DEFAULT_HOLD_PERIOD),
            new InventoryWarehouseStock(inventory),
            new CustomerServiceDirectory(customers),
            new CatalogBookListing(catalog),
            events,
            clock,
            logger);
    ConsoleEmailSender mail = new ConsoleEmailSender();
    OrderNotifications notifications = new OrderNotifications(mail, billing, shipping, SHOP_NAME);
    WaitlistNotifications waitlistNotifications =
        new WaitlistNotifications(mail, clock.getZone(), SHOP_NAME);

    subscribeToEvents(notifications, waitlistNotifications);
  }

  // The order of the subscriptions is the order of the reactions, and so of the output.
  private void subscribeToEvents(
      OrderNotifications notifications, WaitlistNotifications waitlistNotifications) {
    events.subscribe(
        BookAddedToCatalog.class,
        event -> inventory.registerStock(event.isbn(), event.initialStock()));

    events.subscribe(OrderPlaced.class, event -> reserveStock(event));
    events.subscribe(OrderPlaced.class, billing::issueInvoiceFor);
    events.subscribe(OrderPlaced.class, shipping::createShipmentFor);
    events.subscribe(OrderPlaced.class, notifications::confirmOrder);
    events.subscribe(
        OrderPlaced.class,
        event -> customers.awardLoyaltyPoints(event.customerId(), event.total()));

    events.subscribe(OrderShipped.class, event -> shipping.handOverToCarrier(event.orderId()));
    events.subscribe(
        OrderShipped.class,
        event -> event.items().forEach(item -> inventory.shipOut(item.isbn(), item.quantity())));
    events.subscribe(OrderDelivered.class, event -> shipping.markDelivered(event.orderId()));

    events.subscribe(OrderCancelled.class, billing::refundInvoiceFor);
    events.subscribe(
        OrderCancelled.class,
        event -> event.items().forEach(item -> inventory.release(item.isbn(), item.quantity())));
    events.subscribe(OrderCancelled.class, notifications::announceCancellation);
    events.subscribe(
        OrderCancelled.class,
        event -> event.items().forEach(item -> waitlist.offerAvailableCopies(item.isbn())));

    events.subscribe(
        InvoicePaid.class, event -> orders.recordPayment(event.orderId(), event.transactionId()));

    events.subscribe(StockReplenished.class, event -> waitlist.offerAvailableCopies(event.isbn()));
    events.subscribe(CopyReserved.class, waitlistNotifications::announceReservation);
    events.subscribe(ReservationExpired.class, waitlistNotifications::announceExpiry);
  }

  private void reserveStock(OrderPlaced event) {
    for (OrderedItem item : event.items()) {
      inventory.reserve(item.isbn(), item.quantity());
    }
  }

  public CatalogService catalog() {
    return catalog;
  }

  public InventoryService inventory() {
    return inventory;
  }

  public CustomerService customers() {
    return customers;
  }

  public CartService carts() {
    return carts;
  }

  public OrderService orders() {
    return orders;
  }

  public BillingService billing() {
    return billing;
  }

  public ShippingService shipping() {
    return shipping;
  }

  public ReportService reports() {
    return reports;
  }

  public WaitlistService waitlist() {
    return waitlist;
  }

  /** Returns how many informational messages were logged so far. */
  public int logMessageCount() {
    return logger.messageCount();
  }
}
