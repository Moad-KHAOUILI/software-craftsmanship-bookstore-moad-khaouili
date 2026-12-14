package com.bookstore.sales.domain;

import com.bookstore.shared.domain.DomainException;

/**
 * Where an order is in its life. The short codes are what reports and order summaries show, so they
 * are kept; the code base itself uses the names.
 */
public enum OrderStatus {
  /** Placed, waiting for a bank transfer. */
  NEW("NEW"),
  /** Paid, waiting to be handed to the carrier. */
  PAID("P"),
  /** Handed to the carrier. */
  SHIPPED("S1"),
  /** Delivered to the customer. */
  DELIVERED("DONE"),
  /** Cancelled before it was shipped. */
  CANCELLED("CANC");

  private final String code;

  OrderStatus(String code) {
    this.code = code;
  }

  /** Returns the short code shown on summaries and reports, such as P. */
  public String code() {
    return code;
  }

  /**
   * Whether an order in this status may move to the next one. An order only moves forward, one step
   * at a time; cancelling is a separate transition, see {@link Order#cancel()}.
   */
  public boolean canMoveTo(OrderStatus next) {
    return switch (this) {
      case NEW -> next == PAID;
      case PAID -> next == SHIPPED;
      case SHIPPED -> next == DELIVERED;
      case DELIVERED, CANCELLED -> false;
    };
  }

  /**
   * Reads a status from its short code.
   *
   * @throws DomainException if no status has this code
   */
  public static OrderStatus fromCode(String code) {
    for (OrderStatus status : values()) {
      if (status.code.equals(code)) {
        return status;
      }
    }
    throw new DomainException("unknown order status " + code);
  }
}
