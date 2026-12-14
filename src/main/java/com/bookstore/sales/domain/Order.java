package com.bookstore.sales.domain;

import com.bookstore.shared.domain.Address;
import com.bookstore.shared.domain.AggregateRoot;
import com.bookstore.shared.domain.CustomerId;
import com.bookstore.shared.domain.DomainException;
import com.bookstore.shared.domain.EmailAddress;
import com.bookstore.shared.domain.Money;
import com.bookstore.shared.domain.OrderId;
import java.util.List;

/**
 * A customer's order. Aggregate root of Sales: it owns its lines, calculates its own amounts from
 * them and guards its status, so the total always matches the lines and the status can only move
 * the way the business allows. Other aggregates are referenced by id: the customer by CustomerId,
 * the books by ISBN.
 */
public class Order extends AggregateRoot {

  /** The most lines one order may have. */
  public static final int MAX_LINES = 20;

  private final OrderId id;
  private final CustomerId customerId;
  private final String customerName;
  private final EmailAddress customerEmail;
  private final Address deliveryAddress;
  private final List<OrderLine> lines;
  private final DeliveryOptions delivery;
  private final PaymentMethod paymentMethod;
  private final int weightGrams;
  private final Money subTotal;
  private final Money discount;
  private final Money vat;
  private final Money shippingCost;
  private final Money total;
  private OrderStatus status = OrderStatus.NEW;
  private String paymentTransactionId;

  private Order(
      OrderId id,
      Buyer buyer,
      List<OrderLine> lines,
      DeliveryOptions delivery,
      PaymentMethod paymentMethod,
      int weightGrams,
      PriceBreakdown price) {
    this.id = id;
    this.customerId = buyer.id();
    this.customerName = buyer.name();
    this.customerEmail = buyer.email();
    this.deliveryAddress = buyer.address();
    this.lines = List.copyOf(lines);
    this.delivery = delivery;
    this.paymentMethod = paymentMethod;
    this.weightGrams = weightGrams;
    this.subTotal = price.subTotal().rounded();
    this.discount = price.discount().rounded();
    this.vat = price.vat().rounded();
    this.shippingCost = price.shippingCost().rounded();
    this.total = price.total().rounded();
  }

  /**
   * Creates a new order, priced from its lines. Factory method: the order is complete and
   * consistent the moment it exists, instead of being assembled one setter at a time.
   *
   * @param id the id of the new order
   * @param buyer the customer placing the order
   * @param lines the books ordered
   * @param delivery the delivery the customer chose
   * @param paymentMethod how the customer pays
   * @param couponCode the coupon the customer entered, or null
   * @param pricing the pricing rules
   * @return the order, in status NEW and not yet confirmed
   * @throws DomainException if there are no lines or more than {@value #MAX_LINES}
   */
  public static Order place(
      OrderId id,
      Buyer buyer,
      List<OrderLine> lines,
      DeliveryOptions delivery,
      PaymentMethod paymentMethod,
      String couponCode,
      OrderPricing pricing) {
    if (lines.isEmpty()) {
      throw new DomainException("cart is empty");
    }
    if (lines.size() > MAX_LINES) {
      throw new DomainException("too many lines");
    }
    Money subTotal = Money.ZERO;
    int weightGrams = 0;
    for (OrderLine line : lines) {
      subTotal = subTotal.plus(line.lineTotal());
      weightGrams += line.weightGrams();
    }
    PriceBreakdown price = pricing.price(subTotal, weightGrams, buyer, delivery, couponCode);
    return new Order(id, buyer, lines, delivery, paymentMethod, weightGrams, price);
  }

  /**
   * Confirms a placed order and raises OrderPlaced.
   *
   * @param transactionId the transaction of the payment made at checkout, or null when the customer
   *     pays later by bank transfer
   */
  public void confirm(String transactionId) {
    if (transactionId != null) {
      recordPayment(transactionId);
    }
    raise(
        new OrderPlaced(
            id,
            customerId,
            customerName,
            customerEmail,
            deliveryAddress,
            delivery.method().needsShipment(),
            delivery.priority(),
            items(),
            weightGrams,
            subTotal.minus(discount),
            vat,
            shippingCost,
            total,
            status == OrderStatus.PAID,
            paymentTransactionId));
  }

  /**
   * Records that the order was paid. Does nothing when the order is no longer waiting for payment,
   * so a late bank transfer cannot move a shipped order back.
   *
   * @param transactionId the transaction of the payment
   */
  public void recordPayment(String transactionId) {
    if (status == OrderStatus.NEW) {
      status = OrderStatus.PAID;
      paymentTransactionId = transactionId;
    }
  }

  /**
   * Moves the order to the next status. Shipping raises OrderShipped, delivery raises
   * OrderDelivered.
   *
   * @param next the status to move to
   * @throws DomainException if the order was cancelled or cannot move to that status
   */
  public void advanceTo(OrderStatus next) {
    if (status == OrderStatus.CANCELLED) {
      throw new DomainException("order " + id + " is cancelled, cannot change status");
    }
    if (!status.canMoveTo(next)) {
      throw new DomainException("cannot go from " + status.code() + " to " + next.code());
    }
    status = next;
    if (next == OrderStatus.SHIPPED) {
      raise(new OrderShipped(id, items()));
    } else if (next == OrderStatus.DELIVERED) {
      raise(new OrderDelivered(id));
    }
  }

  /**
   * Cancels the order and raises OrderCancelled.
   *
   * @throws DomainException if the order was already shipped or cancelled
   */
  public void cancel() {
    if (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED) {
      throw new DomainException("order already shipped");
    }
    if (status == OrderStatus.CANCELLED) {
      throw new DomainException("order already cancelled");
    }
    status = OrderStatus.CANCELLED;
    raise(new OrderCancelled(id, customerEmail, items()));
  }

  /** Returns the number of copies on all lines together. */
  public int itemCount() {
    return lines.stream().mapToInt(OrderLine::quantity).sum();
  }

  private List<OrderedItem> items() {
    return lines.stream().map(line -> new OrderedItem(line.isbn(), line.quantity())).toList();
  }

  public OrderId id() {
    return id;
  }

  public CustomerId customerId() {
    return customerId;
  }

  public String customerName() {
    return customerName;
  }

  public EmailAddress customerEmail() {
    return customerEmail;
  }

  public Address deliveryAddress() {
    return deliveryAddress;
  }

  public List<OrderLine> lines() {
    return lines;
  }

  public DeliveryOptions delivery() {
    return delivery;
  }

  public PaymentMethod paymentMethod() {
    return paymentMethod;
  }

  public OrderStatus status() {
    return status;
  }

  public String paymentTransactionId() {
    return paymentTransactionId;
  }

  public Money subTotal() {
    return subTotal;
  }

  public Money discount() {
    return discount;
  }

  public Money vat() {
    return vat;
  }

  public Money shippingCost() {
    return shippingCost;
  }

  public Money total() {
    return total;
  }
}
