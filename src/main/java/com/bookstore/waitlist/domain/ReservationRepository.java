package com.bookstore.waitlist.domain;

import java.util.List;
import java.util.Optional;

/** Stores the reservations. */
public interface ReservationRepository {

  /** Hands out a new, unused reservation id. */
  String nextId();

  /** Stores a reservation, replacing the earlier one with the same id. */
  void save(Reservation reservation);

  /** Finds a reservation by its id. */
  Optional<Reservation> findById(String id);

  /** Returns the reservations that are still held. */
  List<Reservation> findActive();
}
