package com.bookstore.waitlist.infrastructure;

import com.bookstore.waitlist.domain.Reservation;
import com.bookstore.waitlist.domain.ReservationRepository;
import com.bookstore.waitlist.domain.ReservationStatus;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Keeps the reservations in memory, in the order they were made. */
public class InMemoryReservationRepository implements ReservationRepository {

  private final Map<String, Reservation> reservations = new LinkedHashMap<>();
  private int lastNumber = 0;

  @Override
  public String nextId() {
    lastNumber++;
    return "RES-" + lastNumber;
  }

  @Override
  public void save(Reservation reservation) {
    reservations.put(reservation.id(), reservation);
  }

  @Override
  public Optional<Reservation> findById(String id) {
    return Optional.ofNullable(reservations.get(id));
  }

  @Override
  public List<Reservation> findActive() {
    return reservations.values().stream()
        .filter(reservation -> reservation.status() == ReservationStatus.ACTIVE)
        .toList();
  }
}
