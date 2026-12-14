package com.bookstore.notification.application;

import com.bookstore.waitlist.domain.CopyReserved;
import com.bookstore.waitlist.domain.ReservationExpired;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Tells customers on a waiting list that a copy is held for them, or that the hold ended. */
public class WaitlistNotifications {

  private static final DateTimeFormatter DEADLINE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

  private final NotificationGateway gateway;
  private final ZoneId zone;
  private final String shopName;

  /**
   * Creates the notifications.
   *
   * @param gateway how messages are sent
   * @param zone the time zone the deadline is written in
   * @param shopName the name the mails are signed with
   */
  public WaitlistNotifications(NotificationGateway gateway, ZoneId zone, String shopName) {
    this.gateway = gateway;
    this.zone = zone;
    this.shopName = shopName;
  }

  /** Reacts to CopyReserved: tells the customer the book is waiting for them, and until when. */
  public void announceReservation(CopyReserved reservation) {
    gateway.sendEmail(
        reservation.email().value(),
        "A copy of " + reservation.isbn() + " is waiting for you",
        "Good news: the book you were waiting for is back.\n"
            + "We hold a copy for you until "
            + DEADLINE.format(reservation.expiresAt().atZone(zone))
            + " (reservation "
            + reservation.reservationId()
            + ").\n\n"
            + shopName);
  }

  /** Reacts to ReservationExpired: tells the customer the held copy went back on sale. */
  public void announceExpiry(ReservationExpired reservation) {
    gateway.sendEmail(
        reservation.email().value(),
        "Your reservation " + reservation.reservationId() + " has expired",
        "The copy of "
            + reservation.isbn()
            + " we held for you went to the next customer in line.\n"
            + "You can join the waiting list again at any time.\n\n"
            + shopName);
  }
}
