package com.bookstore.sales.application;

import com.bookstore.billing.application.PaymentService;
import com.bookstore.catalog.application.CatalogService;
import com.bookstore.catalog.domain.Book;
import com.bookstore.customers.application.CustomerService;
import com.bookstore.customers.domain.Customer;
import com.bookstore.inventory.application.InventoryService;
import com.bookstore.sales.domain.Buyer;
import com.bookstore.sales.domain.Cart;
import com.bookstore.sales.domain.CartItem;
import com.bookstore.sales.domain.CartRepository;
import com.bookstore.sales.domain.DeliveryOptions;
import com.bookstore.sales.domain.Order;
import com.bookstore.sales.domain.OrderLine;
import com.bookstore.sales.domain.OrderPricing;
import com.bookstore.sales.domain.OrderRepository;
import com.bookstore.sales.domain.OrderStatus;
import com.bookstore.sales.domain.PaymentMethod;
import com.bookstore.sales.domain.ShippingMethod;
import com.bookstore.shared.application.EventBus;
import com.bookstore.shared.application.Logger;
import com.bookstore.shared.application.Text;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.Money;
import com.bookstore.shared.domain.OrderId;
import java.util.ArrayList;
import java.util.List;

/**
 * Use cases of an order: placing it, moving it through its statuses and cancelling it. Everything
 * other contexts do in reaction (invoice, shipment, stock, mail, loyalty points) follows from the
 * events the order raises; this service does not call them.
 */
public class OrderService {

  private final OrderRepository orders;
  private final CartRepository carts;
  private final CustomerService customers;
  private final CatalogService catalog;
  private final InventoryService inventory;
  private final PaymentService payments;
  private final OrderPricing pricing;
  private final EventBus events;
  private final Logger logger;

  /**
   * Creates the service.
   *
   * @param orders where the orders are kept
   * @param carts the carts orders are placed from
   * @param customers to look up the customer placing an order
   * @param catalog to look up the books ordered
   * @param inventory to check that enough copies are available
   * @param payments to charge a card or PayPal account at checkout
   * @param pricing the pricing rules
   * @param events where the events of the orders are published
   * @param logger the operations log
   */
  public OrderService(
      OrderRepository orders,
      CartRepository carts,
      CustomerService customers,
      CatalogService catalog,
      InventoryService inventory,
      PaymentService payments,
      OrderPricing pricing,
      EventBus events,
      Logger logger) {
    this.orders = orders;
    this.carts = carts;
    this.customers = customers;
    this.catalog = catalog;
    this.inventory = inventory;
    this.payments = payments;
    this.pricing = pricing;
    this.events = events;
    this.logger = logger;
  }

  /**
   * Places an order for everything in the customer's cart, charges it when the customer pays by
   * card or PayPal, publishes OrderPlaced and empties the cart.
   *
   * @return the placed order
   * @throws DomainException if the customer is unknown, the cart is empty, a method is not
   *     supported, a book is unknown or out of stock, or the payment is refused
   */
  public Order placeOrder(
      CustomerId customerId,
      String paymentMethod,
      String shippingMethod,
      String cardNumber,
      boolean giftWrap,
      boolean priority,
      String couponCode) {
    Customer customer =
        customers
            .findCustomer(customerId)
            .orElseThrow(() -> new DomainException("unknown user " + customerId));
    Cart cart = carts.findByOwner(customerId).orElse(new Cart(null, customerId));
    List<OrderLine> lines = linesFor(cart);
    if (lines.isEmpty()) {
      throw new DomainException("cart is empty");
    }
    DeliveryOptions delivery =
        new DeliveryOptions(ShippingMethod.fromCode(shippingMethod), priority, giftWrap);
    PaymentMethod payment = PaymentMethod.fromCode(paymentMethod);

    Order order =
        Order.place(
            orders.nextId(), buyer(customer), lines, delivery, payment, couponCode, pricing);
    String transactionId = null;
    if (payment.isPaidAtCheckout()) {
      transactionId = payments.chargeAtCheckout(customer.email(), cardNumber, order.total());
    }
    order.confirm(transactionId);
    orders.save(order);
    events.publishAll(order.pullEvents());

    cart.clear();
    carts.save(cart);
    logger.log(
        "order " + order.id() + " placed by " + customerId + " for " + order.total().formatted());
    return order;
  }

  /**
   * Moves an order to the next status, such as from paid (P) to shipped (S1).
   *
   * @param orderId the order
   * @param statusCode the short code of the new status
   * @throws DomainException if the order is unknown or cannot move to that status
   */
  public void advanceStatus(OrderId orderId, String statusCode) {
    Order order = order(orderId);
    order.advanceTo(OrderStatus.fromCode(statusCode));
    orders.save(order);
    events.publishAll(order.pullEvents());
    logger.log("order " + orderId + " is now " + order.status().code());
  }

  /**
   * Cancels an order that was not shipped yet.
   *
   * @throws DomainException if the order is unknown, shipped or already cancelled
   */
  public void cancelOrder(OrderId orderId) {
    Order order = order(orderId);
    order.cancel();
    orders.save(order);
    events.publishAll(order.pullEvents());
    logger.log("order " + orderId + " cancelled");
  }

  /** Records that an order placed for payment by bank transfer was paid. */
  public void recordPayment(OrderId orderId, String transactionId) {
    orders
        .findById(orderId)
        .ifPresent(
            order -> {
              order.recordPayment(transactionId);
              orders.save(order);
            });
  }

  /**
   * Returns an order.
   *
   * @throws DomainException if there is no such order
   */
  public Order order(OrderId orderId) {
    return orders
        .findById(orderId)
        .orElseThrow(() -> new DomainException("unknown order " + orderId));
  }

  /** Returns every order, in the order they were placed. */
  public List<Order> allOrders() {
    return orders.findAll();
  }

  /** Returns what a customer has ordered in all, cancelled orders included, rounded to cents. */
  public Money lifetimeValue(CustomerId customerId) {
    Money total = Money.ZERO;
    for (Order order : orders.findByCustomer(customerId)) {
      total = total.plus(order.total());
    }
    return total.rounded();
  }

  /** Returns the summary of an order as printed for the customer. */
  public String printOrderSummary(OrderId orderId) {
    Order order = order(orderId);
    StringBuilder text = new StringBuilder();
    text.append("ORDER ").append(order.id()).append(" [").append(order.status().code());
    text.append("]\n");
    text.append("client       : ").append(order.customerName()).append(" (");
    text.append(order.deliveryAddress().city()).append(", ");
    text.append(order.deliveryAddress().country()).append(")\n");
    for (OrderLine line : order.lines()) {
      text.append("  ").append(Text.pad(line.quantity() + "x " + line.title(), 40));
      text.append(line.lineTotal().formatted()).append("\n");
    }
    text.append("subtotal     : ").append(order.subTotal().formatted()).append("\n");
    text.append("discount     : ").append(order.discount().formatted()).append("\n");
    text.append("vat          : ").append(order.vat().formatted()).append("\n");
    text.append("shipping     : ").append(order.shippingCost().formatted()).append("\n");
    text.append("total        : ").append(order.total().formatted());
    return text.toString();
  }

  private List<OrderLine> linesFor(Cart cart) {
    List<OrderLine> lines = new ArrayList<>();
    for (CartItem item : cart.items()) {
      Book book = catalog.book(item.isbn());
      if (inventory.available(item.isbn()) < item.quantity()) {
        throw new DomainException("not enough stock for " + book.title());
      }
      lines.add(
          new OrderLine(
              book.isbn(), book.title(), item.quantity(), book.price(), book.weightGrams()));
    }
    return lines;
  }

  private static Buyer buyer(Customer customer) {
    return new Buyer(
        customer.id(),
        customer.name(),
        customer.email(),
        customer.address(),
        customer.type(),
        customer.loyaltyPoints());
  }
}
